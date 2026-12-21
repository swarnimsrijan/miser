import type { LocationQuery, LocationQueryRaw } from 'vue-router'
import type { components, operations } from '@/core/api/schema'
import { isoDate, parseLocalDate } from '@/shared/utils/format'

export type Transaction = components['schemas']['TransactionResponse']
export type Category = components['schemas']['Category']
export type SubCategory = components['schemas']['SubCategory']
export type TxType = 'CREDIT' | 'DEBIT'
export type SearchQuery = NonNullable<operations['search']['parameters']['query']>

export const PAGE_SIZE = 50

/** The transaction filters, as kept in the URL query (dates as yyyy-MM-dd). */
export interface TxFilters {
  q?: string
  type?: TxType
  categoryId?: number
  from?: string
  to?: string
  accountId?: number
  creditCardId?: number
  /** 1-based page number shown in the UI and URL. */
  page: number
}

function one(value: LocationQuery[string] | undefined): string | undefined {
  const v = Array.isArray(value) ? value[0] : value
  return v == null || v === '' ? undefined : v
}
function id(value: LocationQuery[string] | undefined): number | undefined {
  const v = Number(one(value))
  return Number.isInteger(v) && v > 0 ? v : undefined
}
function day(value: LocationQuery[string] | undefined): string | undefined {
  const v = one(value)
  const d = v ? parseLocalDate(v) : null
  return d && !Number.isNaN(d.getTime()) ? isoDate(d) : undefined
}

/** URL query → filters; ignores anything malformed. */
export function parseFilters(query: LocationQuery): TxFilters {
  const type = one(query.type)
  const page = Number(one(query.page))
  return {
    q: one(query.q)?.trim() || undefined,
    type: type === 'CREDIT' || type === 'DEBIT' ? type : undefined,
    categoryId: id(query.categoryId),
    from: day(query.from),
    to: day(query.to),
    accountId: id(query.accountId),
    creditCardId: id(query.creditCardId),
    page: Number.isInteger(page) && page > 1 ? page : 1,
  }
}

/** Filters → URL query (only set values; page 1 is implied). */
export function filtersToQuery(f: TxFilters): LocationQueryRaw {
  const query: LocationQueryRaw = {}
  if (f.q) query.q = f.q
  if (f.type) query.type = f.type
  if (f.categoryId != null) query.categoryId = String(f.categoryId)
  if (f.from) query.from = f.from
  if (f.to) query.to = f.to
  if (f.accountId != null) query.accountId = String(f.accountId)
  if (f.creditCardId != null) query.creditCardId = String(f.creditCardId)
  if (f.page > 1) query.page = String(f.page)
  return query
}

/** Filters → GET /api/transactions query params (0-based page). */
export function toSearchQuery(f: TxFilters, size = PAGE_SIZE): SearchQuery {
  const query: SearchQuery = { page: f.page - 1, size }
  if (f.q) query.q = f.q
  if (f.type) query.type = f.type
  if (f.categoryId != null) query.categoryId = f.categoryId
  if (f.from) query.from = f.from
  if (f.to) query.to = f.to
  if (f.accountId != null) query.accountId = f.accountId
  if (f.creditCardId != null) query.creditCardId = f.creditCardId
  return query
}

/** True when anything narrows the list (so "no results" means "no match"). */
export function hasFilters(f: TxFilters): boolean {
  return !!(f.q || f.type || f.categoryId != null || f.from || f.to || f.accountId != null || f.creditCardId != null)
}

/** Date picker value → yyyy-MM-dd (or undefined when cleared). */
export function dateParam(value: Date | string | null | undefined): string | undefined {
  if (!value) return undefined
  const d = typeof value === 'string' ? parseLocalDate(value) : value
  return d && !Number.isNaN(d.getTime()) ? isoDate(d) : undefined
}

export function sortByName<T extends { name?: string }>(list: T[] | undefined): T[] {
  return [...(list ?? [])].sort((a, b) => (a.name ?? '').localeCompare(b.name ?? ''))
}
