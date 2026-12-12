# 4. Virtual threads with a concurrency limit

Status: accepted

## Context
Calls to models are blocking I/O and slow. Reactive programming would solve this but changes
the whole programming model.

## Decision
Keep Spring MVC with blocking code, run each model call on a virtual thread
(`Executors.newVirtualThreadPerTaskExecutor()`), and limit parallel calls with a `Semaphore`
(`gateway.max-concurrency`, default 4).

## Consequences
+ Simple, readable code; thousands of waiting calls are cheap.
+ The semaphore protects the local Ollama (one GPU/CPU) from overload.
- Virtual threads do not make a model faster; the limit is the real throughput control.
