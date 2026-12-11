export type EvaluationType = 'EXACT' | 'CONTAINS' | 'JUDGE';
export type BenchmarkStatus = 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED';

export interface Page<T> {
  content: T[];
  page: { size: number; number: number; totalElements: number; totalPages: number };
}

export interface Task {
  id: string;
  category: string;
  prompt: string;
  criteria: string;
  evaluationType: EvaluationType;
  createdAt: string;
}

export interface TaskInput {
  category: string;
  prompt: string;
  criteria: string;
  evaluationType: EvaluationType;
}

export interface Benchmark {
  id: string;
  name: string;
  status: BenchmarkStatus;
  createdAt: string;
  taskIds: string[];
  models: string[];
}

export interface BenchmarkInput {
  name: string;
  taskIds: string[];
  models: string[];
}

export interface Execution {
  id: string;
  taskId: string;
  model: string;
  success: boolean;
  responseText: string | null;
  inputTokens: number;
  outputTokens: number;
  latencyMs: number;
  costUsd: number;
  error: string | null;
  score: number | null;
  scoreMethod: string | null;
  scoreExplanation: string | null;
  createdAt: string;
}

export interface ModelSummary {
  model: string;
  total: number;
  succeeded: number;
  avgLatencyMs: number;
  inputTokens: number;
  outputTokens: number;
  costUsd: number;
  evaluated: number;
  avgScore: number | null;
}

export interface EvaluationStarted {
  benchmarkId: string;
  queued: number;
}