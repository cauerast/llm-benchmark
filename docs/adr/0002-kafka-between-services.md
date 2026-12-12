# 2. Kafka between the gateway and the API

Status: accepted

## Context
Model calls take seconds and can fail. The api-service must store results without holding
an HTTP request open for the whole benchmark.

## Decision
The gateway publishes one `ExecutionEvent` per answer to the `executions` topic (keyed by
benchmark id, 3 partitions); the api-service consumes it and saves it. The runner only
dispatches work and the run endpoint answers HTTP 202.

## Consequences
+ The two services are decoupled in time; a slow API does not slow the models.
+ Events can be replayed (`auto-offset-reset: earliest`).
- Delivery is at-least-once, so the consumer must be idempotent (see ADR 3).
- Two copies of `ExecutionEvent` must stay in sync; a shared JSON contract test guards them.
- More infrastructure to run (a single broker locally; no dead-letter topic yet).
- Alternative considered: synchronous HTTP responses. Simpler, but ties request time to the slowest model.
