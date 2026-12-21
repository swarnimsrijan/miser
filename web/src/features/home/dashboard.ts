/** Pure helpers for the dashboard (kept out of the components so they're easy to test). */
import type { components } from '@/core/api/schema'

export type Summary = components['schemas']['Summary']
export type Networth = components['schemas']['Networth']
export type MonthlyFlow = components['schemas']['MonthlyFlow']
export type CategorySpend = components['schemas']['CategorySpend']
export type Tip = components['schemas']['Tip']
export type TipSeverity = NonNullable<Tip['severity']>

export interface CategorySlice {
  category: string
  totalSpent: number
  percent: number
}

/** Largest first; the top `max` categories plus one "Other" slice for the rest. */
export function categorySlices(items: CategorySpend[], max = 7): CategorySlice[] {
  const sorted = items
    .map((c) => ({ category: c.category || 'Uncategorized', totalSpent: Number(c.totalSpent ?? 0) }))
    .filter((c) => c.totalSpent > 0)
    .sort((a, b) => b.totalSpent - a.totalSpent)
  const top = sorted.slice(0, max)
  const rest = sorted.slice(max).reduce((sum, c) => sum + c.totalSpent, 0)
  if (rest > 0) top.push({ category: 'Other', totalSpent: rest })
  const total = top.reduce((sum, c) => sum + c.totalSpent, 0)
  return top.map((c) => ({ ...c, percent: total > 0 ? (c.totalSpent * 100) / total : 0 }))
}

const SEVERITY_ORDER: Record<TipSeverity, number> = { ALERT: 0, WARNING: 1, INFO: 2 }

/** Most severe first, at most `max` tips. */
export function topTips(tips: Tip[], max = 6): Tip[] {
  const rank = (t: Tip) => (t.severity ? SEVERITY_ORDER[t.severity] : 3)
  return [...tips].sort((a, b) => rank(a) - rank(b)).slice(0, max)
}

/** Vuetify colour/alert type for a tip severity. */
export function severityType(severity: Tip['severity']): 'error' | 'warning' | 'info' {
  if (severity === 'ALERT') return 'error'
  if (severity === 'WARNING') return 'warning'
  return 'info'
}

export function severityLabel(severity: Tip['severity']): string {
  if (severity === 'ALERT') return 'Alert'
  if (severity === 'WARNING') return 'Warning'
  return 'Info'
}

/** No transactions in the last 12 months: a new user who hasn't uploaded anything yet. */
export function isNewUser(monthly: MonthlyFlow[] | undefined): boolean {
  return monthly !== undefined && monthly.every((m) => !Number(m.income ?? 0) && !Number(m.expense ?? 0))
}
