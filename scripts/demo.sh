#!/usr/bin/env bash
# Runs a full benchmark end to end against a running stack.
# Usage: ./scripts/demo.sh   (override API / GATEWAY to point elsewhere)
set -euo pipefail

API="${API:-http://localhost:8080}"
GATEWAY="${GATEWAY:-http://localhost:8081}"

need() { command -v "$1" >/dev/null || { echo "missing tool: $1" >&2; exit 1; }; }
need curl
need jq

post() { curl -sf -X POST "$1" -H 'Content-Type: application/json' -d "${2:-}"; }

echo "Available models:"
curl -sf "$GATEWAY/api/models" | jq -c .

TASK=$(post "$API/api/tasks" '{
  "category": "geography",
  "prompt": "What is the capital of France? Answer in one short sentence.",
  "criteria": "Paris",
  "evaluationType": "CONTAINS"
}' | jq -r .id)
echo "Task:      $TASK"

BENCH=$(post "$API/api/benchmarks" "{
  \"name\": \"demo-$(date +%s)\",
  \"taskIds\": [\"$TASK\"],
  \"models\": [\"fake-fast\", \"fake-slow\", \"fake-unstable\"]
}" | jq -r .id)
echo "Benchmark: $BENCH"

post "$API/api/benchmarks/$BENCH/run" >/dev/null
echo -n "Running"
STATUS=UNKNOWN
for _ in $(seq 1 60); do
  STATUS=$(curl -sf "$API/api/benchmarks/$BENCH" | jq -r .status)
  if [ "$STATUS" = "COMPLETED" ] || [ "$STATUS" = "FAILED" ]; then break; fi
  echo -n "."
  sleep 1
done
echo " $STATUS"

if [ "$STATUS" = "COMPLETED" ]; then
  post "$API/api/benchmarks/$BENCH/evaluate" >/dev/null
  sleep 3
fi

echo "Summary:"
summary=$(curl -sf "$API/api/benchmarks/$BENCH/summary" \
  | jq -r '.[] | [.model, "ok=\(.succeeded)/\(.total)", "avg=\(.avgLatencyMs)ms", "cost=\(.costUsd)", "score=\(.avgScore)"] | @tsv')
if command -v column >/dev/null; then echo "$summary" | column -t; else echo "$summary"; fi
