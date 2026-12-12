import { Bar, BarChart, CartesianGrid, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { modelColor } from '../colors';
import { formatCost, formatMs, formatScore } from '../format';
import type { ModelSummary } from '../types';

interface MetricChartProps {
  title: string;
  hint: string;
  rows: ModelSummary[];
  dataKey: 'avgLatencyMs' | 'costUsd' | 'avgScore';
  format: (value: number) => string;
}

const AXIS = { fontSize: 12, fill: '#5C6B7A' };

function MetricChart({ title, hint, rows, dataKey, format }: MetricChartProps) {
  return (
    <figure className="chart">
      <figcaption>
        <span className="chart-title">{title}</span>
        <span className="chart-hint">{hint}</span>
      </figcaption>
      <ResponsiveContainer width="100%" height={rows.length * 40 + 36}>
        <BarChart data={rows} layout="vertical" margin={{ top: 0, right: 16, bottom: 0, left: 0 }}>
          <CartesianGrid horizontal={false} stroke="#DCE2E9" />
          <XAxis
            type="number"
            tick={AXIS}
            tickLine={false}
            axisLine={{ stroke: '#C9D2DC' }}
            tickFormatter={(v) => format(Number(v))}
            tickCount={3}
            domain={dataKey === 'avgScore' ? [0, 1] : [0, 'auto']}
          />
          <YAxis type="category" dataKey="model" tick={AXIS} tickLine={false} axisLine={false} width={92} />
          <Tooltip
            cursor={{ fill: 'rgba(20, 33, 61, 0.05)' }}
            formatter={(value) => format(Number(value))}
            contentStyle={{ borderRadius: 6, border: '1px solid #C9D2DC', fontSize: 13 }}
          />
          <Bar dataKey={dataKey} radius={[0, 3, 3, 0]} barSize={18}>
            {rows.map((row) => (
              <Cell key={row.model} fill={modelColor(row.model)} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </figure>
  );
}

export default function SummaryCharts({ rows }: { rows: ModelSummary[] }) {
  if (rows.length === 0) {
    return null;
  }
  return (
    <div className="charts">
      <MetricChart title="Average latency" hint="lower is better" rows={rows} dataKey="avgLatencyMs" format={formatMs} />
      <MetricChart title="Total cost" hint="USD, lower is better" rows={rows} dataKey="costUsd" format={formatCost} />
      <MetricChart
        title="Average score"
        hint="0 to 1, higher is better"
        rows={rows}
        dataKey="avgScore"
        format={(value) => formatScore(value)}
      />
    </div>
  );
}
