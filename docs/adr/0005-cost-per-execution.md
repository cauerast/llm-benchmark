# 5. Cost stored per execution

Status: accepted

## Context
Prices change over time. Recomputing old costs with new prices would rewrite history.

## Decision
Calculate the cost when the event is ingested, using the price in `model_prices` at that
moment, and store it (`NUMERIC(14,8)`) in the execution row. Money uses `BigDecimal`.
A model without a registered price costs 0 and a warning is logged.

## Consequences
+ Historical results are stable and the summary is a plain SUM.
+ No floating-point rounding errors in stored money.
- If a price was wrong, old rows must be corrected by a migration.
- Prometheus gets a `double` copy of the cost (`llm.cost.usd`): fine for graphs, never for billing.
