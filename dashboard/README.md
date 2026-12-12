# Dashboard

React 19 + TypeScript + Vite front-end of the [LLM Benchmark Platform](../README.md).
Create tasks, run benchmarks and compare models side by side: one lane per model with latency,
cost and score, plus every answer grouped by task.

```bash
npm ci
npm run dev                    # http://localhost:5173, proxies to api-service and gateway-service
VITE_DEMO=true npm run dev     # same UI on simulated data, no back-end needed
npm test -- --run              # Vitest + Testing Library
```

| Variable | Default | Effect |
| --- | --- | --- |
| `VITE_DEMO` | unset | `true` runs on a simulated API in the browser |
| `VITE_API_URL` | same origin | Base URL of `api-service` |
| `VITE_GATEWAY_URL` | `/gateway` | Base URL of `gateway-service` |
