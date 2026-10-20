import { describe, it, expect } from 'vitest';
import { formatRelativeTime, formatCompactNumber, cn } from '../lib/utils';

describe('Frontend Utility Functions', () => {
  it('formats compact numbers properly', () => {
    expect(formatCompactNumber(500)).toBe('500');
    expect(formatCompactNumber(1420)).toBe('1.4k');
    expect(formatCompactNumber(12500)).toBe('12.5k');
    expect(formatCompactNumber(1000000)).toBe('1M');
    expect(formatCompactNumber(2500000)).toBe('2.5M');
  });

  it('formats relative time safely', () => {
    const now = new Date().toISOString();
    expect(formatRelativeTime(now)).toBe('just now');
    expect(formatRelativeTime()).toBe('recently');
  });

  it('merges tailwind class names with cn', () => {
    const result = cn('px-4 py-2', 'bg-blue-500', { 'text-white': true, 'hidden': false });
    expect(result).toContain('px-4');
    expect(result).toContain('bg-blue-500');
    expect(result).toContain('text-white');
    expect(result).not.toContain('hidden');
  });
});
