import type { components } from '@/core/api/schema'
import { spanLabel } from './compare'

export type HealthSpending = components['schemas']['HealthSpending']
export type HealthItem = components['schemas']['HealthItem']
export type HealthLabelResponse = components['schemas']['HealthLabelResponse']
export type HealthLabel = NonNullable<HealthLabelResponse['label']>

export const LABELS: { value: HealthLabel; label: string; color: string }[] = [
  { value: 'HEALTHY', label: 'Healthy', color: 'success' },
  { value: 'NEUTRAL', label: 'Neutral', color: 'medium-emphasis' },
  { value: 'UNHEALTHY', label: 'Unhealthy', color: 'error' },
]

/** "1–20 Nov vs 1–20 Oct", with years when the spans fall in different years. */
export function healthSpans(h: Pick<HealthSpending, 'from' | 'to' | 'previousFrom' | 'previousTo'>): string {
  const years = h.from?.slice(0, 4) !== h.previousFrom?.slice(0, 4)
  return `${spanLabel(h.from, h.to, years)} vs ${spanLabel(h.previousFrom, h.previousTo, years)}`
}

/** Width of each part of the healthy / neutral / unhealthy bar, in percent of the total (0 when nothing was spent). */
export function shares(h: Pick<HealthSpending, 'healthy' | 'neutral' | 'unhealthy' | 'total'>): Record<HealthLabel, number> {
  const total = Number(h.total ?? 0)
  const pct = (n?: number) => (total > 0 ? (Number(n ?? 0) / total) * 100 : 0)
  return { HEALTHY: pct(h.healthy), NEUTRAL: pct(h.neutral), UNHEALTHY: pct(h.unhealthy) }
}

/** "Paan" or, for spending filed without a sub-category, the category: "Medical". */
export const itemName = (i: HealthItem) => i.subCategory ?? i.category ?? 'Uncategorized'

/** Labels grouped by category, categories and sub-categories in name order (the API already sorts them). */
export function byCategory(labels: HealthLabelResponse[]): { category: string; items: HealthLabelResponse[] }[] {
  const groups = new Map<string, HealthLabelResponse[]>()
  for (const l of labels) {
    const key = l.category ?? ''
    groups.set(key, [...(groups.get(key) ?? []), l])
  }
  return [...groups].map(([category, items]) => ({ category, items }))
}
