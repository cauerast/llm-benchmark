# 3. Idempotent consumer

Status: accepted

## Context
Kafka may deliver a message more than once (retries, rebalances). Saving it twice would
duplicate results and cost.

## Decision
Each event carries an `eventId`. The `executions` table has a UNIQUE index on `event_id` and a
UNIQUE constraint on `(benchmark_id, task_id, model)`. The consumer checks `existsByEventId`
first and also handles `DataIntegrityViolationException` for the race between two consumers.

## Consequences
+ Processing the same event twice has the same effect as once.
+ A counter (`executions.duplicates`) shows how often it happens.
- Two layers of protection (check + constraint) to maintain.
- The `(benchmark, task, model)` constraint means a benchmark cannot be re-run in place;
  a new benchmark must be created.
