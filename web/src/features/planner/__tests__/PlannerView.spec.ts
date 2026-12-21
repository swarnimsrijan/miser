import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import PlannerView from '@/features/planner/PlannerView.vue'
import SavingsChart from '@/features/planner/components/SavingsChart.vue'
import {
  basedOnLabel,
  categoryChangeLabel,
  emptyScenario,
  goalEtaChange,
  hasChanges,
  savingsSeries,
  signedINR,
  upcomingMonths,
  whatIfRequest,
  type ChartSeries,
  type ProjectedMonth,
  type WhatIfResponse,
} from '@/features/planner/planner'
import { formatMonth } from '@/shared/utils/format'
import { mountWithApp } from '@/test/mount'
import { installFakeApi, settle, stubVisualViewport } from '@/test/fakeApi'

// jsdom has no canvas; replace the chart.js-backed component with a prop-recording stub.
vi.mock('vue-chartjs', async () => {
  const { defineComponent: define, h: render } = await import('vue')
  return { Line: define({ name: 'LineStub', props: { data: Object, options: Object }, setup: () => () => render('canvas') }) }
})

const Host = defineComponent({ render: () => h(VApp, () => h(PlannerView)) })

const months = (cumulative: number[]): ProjectedMonth[] =>
  cumulative.map((c, i) => ({ month: `2027-0${i + 1}`, income: 100000, expense: 70000, savings: 30000, cumulativeSavings: c }))

const forecast: WhatIfResponse = {
  basedOn: ['2026-09', '2026-10', '2026-11'],
  baseline: { monthlyIncome: 100000, monthlyExpense: 70000, monthlySavings: 30000, totalSavings: 90000, months: months([30000, 60000, 90000]) },
  scenario: { monthlyIncome: 100000, monthlyExpense: 70000, monthlySavings: 30000, totalSavings: 90000, months: months([30000, 60000, 90000]) },
  monthlySavingsDelta: 0,
  categories: [
    { categoryId: 5, category: 'Food', baselineMonthly: 20000, scenarioMonthly: 20000 },
    { category: 'Uncategorized', baselineMonthly: 5000, scenarioMonthly: 5000 },
  ],
  goals: [{ goalId: 1, name: 'Car', baselineCompletion: '2027-08', scenarioCompletion: '2027-08' }],
}

const whatIf: WhatIfResponse = {
  ...forecast,
  scenario: { monthlyIncome: 110000, monthlyExpense: 64000, monthlySavings: 46000, totalSavings: 138000, months: months([46000, 92000, 138000]) },
  monthlySavingsDelta: 16000,
  goals: [{ goalId: 1, name: 'Car', baselineCompletion: '2027-08', scenarioCompletion: '2027-05' }],
}

describe('planner helpers', () => {
  it('maps scenario inputs to the what-if body exactly', () => {
    const s = emptyScenario()
    s.incomeChangePercent = 10
    s.extraMonthlyIncome = ' 5000 '
    s.categoryChanges.set(5, -30)
    s.categoryChanges.set(6, 0) // unchanged: not sent
    s.categoryChanges.set(null, 20) // uncategorised: no categoryId
    s.oneOffs.push({ month: '2027-03', amount: 40000, label: 'Goa trip', isExpense: true })
    s.oneOffs.push({ month: '2027-04', amount: 25000, label: 'Bonus', isExpense: false })
    expect(whatIfRequest(s)).toEqual({
      months: 12,
      incomeChangePercent: 10,
      extraMonthlyIncome: 5000,
      categoryChanges: [{ categoryId: 5, changePercent: -30 }, { changePercent: 20 }],
      oneOffs: [
        { month: '2027-03', amount: 40000, label: 'Goa trip' },
        { month: '2027-04', amount: -25000, label: 'Bonus' },
      ],
    })
  })

  it('an untouched scenario sends zeros and empty lists', () => {
    const s = emptyScenario()
    expect(hasChanges(s)).toBe(false)
    expect(whatIfRequest(s)).toEqual({ months: 12, incomeChangePercent: 0, extraMonthlyIncome: 0, categoryChanges: [], oneOffs: [] })
    s.extraMonthlyIncome = 'abc'
    expect(whatIfRequest(s).extraMonthlyIncome).toBe(0)
    s.categoryChanges.set(1, -100)
    expect(hasChanges(s)).toBe(true)
  })

  it('builds baseline and scenario chart series', () => {
    const base = months([1, 2])
    expect(savingsSeries(base, null)).toEqual({ labels: [formatMonth('2027-01'), formatMonth('2027-02')], datasets: [{ label: 'Baseline', data: [1, 2] }] })
    expect(savingsSeries(base, months([3, 4])).datasets).toEqual([
      { label: 'Baseline', data: [1, 2] },
      { label: 'Scenario', data: [3, 4] },
    ])
  })

  it('describes goal ETA changes', () => {
    expect(goalEtaChange({ baselineCompletion: '2027-08', scenarioCompletion: '2027-05' })).toEqual({ text: '3 mo sooner', tone: 'success' })
    expect(goalEtaChange({ baselineCompletion: '2027-11', scenarioCompletion: '2028-01' })).toEqual({ text: '2 mo later', tone: 'error' })
    expect(goalEtaChange({ baselineCompletion: '2027-08', scenarioCompletion: '2027-08' })?.text).toBe('no change')
    expect(goalEtaChange({ baselineCompletion: '2027-08' })?.text).toBe('out of reach')
    expect(goalEtaChange({ scenarioCompletion: '2027-08' })?.text).toBe('now reachable')
    expect(goalEtaChange({})).toBeNull()
  })

  it('formats labels', () => {
    expect(signedINR(16000)).toBe('+₹16,000')
    expect(signedINR(-1200)).toBe('-₹1,200')
    expect(categoryChangeLabel(8000, 0)).toBe('₹8,000/mo')
    expect(categoryChangeLabel(8000, -30)).toBe('-30% → ₹5,600/mo')
    expect(basedOnLabel(['2026-10', '2026-11'])).toBe(`Based on ${formatMonth('2026-10')}, ${formatMonth('2026-11')}`)
    expect(basedOnLabel([])).toBeNull()
    expect(upcomingMonths(3, new Date(2026, 10, 20))).toEqual(['2026-11', '2026-12', '2027-01'])
  })
})

