ALTER TABLE executions ADD COLUMN event_id UUID;
ALTER TABLE executions ADD COLUMN cost_usd NUMERIC(14, 8) NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX uq_executions_event_id ON executions (event_id);

CREATE TABLE model_prices (
    model              VARCHAR(100) PRIMARY KEY,
    input_per_million  NUMERIC(12, 6) NOT NULL,
    output_per_million NUMERIC(12, 6) NOT NULL
);

INSERT INTO model_prices (model, input_per_million, output_per_million)
VALUES
    ('llama3.2:3b',   0.00, 0.00),
    ('fake-fast',     0.10, 0.40),
    ('fake-slow',     1.00, 3.00),
    ('fake-unstable', 0.50, 1.50);