import { defineComponent, h } from 'vue'
import { flushPromises, type DOMWrapper } from '@vue/test-utils'
import { VApp } from 'vuetify/components'
import { createMiserClient, setApi, type TokenSource } from '@/core/api/client'
import { mountWithApp } from '@/test/mount'
import HomeView from '../HomeView.vue'
import { categorySlices, greeting, highlights, isNewUser, monthRange, topTips } from '../dashboard'

const tokens: TokenSource = { accessToken: async () => 't', handleUnauthorized: async () => {} }
type Routes = Record<string, unknown | { status: number; body: unknown }>

const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })

/** Fake backend: maps a path to a JSON body, or to {status, body} for errors. */
function fakeApi(routes: Routes) {
  const calls: string[] = []
  const fetchFn = (async (r: Request) => {
    const url = new URL(r.url)
    const path = url.pathname
    calls.push(path + url.search)
    const hit = routes[path]
    if (hit === undefined) return json({ status: 404, message: 'Not found' }, 404)
    if (hit && typeof hit === 'object' && 'status' in hit && 'body' in hit) return json(hit.body, hit.status as number)
    return json(hit)
  }) as typeof fetch
  setApi(createMiserClient(tokens, 'http://api', fetchFn))
  return calls
}

const fail = { status: 500, body: { status: 500, message: 'Database unavailable' } }

const full: Routes = {
  '/api/dashboard/summary': { from: '2026-12-01', to: '2026-12-16', totalIncome: 123456.5, totalExpense: 45000, net: 78456.5, savingsRatePercent: 63.6 },
  '/api/dashboard/networth': { bankBalances: 250000, creditCardOutstanding: 12000, networth: 238000 },
  '/api/dashboard/monthly': [{ month: '2026-11', income: 100000, expense: 40000, net: 60000 }],
  '/api/dashboard/breakdown': {
    from: '2026-12-01',
    to: '2026-12-16',
    totalSpent: 45000,
    sources: [
      { key: 'CARD-7', type: 'CARD', id: 7, name: 'slice', bank: 'slice', masked: 'XXXX1234', spent: 30000, received: 0, transactionCount: 20 },
      { key: 'ACCOUNT-1', type: 'ACCOUNT', id: 1, name: 'Salary', bank: 'HDFC', spent: 15000, received: 123456.5, transactionCount: 5 },
    ],
    methods: [
      { method: 'UPI', spent: 27000, transactionCount: 18 },
      { method: 'CARD', spent: 18000, transactionCount: 7 },
    ],
    upi: [{ sourceKey: 'ACCOUNT-1', sourceName: 'Salary', spent: 12000, transactionCount: 14, upiIds: [{ id: 1, handle: 'asha@okbank', app: 'Google Pay' }, { id: 2, handle: '98765@ybl', app: 'PhonePe' }] }],
    categories: [
      { categoryId: 1, category: 'Food', spent: 20000, transactionCount: 12, subCategories: [{ subCategoryId: 2, subCategory: 'Delivery', spent: 15000, transactionCount: 9, brands: [{ brand: 'Zomato', spent: 9000, transactionCount: 5 }] }] },
      { categoryId: 3, category: 'Travel', spent: 25000, transactionCount: 13, subCategories: [] },
    ].sort((a, b) => b.spent - a.spent),
  },
  '/api/dashboard/monthly-by-source': {
    sources: [{ key: 'CARD-7', type: 'CARD', id: 7, name: 'slice', spent: 0, received: 0, transactionCount: 0 }],
    months: [{ month: '2026-11', spent: 40000, sources: [{ key: 'CARD-7', spent: 40000 }] }],
  },
  '/api/insights/tips': [
    { type: 'SPIKE', severity: 'INFO', title: 'Info tip', message: 'Just so you know' },
    { type: 'BUDGET', severity: 'ALERT', title: 'Over budget', message: 'Food is over budget', amount: 1200 },
    { type: 'RISE', severity: 'WARNING', title: 'Rising spend', message: 'Shopping is up' },
  ],
}

const hasRetry = (el: DOMWrapper<Element>) => el.findAll('button').some((b) => b.text() === 'Retry')

const Host = defineComponent({ render: () => h(VApp, () => h(HomeView)) })
const stubs = { MonthlyChart: true, CategoryChart: true, MonthlyBySourceChart: true }

async function mountHome(routes: Routes) {
  fakeApi(routes)
  const { wrapper, router } = await mountWithApp(Host, { global: { stubs } })
  await flushPromises()
  return { wrapper, router }
}

