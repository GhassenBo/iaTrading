CREATE EXTENSION IF NOT EXISTS timescaledb CASCADE;

-- Candles hypertable
CREATE TABLE candles (
    symbol      VARCHAR(20)    NOT NULL,
    timeframe   VARCHAR(10)    NOT NULL,
    time        TIMESTAMPTZ    NOT NULL,
    open        NUMERIC(20,8)  NOT NULL,
    high        NUMERIC(20,8)  NOT NULL,
    low         NUMERIC(20,8)  NOT NULL,
    close       NUMERIC(20,8)  NOT NULL,
    volume      NUMERIC(30,8)  NOT NULL,
    PRIMARY KEY (symbol, timeframe, time)
);

SELECT create_hypertable('candles', 'time', if_not_exists => TRUE);
CREATE INDEX idx_candles_symbol_tf_time_desc ON candles (symbol, timeframe, time DESC);

-- Positions
CREATE TABLE positions (
    id          BIGSERIAL PRIMARY KEY,
    symbol      VARCHAR(20)    NOT NULL,
    side        VARCHAR(10)    NOT NULL CHECK (side IN ('LONG','SHORT')),
    entry_price NUMERIC(20,8)  NOT NULL,
    quantity    NUMERIC(20,8)  NOT NULL,
    entry_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    status      VARCHAR(10)    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED')),
    exit_price  NUMERIC(20,8),
    exit_at     TIMESTAMPTZ,
    stop_loss   NUMERIC(20,8),
    take_profit NUMERIC(20,8),
    notes       TEXT,
    created_via VARCHAR(20)    NOT NULL DEFAULT 'WEB' CHECK (created_via IN ('TELEGRAM','WEB')),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_positions_symbol_status ON positions (symbol, status);

-- Position events
CREATE TABLE position_events (
    id          BIGSERIAL PRIMARY KEY,
    position_id BIGINT          NOT NULL REFERENCES positions(id) ON DELETE CASCADE,
    at          TIMESTAMPTZ     NOT NULL DEFAULT now(),
    event_type  VARCHAR(30)     NOT NULL CHECK (event_type IN ('OPENED','STOP_SET','TARGET_HIT','AGENT_SUGGESTION','CLOSED')),
    payload     TEXT
);

CREATE INDEX idx_position_events_pid ON position_events (position_id);

-- Opinions
CREATE TABLE opinions (
    id                  BIGSERIAL PRIMARY KEY,
    symbol              VARCHAR(20)    NOT NULL,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    direction           VARCHAR(10)    NOT NULL CHECK (direction IN ('BULLISH','BEARISH','NEUTRAL')),
    confidence          NUMERIC(4,3)   NOT NULL,
    horizon             VARCHAR(10)    NOT NULL CHECK (horizon IN ('SCALP','SWING','POSITION')),
    key_signals         TEXT           NOT NULL DEFAULT '[]',
    invalidation_level  NUMERIC(20,8),
    target_zones        TEXT           NOT NULL DEFAULT '[]',
    risk_flags          TEXT           NOT NULL DEFAULT '[]',
    reasoning           TEXT           NOT NULL,
    position_advice     TEXT           NOT NULL DEFAULT '[]',
    entry_opportunity   TEXT,
    trigger_type        VARCHAR(30)    NOT NULL DEFAULT 'SCHEDULED' CHECK (trigger_type IN ('SCHEDULED','OPPORTUNITY_DETECTOR')),
    trigger_reason      TEXT,
    alert_level         VARCHAR(10)    NOT NULL DEFAULT 'INFO' CHECK (alert_level IN ('INFO','SIGNAL','ACTION')),
    tool_calls          TEXT,
    raw_llm_response    TEXT
);

CREATE INDEX idx_opinions_symbol_created ON opinions (symbol, created_at DESC);

-- Alert log
CREATE TABLE alerts_log (
    id          BIGSERIAL PRIMARY KEY,
    opinion_id  BIGINT       REFERENCES opinions(id),
    level       VARCHAR(10)  NOT NULL CHECK (level IN ('INFO','SIGNAL','ACTION')),
    symbol      VARCHAR(20)  NOT NULL,
    title       TEXT         NOT NULL,
    body        TEXT         NOT NULL,
    sent_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    channel     VARCHAR(15)  NOT NULL CHECK (channel IN ('TELEGRAM','DB_ONLY')),
    status      VARCHAR(15)  NOT NULL DEFAULT 'SENT' CHECK (status IN ('SENT','FAILED','SUPPRESSED'))
);

CREATE INDEX idx_alerts_symbol_sent ON alerts_log (symbol, sent_at DESC);
CREATE INDEX idx_alerts_level ON alerts_log (level);

-- News items
CREATE TABLE news_items (
    id          BIGSERIAL PRIMARY KEY,
    source      VARCHAR(100) NOT NULL,
    title       TEXT         NOT NULL,
    url         TEXT         NOT NULL UNIQUE,
    published_at TIMESTAMPTZ NOT NULL,
    fetched_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    summary     TEXT,
    sentiment   VARCHAR(10)  CHECK (sentiment IN ('BULLISH','BEARISH','NEUTRAL')),
    keywords    TEXT         NOT NULL DEFAULT '[]',
    raw_content TEXT
);

CREATE INDEX idx_news_published ON news_items (published_at DESC);
CREATE INDEX idx_news_sentiment ON news_items (sentiment);

-- Config key-value
CREATE TABLE config (
    key         VARCHAR(100) PRIMARY KEY,
    value       TEXT         NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Mute state for Telegram notifications
CREATE TABLE notification_mute (
    id          BIGSERIAL PRIMARY KEY,
    muted_until TIMESTAMPTZ NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
