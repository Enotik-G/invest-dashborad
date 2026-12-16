CREATE TABLE IF NOT EXISTS portfolio_snapshot (
    account_id text NOT NULL,
    captured_at timestamptz NOT NULL,
    total_rub numeric NOT NULL,
    PRIMARY KEY (account_id, captured_at)
);
