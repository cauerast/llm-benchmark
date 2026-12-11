import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import ErrorMessage from '../components/ErrorMessage';
import StatusBadge from '../components/StatusBadge';
import { useBenchmarks, useCreateBenchmark, useDeleteBenchmark, useModels, useTasks } from '../hooks';
import { truncate } from '../format';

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
    <section>
      <h2>Benchmarks</h2>

      <form onSubmit={submit} className="card">
        <h3>New benchmark</h3>
        <label>
          Name
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>

        <fieldset>
          <legend>Tasks</legend>
          {tasks.data?.content.length === 0 && <p className="muted">Create tasks first.</p>}
          {tasks.data?.content.map((task) => (
            <label key={task.id} className="check">
              <input
                type="checkbox"
                checked={taskIds.includes(task.id)}
                onChange={() => setTaskIds(toggle(taskIds, task.id))}
              />
              [{task.category}] {truncate(task.prompt, 60)}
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
              {model}
            </label>
          ))}
        </fieldset>

        <button
          type="submit"
          disabled={createBenchmark.isPending || taskIds.length === 0 || selectedModels.length === 0}
        >
          {createBenchmark.isPending ? 'Saving…' : 'Create benchmark'}
        </button>
        <ErrorMessage error={createBenchmark.error} />
      </form>

      <ErrorMessage error={benchmarks.error} />
      <ErrorMessage error={deleteBenchmark.error} />
      {benchmarks.isPending ? (
        <p>Loading…</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Status</th>
              <th>Tasks</th>
              <th>Models</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {benchmarks.data?.map((benchmark) => (
              <tr key={benchmark.id}>
                <td>
                  <Link to={`/benchmarks/${benchmark.id}`}>{benchmark.name}</Link>
                </td>
                <td>
                  <StatusBadge status={benchmark.status} />
                </td>
                <td>{benchmark.taskIds.length}</td>
                <td>{benchmark.models.join(', ')}</td>
                <td>
                  <button className="link" onClick={() => deleteBenchmark.mutate(benchmark.id)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}