describe('HomeView', () => {
  it('renders the summary and net worth with INR formatting', async () => {
    const { wrapper } = await mountHome(full)
    const summary = wrapper.find('[data-test="summary-card"]').text()
    expect(summary).toContain('₹1,23,456.50')
    expect(summary).toContain('₹45,000')
    expect(summary).toContain('+₹78,456.50')
    expect(summary).toContain('63.6%')
    const networth = wrapper.find('[data-test="networth-card"]').text()
    expect(networth).toContain('₹2,38,000')
    expect(networth).toContain('Bank balances ₹2,50,000')
    expect(networth).toContain('Card outstanding ₹12,000')
    expect(wrapper.find('[data-test="category-card"]').text()).toContain('Food')
    expect(wrapper.find('[data-test="welcome"]').exists()).toBe(false)
  })

  it('splits spend by account & card and payment method, and opens a category to its subcategories and brands', async () => {
    const { wrapper } = await mountHome(full)
    const sources = wrapper.find('[data-test="sources-card"]').text()
    expect(sources).toContain('slice · XXXX1234')
    expect(sources).toContain('₹30,000')
    expect(sources).toContain('67%')
    expect(sources).toContain('Salary')
    expect(wrapper.find('[data-test="source-CARD-7"]').attributes('href')).toContain('creditCardId=7')
    const upi = wrapper.find('[data-test="upi-card"]').text()
    expect(upi).toContain('Salary')
    expect(upi).toContain('asha@okbank · Google Pay')
    expect(upi).toContain('98765@ybl · PhonePe')
    expect(upi).toContain('₹12,000')
    const methods = wrapper.find('[data-test="methods-card"]').text()
    expect(methods).toContain('UPI')
    expect(methods).toContain('60%')
    await wrapper.find('[data-test="category-Food"]').trigger('click')
    await flushPromises()
    const tree = wrapper.find('[data-test="category-card"]').text()
    expect(tree).toContain('Delivery')
    expect(tree).toContain('Zomato · ₹9,000')
  })

  it('selects the month clicked in the chart and reloads everything for it', async () => {
    const calls = fakeApi(full)
    const { wrapper } = await mountWithApp(Host, { global: { stubs } })
    await flushPromises()
    wrapper.findComponent({ name: 'MonthlyBySourceChart' }).vm.$emit('select', '2026-11')
    await flushPromises()
    expect(wrapper.find('[data-test="month-label"]').text()).toBe('Nov 2026')
    expect(calls).toContain('/api/dashboard/breakdown?from=2026-11-01&to=2026-11-30')
    expect(calls).toContain('/api/dashboard/summary?from=2026-11-01&to=2026-11-30')
  })

  it('hides sections the user switched off, and remembers it', async () => {
    localStorage.removeItem('miser.home.hidden')
    const { wrapper } = await mountHome(full)
    await wrapper.find('[data-test="customize"]').trigger('click')
    await flushPromises()
    const toggle = document.querySelector('[data-test="toggle-methods"] input') as HTMLInputElement
    toggle.click()
    await flushPromises()
    expect(wrapper.find('[data-test="methods-card"]').exists()).toBe(false)
    expect(JSON.parse(localStorage.getItem('miser.home.hidden')!)).toEqual(['methods'])
    wrapper.unmount()
    const again = await mountHome(full)
    expect(again.wrapper.find('[data-test="methods-card"]').exists()).toBe(false)
    localStorage.removeItem('miser.home.hidden')
  })

  // Which cards each endpoint feeds.
  const feeds: Record<string, string[]> = {
    '/api/dashboard/summary': ['summary'],
    '/api/dashboard/networth': ['networth'],
    '/api/dashboard/monthly-by-source': ['monthly'],
    '/api/dashboard/breakdown': ['sources', 'methods', 'upi', 'category'],
    '/api/insights/tips': ['tips'],
  }
  it.each(Object.keys(feeds))('shows Retry only on the cards fed by %s when it fails, and retries', async (path) => {
    const routes = { ...full, [path]: fail }
    const { wrapper } = await mountHome(routes)
    for (const other of ['summary', 'networth', 'monthly', 'sources', 'methods', 'upi', 'category', 'tips']) {
      const el = wrapper.find(`[data-test="${other}-card"]`)
      expect(hasRetry(el), other).toBe(feeds[path]!.includes(other))
    }
    const card = feeds[path]![0]!
    const failed = wrapper.find(`[data-test="${card}-card"]`)
    expect(failed.text()).toContain('Database unavailable')

    routes[path] = full[path]
    const retry = failed.findAll('button').find((b) => b.text() === 'Retry')
    expect(retry).toBeDefined()
    await retry!.trigger('click')
    await flushPromises()
    expect(hasRetry(wrapper.find(`[data-test="${card}-card"]`))).toBe(false)
    expect(wrapper.find(`[data-test="${card}-card"]`).text()).not.toContain('Database unavailable')
  })

  it('colours and labels tips by severity, most severe first', async () => {
    const { wrapper } = await mountHome(full)
    const tips = wrapper.findAll('[data-test="tip"]')
    expect(tips.map((t) => t.attributes('data-severity'))).toEqual(['ALERT', 'WARNING', 'INFO'])
    expect(tips[0]!.find('.v-alert').classes().join(' ')).toContain('text-error')
    expect(tips[1]!.find('.v-alert').classes().join(' ')).toContain('text-warning')
    expect(tips[2]!.find('.v-alert').classes().join(' ')).toContain('text-info')
    expect(tips[0]!.text()).toContain('Alert')
    expect(tips[0]!.text()).toContain('Over budget')
    expect(tips[0]!.text()).toContain('₹1,200')
    expect(tips[1]!.text()).toContain('Warning')
    expect(tips[2]!.text()).toContain('Info')
  })

  it('points a new user to Accounts and Upload', async () => {
    const { wrapper } = await mountHome({
      '/api/dashboard/summary': { totalIncome: 0, totalExpense: 0, net: 0, savingsRatePercent: 0 },
      '/api/dashboard/networth': { bankBalances: 0, creditCardOutstanding: 0, networth: 0 },
      '/api/dashboard/monthly': [],
      '/api/dashboard/breakdown': { totalSpent: 0, sources: [], methods: [], categories: [] },
      '/api/dashboard/monthly-by-source': { sources: [], months: [] },
      '/api/insights/tips': [],
    })
    const welcome = wrapper.find('[data-test="welcome"]')
    expect(welcome.exists()).toBe(true)
    expect(welcome.find('[data-test="go-accounts"]').attributes('href')).toBe('/accounts')
    expect(welcome.find('[data-test="go-upload"]').attributes('href')).toBe('/upload')
    expect(wrapper.text()).toContain('No spending recorded this month yet.')
    expect(wrapper.text()).toContain('Nothing to flag right now.')
  })
})

