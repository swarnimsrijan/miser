/** Date ranges for the any-period dashboard. Pure, so they are easy to test. */
import { isoDate } from '@/shared/utils/format'

export interface DateRange {
  from: string
  to: string
}

export interface Preset {
  id: string
  label: string
  range: (today: Date) => DateRange
}

const d = (y: number, m: number, day: number) => new Date(y, m, day)
const back = (today: Date, days: number) => d(today.getFullYear(), today.getMonth(), today.getDate() - days)
/** India's financial year runs 1 April – 31 March. */
const fyStart = (today: Date) => (today.getMonth() >= 3 ? today.getFullYear() : today.getFullYear() - 1)

export const PRESETS: Preset[] = [
  { id: '7d', label: 'Last 7 days', range: (t) => ({ from: isoDate(back(t, 6)), to: isoDate(t) }) },
  { id: '30d', label: 'Last 30 days', range: (t) => ({ from: isoDate(back(t, 29)), to: isoDate(t) }) },
  { id: '3m', label: 'Last 3 months', range: (t) => ({ from: isoDate(d(t.getFullYear(), t.getMonth() - 2, 1)), to: isoDate(t) }) },
  { id: '6m', label: 'Last 6 months', range: (t) => ({ from: isoDate(d(t.getFullYear(), t.getMonth() - 5, 1)), to: isoDate(t) }) },
  { id: 'fy', label: 'This financial year', range: (t) => ({ from: isoDate(d(fyStart(t), 3, 1)), to: isoDate(t) }) },
  { id: 'last-fy', label: 'Last financial year', range: (t) => ({ from: isoDate(d(fyStart(t) - 1, 3, 1)), to: isoDate(d(fyStart(t), 2, 31)) }) },
  { id: 'ytd', label: 'This year', range: (t) => ({ from: isoDate(d(t.getFullYear(), 0, 1)), to: isoDate(t) }) },
  { id: 'last-year', label: 'Last year', range: (t) => ({ from: isoDate(d(t.getFullYear() - 1, 0, 1)), to: isoDate(d(t.getFullYear() - 1, 11, 31)) }) },
]

const ISO = /^\d{4}-\d{2}-\d{2}$/

/** A range from the URL if it is valid (from ≤ to, both real dates), else null. */
export function parseRange(from: unknown, to: unknown): DateRange | null {
  if (typeof from !== 'string' || typeof to !== 'string' || !ISO.test(from) || !ISO.test(to)) return null
  if (Number.isNaN(Date.parse(from)) || Number.isNaN(Date.parse(to)) || from > to) return null
  return { from, to }
}

/** Which preset (if any) a range is, for highlighting its chip. */
export function presetOf(range: DateRange, today: Date): string | null {
  return PRESETS.find((p) => {
    const r = p.range(today)
    return r.from === range.from && r.to === range.to
  })?.id ?? null
}

/** Whole days in a range, both ends included. */
export function dayCount(range: DateRange): number {
  return Math.round((Date.parse(range.to) - Date.parse(range.from)) / 86_400_000) + 1
}
