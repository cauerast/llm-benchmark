import type { BenchmarkStatus } from '../types';

export default function StatusBadge({ status }: { status: BenchmarkStatus }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{status}</span>;
}