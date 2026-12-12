import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import ErrorMessage from '../components/ErrorMessage';
import ExecutionsTable from '../components/ExecutionsTable';
import ModelLanes from '../components/ModelLanes';
import StatusBadge from '../components/StatusBadge';
import SummaryCharts from '../components/SummaryCharts';
import { formatDate } from '../format';
import {
  useBenchmark,
  useEvaluateBenchmark,
  useExecutions,
  useRunBenchmark,
  useSummary,
  useTasks,
} from '../hooks';

export default function BenchmarkDetailPage() {
  const { id = '' } = useParams();
  const benchmark = useBenchmark(id);
  const tasks = useTasks();
  const status = benchmark.data?.status;

  const [scoringRequested, setScoringRequested] = useState(false);
  const running = status === 'RUNNING';

  const summary = useSummary(id, running, scoringRequested);
  const executions = useExecutions(id, running, scoringRequested);
  const run = useRunBenchmark(id);
  const evaluate = useEvaluateBenchmark(id);

  if (benchmark.isPending) {
    return <p className="loading">Loading benchmark…</p>;
  }
  if (benchmark.error || !benchmark.data) {
    return (
      <>
        <Link to="/" className="back">
          Back to benchmarks
        </Link>
        <ErrorMessage error={benchmark.error ?? new Error('Benchmark not found')} />
      </>
    );
  }

  const data = benchmark.data;
  const expected = data.taskIds.length * data.models.length;
  const received = executions.data?.length ?? 0;

  return (
    <article className="detail">
      <Link to="/" className="back">
        Back to benchmarks
      </Link>

      <header className="detail-head">
        <div>
          <h1>{data.name}</h1>
          <p className="lede">
            {data.taskIds.length} {data.taskIds.length === 1 ? 'task' : 'tasks'} on{' '}
            {data.models.length} {data.models.length === 1 ? 'model' : 'models'}, created{' '}
            {formatDate(data.createdAt)}
          </p>
        </div>
        <StatusBadge status={data.status} />
      </header>

      <div className="actions">
        {data.status === 'PENDING' && (
          <button type="button" onClick={() => run.mutate()} disabled={run.isPending}>
            {run.isPending ? 'Starting…' : 'Run benchmark'}
          </button>
        )}
        {data.status === 'COMPLETED' && (
          <button
            type="button"
            onClick={() => evaluate.mutate(undefined, { onSuccess: () => setScoringRequested(true) })}
            disabled={evaluate.isPending}
          >
            {evaluate.isPending ? 'Queuing…' : 'Score answers'}
          </button>
        )}
        {running && (
          <p className="progress" role="status">
            <span className="pulse" aria-hidden="true" />
            {received} of {expected} answers in
          </p>
        )}
        {evaluate.data && (
          <p className="progress" role="status">
            {evaluate.data.queued === 0
              ? 'Every answer is already scored.'
              : `${evaluate.data.queued} answers queued for scoring.`}
          </p>
        )}
      </div>
      <ErrorMessage error={run.error} />
      <ErrorMessage error={evaluate.error} />
      {data.status === 'FAILED' && (
        <p className="error">
          The run failed before every answer arrived. Check that gateway-service and Kafka are up,
          then create a new benchmark with the same tasks.
        </p>
      )}

      <section className="block">
        <h2>How the models compare</h2>
        <ErrorMessage error={summary.error} />
        <ModelLanes rows={summary.data ?? []} />
      </section>

      {(summary.data?.length ?? 0) > 0 && (
        <section className="block">
          <h2>Side by side</h2>
          <SummaryCharts rows={summary.data ?? []} />
        </section>
      )}

      <section className="block">
        <h2>Answers</h2>
        <ErrorMessage error={executions.error} />
        <ExecutionsTable rows={executions.data ?? []} tasks={tasks.data?.content ?? []} />
      </section>
    </article>
  );
}
