CREATE TABLE tasks (
    id UUID PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    prompt TEXT NOT NULL,
    criteria TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tasks_category on tasks(category);

CREATE TABLE benchmarks (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE benchmark_tasks (
    benchmark_id UUID NOT NULL REFERENCES benchmarks(id) ON DELETE CASCADE,
    task_id UUID NOT NULL REFERENCES tasks(id),
    PRIMARY KEY (benchmark_id, task_id)
);

CREATE TABLE benchmark_models (
    benchmark_id UUID NOT NULL REFERENCES benchmarks(id) ON DELETE CASCADE,
    model VARCHAR(100) NOT NULL,
    PRIMARY KEY (benchmark_id, model)
);
