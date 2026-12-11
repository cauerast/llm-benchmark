import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { formatCost, formatMs, formatScore } from '../format';
import type { ModelSummary } from '../types';

interface MetricChartProps {
  title: string;
  rows: ModelSummary[];
  dataKey: 'avgLatencyMs' | 'costUsd' | 'avgScore';
  format: (value: number) => string;
}

function MetricChart({ title, rows, dataKey, format }: MetricChartProps) {
  return (
    <div className="chart">
      <h3>{title}</h3>
      <ResponsiveContainer width="100%" height={220}>
        <BarChart data={rows}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="model" />
          <YAxis />
          <Tooltip formatter={(value) => format(Number(value))} />
          <Bar dataKey={dataKey} fill="#4f6df5" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

export default function SummaryCharts({ rows }: { rows: ModelSummary[] }) {
  if (rows.length === 0) {
    return null;
  }
  return (
    <div className="charts">
      <MetricChart title="Average latency" rows={rows} dataKey="avgLatencyMs" format={formatMs} />
      <MetricChart title="Cost (USD)" rows={rows} dataKey="costUsd" format={formatCost} />
      <MetricChart
        title="Average score (0 to 1)"
        rows={rows}
        dataKey="avgScore"
        format={(value) => formatScore(value)}
      />
    </div>
  );
}