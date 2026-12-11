import { afterEach, describe, expect, it, vi } from 'vitest';
import { api } from './api';

afterEach(() => {
  vi.unstubAllGlobals();
});

function stubFetch(response: Response) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(response));
}

describe('api', () => {
  it('turns a problem-detail error into an ApiError with fields', async () => {
    stubFetch(
      new Response(
        JSON.stringify({ detail: 'Invalid data', fields: { prompt: 'must not be blank' } }),
        { status: 400, headers: { 'Content-Type': 'application/problem+json' } },
      ),
    );

    await expect(
      api.createTask({ category: 'x', prompt: '', criteria: 'y', evaluationType: 'EXACT' }),
    ).rejects.toMatchObject({
      status: 400,
      message: 'Invalid data',
      fields: { prompt: 'must not be blank' },
    });
  });

  it('falls back to the status text when the error body is not JSON', async () => {
    stubFetch(new Response('<html>bad gateway</html>', { status: 502, statusText: 'Bad Gateway' }));

    await expect(api.listBenchmarks()).rejects.toMatchObject({ status: 502 });
  });

  it('returns undefined for 204 responses', async () => {
    stubFetch(new Response(null, { status: 204 }));

    await expect(api.deleteTask('1')).resolves.toBeUndefined();
  });

  it('returns parsed JSON on success', async () => {
    stubFetch(
      new Response(JSON.stringify(['fake-fast']), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await expect(api.listModels()).resolves.toEqual(['fake-fast']);
  });
});