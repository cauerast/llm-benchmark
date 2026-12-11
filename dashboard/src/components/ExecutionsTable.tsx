import { formatCost, formatMs, formatScore, truncate } from '../format';
import type { Execution } from '../types';

export default function ExecutionsTable({ rows }: { rows: Execution[] }) {
  if (rows.length === 0) {
    return <p className="muted">No executions yet.</p>;
  }
  return (
    <table>
      <thead>
        <tr>
          <th>Model</th>
          <th>OK</th>
          <th>Answer</th>
          <th>Latency</th>
          <th>Cost</th>
          <th>Score</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.id}>
            <td>{row.model}</td>
            <td>{row.success ? '✓' : '✗'}</td>
            <td title={row.responseText ?? row.error ?? ''}>
              {truncate(row.responseText ?? row.error)}
            </td>
            <td>{formatMs(row.latencyMs)}</td>
            <td>{formatCost(row.costUsd)}</td>
            <td title={row.scoreExplanation ?? ''}>{formatScore(row.score)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}