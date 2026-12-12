# 1. Ports and adapters for models and the gateway

Status: accepted

## Context
The platform must call different models (Ollama, fakes, maybe paid APIs later) and the
api-service must call the gateway. Tests must not need a GPU or a network.

## Decision
Define interfaces (`ModelClient`, `GatewayClient`, `EventPublisher`, `Evaluator`) in the core
code and implement them in adapters (`OllamaClient`, `FakeClient`, `HttpGatewayClient`,
`KafkaEventPublisher`, the three evaluators). Business code depends only on the interfaces.

## Consequences
+ Fake adapters make tests fast and deterministic; the demo works without Ollama.
+ Adding a model provider means one new class, no changes in business code.
+ Cross-cutting behavior (metrics) is added with a decorator (`MeteredModelClient`).
- More classes and indirection than calling Ollama directly.
