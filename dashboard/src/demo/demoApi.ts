// In-browser stand-in for api-service + gateway-service, used when VITE_DEMO=true.
// It lets the dashboard be published as a static site (for example on Vercel) and still
// show the whole flow: create tasks, run a benchmark, watch results arrive, score them.
// Results "arrive" over time: every execution has an arrival timestamp and reads only
// return what has already arrived, so a page reload in the middle of a run keeps working.

import { ApiError } from '../apiError';
import type {
  Benchmark,
  BenchmarkInput,
  EvaluationStarted,
  EvaluationType,
  Execution,
  ModelSummary,
  Page,
  Task,
  TaskInput,
} from '../types';

const STORAGE_KEY = 'llm-benchmark-demo-v1';

const MODELS = ['llama3.2:3b', 'fake-fast', 'fake-slow', 'fake-unstable'];

// Same prices as the V3 Flyway migration (USD per million tokens).
const PRICES: Record<string, { input: number; output: number }> = {
  'llama3.2:3b': { input: 0, output: 0 },
  'fake-fast': { input: 0.1, output: 0.4 },
  'fake-slow': { input: 1, output: 3 },
  'fake-unstable': { input: 0.5, output: 1.5 },
};

interface StoredTask extends Task {
  answer?: string;
}

interface StoredExecution extends Execution {
  benchmarkId: string;
  arrivesAt: number;
  scoreAt: number | null;
  pendingScore: number | null;
  pendingExplanation: string | null;
}

interface StoredBenchmark extends Omit<Benchmark, 'status'> {
  started: boolean;
}

interface State {
  tasks: StoredTask[];
  benchmarks: StoredBenchmark[];
  executions: StoredExecution[];
}

// ---------- helpers ----------

function uuid(): string {
  return crypto.randomUUID();
}

function delay<T>(value: T, ms = 120): Promise<T> {
  return new Promise((resolve) => setTimeout(() => resolve(value), ms));
}

/** Small deterministic hash so the same answer always gets the same judge score. */
function hash(text: string): number {
  let h = 2166136261;
  for (let i = 0; i < text.length; i++) {
    h ^= text.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return (h >>> 0) / 4294967295;
}

function tokens(text: string): number {
  return Math.max(1, Math.round(text.split(/\s+/).filter(Boolean).length * 1.3));
}

function cost(model: string, input: number, output: number): number {
  const price = PRICES[model];
  if (!price) {
    return 0;
  }
  return Number(((input * price.input + output * price.output) / 1_000_000).toFixed(8));
}

function normalize(text: string): string {
  return text.trim().toLowerCase().replace(/[.!?]+$/, '');
}

// ---------- the simulated models (mirror FakeClient in gateway-service) ----------

function simulate(model: string, task: StoredTask, seed: string) {
  const inputTokens = tokens(task.prompt);
  switch (model) {
    case 'fake-fast':
      return { success: true, text: 'Simulated answer from fake-fast', latency: 200, inputTokens, outputTokens: 10 };
    case 'fake-slow':
      return { success: true, text: 'Simulated answer from fake-slow', latency: 1500, inputTokens, outputTokens: 10 };
    case 'fake-unstable':
      return { success: false, error: 'Simulated failure (fake-unstable)', latency: 300, inputTokens: 0, outputTokens: 0 };
    default: {
      const text = task.answer ?? `${task.criteria}.`;
      return {
        success: true,
        text,
        latency: Math.round(1800 + hash(seed) * 2200),
        inputTokens,
        outputTokens: tokens(text),
      };
    }
  }
}

function score(type: EvaluationType, criteria: string, answer: string, seed: string) {
  if (type === 'EXACT') {
    const ok = normalize(answer) === normalize(criteria);
    return { value: ok ? 1 : 0, explanation: ok ? 'Exact match' : 'Answer differs from the reference' };
  }
  if (type === 'CONTAINS') {
    const ok = answer.toLowerCase().includes(criteria.toLowerCase());
    return { value: ok ? 1 : 0, explanation: ok ? `Contains "${criteria}"` : `Does not contain "${criteria}"` };
  }
  // The fakes answer a fixed placeholder sentence, so a judge would always find them off-topic.
  const relevant = !answer.startsWith('Simulated answer');
  const value = relevant ? 0.7 + hash(seed) * 0.28 : 0.05 + hash(seed) * 0.2;
  return {
    value: Number(value.toFixed(2)),
    explanation: relevant
      ? 'Covers the rubric with minor omissions (simulated judge)'
      : 'Does not address the rubric (simulated judge)',
  };
}

// ---------- state ----------

function seed(): State {
  const now = Date.now();
  const day = 24 * 60 * 60 * 1000;
  const tasks: StoredTask[] = [
    {
      id: uuid(),
      category: 'geography',
      prompt: 'What is the capital of France? Answer in one short sentence.',
      criteria: 'Paris',
      evaluationType: 'CONTAINS',
      createdAt: new Date(now - 2 * day).toISOString(),
      answer: 'The capital of France is Paris.',
    },
    {
      id: uuid(),
      category: 'math',
      prompt: 'What is 17 multiplied by 3? Reply with the number only.',
      criteria: '51',
      evaluationType: 'EXACT',
      createdAt: new Date(now - 2 * day).toISOString(),
      answer: '51',
    },
    {
      id: uuid(),
      category: 'explanation',
      prompt: 'Explain in two sentences why a database index makes reads faster.',
      criteria: 'Mentions avoiding a full table scan and the cost on writes',
      evaluationType: 'JUDGE',
      createdAt: new Date(now - day).toISOString(),
      answer:
        'An index keeps a sorted structure of a column, so the database can jump to matching rows instead of scanning the whole table. The trade-off is extra work on every write to keep the index updated.',
    },
  ];

  const state: State = { tasks, benchmarks: [], executions: [] };
  const benchmark: StoredBenchmark = {
    id: uuid(),
    name: 'Local models vs fakes',
    createdAt: new Date(now - day).toISOString(),
    taskIds: tasks.map((t) => t.id),
    models: [...MODELS],
    started: true,
  };
  state.benchmarks.push(benchmark);
  dispatch(state, benchmark, now - day);
  for (const e of state.executions) {
    e.scoreAt = e.success ? now - day : null;
  }
  return state;
}

function load(): State {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      return JSON.parse(raw) as State;
    }
  } catch {
    // corrupted storage: start again
  }
  const state = seed();
  save(state);
  return state;
}

