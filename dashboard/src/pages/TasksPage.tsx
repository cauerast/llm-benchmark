import { useState, type FormEvent } from 'react';
import ErrorMessage from '../components/ErrorMessage';
import { useCreateTask, useDeleteTask, useTasks } from '../hooks';
import { truncate } from '../format';
import type { EvaluationType, TaskInput } from '../types';

const EVALUATION_TYPES: EvaluationType[] = ['CONTAINS', 'EXACT', 'JUDGE'];

const EMPTY_TASK: TaskInput = {
  category: '',
  prompt: '',
  criteria: '',
  evaluationType: 'CONTAINS',
};

export default function TasksPage() {
  const tasks = useTasks();
  const createTask = useCreateTask();
  const deleteTask = useDeleteTask();
  const [form, setForm] = useState<TaskInput>(EMPTY_TASK);

  function submit(event: FormEvent) {
    event.preventDefault();
    createTask.mutate(form, { onSuccess: () => setForm(EMPTY_TASK) });
  }

  return (
    <section>
      <h2>Tasks</h2>

      <form onSubmit={submit} className="card">
        <h3>New task</h3>
        <label>
          Category
          <input
            value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })}
            required
          />
        </label>
        <label>
          Prompt (sent to the models)
          <textarea
            value={form.prompt}
            onChange={(e) => setForm({ ...form, prompt: e.target.value })}
            rows={3}
            required
          />
        </label>
        <label>
          Criteria (reference answer or rubric)
          <input
            value={form.criteria}
            onChange={(e) => setForm({ ...form, criteria: e.target.value })}
            required
          />
        </label>
        <label>
          Evaluation
          <select
            value={form.evaluationType}
            onChange={(e) => setForm({ ...form, evaluationType: e.target.value as EvaluationType })}
          >
            {EVALUATION_TYPES.map((type) => (
              <option key={type} value={type}>
                {type}
              </option>
            ))}
          </select>
        </label>
        <button type="submit" disabled={createTask.isPending}>
          {createTask.isPending ? 'Saving…' : 'Create task'}
        </button>
        <ErrorMessage error={createTask.error} />
      </form>

      <ErrorMessage error={tasks.error} />
      <ErrorMessage error={deleteTask.error} />
      {tasks.isPending ? (
        <p>Loading…</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Category</th>
              <th>Prompt</th>
              <th>Criteria</th>
              <th>Evaluation</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {tasks.data?.content.map((task) => (
              <tr key={task.id}>
                <td>{task.category}</td>
                <td title={task.prompt}>{truncate(task.prompt)}</td>
                <td title={task.criteria}>{truncate(task.criteria, 40)}</td>
                <td>{task.evaluationType}</td>
                <td>
                  <button className="link" onClick={() => deleteTask.mutate(task.id)}>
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