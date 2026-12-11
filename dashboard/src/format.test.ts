import { describe, expect, it } from 'vitest';
import { formatCost, formatMs, formatScore, truncate } from './format';

describe('format', () => {
  it('formats cost with six decimals and zero as $0', () => {
    expect(formatCost(0)).toBe('$0');
    expect(formatCost(0.3)).toBe('$0.300000');
  });

  it('formats milliseconds and seconds', () => {
    expect(formatMs(250.4)).toBe('250 ms');
    expect(formatMs(1500)).toBe('1.5 s');
  });

  it('shows a dash for a missing score', () => {
    expect(formatScore(null)).toBe('–');
    expect(formatScore(0.8)).toBe('0.80');
  });

  it('truncates long text and keeps short text', () => {
    expect(truncate('short', 10)).toBe('short');
    expect(truncate('a'.repeat(20), 10)).toBe(`${'a'.repeat(10)}…`);
    expect(truncate(null)).toBe('');
  });
});