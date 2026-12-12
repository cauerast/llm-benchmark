import { modelColor } from '../colors';
import { formatCost, formatMs, formatScore } from '../format';
import type { ModelSummary } from '../types';
import ModelName from './ModelName';

/** Tags that point out the winner of each dimension, only when there is a real difference. */
function highlights(rows: ModelSummary[]): Map<string, string[]> {
  const tags = new Map<string, string[]>(rows.map((r) => [r.model, []]));
  const add = (model: string | undefined, tag: string) => model && tags.get(model)?.push(tag);

  const scored = rows.filter((r) => r.avgScore !== null);
  if (scored.length > 1) {
    const best = [...scored].sort((a, b) => (b.avgScore ?? 0) - (a.avgScore ?? 0));
    if ((best[0].avgScore ?? 0) > (best[1].avgScore ?? 0)) add(best[0].model, 'Best score');
  }
  const answered = rows.filter((r) => r.succeeded > 0);
  if (answered.length > 1) {
    const fastest = [...answered].sort((a, b) => a.avgLatencyMs - b.avgLatencyMs);
    if (fastest[0].avgLatencyMs < fastest[1].avgLatencyMs) add(fastest[0].model, 'Fastest');
    const cheapest = [...answered].sort((a, b) => a.costUsd - b.costUsd);
    if (cheapest[0].costUsd < cheapest[1].costUsd) add(cheapest[0].model, 'Cheapest');
  }
  return tags;
}

function order(rows: ModelSummary[]): ModelSummary[] {
  return [...rows].sort(
    (a, b) =>
      (b.avgScore ?? -1) - (a.avgScore ?? -1) ||
      b.succeeded / Math.max(b.total, 1) - a.succeeded / Math.max(a.total, 1) ||
      a.avgLatencyMs - b.avgLatencyMs,
  );
}

export default function ModelLanes({ rows }: { rows: ModelSummary[] }) {
  if (rows.length === 0) {
    return (
      <p className="empty">
        No answers yet. Run the benchmark and each model gets a lane here as its answers arrive.
      </p>
    );
  }

  const slowest = Math.max(...rows.map((r) => r.avgLatencyMs), 1);
  const tags = highlights(rows);

  return (
    <ol className="lanes">
      {order(rows).map((row) => {
        const width = Math.max((row.avgLatencyMs / slowest) * 100, 2);
        const failed = row.total - row.succeeded;
        return (
          <li key={row.model} className="lane">
            <div className="lane-head">
              <ModelName model={row.model} />
              {tags.get(row.model)?.map((tag) => (
                <span key={tag} className="tag">
                  {tag}
                </span>
              ))}
            </div>

            <div className="lane-track" aria-label={`Average latency ${formatMs(row.avgLatencyMs)}`}>
              <span
                className="lane-bar"
                style={{ width: `${width}%`, background: modelColor(row.model) }}
              />
              <span className="lane-time">{formatMs(row.avgLatencyMs)}</span>
            </div>

            <dl className="lane-stats">
              <div>
                <dt>Answered</dt>
                <dd className={failed > 0 ? 'bad' : undefined}>
                  {row.succeeded} of {row.total}
                </dd>
              </div>
              <div>
                <dt>Cost</dt>
                <dd>{formatCost(row.costUsd)}</dd>
              </div>
              <div>
                <dt>Tokens in / out</dt>
                <dd>
                  {row.inputTokens} / {row.outputTokens}
                </dd>
              </div>
            </dl>

            <div className="lane-score">
              <span className="score-value">{formatScore(row.avgScore)}</span>
              <span className="score-label">
                {row.avgScore === null
                  ? row.succeeded === 0
                    ? 'nothing to score'
                    : 'not scored yet'
                  : `score from ${row.evaluated} answer${row.evaluated === 1 ? '' : 's'}`}
              </span>
            </div>
          </li>
        );
      })}
    </ol>
  );
}
