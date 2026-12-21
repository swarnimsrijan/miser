import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import ExploreView from '@/features/explore/ExploreView.vue'
import { PRESETS, dayCount, parseRange, presetOf } from '@/features/explore/ranges'
import { mountWithApp } from '@/test/mount'
import { click, fakeApi, settle } from '@/test/fakeBackend'

vi.mock('vue-chartjs', () => ({ Bar: { name: 'Bar', props: ['data', 'options'], render: () => null }, Doughnut: { name: 'Doughnut', render: () => null } }))

const Host = defineComponent({ render: () => h(VApp, () => h(ExploreView)) })
const range = (id: string, today: Date) => PRESETS.find((p) => p.id === id)!.range(today)

afterEach(() => {
  document.body.innerHTML = ''
})

describe('ranges', () => {
  const dec21 = new Date(2026, 11, 21)
  it('builds the quick ranges, with the April–March financial year', () => {
    expect(range('7d', dec21)).toEqual({ from: '2026-12-15', to: '2026-12-21' })
    expect(range('3m', dec21)).toEqual({ from: '2026-10-01', to: '2026-12-21' })
    expect(range('fy', dec21)).toEqual({ from: '2026-04-01', to: '2026-12-21' })
    expect(range('last-fy', dec21)).toEqual({ from: '2025-04-01', to: '2026-03-31' })
    // In February the financial year began the April before.
    expect(range('fy', new Date(2027, 1, 10))).toEqual({ from: '2026-04-01', to: '2027-02-10' })
    expect(range('last-year', dec21)).toEqual({ from: '2025-01-01', to: '2025-12-31' })
  })

  it('accepts only real, ordered dates from the URL', () => {
    expect(parseRange('2026-01-01', '2026-01-31')).toEqual({ from: '2026-01-01', to: '2026-01-31' })
    expect(parseRange('2026-02-01', '2026-01-31')).toBeNull()
    expect(parseRange('yesterday', '2026-01-31')).toBeNull()
    expect(parseRange(undefined, '2026-01-31')).toBeNull()
  })

  it('recognises a preset and counts days', () => {
    expect(presetOf({ from: '2026-12-15', to: '2026-12-21' }, dec21)).toBe('7d')
    expect(presetOf({ from: '2026-12-14', to: '2026-12-21' }, dec21)).toBeNull()
    expect(dayCount({ from: '2026-12-01', to: '2026-12-31' })).toBe(31)
  })
})

describe('ExploreView', () => {
  it('loads everything for the range in the URL, and a preset changes it', async () => {
    const api = fakeApi({
      'GET /api/dashboard/summary': { body: { totalIncome: 90000, totalExpense: 31000, net: 59000 } },
      'GET /api/dashboard/breakdown': { body: {
        totalSpent: 31000,
        sources: [{ key: 'ACCOUNT-1', type: 'ACCOUNT', kind: 'BANK', id: 1, name: 'Main', spent: 31000, received: 90000, transactionCount: 12 }],
        methods: [{ method: 'UPI', spent: 31000, transactionCount: 12 }],
        upi: [],
        categories: [{ categoryId: 1, category: 'Food', spent: 31000, transactionCount: 12, subCategories: [] }],
      } },
      'GET /api/dashboard/timeline': { body: { granularity: 'WEEK', buckets: [{ from: '2026-10-01', to: '2026-10-04', spent: 1000, income: 0 }] } },
    })
    const { wrapper, router } = await mountWithApp(Host, { attachTo: document.body }, '/explore?from=2026-10-01&to=2026-12-31')
    await settle()
    for (const path of ['/api/dashboard/summary', '/api/dashboard/breakdown', '/api/dashboard/timeline']) {
      expect(api.calls('GET', path)[0]!.url.search).toBe('?from=2026-10-01&to=2026-12-31')
    }
    const totals = document.querySelector('[data-test="range-totals"]')!.textContent!
    expect(totals).toContain('₹31,000')
    expect(totals).toContain('92 days')
    expect(totals).toContain('12')
    expect(document.querySelector('[data-test="timeline-card"]')!.textContent).toContain('Spent per week')
    expect(document.querySelector('[data-test="range-transactions"]')!.getAttribute('href')).toBe('/transactions?from=2026-10-01&to=2026-12-31')

    await click('preset-7d')
    await settle()
    expect(router.currentRoute.value.query.from).toBe(range('7d', new Date()).from)
    expect(api.calls('GET', '/api/dashboard/timeline')).toHaveLength(2)
    wrapper.unmount()
  })

  it('falls back to the last 30 days for a missing or broken range', async () => {
    const api = fakeApi({ 'GET /api/dashboard/summary': { body: {} }, 'GET /api/dashboard/breakdown': { body: {} }, 'GET /api/dashboard/timeline': { body: { buckets: [] } } })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body }, '/explore?from=2026-12-31&to=2026-01-01')
    await settle()
    const r = range('30d', new Date())
    expect(api.calls('GET', '/api/dashboard/summary')[0]!.url.search).toBe(`?from=${r.from}&to=${r.to}`)
    wrapper.unmount()
  })
})
