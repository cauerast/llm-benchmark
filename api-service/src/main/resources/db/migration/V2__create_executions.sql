CREATE TABLE executions (
    id UUID PRIMARY KEY,
    benchmark_id UUID NOT NULL REFERENCES benchmarks(id) ON DELETE CASCADE,
    task_id UUID NOT NULL REFERENCES tasks(id),
    model varchar(100) NOT NULL,
    success BOOLEAN NOT NULL,
    response_text text,
    input_tokens INTEGER NOT NULL DEFAULT 0,
    output_tokens INTEGER NOT NULL DEFAULT 0,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    error text,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_execution UNIQUE (benchmark_id, task_id, model)

);

CREATE INDEX idx_executions_benchmark ON executions (benchmark_id);