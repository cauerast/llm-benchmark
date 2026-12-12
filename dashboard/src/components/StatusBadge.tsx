import type { BenchmarkStatus } from '../types';

const LABEL: Record<BenchmarkStatus, string> = {
  PENDING: 'Not started',
  RUNNING: 'Running',
  COMPLETED: 'Completed',
  FAILED: 'Failed',
};

export default function StatusBadge({ status }: { status: BenchmarkStatus }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{LABEL[status]}</span>;
}
