import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import ErrorMessage from '../components/ErrorMessage';
import ExecutionsTable from '../components/ExecutionsTable';
import StatusBadge from '../components/StatusBadge';
import SummaryCharts from '../components/SummaryCharts';
import SummaryTable from '../components/SummaryTable';
import {
  useBenchmark,
  useEvaluateBenchmark,
  useExecutions,
  useRunBenchmark,
  useSummary,
} from '../hooks';

export default function BenchmarkDetailPage() {
  const { id = '' } = useParams();
  const benchmark = useBenchmark(id);
  const status = benchmark.data?.status;

  const [scoringRequested, setScoringRequested] = useState(false);
  const running = status === 'RUNNING';

  const summary = useSummary(id, running, scoringRequested);
  const executions = useExecutions(id, running, scoringRequested);
  const run = useRunBenchmark(id);
  const evaluate = useEvaluateBenchmark(id);

  if (benchmark.isPending) {
    return <p>Loading…</p>;
  }
  if (benchmark.error || !benchmark.data) {
    return <ErrorMessage error={benchmark.error ?? new Error('Benchmark not found')} />;
  }

  const data = benchmark.data;

  return (
    <section>
      <p>
        <Link to="/">← Benchmarks</Link>
      </p>
      <h2>
        {data.name} <StatusBadge status={data.status} />
      </h2>
      <p className="muted">
        {data.taskIds.length} tasks · models: {data.models.join(', ')}
      </p>

      <div className="actions">
        <button onClick={() => run.mutate()} disabled={data.status !== 'PENDING' || run.isPending}>
          Run
        </button>
        <button
          onClick={() => evaluate.mutate(undefined, { onSuccess: () => setScoringRequested(true) })}
          disabled={data.status !== 'COMPLETED' || evaluate.isPending}
        >
          Evaluate
        </button>
        {evaluate.data && <span className="muted">{evaluate.data.queued} answers queued for scoring</span>}
      </div>
      <ErrorMessage error={run.error} />
      <ErrorMessage error={evaluate.error} />
      {running && <p className="muted">Running… results appear as they arrive.</p>}
      {data.status === 'FAILED' && (
        <p className="error">
          The benchmark failed (for example, the gateway or Kafka was unavailable). See the error
          column below.
        </p>
      )}

      <h3>Comparison</h3>
      <ErrorMessage error={summary.error} />
      <SummaryTable rows={summary.data ?? []} />
      <SummaryCharts rows={summary.data ?? []} />

      <h3>Answers</h3>
      <ErrorMessage error={executions.error} />
      <ExecutionsTable rows={executions.data ?? []} />
    </section>
  );
}
