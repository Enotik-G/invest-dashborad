CREATE TABLE IF NOT EXISTS portfolio_snapshot (
    account_id text NOT NULL,
    captured_at timestamptz NOT NULL,
    total_rub numeric NOT NULL,
    PRIMARY KEY (account_id, captured_at)
);

CREATE UNIQUE INDEX IF NOT EXISTS snapshot_account_hour
    ON portfolio_snapshot (account_id, date_trunc('hour', captured_at AT TIME ZONE 'UTC'));
