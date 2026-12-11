ALTER TABLE tasks ADD COLUMN evaluation_type VARCHAR(20) NOT NULL DEFAULT 'JUDGE';

CREATE TABLE evaluations (
    id UUID PRIMARY KEY,
    execution_id UUID NOT NULL UNIQUE REFERENCES executions (id) ON DELETE CASCADE,
    method VARCHAR(20) NOT NULL,
    score DOUBLE PRECISION NOT NULL,
    explanation TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);