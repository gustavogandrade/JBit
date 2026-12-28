CREATE TABLE quotes (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(10) NOT NULL,
    price NUMERIC(30, 12) NOT NULL,
    collected_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_quotes_symbol_collected_at ON quotes (symbol, collected_at DESC);
