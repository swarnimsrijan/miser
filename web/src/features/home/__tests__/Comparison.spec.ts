import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import ComparisonCard from '@/features/home/components/ComparisonCard.vue'
import { biggestMovers, changeLabel, changeTone, pointLabel, spanLabel, spansLabel } from '@/features/home/compare'
import { mountWithApp } from '@/test/mount'
import { click, fakeApi, settle } from '@/test/fakeBackend'

vi.mock('vue-chartjs', () => ({ Bar: { name: 'Bar', props: ['data', 'options'], render: () => null } }))

// Made-up numbers: food up, commute down, shopping new.
const month = {
  period: 'MONTH',
  current: { from: '2026-12-01', to: '2026-12-21', spent: 1300, income: 50000, transactionCount: 9 },
  previous: { from: '2026-11-01', to: '2026-11-21', spent: 1000, income: 50000, transactionCount: 7 },
  spentChange: { amount: 300, percent: 30 },
  incomeChange: { amount: 0, percent: 0 },
  categories: [
    { categoryId: 1, category: 'Food', current: 900, previous: 500, change: { amount: 400, percent: 80 },
      subCategories: [{ subCategoryId: 2, subCategory: 'Delivery', current: 900, previous: 500, change: { amount: 400, percent: 80 } }] },
    { categoryId: 3, category: 'Commute', current: 100, previous: 500, change: { amount: -400, percent: -80 }, subCategories: [] },
    { categoryId: 4, category: 'Shopping', current: 300, previous: 0, change: { amount: 300, percent: null }, subCategories: [] },
  ],
  history: [{ from: '2026-11-01', to: '2026-11-30', spent: 1500 }, { from: '2026-12-01', to: '2026-12-21', spent: 1300 }],
}

const Host = defineComponent({ props: { date: { type: String, required: true } }, setup: (p) => () => h(VApp, () => h(ComparisonCard, { date: p.date })) })

afterEach(() => {
  document.body.innerHTML = ''
  localStorage.clear()
})

describe('compare helpers', () => {
  it('labels changes, with New when there was nothing before', () => {
    expect(changeLabel({ amount: 300, percent: 30 }, 1300)).toBe('+30%')
    expect(changeLabel({ amount: -400, percent: -80.4 }, 100)).toBe('−80%')
    expect(changeLabel({ amount: 300, percent: undefined }, 300)).toBe('New')
    expect(changeLabel({ amount: 0, percent: undefined }, 0)).toBe('No change')
  })

  it('more spending is the warning, more income the good news', () => {
    expect(changeTone({ amount: 300 })).toBe('error')
    expect(changeTone({ amount: -300 })).toBe('success')
    expect(changeTone({ amount: 300 }, 'income')).toBe('success')
    expect(changeTone({ amount: 0 })).toBe('medium-emphasis')
  })

  it('writes spans and trend labels compactly', () => {
    expect(spanLabel('2026-12-01', '2026-12-21')).toBe('1–21 Dec')
    expect(spanLabel('2026-11-30', '2026-12-06')).toBe('30 Nov – 6 Dec')
    expect(spanLabel('2025-12-29', '2026-01-04')).toBe('29 Dec 2025 – 4 Jan 2026')
    expect(spansLabel({ current: { from: '2026-01-01', to: '2026-12-21' }, previous: { from: '2025-01-01', to: '2025-12-21' } }))
      .toBe('1 Jan – 21 Dec 2026 vs 1 Jan – 21 Dec 2025')
    expect(spansLabel({ current: { from: '2026-12-01', to: '2026-12-21' }, previous: { from: '2026-11-01', to: '2026-11-21' } })).toBe('1–21 Dec vs 1–21 Nov')
    expect(pointLabel('MONTH', '2026-11-01')).toBe('Nov')
    expect(pointLabel('WEEK', '2026-12-14')).toBe('14 Dec')
    expect(pointLabel('YEAR', '2025-01-01')).toBe('2025')
  })

  it('ranks categories by how much they moved, either way', () => {
    expect(biggestMovers(month.categories as never).map((c) => c.category)).toEqual(['Food', 'Commute', 'Shopping'])
  })
})

describe('ComparisonCard', () => {
  it('shows month on month, per category, and switches period', async () => {
    const api = fakeApi({
      'GET /api/dashboard/compare': (req) => ({ body: { ...month, period: req.url.searchParams.get('period') } }),
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body, props: { date: '2026-12-21' } })
    await settle()
    expect(api.calls('GET', '/api/dashboard/compare')[0]!.url.search).toBe('?period=MONTH&date=2026-12-21')
    const text = () => document.querySelector('[data-test="compare-card"]')!.textContent!
    expect(text()).toContain('1–21 Dec vs 1–21 Nov')
    expect(text()).toContain('₹1,300')
    expect(document.querySelector('[data-test="compare-spent-change"]')!.textContent).toContain('+30%')
    expect(document.querySelector('[data-test="compare-cat-Food"]')!.textContent).toContain('+80%')
    expect(document.querySelector('[data-test="compare-cat-Shopping"]')!.textContent).toContain('New')

    // Subcategories open under their category.
    expect(document.querySelector('[data-test="compare-sub-Food-Delivery"]')).toBeNull()
    await click('compare-cat-Food')
    expect(document.querySelector('[data-test="compare-sub-Food-Delivery"]')!.textContent).toContain('₹900')

    await click('period-WEEK')
    await settle()
    expect(api.calls('GET', '/api/dashboard/compare').at(-1)!.url.searchParams.get('period')).toBe('WEEK')
    expect(localStorage.getItem('miser.home.compare')).toBe('WEEK')

    // Picking a past month on Home compares up to its end.
    await wrapper.setProps({ date: '2026-11-30' })
    await settle()
    expect(api.calls('GET', '/api/dashboard/compare').at(-1)!.url.searchParams.get('date')).toBe('2026-11-30')
    wrapper.unmount()
  })
})
