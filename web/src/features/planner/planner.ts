/** Pure helpers for the Planner screen (scenario → request, chart series, goal ETA changes). */
import type { components } from '@/core/api/schema'
import { formatINR, formatMonth, isoMonth } from '@/shared/utils/format'

export type WhatIfRequest = components['schemas']['WhatIfRequest']
export type WhatIfResponse = components['schemas']['WhatIfResponse']
export type ProjectedMonth = components['schemas']['ProjectedMonth']
export type CategoryLine = components['schemas']['CategoryLine']
export type GoalEta = components['schemas']['GoalEta']

export const HORIZON_MONTHS = 12
export const INCOME_MIN = -50
export const INCOME_MAX = 50
export const CATEGORY_MIN = -100
export const CATEGORY_MAX = 50

export interface OneOffDraft {
  /** yyyy-MM */
  month: string
  /** Always positive; the sign comes from isExpense. */
  amount: number
  label: string
  isExpense: boolean
}

export interface ScenarioInputs {
  incomeChangePercent: number
  /** Raw text of the extra-income field. */
  extraMonthlyIncome: string
  /** categoryId (null = uncategorised) → % change. */
  categoryChanges: Map<number | null, number>
  oneOffs: OneOffDraft[]
}

export function emptyScenario(): ScenarioInputs {
  return { incomeChangePercent: 0, extraMonthlyIncome: '', categoryChanges: new Map(), oneOffs: [] }
}

function parseNumber(text: string): number {
  const n = Number(text.trim())
  return text.trim() && Number.isFinite(n) ? n : 0
}

export function hasChanges(s: ScenarioInputs): boolean {
  return (
    s.incomeChangePercent !== 0 ||
    parseNumber(s.extraMonthlyIncome) !== 0 ||
    [...s.categoryChanges.values()].some((v) => v !== 0) ||
    s.oneOffs.length > 0
  )
}

/**
 * POST /api/planner/what-if body (same mapping as the Flutter screen): whole
 * percents, only categories that changed, and one-offs signed by the backend's
 * convention (positive = extra expense, negative = extra income).
 */
export function whatIfRequest(s: ScenarioInputs, months = HORIZON_MONTHS): WhatIfRequest {
  return {
    months,
    incomeChangePercent: Math.round(s.incomeChangePercent),
    extraMonthlyIncome: parseNumber(s.extraMonthlyIncome),
    categoryChanges: [...s.categoryChanges.entries()]
      .filter(([, pct]) => Math.round(pct) !== 0)
      .map(([categoryId, pct]) => (categoryId === null ? { changePercent: Math.round(pct) } : { categoryId, changePercent: Math.round(pct) })),
    oneOffs: s.oneOffs.map((o) => ({
      month: o.month,
      amount: o.isExpense ? Math.abs(o.amount) : -Math.abs(o.amount),
      label: o.label,
    })),
  }
}

/** The next `count` months as yyyy-MM, starting with the month of `from`. */
export function upcomingMonths(count = HORIZON_MONTHS, from = new Date()): string[] {
  return Array.from({ length: count }, (_, i) => isoMonth(new Date(from.getFullYear(), from.getMonth() + i, 1)))
}

/** Biggest spenders first. */
export function sortCategories(lines: CategoryLine[] | undefined): CategoryLine[] {
  return [...(lines ?? [])].sort((a, b) => (b.baselineMonthly ?? 0) - (a.baselineMonthly ?? 0))
}

/** "₹8,000/mo" or "-30% → ₹5,600/mo". */
export function categoryChangeLabel(baselineMonthly: number | undefined, pct: number): string {
  const base = baselineMonthly ?? 0
  if (pct === 0) return `${formatINR(base, { whole: true })}/mo`
  const adjusted = base * (1 + pct / 100)
  return `${pct > 0 ? '+' : ''}${Math.round(pct)}% → ${formatINR(adjusted, { whole: true })}/mo`
}

/** "+₹2,500" / "-₹1,200". */
export function signedINR(value: number): string {
  const sign = value > 0 ? '+' : value < 0 ? '-' : ''
  return `${sign}${formatINR(Math.abs(value), { whole: true })}`
}

/** "Based on Sep 2026, Oct 2026, Nov 2026", or null when there's no history. */
export function basedOnLabel(basedOn: string[] | undefined): string | null {
  if (!basedOn?.length) return null
  return `Based on ${basedOn.map((m) => formatMonth(m)).join(', ')}`
}

export interface ChartSeries {
  labels: string[]
  datasets: Array<{ label: 'Baseline' | 'Scenario'; data: number[] }>
}

/** Cumulative savings per month: the baseline, plus the scenario once one has been run. */
export function savingsSeries(baseline: ProjectedMonth[] | undefined, scenario?: ProjectedMonth[] | null): ChartSeries {
  const base = baseline ?? []
  const datasets: ChartSeries['datasets'] = [{ label: 'Baseline', data: base.map((m) => m.cumulativeSavings ?? 0) }]
  if (scenario) datasets.push({ label: 'Scenario', data: scenario.map((m) => m.cumulativeSavings ?? 0) })
  return { labels: base.map((m) => formatMonth(m.month)), datasets }
}

function monthIndex(ym: string | undefined): number | null {
  const m = /^(\d{4})-(\d{2})/.exec(ym ?? '')
  return m ? Number(m[1]) * 12 + Number(m[2]) - 1 : null
}

export type EtaTone = 'success' | 'error' | undefined

/** How a goal's completion moves under the scenario ("3 mo sooner", "out of reach", ...). */
export function goalEtaChange(goal: GoalEta): { text: string; tone: EtaTone } | null {
  const base = monthIndex(goal.baselineCompletion)
  const scen = monthIndex(goal.scenarioCompletion)
  if (base !== null && scen !== null) {
    const diff = scen - base
    if (diff < 0) return { text: `${-diff} mo sooner`, tone: 'success' }
    if (diff > 0) return { text: `${diff} mo later`, tone: 'error' }
    return { text: 'no change', tone: undefined }
  }
  if (base !== null && scen === null) return { text: 'out of reach', tone: 'error' }
  if (base === null && scen !== null) return { text: 'now reachable', tone: 'success' }
  return null
}

export function completionLabel(ym: string | undefined): string {
  return ym ? formatMonth(ym) : 'not reachable'
}