describe('PlannerView', () => {
  beforeAll(stubVisualViewport)
  afterEach(() => {
    document.body.innerHTML = ''
  })

  it('loads the 12-month forecast, runs a scenario, and shows chart series, delta and goal ETAs', async () => {
    const seen = installFakeApi({ 'GET /api/planner/forecast': forecast, 'POST /api/planner/what-if': whatIf })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body, global: { stubs: { SavingsChart: true } } })
    await settle()

    expect(seen[0]?.path).toBe('/api/planner/forecast')
    expect(seen[0]?.search.get('months')).toBe('12')
    expect(wrapper.find('[data-test="based-on"]').text()).toBe(basedOnLabel(forecast.basedOn))
    expect(wrapper.findAll('[data-test="category-row"]')).toHaveLength(2)

    // Baseline only before running
    let series = wrapper.findComponent(SavingsChart).props('series') as ChartSeries
    expect(series.datasets.map((d) => d.label)).toEqual(['Baseline'])
    expect(wrapper.find('[data-test="savings-delta"]').exists()).toBe(false)

    const extra = document.querySelector<HTMLInputElement>('[data-test="extra-income"] input')!
    extra.value = '5000'
    extra.dispatchEvent(new Event('input'))
    await settle()
    await wrapper.find('[data-test="run-scenario"]').trigger('click')
    await settle()

    const post = seen.find((r) => r.method === 'POST')
    expect(post?.path).toBe('/api/planner/what-if')
    expect(post?.body).toEqual({ months: 12, incomeChangePercent: 0, extraMonthlyIncome: 5000, categoryChanges: [], oneOffs: [] })

    series = wrapper.findComponent(SavingsChart).props('series') as ChartSeries
    expect(series.datasets).toEqual([
      { label: 'Baseline', data: [30000, 60000, 90000] },
      { label: 'Scenario', data: [46000, 92000, 138000] },
    ])
    expect(wrapper.find('[data-test="savings-delta"]').text()).toBe('Monthly savings change: +₹16,000')
    expect(wrapper.find('[data-test="goal-eta"]').text()).toContain('Scenario:')
    expect(wrapper.find('[data-test="goal-eta-change"]').text()).toBe('3 mo sooner')
    wrapper.unmount()
  })

  it('adds a one-off income event and sends it as a negative amount', async () => {
    const seen = installFakeApi({ 'GET /api/planner/forecast': forecast, 'POST /api/planner/what-if': whatIf })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body, global: { stubs: { SavingsChart: true } } })
    await settle()

    await wrapper.find('[data-test="add-one-off"]').trigger('click')
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="one-off-income"]')!.click()
    for (const [sel, value] of [
      ['one-off-amount', '25000'],
      ['one-off-label', 'Bonus'],
    ]) {
      const input = document.querySelector<HTMLInputElement>(`[data-test="${sel}"] input`)!
      input.value = value!
      input.dispatchEvent(new Event('input'))
    }
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="save-one-off"]')!.click()
    await settle()
    expect(wrapper.findAll('[data-test="one-off"]')).toHaveLength(1)

    await wrapper.find('[data-test="run-scenario"]').trigger('click')
    await settle()
    const post = seen.find((r) => r.method === 'POST')
    expect((post?.body as { oneOffs: unknown[] }).oneOffs).toEqual([{ month: upcomingMonths(1)[0], amount: -25000, label: 'Bonus' }])
    wrapper.unmount()
  })
})

describe('SavingsChart', () => {
  it('passes both series to the line chart, with the baseline dashed once a scenario exists', async () => {
    const { Line } = await import('vue-chartjs')
    const series: ChartSeries = { labels: ['Jan', 'Feb'], datasets: [{ label: 'Baseline', data: [1, 2] }, { label: 'Scenario', data: [3, 4] }] }
    const { wrapper } = await mountWithApp(SavingsChart, { props: { series } })
    const data = wrapper.findComponent(Line).props('data') as { labels: string[]; datasets: Array<{ label: string; data: number[]; borderDash: number[] }> }
    expect(data.labels).toEqual(['Jan', 'Feb'])
    expect(data.datasets.map((d) => [d.label, d.data])).toEqual([
      ['Baseline', [1, 2]],
      ['Scenario', [3, 4]],
    ])
    expect(data.datasets[0]!.borderDash).toEqual([6, 4])
    expect(data.datasets[1]!.borderDash).toEqual([])
  })
})
