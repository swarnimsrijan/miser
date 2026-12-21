import { formatCompactINR, formatDate, formatINR, formatMonth, isoDate, isoMonth, parseLocalDate } from '@/shared/utils/format'

describe('INR formatting', () => {
  it('uses Indian digit grouping', () => {
    expect(formatINR(123456.78)).toBe('₹1,23,456.78')
    expect(formatINR(12345678)).toBe('₹1,23,45,678')
    expect(formatINR(-450)).toBe('-₹450')
    expect(formatINR(null)).toBe('—')
  })
  it('compacts into K, L and Cr', () => {
    expect(formatCompactINR(950)).toBe('₹950')
    expect(formatCompactINR(12500)).toBe('₹12.5K')
    expect(formatCompactINR(340000)).toBe('₹3.4L')
    expect(formatCompactINR(21000000)).toBe('₹2.1Cr')
    expect(formatCompactINR(-150000)).toBe('-₹1.5L')
  })
})

describe('dates', () => {
  it('formats local calendar dates without UTC shifts', () => {
    expect(isoDate(new Date(2025, 3, 1, 23, 59))).toBe('2025-04-01')
    expect(isoMonth(new Date(2025, 11, 31))).toBe('2025-12')
    expect(parseLocalDate('2025-04-01')?.getDate()).toBe(1)
    expect(formatDate('2025-04-12')).toBe('12 Apr 2025')
    expect(formatMonth('2025-04')).toBe('Apr 2025')
    expect(formatDate(undefined)).toBe('—')
  })
})
