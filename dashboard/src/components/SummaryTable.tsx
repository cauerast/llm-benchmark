import { formatCost, formatMs, formatScore } from '../format';
import type { ModelSummary } from '../types';

export default function SummaryTable({ rows }: { rows: ModelSummary[] }) {
  if (rows.length === 0) {
    return <p className="muted">No results yet.</p>;
  }
  return (
    <table>
      <thead>
        <tr>
          <th>Model</th>
          <th>Succeeded</th>
          <th>Avg latency</th>
          <th>Tokens in / out</th>
          <th>Cost</th>
          <th>Scored</th>
          <th>Avg score</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.model}>
            <td>{row.model}</td>
            <td>
              {row.succeeded} / {row.total}
            </td>
            <td>{formatMs(row.avgLatencyMs)}</td>
            <td>
              {row.inputTokens} / {row.outputTokens}
            </td>
            <td>{formatCost(row.costUsd)}</td>
            <td>
              {row.evaluated} / {row.succeeded}
            </td>
            <td>{formatScore(row.avgScore)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}