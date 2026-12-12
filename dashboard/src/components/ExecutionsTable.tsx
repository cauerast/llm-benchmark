import { formatCost, formatMs, formatScore } from '../format';
import type { Execution, Task } from '../types';
import ModelName from './ModelName';

interface Props {
  rows: Execution[];
  tasks: Task[];
}

/** Answers grouped by task, so models are compared on the same prompt. */
export default function ExecutionsTable({ rows, tasks }: Props) {
  if (rows.length === 0) {
    return <p className="empty">Answers show up here, grouped by task, as soon as they arrive.</p>;
  }

  const byTask = new Map<string, Execution[]>();
  for (const row of rows) {
    byTask.set(row.taskId, [...(byTask.get(row.taskId) ?? []), row]);
  }

  return (
    <div className="answers">
      {[...byTask.entries()].map(([taskId, answers]) => {
        const task = tasks.find((t) => t.id === taskId);
        return (
          <section key={taskId} className="answer-group">
            <header>
              <p className="prompt">{task?.prompt ?? 'Task removed'}</p>
              {task && (
                <p className="criteria">
                  {task.evaluationType === 'JUDGE' ? 'Rubric' : 'Expected'}: {task.criteria}{' '}
                  <span className="method">({task.evaluationType.toLowerCase()})</span>
                </p>
              )}
            </header>
            <ul>
              {answers.map((row) => (
                <li key={row.id} className={row.success ? 'answer' : 'answer failed'}>
                  <ModelName model={row.model} />
                  <p className="answer-text">{row.success ? row.responseText : row.error}</p>
                  <span className="answer-meta">
                    {formatMs(row.latencyMs)}
                    <span className="sep" />
                    {formatCost(row.costUsd)}
                  </span>
                  <span className="answer-score" title={row.scoreExplanation ?? undefined}>
                    {row.success ? formatScore(row.score) : 'failed'}
                  </span>
                </li>
              ))}
            </ul>
          </section>
        );
      })}
    </div>
  );
}
