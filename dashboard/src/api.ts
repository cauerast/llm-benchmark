import type {
  Benchmark,
  BenchmarkInput,
  EvaluationStarted,
  Execution,
  ModelSummary,
  Page,
  Task,
  TaskInput,
} from './types';

export class ApiError extends Error {
  readonly status: number;
  readonly fields?: Record<string, string>;

  constructor(status: number, message: string, fields?: Record<string, string>) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fields = fields;
  }
}

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  });

  if (!response.ok) {
    let detail = `${response.status} ${response.statusText}`;
    let fields: Record<string, string> | undefined;
    try {
      const problem = await response.json();
      detail = problem.detail ?? detail;
      fields = problem.fields;
    } catch {
      // the error body was not JSON; keep the status text
    }
    throw new ApiError(response.status, detail, fields);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export const api = {
  listTasks: () => request<Page<Task>>('/api/tasks?size=100'),
  createTask: (input: TaskInput) =>
    request<Task>('/api/tasks', { method: 'POST', body: JSON.stringify(input) }),
  deleteTask: (id: string) => request<void>(`/api/tasks/${id}`, { method: 'DELETE' }),

  listBenchmarks: () => request<Benchmark[]>('/api/benchmarks'),
  getBenchmark: (id: string) => request<Benchmark>(`/api/benchmarks/${id}`),
  createBenchmark: (input: BenchmarkInput) =>
    request<Benchmark>('/api/benchmarks', { method: 'POST', body: JSON.stringify(input) }),
  deleteBenchmark: (id: string) => request<void>(`/api/benchmarks/${id}`, { method: 'DELETE' }),
  runBenchmark: (id: string) => request<Benchmark>(`/api/benchmarks/${id}/run`, { method: 'POST' }),
  evaluateBenchmark: (id: string) =>
    request<EvaluationStarted>(`/api/benchmarks/${id}/evaluate`, { method: 'POST' }),
  executions: (id: string) => request<Execution[]>(`/api/benchmarks/${id}/executions`),
  summary: (id: string) => request<ModelSummary[]>(`/api/benchmarks/${id}/summary`),

  listModels: () => request<string[]>('/gateway/api/models'),
};