function save(state: State) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

/** Creates one execution per task x model, each arriving after its simulated latency. */
function dispatch(state: State, benchmark: StoredBenchmark, startedAt: number) {
  for (const taskId of benchmark.taskIds) {
    const task = state.tasks.find((t) => t.id === taskId);
    if (!task) continue;
    for (const model of benchmark.models) {
      const id = uuid();
      const r = simulate(model, task, `${task.id}${model}`);
      const s = r.success && r.text ? score(task.evaluationType, task.criteria, r.text, id) : null;
      state.executions.push({
        id,
        benchmarkId: benchmark.id,
        taskId,
        model,
        success: r.success,
        responseText: r.text ?? null,
        inputTokens: r.inputTokens,
        outputTokens: r.outputTokens,
        latencyMs: r.latency,
        costUsd: cost(model, r.inputTokens, r.outputTokens),
        error: r.error ?? null,
        score: null,
        scoreMethod: null,
        scoreExplanation: null,
        createdAt: new Date(startedAt + r.latency).toISOString(),
        arrivesAt: startedAt + r.latency,
        scoreAt: null,
        pendingScore: s?.value ?? null,
        pendingExplanation: s?.explanation ?? null,
      });
    }
  }
}

function arrived(state: State, benchmarkId: string, now = Date.now()) {
  return state.executions.filter((e) => e.benchmarkId === benchmarkId && e.arrivesAt <= now);
}

function statusOf(state: State, b: StoredBenchmark): Benchmark['status'] {
  if (!b.started) return 'PENDING';
  const expected = b.taskIds.length * b.models.length;
  return arrived(state, b.id).length >= expected ? 'COMPLETED' : 'RUNNING';
}

function toBenchmark(state: State, b: StoredBenchmark): Benchmark {
  const { started: _started, ...rest } = b;
  return { ...rest, status: statusOf(state, b) };
}

function toExecution(state: State, e: StoredExecution, now = Date.now()): Execution {
  const scored = e.scoreAt !== null && e.scoreAt <= now;
  const task = state.tasks.find((t) => t.id === e.taskId);
  return {
    id: e.id,
    taskId: e.taskId,
    model: e.model,
    success: e.success,
    responseText: e.responseText,
    inputTokens: e.inputTokens,
    outputTokens: e.outputTokens,
    latencyMs: e.latencyMs,
    costUsd: e.costUsd,
    error: e.error,
    score: scored ? e.pendingScore : null,
    scoreMethod: scored ? (task?.evaluationType ?? null) : null,
    scoreExplanation: scored ? e.pendingExplanation : null,
    createdAt: e.createdAt,
  };
}

function findBenchmark(state: State, id: string): StoredBenchmark {
  const b = state.benchmarks.find((x) => x.id === id);
  if (!b) throw new ApiError(404, `Benchmark not found: ${id}`);
  return b;
}

function validateTask(input: TaskInput) {
  const fields: Record<string, string> = {};
  if (!input.category?.trim()) fields.category = 'must not be blank';
  if (!input.prompt?.trim()) fields.prompt = 'must not be blank';
  if (!input.criteria?.trim()) fields.criteria = 'must not be blank';
  if (Object.keys(fields).length > 0) throw new ApiError(400, 'Invalid data', fields);
}

// ---------- the API (same shape as the HTTP one) ----------

