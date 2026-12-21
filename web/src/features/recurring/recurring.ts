/** Pure helpers for the Recurring payments screen. */
import type { components } from '@/core/api/schema'

export type RecurringPayment = components['schemas']['RecurringPayment']

export function frequencyLabel(f: RecurringPayment['frequency']): string {
  switch (f) {
    case 'WEEKLY':
      return 'Weekly'
    case 'MONTHLY':
      return 'Monthly'
    case 'QUARTERLY':
      return 'Quarterly'
    case 'YEARLY':
      return 'Yearly'
    default:
      return 'Recurring'
  }
}

/** Active unless the API says otherwise (a missed expected payment → probably cancelled). */
export const isActive = (r: RecurringPayment) => r.active !== false

export function activityLabel(r: RecurringPayment): 'Active' | 'Probably cancelled' {
  return isActive(r) ? 'Active' : 'Probably cancelled'
}

/** Sum of monthly equivalents of the active ones. */
export function activeMonthlyTotal(list: RecurringPayment[]): number {
  return list.filter(isActive).reduce((sum, r) => sum + (r.monthlyEquivalent ?? 0), 0)
}

/** Largest monthly commitment first. */
export function sortByMonthly(list: RecurringPayment[]): RecurringPayment[] {
  return [...list].sort((a, b) => (b.monthlyEquivalent ?? 0) - (a.monthlyEquivalent ?? 0))
}

/** EMIs and loans get a bank icon, everything else a subscription icon. */
export function looksLikeLoan(r: RecurringPayment): boolean {
  const c = (r.category ?? '').toLowerCase()
  return c.includes('emi') || c.includes('loan')
}
