import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import ErrorMessage from '../components/ErrorMessage';
import ModelDot from '../components/ModelDot';
import ModelName from '../components/ModelName';
import StatusBadge from '../components/StatusBadge';
import { formatDate, truncate } from '../format';
import { useBenchmarks, useCreateBenchmark, useDeleteBenchmark, useModels, useTasks } from '../hooks';

function toggle(list: string[], value: string): string[] {
  return list.includes(value) ? list.filter((item) => item !== value) : [...list, value];
}

export default function BenchmarksPage() {
  const benchmarks = useBenchmarks();
  const tasks = useTasks();
  const models = useModels();
  const createBenchmark = useCreateBenchmark();
  const deleteBenchmark = useDeleteBenchmark();

  const [name, setName] = useState('');
  const [taskIds, setTaskIds] = useState<string[]>([]);
  const [selectedModels, setSelectedModels] = useState<string[]>([]);

  function submit(event: FormEvent) {
    event.preventDefault();
    createBenchmark.mutate(
      { name, taskIds, models: selectedModels },
      {
        onSuccess: () => {
          setName('');
          setTaskIds([]);
          setSelectedModels([]);
        },
      },
    );
  }

  return (
    <>
      <header className="page-head">
        <h1>Benchmarks</h1>
        <p className="lede">
          Pick tasks and models, run them, and compare quality, speed and cost on the same prompts.
        </p>
      </header>

      <div className="split">
        <section aria-labelledby="list-title">
          <h2 id="list-title" className="visually-hidden">
            Your benchmarks
          </h2>
          <ErrorMessage error={benchmarks.error} />
          <ErrorMessage error={deleteBenchmark.error} />
          {benchmarks.isPending ? (
            <p className="loading">Loading benchmarks…</p>
          ) : benchmarks.data?.length === 0 ? (
            <p className="empty">No benchmarks yet. Create one with the form to compare your first models.</p>
          ) : (
            <ul className="rows">
              {benchmarks.data?.map((benchmark) => (
                <li key={benchmark.id} className="row">
                  <div className="row-main">
                    <Link to={`/benchmarks/${benchmark.id}`} className="row-title">
                      {benchmark.name}
                    </Link>
                    <span className="row-sub">
                      {benchmark.taskIds.length} {benchmark.taskIds.length === 1 ? 'task' : 'tasks'},{' '}
                      {formatDate(benchmark.createdAt)}
                    </span>
                  </div>
                  <span className="dots" title={benchmark.models.join(', ')}>
                    {benchmark.models.map((model) => (
                      <ModelDot key={model} model={model} />
                    ))}
                  </span>
                  <StatusBadge status={benchmark.status} />
                  <button
                    type="button"
                    className="quiet danger"
                    onClick={() => deleteBenchmark.mutate(benchmark.id)}
                    aria-label={`Delete ${benchmark.name}`}
                  >
                    Delete
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <form onSubmit={submit} className="panel">
          <h2>New benchmark</h2>
          <label>
            Name
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Geography, small models"
              required
            />
          </label>

          <fieldset>
            <legend>Tasks</legend>
            {tasks.data?.content.length === 0 && (
              <p className="hint">
                You have no tasks yet. <Link to="/tasks">Create a task</Link> first.
              </p>
            )}
            {tasks.data?.content.map((task) => (
              <label key={task.id} className="check">
                <input
                  type="checkbox"
                  checked={taskIds.includes(task.id)}
                  onChange={() => setTaskIds(toggle(taskIds, task.id))}
                />
                <span>
                  <span className="chip">{task.category}</span> {truncate(task.prompt, 56)}
                </span>
              </label>
            ))}
          </fieldset>

          <fieldset>
            <legend>Models</legend>
            <ErrorMessage error={models.error} />
            {models.data?.map((model) => (
              <label key={model} className="check">
                <input
                  type="checkbox"
                  checked={selectedModels.includes(model)}
                  onChange={() => setSelectedModels(toggle(selectedModels, model))}
                />
                <ModelName model={model} />
              </label>
            ))}
          </fieldset>

          <button
            type="submit"
            disabled={createBenchmark.isPending || taskIds.length === 0 || selectedModels.length === 0}
          >
            {createBenchmark.isPending ? 'Creating…' : 'Create benchmark'}
          </button>
          <ErrorMessage error={createBenchmark.error} />
        </form>
      </div>
    </>
  );
}
