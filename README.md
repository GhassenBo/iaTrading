# Crypto AI Analyst v2

Personal-use crypto trading copilot: 24/7 market watch, opportunity detection,
position memory, contextual Telegram alerts and a bidirectional bot.

> **Personal use only.** The agent never executes orders — every decision stays
> with the human.

## What it does

1. Ingests Binance market data in real time (BTC + ETH by default, configurable).
2. Tracks your manually-entered positions and computes live unrealised P&L.
3. Runs two coupled loops:
   - **Fast loop (every ~90s):** rule-based opportunity detector
     (volume spike, RSI extremes, BB break, MACD cross, price-near-stop,
     news impact, funding-rate extreme, multi-TF alignment).
   - **Slow loop (every 15 min):** an LLM agent (Claude Sonnet 4.6) produces
     a structured opinion for each watched symbol.
4. When the detector triggers, the agent is woken out-of-cycle to qualify the
   situation in the context of your open positions.
5. Tiered alerts (`INFO` / `SIGNAL` / `ACTION`) are routed to Telegram with
   cooldowns to avoid noise.
6. A bidirectional Telegram bot lets you open / close / inspect positions
   from your phone.
7. A React dashboard shows the chart, positions, opinions, and alert feed.

## Stack

- **Backend:** Java 21, Spring Boot 3.3, Spring WebFlux, JPA, PostgreSQL 16 +
  TimescaleDB, ta4j, TelegramBots, Anthropic Messages API (raw WebClient).
- **Frontend:** React 18 + TypeScript + Vite, TailwindCSS, lightweight-charts,
  TanStack Query, Zustand.
- **Infra:** Docker Compose.

## Quick start

```bash
cp .env.example .env
# Edit .env: set ANTHROPIC_API_KEY, TELEGRAM_BOT_TOKEN, TELEGRAM_ALLOWED_CHAT_ID
docker compose up -d --build
```

- Backend: http://localhost:8080 (Basic Auth — credentials in `.env`)
- Frontend: http://localhost:5173

## Telegram commands

```
/buy SYMBOL PRICE QTY [stop=X] [tp=Y]   open a long
/sell SYMBOL PRICE QTY [stop=X] [tp=Y]  open a short
/close ID [PRICE]                       close a position
/stop ID PRICE                          update stop loss
/target ID PRICE                        update take profit
/positions                              list open positions
/position ID                            detail of a position
/status SYMBOL                          force an immediate AI analysis
/history [LIMIT]                        recent closed positions
/symbols                                watched symbols and prices
/mute MINUTES                           silence alerts
/unmute                                 re-enable alerts
/help                                   list all commands
```

## Architecture

See [`docs/architecture.md`](docs/architecture.md).

## Tests

```bash
cd backend && mvn test       # unit tests on rules, parser, P&L
cd frontend && npm run build  # type-check + bundle
```

## Project layout

```
crypto-ai-analyst/
├── docker-compose.yml
├── .env.example
├── backend/                 # Spring Boot 3.3 (Java 21)
│   └── src/main/java/com/ghassen/cryptoai/
│       ├── marketdata/      # Binance WebSocket + REST backfill
│       ├── indicators/      # ta4j wrappers
│       ├── positions/       # CRUD + P&L
│       ├── news/            # RSS + Fear & Greed + funding
│       ├── agent/           # LLM orchestrator + tools
│       ├── detector/        # Opportunity rules
│       ├── alerts/          # Routing + cooldown + mute
│       ├── telegram/        # Bot listener + command handlers
│       └── api/             # SSE streaming
└── frontend/                # React 18 + Vite
    └── src/pages/           # Dashboard / Positions / Opinions / Alerts / News / Settings
```
