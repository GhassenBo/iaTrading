# Architecture

```
┌────────────────────────────────────────────────────────────────────┐
│                          FRONTEND (React)                          │
│  Dashboard ─ Chart ─ Positions ─ Opinions ─ Alerts ─ News ─ Set.   │
└──────────────────────────┬─────────────────────────────────────────┘
                           │  REST + SSE  (Basic Auth)
┌──────────────────────────┴─────────────────────────────────────────┐
│                        BACKEND (Spring Boot)                       │
│                                                                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐      │
│  │ market-data  │  │  indicators  │  │   news-aggregator    │      │
│  │ (WS Binance) │  │    (ta4j)    │  │ (RSS / F&G / funding)│      │
│  └──────┬───────┘  └──────┬───────┘  └──────────┬───────────┘      │
│         │                 │                     │                  │
│         ▼                 ▼                     ▼                  │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │  TimescaleDB: candles + opinions + alerts_log + news +    │     │
│  │  positions + position_events + fear_greed_snapshots       │     │
│  └───────────────────────────────────────────────────────────┘     │
│         ▲                                          ▲               │
│         │                                          │               │
│  ┌──────┴───────────────────────┐    ┌─────────────┴────────────┐  │
│  │   OPPORTUNITY DETECTOR       │    │       POSITIONS          │  │
│  │   @Scheduled (every 90s)     │    │   CRUD + live P&L        │  │
│  │   10 deterministic rules     │    └──────────────────────────┘  │
│  └──────┬───────────────────────┘                  ▲               │
│         │ escalate (score >=3 OR HIGH pos rule)    │               │
│         ▼                                          │               │
│  ┌───────────────────────────────────────────────┐ │               │
│  │              AGENT ORCHESTRATOR               │ │               │
│  │   - 15-min periodic + on-demand               │ │               │
│  │   - 10 tools (incl. get_user_positions)───────┼─┘               │
│  │   - JSON output schema (Annex A)              │                 │
│  └──────┬────────────────────────────────────────┘                 │
│         ▼ OpinionEmittedEvent                                      │
│  ┌──────────────────────────────────────────────────────────┐      │
│  │   ALERT ROUTER (INFO / SIGNAL / ACTION + cooldown + mute)│      │
│  └──────┬──────────────────────────────────────────┬────────┘      │
│         ▼                                          ▼               │
│  ┌─────────────────┐                  ┌────────────────────────┐   │
│  │ alerts_log (DB) │                  │ TELEGRAM BOT (bidir.)  │   │
│  └─────────────────┘                  │  - push alerts         │   │
│                                       │  - 13 commands         │   │
│                                       └────────────────────────┘   │
└────────────────────────────────────────────────────────────────────┘
```

## Data flow

### 1. Market data
- On startup: REST backfill of 500 candles per (symbol, timeframe).
- WebSocket subscription `wss://stream.binance.com:9443/stream?streams=…`.
- On each closed kline: persisted to TimescaleDB and `CandleClosedEvent` fired.

### 2. Opportunity detector
Runs every 90 s per symbol. Builds a `MarketContext` (indicators across all
TFs, current price, open positions, recent news, funding rate) and evaluates
10 stateless rules:

| Rule | Strength |
|---|---|
| VolumeSpike | MEDIUM / HIGH |
| RsiExtreme | MEDIUM |
| BollingerBreakout | MEDIUM |
| MacdCross | MEDIUM |
| PriceApproachesPositionLevel | **HIGH** |
| PriceApproachesEntryLevel | MEDIUM |
| KeyLevelTouch | MEDIUM |
| NewsImpact | HIGH |
| FundingRateExtreme | LOW |
| MultiTimeframeAlignment | MEDIUM |

Score = sum of weights (LOW=1, MED=2, HIGH=4). Escalation rule:
```
score >= 3 OR any position-related rule is HIGH
AND no opportunity_detector opinion in the last 5 min
```

### 3. Agent
Uses the Anthropic Messages API directly (raw `WebClient` POST to
`/v1/messages`). Tool-use loop, max 10 iterations. The agent must call
`get_user_positions` and `get_portfolio_overview` first.

The output is a strict JSON object (Annex A in the spec) — parsed by
`OpinionParser` which is tolerant to markdown fences and surrounding text.

### 4. Alerts
`AlertLevelDecider` reconciles the agent's suggested level with content-based
heuristics (close/reduce advice ⇒ ACTION, direction flip ⇒ SIGNAL, high
confidence entry ⇒ ACTION/SIGNAL). `CooldownManager` enforces:
- ACTION: max 1 / 15 min / symbol
- SIGNAL: max 1 / 60 min / symbol
- INFO: never pushed to Telegram, only logged

`MuteService` supports `/mute N` from Telegram to silence alerts.

### 5. Telegram bot
Long-polling mode. Single-user — only `TELEGRAM_ALLOWED_CHAT_ID` receives
replies. Outbound queue rate-limited to ~25 msg/s (under the 30/s API limit).

## Storage

All enum-like columns use `VARCHAR(N) CHECK (col IN (...))` rather than
PostgreSQL native enums — simpler Hibernate mapping, same constraint power.

JSON fields (position_advice, entry_opportunity, key_signals, etc.) are
stored as `TEXT` and (de)serialised in the service layer with Jackson.

## Configuration

All via `.env`. The application reads through `@ConfigurationProperties`
prefixed `app.` (see `config/AppProperties.java`).