describe('dashboard helpers', () => {
  it('greets by first name and time of day', () => {
    expect(greeting('Asha Rao', 9)).toBe('Good morning, Asha')
    expect(greeting('Asha', 15)).toBe('Good afternoon, Asha')
    expect(greeting('Asha', 21)).toBe('Good evening, Asha')
    expect(greeting('asha@example.test', 9)).toBe('Welcome back')
    expect(greeting('', 9)).toBe('Welcome back')
  })

  it('gives a month range capped at today', () => {
    expect(monthRange(new Date(2026, 10, 1), new Date(2026, 11, 21))).toEqual({ from: '2026-11-01', to: '2026-11-30' })
    expect(monthRange(new Date(2026, 11, 1), new Date(2026, 11, 21))).toEqual({ from: '2026-12-01', to: '2026-12-21' })
  })

  it('writes highlights against the user\'s own 3-month average', () => {
    const notes = highlights({
      month: '2026-12',
      monthLabel: 'Dec 2026',
      current: true,
      monthly: [
        { month: '2026-09', expense: 40000 },
        { month: '2026-10', expense: 50000 },
        { month: '2026-11', expense: 60000 },
        { month: '2026-12', expense: 45000 },
      ],
      breakdown: full['/api/dashboard/breakdown'] as never,
      summary: { totalIncome: 100000, savingsRatePercent: 55 },
      formatMoney: (n) => `₹${n}`,
    })
    const text = Object.fromEntries(notes.map((n) => [n.id, n.text]))
    expect(text['vs-average']).toBe('₹45000 spent so far in Dec 2026, 10% less than your 3-month average')
    expect(text['top-category']).toBe('Travel is your biggest spend: ₹25000 (56%)')
    expect(text['top-source']).toContain('slice')
    expect(text.upi).toBe('60% paid by UPI (18 payments)')
    expect(text.savings).toBe('You kept 55% of what came in')
  })

  it('keeps the top 7 categories and folds the rest into Other', () => {
    const items = Array.from({ length: 9 }, (_, i) => ({ category: `C${i}`, totalSpent: (i + 1) * 100 }))
    const slices = categorySlices([...items, { category: undefined, totalSpent: 0 }])
    expect(slices.map((s) => s.category)).toEqual(['C8', 'C7', 'C6', 'C5', 'C4', 'C3', 'C2', 'Other'])
    expect(slices.at(-1)!.totalSpent).toBe(300)
    expect(slices.reduce((s, c) => s + c.percent, 0)).toBeCloseTo(100)
  })

  it('sorts tips by severity and caps them', () => {
    const tips = Array.from({ length: 8 }, () => ({ severity: 'INFO' as const }))
    expect(topTips([...tips, { severity: 'ALERT' }])).toHaveLength(6)
    expect(topTips([...tips, { severity: 'ALERT' }])[0]!.severity).toBe('ALERT')
  })

  it('treats no activity in 12 months as a new user, but not before it has loaded', () => {
    expect(isNewUser(undefined)).toBe(false)
    expect(isNewUser([])).toBe(true)
    expect(isNewUser([{ month: '2026-11', income: 0, expense: 10 }])).toBe(false)
  })
})
