/** Pure helpers for period comparisons (week, month, year so far against the one before). */
import type { components } from '@/core/api/schema'

export type Comparison = components['schemas']['PeriodComparisonResponse']
export type CategoryComparison = components['schemas']['CategoryComparison']
export type Change = components['schemas']['Change']
export type ComparePeriod = NonNullable<Comparison['period']>

export const PERIODS: { value: ComparePeriod; label: string; short: string }[] = [
  { value: 'WEEK', label: 'Week on week', short: 'WoW' },
  { value: 'MONTH', label: 'Month on month', short: 'MoM' },
  { value: 'YEAR', label: 'Year on year', short: 'YoY' },
]

/** "+33%", "−12%", "New" when there was nothing before, "No change" when both are zero. */
export function changeLabel(change: Change | undefined, now: number): string {
  const pct = change?.percent
  if (pct == null) return now > 0 ? 'New' : 'No change'
  const n = Number(pct)
  if (n === 0) return 'No change'
  return `${n > 0 ? '+' : '−'}${Math.abs(Math.round(n))}%`
}

/** For spending, going up is the warning and going down the good news; income is the other way round. */
export function changeTone(change: Change | undefined, kind: 'spend' | 'income' = 'spend'): 'error' | 'success' | 'medium-emphasis' {
  const amount = Number(change?.amount ?? 0)
  if (amount === 0) return 'medium-emphasis'
  const up = amount > 0
  return (kind === 'spend') === up ? 'error' : 'success'
}

const day = (iso: string) => Number(iso.slice(8, 10))
const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
const mon = (iso: string) => MONTHS[Number(iso.slice(5, 7)) - 1] ?? ''

/** "1–21 Dec", "28 Nov – 4 Dec", or with `withYear` "1 Jan – 21 Dec 2026". */
export function spanLabel(from?: string, to?: string, withYear = false): string {
  if (!from || !to) return ''
  const sameMonth = from.slice(0, 7) === to.slice(0, 7)
  const sameYear = from.slice(0, 4) === to.slice(0, 4)
  const year = withYear ? ` ${to.slice(0, 4)}` : ''
  if (from === to) return `${day(from)} ${mon(from)}${year}`
  if (sameMonth) return `${day(from)}–${day(to)} ${mon(to)}${year}`
  if (sameYear) return `${day(from)} ${mon(from)} – ${day(to)} ${mon(to)}${year}`
  return `${day(from)} ${mon(from)} ${from.slice(0, 4)} – ${day(to)} ${mon(to)} ${to.slice(0, 4)}`
}

/** "1–21 Dec vs 1–21 Nov"; years are added when the two spans fall in different years. */
export function spansLabel(c: Pick<Comparison, 'current' | 'previous'>): string {
  const years = c.current?.from?.slice(0, 4) !== c.previous?.from?.slice(0, 4)
  return `${spanLabel(c.current?.from, c.current?.to, years)} vs ${spanLabel(c.previous?.from, c.previous?.to, years)}`
}

/** Label for one bar of the trend: "Nov", "2025", or the week's Monday "14 Dec". */
export function pointLabel(period: ComparePeriod, from?: string): string {
  if (!from) return ''
  if (period === 'YEAR') return from.slice(0, 4)
  if (period === 'MONTH') return mon(from)
  return `${day(from)} ${mon(from)}`
}

/** The categories that moved most (either way), at most `max`, with anything still spent on first. */
export function biggestMovers(categories: CategoryComparison[], max = 8): CategoryComparison[] {
  return [...categories]
    .filter((c) => Number(c.current ?? 0) > 0 || Number(c.previous ?? 0) > 0)
    .sort((a, b) => Math.abs(Number(b.change?.amount ?? 0)) - Math.abs(Number(a.change?.amount ?? 0)))
    .slice(0, max)
}
