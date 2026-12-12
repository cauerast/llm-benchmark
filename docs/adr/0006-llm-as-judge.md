# 6. LLM-as-judge evaluations

Status: accepted

## Context
Some tasks have no single correct string (summaries, explanations). Exact matching cannot score them.

## Decision
Provide three strategies behind an `Evaluator` interface: EXACT, CONTAINS and JUDGE. The
judge sends a rubric to a configured model (`evaluation.judge-model`) through the gateway and
parses a 0..1 score. Evaluations are stored in their own table, linked one-to-one to an execution.

## Consequences
+ Open-ended tasks can be compared.
+ Scores are produced by a background job and only missing evaluations are computed,
  so evaluating again is safe.
- A judge model has its own bias and mistakes; scores are indicative.
- Judge calls bypass Kafka on purpose: they are sent without a benchmark id, so the gateway
  does not publish them as benchmark results.
