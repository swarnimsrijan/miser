/** Formatting shared by every screen: INR with Indian digit grouping, dates. */

const inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 })
const inrWhole = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 })

/** ₹1,23,456.78 (two decimals only when needed). Null/undefined → "—". */
export function formatINR(value: number | null | undefined, { whole = false } = {}): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—'
  if (whole || Number.isInteger(value)) return inrWhole.format(value)
  return inr.format(value)
}

/** Compact Indian units: ₹950, ₹12.5K, ₹3.4L, ₹2.1Cr. */
export function formatCompactINR(value: number | null | undefined): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—'
  const sign = value < 0 ? '-' : ''
  const abs = Math.abs(value)
  const units: Array<[number, string]> = [
    [1e7, 'Cr'],
    [1e5, 'L'],
    [1e3, 'K'],
  ]
  for (const [size, suffix] of units) {
    if (abs >= size) {
      const n = abs / size
      return `${sign}₹${n >= 100 ? Math.round(n) : Number(n.toFixed(1))}${suffix}`
    }
  }
  return `${sign}₹${Math.round(abs)}`
}

/** yyyy-MM-dd in local time (what the API's LocalDate params expect). */
export function isoDate(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

/** First day of the month [delta] months from [month]'s month. */
export function shiftMonth(month: Date, delta: number): Date {
  return new Date(month.getFullYear(), month.getMonth() + delta, 1)
}

/** yyyy-MM for month params. */
export function isoMonth(date: Date): string {
  return isoDate(date).slice(0, 7)
}

/** "12 Apr 2025" from a yyyy-MM-dd string or Date. */
export function formatDate(value: string | Date | null | undefined): string {
  if (!value) return '—'
  const date = typeof value === 'string' ? parseLocalDate(value) : value
  if (!date || Number.isNaN(date.getTime())) return '—'
  return date.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })
}

/** "Apr 2025" from yyyy-MM. */
export function formatMonth(value: string | null | undefined): string {
  if (!value) return '—'
  const date = parseLocalDate(`${value.slice(0, 7)}-01`)
  return date ? date.toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : '—'
}

/** Parses yyyy-MM-dd as a local calendar date (not UTC midnight). */
export function parseLocalDate(value: string): Date | null {
  const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(value)
  if (!match) return null
  return new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3]))
}

export function formatPercent(value: number | null | undefined, digits = 1): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—'
  return `${value.toFixed(digits)}%`
}
