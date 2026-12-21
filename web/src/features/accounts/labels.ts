import type { components } from '@/core/api/schema'

export type Account = components['schemas']['AccountResponse']
export type CreditCard = components['schemas']['CreditCardResponse']
export type Bank = components['schemas']['Bank']

/** "Salary · XXXX1234" (nickname, else bank name, plus the masked number). */
export function accountLabel(a: Account): string {
  const name = a.nickname?.trim() ? a.nickname : (a.bankName ?? 'Account')
  return a.accountNumberMasked?.trim() ? `${name} · ${a.accountNumberMasked}` : name
}

/** "Regalia · XXXX9876". */
export function cardLabel(c: CreditCard): string {
  const name = c.cardName?.trim() ? c.cardName : 'Card'
  return c.maskedNumber?.trim() ? `${name} · ${c.maskedNumber}` : name
}

/** Banks sorted by name for the pickers. */
export function sortBanks(banks: Bank[] | undefined): Bank[] {
  return [...(banks ?? [])].sort((a, b) => (a.name ?? '').localeCompare(b.name ?? ''))
}

export const ACCOUNT_TYPES = ['SAVINGS', 'CURRENT', 'SALARY', 'FD', 'RD'] as const
export type AccountType = (typeof ACCOUNT_TYPES)[number]
