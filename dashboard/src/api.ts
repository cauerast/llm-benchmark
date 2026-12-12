import { ApiError } from './apiError';
import { demoApi } from './demo/demoApi';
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

export { ApiError };

/** Where the api-service lives. Empty = same origin (Vite proxy locally, rewrites on Vercel). */
const API_BASE = import.meta.env.VITE_API_URL ?? '';
/** Where the gateway-service lives. Defaults to the /gateway proxy prefix. */
const GATEWAY_BASE = import.meta.env.VITE_GATEWAY_URL ?? '/gateway';

/** True when the dashboard runs on simulated data in the browser (static deploys). */
export const DEMO_MODE = import.meta.env.VITE_DEMO === 'true';

async function request<T>(url: string, init?: RequestInit, base = API_BASE): Promise<T> {
  const response = await fetch(`${base}${url}`, {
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

const httpApi = {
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

  listModels: () => request<string[]>('/api/models', undefined, GATEWAY_BASE),
};

export type Api = typeof httpApi;

export const api: Api = DEMO_MODE ? demoApi : httpApi;