export const demoApi = {
  listTasks: async (): Promise<Page<Task>> => {
    const content = [...load().tasks]
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
      .map(({ answer: _answer, ...task }) => task);
    return delay({
      content,
      page: { size: 100, number: 0, totalElements: content.length, totalPages: 1 },
    });
  },

  createTask: async (input: TaskInput): Promise<Task> => {
    validateTask(input);
    const state = load();
    const task: StoredTask = { ...input, id: uuid(), createdAt: new Date().toISOString() };
    state.tasks.push(task);
    save(state);
    return delay(task);
  },

  deleteTask: async (id: string): Promise<void> => {
    const state = load();
    if (state.benchmarks.some((b) => b.taskIds.includes(id))) {
      throw new ApiError(409, 'Task is used by a benchmark; delete the benchmark first');
    }
    state.tasks = state.tasks.filter((t) => t.id !== id);
    save(state);
    return delay(undefined);
  },

  listBenchmarks: async (): Promise<Benchmark[]> => {
    const state = load();
    return delay(
      [...state.benchmarks]
        .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
        .map((b) => toBenchmark(state, b)),
    );
  },

  getBenchmark: async (id: string): Promise<Benchmark> => {
    const state = load();
    return delay(toBenchmark(state, findBenchmark(state, id)));
  },

  createBenchmark: async (input: BenchmarkInput): Promise<Benchmark> => {
    const fields: Record<string, string> = {};
    if (!input.name?.trim()) fields.name = 'must not be blank';
    if (input.taskIds.length === 0) fields.taskIds = 'must not be empty';
    if (input.models.length === 0) fields.models = 'must not be empty';
    if (Object.keys(fields).length > 0) throw new ApiError(400, 'Invalid data', fields);

    const state = load();
    const b: StoredBenchmark = {
      id: uuid(),
      name: input.name.trim(),
      createdAt: new Date().toISOString(),
      taskIds: [...input.taskIds],
      models: [...input.models],
      started: false,
    };
    state.benchmarks.push(b);
    save(state);
    return delay(toBenchmark(state, b));
  },

  deleteBenchmark: async (id: string): Promise<void> => {
    const state = load();
    state.benchmarks = state.benchmarks.filter((b) => b.id !== id);
    state.executions = state.executions.filter((e) => e.benchmarkId !== id);
    save(state);
    return delay(undefined);
  },

  runBenchmark: async (id: string): Promise<Benchmark> => {
    const state = load();
    const b = findBenchmark(state, id);
    if (b.started) throw new ApiError(409, 'Benchmark was already started');
    b.started = true;
    dispatch(state, b, Date.now());
    save(state);
    return delay(toBenchmark(state, b));
  },

  evaluateBenchmark: async (id: string): Promise<EvaluationStarted> => {
    const state = load();
    const b = findBenchmark(state, id);
    const status = statusOf(state, b);
    if (status !== 'COMPLETED') {
      throw new ApiError(409, `Benchmark can only be evaluated when COMPLETED (now ${status})`);
    }
    const now = Date.now();
    const todo = state.executions.filter(
      (e) => e.benchmarkId === id && e.success && e.scoreAt === null,
    );
    todo.forEach((e, i) => {
      e.scoreAt = now + 400 + i * 250;
    });
    save(state);
    return delay({ benchmarkId: id, queued: todo.length });
  },

  executions: async (id: string): Promise<Execution[]> => {
    const state = load();
    findBenchmark(state, id);
    const now = Date.now();
    return delay(
      arrived(state, id, now)
        .sort((a, b) => a.arrivesAt - b.arrivesAt)
        .map((e) => toExecution(state, e, now)),
    );
  },

  summary: async (id: string): Promise<ModelSummary[]> => {
    const state = load();
    const b = findBenchmark(state, id);
    const now = Date.now();
    const rows = arrived(state, id, now).map((e) => toExecution(state, e, now));
    return delay(
      b.models
        .map((model) => {
          const mine = rows.filter((r) => r.model === model);
          const scored = mine.filter((r) => r.score !== null);
          return {
            model,
            total: mine.length,
            succeeded: mine.filter((r) => r.success).length,
            avgLatencyMs: mine.length ? mine.reduce((s, r) => s + r.latencyMs, 0) / mine.length : 0,
            inputTokens: mine.reduce((s, r) => s + r.inputTokens, 0),
            outputTokens: mine.reduce((s, r) => s + r.outputTokens, 0),
            costUsd: Number(mine.reduce((s, r) => s + r.costUsd, 0).toFixed(8)),
            evaluated: scored.length,
            avgScore: scored.length
              ? scored.reduce((s, r) => s + (r.score ?? 0), 0) / scored.length
              : null,
          };
        })
        .filter((row) => row.total > 0),
    );
  },

  listModels: async (): Promise<string[]> => delay([...MODELS]),
};

/** Clears the browser copy and starts again from the sample data. */
export function resetDemo() {
  localStorage.removeItem(STORAGE_KEY);
}
