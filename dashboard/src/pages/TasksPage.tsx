import { useState, type FormEvent } from 'react';
import ErrorMessage from '../components/ErrorMessage';
import { useCreateTask, useDeleteTask, useTasks } from '../hooks';
import type { EvaluationType, TaskInput } from '../types';

const EVALUATIONS: { type: EvaluationType; label: string; help: string }[] = [
  { type: 'CONTAINS', label: 'Contains', help: 'The answer must include the expected text.' },
  { type: 'EXACT', label: 'Exact', help: 'The answer must equal the expected text.' },
  { type: 'JUDGE', label: 'Judge', help: 'Another model scores the answer against your rubric.' },
];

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

  const judge = form.evaluationType === 'JUDGE';

  return (
    <>
      <header className="page-head">
        <h1>Tasks</h1>
        <p className="lede">
          A task is one prompt plus the way to grade it. Every benchmark runs the same tasks on every
          model.
        </p>
      </header>

      <div className="split">
        <section aria-labelledby="tasks-title">
          <h2 id="tasks-title" className="visually-hidden">
            Your tasks
          </h2>
          <ErrorMessage error={tasks.error} />
          <ErrorMessage error={deleteTask.error} />
          {tasks.isPending ? (
            <p className="loading">Loading tasks…</p>
          ) : tasks.data?.content.length === 0 ? (
            <p className="empty">No tasks yet. Write a prompt and the answer you expect to get started.</p>
          ) : (
            <ul className="rows">
              {tasks.data?.content.map((task) => (
                <li key={task.id} className="row task-row">
                  <div className="row-main">
                    <span className="row-title plain">{task.prompt}</span>
                    <span className="row-sub">
                      <span className="chip">{task.category}</span>
                      {task.evaluationType === 'JUDGE' ? 'Rubric' : 'Expected'}: {task.criteria}
                    </span>
                  </div>
                  <span className="method-label">
                    {EVALUATIONS.find((e) => e.type === task.evaluationType)?.label}
                  </span>
                  <button
                    type="button"
                    className="quiet danger"
                    onClick={() => deleteTask.mutate(task.id)}
                    aria-label="Delete task"
                  >
                    Delete
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <form onSubmit={submit} className="panel">
          <h2>New task</h2>
          <label>
            Category
            <input
              value={form.category}
              onChange={(e) => setForm({ ...form, category: e.target.value })}
              placeholder="geography"
              required
            />
          </label>
          <label>
            Prompt
            <textarea
              value={form.prompt}
              onChange={(e) => setForm({ ...form, prompt: e.target.value })}
              rows={3}
              placeholder="What is the capital of France? Answer in one short sentence."
              required
            />
          </label>

          <fieldset>
            <legend>How to grade the answer</legend>
            <div className="segmented">
              {EVALUATIONS.map((option) => (
                <label key={option.type} className={form.evaluationType === option.type ? 'on' : undefined}>
                  <input
                    type="radio"
                    name="evaluation"
                    value={option.type}
                    checked={form.evaluationType === option.type}
                    onChange={() => setForm({ ...form, evaluationType: option.type })}
                  />
                  {option.label}
                </label>
              ))}
            </div>
            <p className="hint">{EVALUATIONS.find((e) => e.type === form.evaluationType)?.help}</p>
          </fieldset>

          <label>
            {judge ? 'Rubric for the judge' : 'Expected answer'}
            <input
              value={form.criteria}
              onChange={(e) => setForm({ ...form, criteria: e.target.value })}
              placeholder={judge ? 'Mentions X and explains Y' : 'Paris'}
              required
            />
          </label>
          <button type="submit" disabled={createTask.isPending}>
            {createTask.isPending ? 'Creating…' : 'Create task'}
          </button>
          <ErrorMessage error={createTask.error} />
        </form>
      </div>
    </>
  );
}
