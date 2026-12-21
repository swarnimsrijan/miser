/** Pure helpers for the Budgets screen (kept out of the .vue file so they're unit-tested). */
import type { components } from '@/core/api/schema'
import { formatINR, isoMonth } from '@/shared/utils/format'

export type BudgetStatus = components['schemas']['BudgetStatus']
export type BudgetResponse = components['schemas']['BudgetResponse']
export type BudgetRequest = components['schemas']['BudgetRequest']
export type BudgetState = NonNullable<BudgetStatus['status']>

/** Vuetify theme colour for a status (same mapping as the Flutter card). */
export function budgetStatusColor(status: BudgetState | undefined): 'success' | 'warning' | 'error' {
  if (status === 'EXCEEDED') return 'error'
  if (status === 'WARNING') return 'warning'
  return 'success'
}

export function budgetStatusLabel(status: BudgetState | undefined): string {
  switch (status) {
    case 'EXCEEDED':
      return 'Exceeded'
    case 'WARNING':
      return 'Warning'
    case 'ON_TRACK':
      return 'On track'
    default:
      return 'Unknown'
  }
}

/** First day of the month `delta` months away. */
export function shiftMonth(month: Date, delta: number): Date {
  return new Date(month.getFullYear(), month.getMonth() + delta, 1)
}

/** `?month=yyyy-MM` for GET /api/budgets/status. */
export function statusQuery(month: Date): { month: string } {
  return { month: isoMonth(month) }
}

export const DEFAULT_THRESHOLD = 80

/** Parses the limit field; null when it isn't a positive number. */
export function parseAmount(text: string): number | null {
  const trimmed = text.trim()
  if (!trimmed) return null
  const n = Number(trimmed)
  return Number.isFinite(n) && n > 0 ? n : null
}

/** PUT /api/budgets/{categoryId} body. */
export function budgetRequest(limitText: string, thresholdPercent: number): BudgetRequest {
  const monthlyLimit = parseAmount(limitText)
  if (monthlyLimit === null) throw new Error('Enter an amount above zero')
  return { monthlyLimit, alertThresholdPercent: Math.round(thresholdPercent) }
}

/** "₹2,000 left" or "₹500 over". */
export function remainingLabel(remaining: number | undefined): string {
  const r = remaining ?? 0
  return r >= 0 ? `${formatINR(r, { whole: true })} left` : `${formatINR(-r, { whole: true })} over`
}

/** True when the projected month-end spend is above the cap. */
export function onPaceToExceed(s: BudgetStatus): boolean {
  const limit = s.monthlyLimit ?? 0
  return s.projectedSpend != null && limit > 0 && s.projectedSpend > limit
}

/** "On pace for ₹X" (plus a warning when that's over the cap); null without a projection. */
export function projectedLabel(s: BudgetStatus): string | null {
  if (s.projectedSpend == null) return null
  const base = `On pace for ${formatINR(s.projectedSpend, { whole: true })}`
  return onPaceToExceed(s) ? `${base}, over the cap` : base
}

/** Most-used first, like the Flutter screen. */
export function sortByUsage(list: BudgetStatus[]): BudgetStatus[] {
  return [...list].sort((a, b) => (b.percentUsed ?? 0) - (a.percentUsed ?? 0))
}
