import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { demoApi, resetDemo } from './demoApi';

beforeEach(() => {
  resetDemo();
  vi.useFakeTimers({ toFake: ['Date'] });
});

afterEach(() => {
  vi.useRealTimers();
});

describe('demoApi', () => {
  it('starts with sample tasks and a completed, scored benchmark', async () => {
    const tasks = await demoApi.listTasks();
    const [benchmark] = await demoApi.listBenchmarks();
    const summary = await demoApi.summary(benchmark.id);

    expect(tasks.content.length).toBeGreaterThan(0);
    expect(benchmark.status).toBe('COMPLETED');
    expect(summary.find((s) => s.model === 'fake-unstable')?.succeeded).toBe(0);
    expect(summary.find((s) => s.model === 'llama3.2:3b')?.avgScore).toBeGreaterThan(0.5);
  });

  it('runs a benchmark: answers arrive after their latency, then can be scored', async () => {
    const task = await demoApi.createTask({
      category: 'geo',
      prompt: 'Capital of Italy?',
      criteria: 'Rome',
      evaluationType: 'CONTAINS',
    });
    const created = await demoApi.createBenchmark({
      name: 'test',
      taskIds: [task.id],
      models: ['fake-fast', 'fake-slow', 'fake-unstable'],
    });
    expect(created.status).toBe('PENDING');

    await demoApi.runBenchmark(created.id);
    expect((await demoApi.getBenchmark(created.id)).status).toBe('RUNNING');

    vi.setSystemTime(Date.now() + 250);
    expect((await demoApi.executions(created.id)).map((e) => e.model)).toEqual(['fake-fast']);

    vi.setSystemTime(Date.now() + 2000);
    expect((await demoApi.getBenchmark(created.id)).status).toBe('COMPLETED');

    const started = await demoApi.evaluateBenchmark(created.id);
    expect(started.queued).toBe(2);
    vi.setSystemTime(Date.now() + 5000);
    const fast = (await demoApi.summary(created.id)).find((s) => s.model === 'fake-fast');
    expect(fast?.avgScore).toBe(0); // "Simulated answer from fake-fast" does not contain "Rome"
    expect(fast?.costUsd).toBeGreaterThan(0);
  });

  it('rejects invalid input with field errors, like the real API', async () => {
    await expect(
      demoApi.createTask({ category: '', prompt: 'x', criteria: 'y', evaluationType: 'EXACT' }),
    ).rejects.toMatchObject({ status: 400, fields: { category: 'must not be blank' } });
  });
});
