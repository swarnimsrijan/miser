import { dateParam, filtersToQuery, hasFilters, parseFilters, toSearchQuery } from '@/features/transactions/filters'

describe('transaction filters', () => {
  it('parses the URL query and ignores malformed values', () => {
    expect(parseFilters({ q: ' swiggy ', type: 'DEBIT', categoryId: '4', from: '2025-03-01', to: '2025-03-31', page: '3' })).toEqual({
      q: 'swiggy',
      type: 'DEBIT',
      categoryId: 4,
      from: '2025-03-01',
      to: '2025-03-31',
      accountId: undefined,
      creditCardId: undefined,
      page: 3,
    })
    expect(parseFilters({ type: 'BOTH', categoryId: 'x', from: 'yesterday', page: '-1' })).toEqual({ page: 1, q: undefined, type: undefined, categoryId: undefined, from: undefined, to: undefined, accountId: undefined, creditCardId: undefined })
  })

  it('round-trips through the URL', () => {
    const f = { q: 'rent', type: 'CREDIT' as const, categoryId: 2, from: '2025-01-01', to: '2025-01-31', accountId: 9, page: 2 }
    expect(parseFilters(filtersToQuery(f) as Record<string, string>)).toEqual({ ...f, creditCardId: undefined })
    expect(filtersToQuery({ page: 1 })).toEqual({})
  })

  it('maps to API params with a 0-based page and yyyy-MM-dd dates', () => {
    expect(toSearchQuery({ q: 'rent', type: 'DEBIT', categoryId: 2, from: '2025-01-01', to: '2025-01-31', creditCardId: 7, page: 2 })).toEqual({
      page: 1,
      size: 50,
      q: 'rent',
      type: 'DEBIT',
      categoryId: 2,
      from: '2025-01-01',
      to: '2025-01-31',
      creditCardId: 7,
    })
    expect(toSearchQuery({ page: 1 })).toEqual({ page: 0, size: 50 })
  })

  it('formats picked dates as local yyyy-MM-dd', () => {
    expect(dateParam(new Date(2025, 0, 5))).toBe('2025-01-05')
    expect(dateParam(new Date(2025, 11, 31, 23, 59))).toBe('2025-12-31')
    expect(dateParam(null)).toBeUndefined()
    expect(hasFilters({ page: 4 })).toBe(false)
    expect(hasFilters({ page: 1, type: 'CREDIT' })).toBe(true)
  })
})
