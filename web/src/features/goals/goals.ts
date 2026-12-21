/**
 * Pure helpers for the Goals screen; a port of the Flutter app's goal_requests.dart
 * plus the card's state logic.
 */
import type { components } from '@/core/api/schema'
import { isoDate, parseLocalDate } from '@/shared/utils/format'

export type Goal = components['schemas']['GoalResponse']
export type GoalStatus = NonNullable<Goal['status']>
export type CreateGoalRequest = components['schemas']['CreateGoalRequest']
export type UpdateGoalRequest = components['schemas']['UpdateGoalRequest']
export type ContributionRequest = components['schemas']['ContributionRequest']

export const GOAL_STATUSES: GoalStatus[] = ['ACTIVE', 'ACHIEVED', 'PAUSED']
export const DEFAULT_PRIORITY = 3

/**
 * A calendar date as yyyy-MM-dd (what the API's LocalDate expects), or null.
 * Accepts a Date (local calendar day) or a string starting with yyyy-MM-dd.
 */
export function toIsoDate(value: Date | string | null | undefined): string | null {
  if (value === null || value === undefined || value === '') return null
  if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : isoDate(value)
  const parsed = parseLocalDate(value)
  return parsed ? isoDate(parsed) : null
}

/** Parses a money field; null when blank or not a number. */
export function parseNumber(text: string | null | undefined): number | null {
  const t = (text ?? '').trim()
  if (!t) return null
  const n = Number(t)
  return Number.isFinite(n) ? n : null
}

/** Validation for amount fields; true or an error message (Vuetify rule shape). */
export function amountRule(text: string, { required = true } = {}): true | string {
  const t = (text ?? '').trim()
  if (!t) return required ? 'Required' : true
  const n = parseNumber(t)
  if (n === null) return 'Not a number'
  if (required && n <= 0) return 'Must be above zero'
  if (n < 0) return 'Cannot be negative'
  return true
}

export interface GoalForm {
  name: string
  targetAmount: string
  /** Only used when creating. */
  savedAmount: string
  targetDate: Date | string | null
  priority: number
  status: GoalStatus
}

/** POST /api/goals body. */
export function goalCreateRequest(form: GoalForm): CreateGoalRequest {
  const body: CreateGoalRequest = {
    name: form.name.trim(),
    targetAmount: parseNumber(form.targetAmount) ?? undefined,
    priority: form.priority,
  }
  const date = toIsoDate(form.targetDate)
  if (date) body.targetDate = date
  const saved = parseNumber(form.savedAmount)
  if (saved !== null) body.savedAmount = saved
  return body
}

/**
 * PATCH /api/goals/{id} body. The API keeps the current target date when
 * `targetDate` is omitted or null, so removing a date has to be sent
 * explicitly as `clearTargetDate: true` (and then without `targetDate`).
 */
export function goalUpdateRequest(args: {
  name: string
  targetAmount: number
  originalTargetDate: Date | string | null | undefined
  targetDate: Date | string | null | undefined
  priority: number
  status: GoalStatus
}): UpdateGoalRequest {
  const original = toIsoDate(args.originalTargetDate)
  const next = toIsoDate(args.targetDate)
  const cleared = original !== null && next === null
  const body: UpdateGoalRequest = {
    name: args.name,
    targetAmount: args.targetAmount,
    clearTargetDate: cleared,
    priority: args.priority,
    status: args.status,
  }
  if (next !== null) body.targetDate = next
  return body
}

/** POST /api/goals/{id}/contributions body; withdrawals are sent as negative amounts. */
export function contributionRequest(amount: number, withdraw: boolean, note: string): ContributionRequest {
  const magnitude = Math.abs(amount)
  const body: ContributionRequest = { amount: withdraw ? -magnitude : magnitude }
  const trimmed = note.trim()
  if (trimmed) body.note = trimmed
  return body
}

/** Validation for the contribution amount; a withdrawal can't exceed what's saved. */
export function contributionRule(text: string, withdraw: boolean, saved: number | undefined): true | string {
  const n = parseNumber(text)
  if (n === null || n <= 0) return 'Enter an amount above zero'
  if (withdraw && n > (saved ?? 0)) return 'You can only withdraw what has been saved'
  return true
}

export type StateColor = 'success' | 'warning' | 'grey'

/** The chip on a goal card: Achieved, Paused, On track, Behind, or No target date. */
export function goalState(goal: Goal): { label: string; color: StateColor } {
  if (goal.status === 'ACHIEVED') return { label: 'Achieved', color: 'success' }
  if (goal.status === 'PAUSED') return { label: 'Paused', color: 'grey' }
  if (goal.onTrack === true) return { label: 'On track', color: 'success' }
  if (goal.onTrack === false) return { label: 'Behind', color: 'warning' }
  return { label: 'No target date', color: 'grey' }
}

export function statusLabel(status: GoalStatus | undefined): string {
  switch (status) {
    case 'ACHIEVED':
      return 'Achieved'
    case 'PAUSED':
      return 'Paused'
    case 'ACTIVE':
      return 'Active'
    default:
      return 'Unknown'
  }
}

/** Highest priority (1) first, like the Flutter screen. */
export function sortByPriority(goals: Goal[]): Goal[] {
  return [...goals].sort((a, b) => (a.priority ?? DEFAULT_PRIORITY) - (b.priority ?? DEFAULT_PRIORITY))
}
