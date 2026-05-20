CREATE TABLE fear_greed_snapshots (
    id          BIGSERIAL PRIMARY KEY,
    fetched_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    value       INTEGER     NOT NULL,
    label       VARCHAR(50) NOT NULL
);

CREATE INDEX ON fear_greed_snapshots (fetched_at DESC);
