import { defineComponent, h } from 'vue'
import { flushPromises, type DOMWrapper } from '@vue/test-utils'
import { VApp } from 'vuetify/components'
import { createMiserClient, setApi, type TokenSource } from '@/api/client'
import { mountWithApp } from '@/__tests__/test-utils'
import HomeView from '../HomeView.vue'
import { categorySlices, isNewUser, topTips } from '../dashboard'

const tokens: TokenSource = { accessToken: async () => 't', handleUnauthorized: async () => {} }
type Routes = Record<string, unknown | { status: number; body: unknown }>

const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })

/** Fake backend: maps a path to a JSON body, or to {status, body} for errors. */
function fakeApi(routes: Routes) {
  const calls: string[] = []
  const fetchFn = (async (r: Request) => {
    const path = new URL(r.url).pathname
    calls.push(path)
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
  '/api/dashboard/category': [{ category: 'Food', totalSpent: 5000, transactionCount: 3 }],
  '/api/insights/tips': [
    { type: 'SPIKE', severity: 'INFO', title: 'Info tip', message: 'Just so you know' },
    { type: 'BUDGET', severity: 'ALERT', title: 'Over budget', message: 'Food is over budget', amount: 1200 },
    { type: 'RISE', severity: 'WARNING', title: 'Rising spend', message: 'Shopping is up' },
  ],
}

const hasRetry = (el: DOMWrapper<Element>) => el.findAll('button').some((b) => b.text() === 'Retry')

const Host = defineComponent({ render: () => h(VApp, () => h(HomeView)) })
const stubs = { MonthlyChart: true, CategoryChart: true }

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

  it.each(['summary', 'networth', 'monthly', 'category', 'tips'])('shows Retry on the %s card alone when it fails, and retries', async (card) => {
    const path = card === 'tips' ? '/api/insights/tips' : `/api/dashboard/${card}`
    const routes = { ...full, [path]: fail }
    const { wrapper } = await mountHome(routes)
    const cards = ['summary', 'networth', 'monthly', 'category', 'tips']
    for (const other of cards) {
      const el = wrapper.find(`[data-test="${other}-card"]`)
      expect(hasRetry(el), other).toBe(other === card)
    }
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
      '/api/dashboard/category': [],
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
