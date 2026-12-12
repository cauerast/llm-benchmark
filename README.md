# LLM Benchmark Platform

[![ci](https://github.com/cauerast/llm-benchmark/actions/workflows/ci.yml/badge.svg)](https://github.com/cauerast/llm-benchmark/actions/workflows/ci.yml)

Compare language models on **your own tasks**: quality, latency and cost, side by side.
Java back-end (Spring Boot 4, Java 21), React dashboard, event-driven with Kafka, observable with
Prometheus and Grafana. Runs entirely on your machine for free (Ollama + Docker).

### [▶ Try the live demo](https://llm-benchmark-cauerast.vercel.app)

No install needed: the demo runs the whole flow in your browser with simulated models. Create a
task, run a benchmark, watch the answers arrive and score them.

![Benchmark comparison: one lane per model with latency, cost and score](docs/images/dashboard.png)

## Architecture

```mermaid
flowchart LR
    UI[React dashboard] -->|REST| API[api-service]
    API -->|HTTP| GW[gateway-service]
    GW -->|HTTP| OL[(Ollama)]
    GW -->|ExecutionEvent| K[[Kafka: executions]]
    K --> API
    API --> DB[(PostgreSQL)]
    API -.->|/actuator/prometheus| P[Prometheus]
    GW -.->|/actuator/prometheus| P
    P --> G[Grafana]
```

| Service | Responsibility |
| --- | --- |
| `gateway-service` | Calls the models (Ollama or fakes) with bounded concurrency, publishes one event per answer. |
| `api-service` | Tasks, benchmarks, run orchestration, idempotent event consumer, cost calculation, evaluation. |
| `dashboard` | Create, run and compare benchmarks. Live updates by polling. |

## Quick start

Requirements: Docker, Java 21, Node 22+, [Ollama](https://ollama.com) (optional, fake models work without it), `jq` for the demo script.

```bash
cp .env.example .env                                  # then fill in the values
PROMETHEUS_CONFIG=./prometheus/prometheus.docker.yml \
  docker compose --profile full up --build -d         # everything in containers
./scripts/demo.sh                                     # run a full benchmark from the terminal
cd dashboard && npm ci && npm run dev                 # UI on http://localhost:5173
```

| URL | What |
| --- | --- |
| http://localhost:5173 | Dashboard |
| http://localhost:8080/actuator/health | api-service |
| http://localhost:8081/api/models | gateway-service |
| http://localhost:3000 | Grafana (dashboard "LLM Benchmark") |
| http://localhost:9090 | Prometheus |

**Development mode:** `docker compose up -d` starts only the infrastructure (PostgreSQL, Kafka,
Prometheus, Grafana); run the two services from your IDE. Example requests live in
[`docs/requests.http`](docs/requests.http).

**Dashboard without a back-end:** `cd dashboard && VITE_DEMO=true npm run dev` runs the same
UI on simulated data in the browser.

**Ollama inside Docker:** the gateway container reaches Ollama on your host through
`host.docker.internal:11434`. If Ollama only listens on localhost, start it with
`OLLAMA_HOST=0.0.0.0`, or point `OLLAMA_URL_FOR_DOCKER` in `.env` to another address.

## Features

- Tasks with three evaluation strategies: `EXACT`, `CONTAINS` and `JUDGE` (another model scores the answer).
- Benchmarks run in the background (202 Accepted); results stream in through Kafka.
- Per-model summary: success rate, average latency, tokens, cost (`NUMERIC`, never floating point), average score.
- Fake models (`fake-fast`, `fake-slow`, `fake-unstable`) to demo and test without a GPU.
- Metrics per model (p95 latency, tokens, errors, cost, duplicate events) on a provisioned Grafana dashboard.

## Design decisions

The important ones are written down in [`docs/adr`](docs/adr):

1. [Ports and adapters for models and gateway](docs/adr/0001-ports-and-adapters.md)
2. [Kafka between the gateway and the API](docs/adr/0002-kafka-between-services.md)
3. [Idempotent consumer](docs/adr/0003-idempotent-consumer.md)
4. [Virtual threads with a concurrency limit](docs/adr/0004-virtual-threads.md)
5. [Cost stored per execution](docs/adr/0005-cost-per-execution.md)
6. [LLM-as-judge evaluations](docs/adr/0006-llm-as-judge.md)

## Testing

| Level | Tools |
| --- | --- |
| Unit | JUnit 5, Mockito, AssertJ, Micrometer `SimpleMeterRegistry` |
| HTTP clients | `MockRestServiceServer`, WireMock (timeouts, malformed bodies) |
| Integration | `@SpringBootTest` + Testcontainers (PostgreSQL, Kafka), Awaitility |
| Contract | Shared JSON fixture for the Kafka message, checked in both services and in CI |
| Front-end | Vitest, Testing Library |

```bash
cd api-service && ./mvnw test
cd gateway-service && ./mvnw test
cd dashboard && npm test -- --run
```

CI (GitHub Actions) runs the three suites, checks that both contract fixtures are identical and
builds both Docker images.

## License

Copyright 2026 cauerast

Licensed under the [Apache License, Version 2.0](LICENSE). You may use, modify and distribute this
project, including commercially, as long as you keep the copyright and license notices and state
the changes you make. See [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE) for the full terms.

## Author

Designed and built by [**cauerast**](https://github.com/cauerast): architecture,
back-end services, event pipeline, observability, dashboard and tests.

If this project helped you or you want to talk about it, open an issue or reach out on GitHub.
