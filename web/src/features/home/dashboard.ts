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

export type Breakdown = components['schemas']['SpendingBreakdown']
export type SpendSource = components['schemas']['SpendSource']
export type MethodSpend = components['schemas']['MethodSpend']
export type CategoryBreakdown = components['schemas']['CategoryBreakdown']
export type MonthlyBySource = components['schemas']['MonthlyBySource']
export type UpiSourceSpend = components['schemas']['UpiSourceSpend']

/** The API's placeholder for spend it couldn't put in a subcategory, said plainly. */
export const subCategoryLabel = (s?: string | null) => (s && s !== 'No subcategory' ? s : 'Uncategorized')

/** The same donut slices as [categorySlices], but for one category's parts. */
export function subCategorySlices(category: CategoryBreakdown, max = 7): CategorySlice[] {
  const parts = (category.subCategories ?? []).map((s) => ({
    category: subCategoryLabel(s.subCategory),
    totalSpent: Number(s.spent ?? 0),
    transactionCount: s.transactionCount,
  }))
  return categorySlices(parts, max)
}

/** "Good evening, Asha" (first name only); "Welcome back" without a name. */
export function greeting(displayName: string, hour: number): string {
  const part = hour < 5 ? 'Good evening' : hour < 12 ? 'Good morning' : hour < 17 ? 'Good afternoon' : 'Good evening'
  const first = displayName.includes('@') ? '' : (displayName.trim().split(/\s+/)[0] ?? '')
  return first ? `${part}, ${first}` : 'Welcome back'
}

/** First and last day of the month (the last day capped at today) as yyyy-MM-dd. */
export function monthRange(month: Date, today = new Date()): { from: string; to: string } {
  const pad = (n: number) => String(n).padStart(2, '0')
  const iso = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
  const first = new Date(month.getFullYear(), month.getMonth(), 1)
  const last = new Date(month.getFullYear(), month.getMonth() + 1, 0)
  return { from: iso(first), to: iso(last > today ? today : last) }
}

export const METHOD_LABELS: Record<string, string> = {
  UPI: 'UPI',
  CARD: 'Card',
  BANK_TRANSFER: 'Bank transfer',
  CASH: 'Cash (ATM)',
  AUTOPAY: 'Autopay & mandates',
  OTHER: 'Other',
}
export const methodLabel = (m?: string | null) => METHOD_LABELS[m ?? 'OTHER'] ?? m ?? 'Other'

/** "Swiggy" or "My card · XXXX1234". */
export function sourceLabel(s: Pick<SpendSource, 'name' | 'masked'>): string {
  return s.masked?.trim() ? `${s.name} · ${s.masked}` : (s.name ?? 'Account')
}

/** Share of [total] as a whole percent, 0 when there's no total. */
export const share = (part: number, total: number) => (total > 0 ? Math.round((part * 100) / total) : 0)

export interface Highlight {
  id: string
  icon: 'trend-down' | 'trend-up' | 'category' | 'source' | 'upi' | 'savings'
  text: string
  tone: 'success' | 'warning' | 'info'
}

/**
 * A few personal one-liners for the chosen month: spend against the user's own
 * 3-month average, the biggest category (and what inside it), the most used
 * account or card, how much went by UPI, and the savings rate.
 */
export function highlights(input: {
  month: string // yyyy-MM
  monthLabel: string
  current: boolean
  summary?: Summary
  monthly?: MonthlyFlow[]
  breakdown?: Breakdown
  formatMoney: (n: number) => string
}): Highlight[] {
  const out: Highlight[] = []
  const { summary, monthly, breakdown, formatMoney } = input
  const spent = Number(breakdown?.totalSpent ?? summary?.totalExpense ?? 0)

  if (monthly && spent > 0) {
    const before = monthly.filter((m) => (m.month ?? '') < input.month).slice(-3)
    const avg = before.length === 3 ? before.reduce((s, m) => s + Number(m.expense ?? 0), 0) / 3 : 0
    if (avg > 0) {
      const diff = Math.round(((spent - avg) * 100) / avg)
      const sofar = input.current ? ' so far' : ''
      if (diff <= -5) out.push({ id: 'vs-average', icon: 'trend-down', tone: 'success', text: `${formatMoney(spent)} spent${sofar} in ${input.monthLabel}, ${-diff}% less than your 3-month average` })
      else if (diff >= 5) out.push({ id: 'vs-average', icon: 'trend-up', tone: 'warning', text: `${formatMoney(spent)} spent${sofar} in ${input.monthLabel}, ${diff}% more than your 3-month average` })
      else out.push({ id: 'vs-average', icon: 'trend-down', tone: 'info', text: `${formatMoney(spent)} spent${sofar} in ${input.monthLabel}, in line with your 3-month average` })
    }
  }

  const top = breakdown?.categories?.[0]
  if (top && spent > 0) {
    const sub = top.subCategories?.[0]
    const inner = sub && sub.subCategory !== 'No subcategory' ? [sub.subCategory, sub.brands?.[0]?.brand].filter(Boolean).join(' · ') : ''
    out.push({
      id: 'top-category',
      icon: 'category',
      tone: 'info',
      text: `${top.category} is your biggest spend: ${formatMoney(Number(top.spent ?? 0))} (${share(Number(top.spent ?? 0), spent)}%)${inner ? `, mostly ${inner}` : ''}`,
    })
  }

  const used = breakdown?.sources?.filter((s) => Number(s.spent ?? 0) > 0) ?? []
  if (used.length > 1) {
    const s = used[0]!
    out.push({ id: 'top-source', icon: 'source', tone: 'info', text: `Most of it went through ${s.name}: ${formatMoney(Number(s.spent ?? 0))} across ${s.transactionCount ?? 0} payments` })
  }

  const upi = breakdown?.methods?.find((m) => m.method === 'UPI')
  if (upi && spent > 0 && share(Number(upi.spent ?? 0), spent) >= 10) {
    out.push({ id: 'upi', icon: 'upi', tone: 'info', text: `${share(Number(upi.spent ?? 0), spent)}% paid by UPI (${upi.transactionCount ?? 0} payments)` })
  }

  const income = Number(summary?.totalIncome ?? 0)
  if (income > 0) {
    const rate = Math.round(Number(summary?.savingsRatePercent ?? 0))
    out.push({
      id: 'savings',
      icon: 'savings',
      tone: rate >= 20 ? 'success' : rate >= 0 ? 'info' : 'warning',
      text: rate >= 0 ? `You kept ${rate}% of what came in` : `You spent ${-rate}% more than came in`,
    })
  }
  return out
}
