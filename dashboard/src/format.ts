export function formatCost(value: number): string {
  return value === 0 ? '$0' : `$${value.toFixed(6)}`;
}

export function formatMs(value: number): string {
  return value >= 1000 ? `${(value / 1000).toFixed(1)} s` : `${Math.round(value)} ms`;
}

export function formatScore(value: number | null): string {
  return value === null ? '–' : value.toFixed(2);
}

export function truncate(text: string | null, max = 80): string {
  if (text === null) {
    return '';
  }
  return text.length <= max ? text : `${text.slice(0, max)}…`;
}
export function formatDate(iso: string): string {
  return new Date(iso).toLocaleDateString('en', { month: 'short', day: 'numeric', year: 'numeric' });
}
