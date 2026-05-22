CREATE TABLE tracked_wallets (
  id BIGSERIAL PRIMARY KEY,
  address VARCHAR(128) NOT NULL,
  chain VARCHAR(20) NOT NULL,
  label VARCHAR(100) NOT NULL,
  entity VARCHAR(60) NOT NULL,
  category VARCHAR(30) NOT NULL CHECK (category IN ('exchange_hot','exchange_cold','stablecoin_treasury','corporate_treasury','fund','miner_pool','individual_whale')),
  last_balance NUMERIC,
  last_checked_at TIMESTAMPTZ,
  active BOOLEAN DEFAULT TRUE,
  UNIQUE (address, chain)
);

CREATE TABLE tracked_wallet_events (
  id BIGSERIAL PRIMARY KEY,
  wallet_id BIGINT REFERENCES tracked_wallets(id),
  observed_at TIMESTAMPTZ NOT NULL,
  balance_before NUMERIC,
  balance_after NUMERIC,
  delta_native NUMERIC,
  delta_usd NUMERIC,
  related_tx_hash VARCHAR(128)
);
CREATE INDEX ON tracked_wallet_events(observed_at DESC);
CREATE INDEX ON tracked_wallet_events(wallet_id, observed_at DESC);

CREATE TABLE whale_transactions (
  id BIGSERIAL PRIMARY KEY,
  tx_hash VARCHAR(128) UNIQUE NOT NULL,
  chain VARCHAR(20) NOT NULL,
  symbol VARCHAR(10) NOT NULL,
  amount_native NUMERIC NOT NULL,
  amount_usd NUMERIC NOT NULL,
  from_address VARCHAR(128) NOT NULL,
  to_address VARCHAR(128) NOT NULL,
  from_label VARCHAR(100),
  to_label VARCHAR(100),
  category VARCHAR(30) NOT NULL CHECK (category IN ('exchange_in','exchange_out','between_exchanges','stablecoin_treasury_out','stablecoin_treasury_in','miner_to_exchange','unknown')),
  observed_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_whale_tx_observed ON whale_transactions(observed_at DESC);
CREATE INDEX idx_whale_tx_symbol ON whale_transactions(symbol, observed_at DESC);

CREATE TABLE onchain_metrics (
  time TIMESTAMPTZ NOT NULL,
  symbol VARCHAR(10) NOT NULL,
  metric VARCHAR(60) NOT NULL,
  value NUMERIC NOT NULL,
  PRIMARY KEY (symbol, metric, time)
);
SELECT create_hypertable('onchain_metrics', 'time', if_not_exists => TRUE);

INSERT INTO config (key, value) VALUES
  ('onchain.netflow.threshold.btc.usd', '50000000'),
  ('onchain.netflow.threshold.eth.usd', '20000000'),
  ('onchain.wallet.movement.min.usd', '5000000'),
  ('onchain.stablecoin.to.exchange.threshold.usd', '100000000'),
  ('onchain.mempool.buildup.count', '150000')
ON CONFLICT (key) DO NOTHING;
