import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import BudgetsView from '@/features/budgets/BudgetsView.vue'
import {
  budgetRequest,
  budgetStatusColor,
  budgetStatusLabel,
  projectedLabel,
  remainingLabel,
  shiftMonth,
  sortByUsage,
  statusQuery,
  type BudgetStatus,
} from '@/features/budgets/budgets'
import { isoMonth } from '@/shared/utils/format'
import { mountWithApp } from '@/test/mount'
import { installFakeApi, settle, stubVisualViewport } from '@/test/fakeApi'

const Host = defineComponent({ render: () => h(VApp, () => h(BudgetsView)) })

const status = (s: Partial<BudgetStatus>): BudgetStatus => ({
  categoryId: 1,
  category: 'Food',
  month: '2026-12',
  monthlyLimit: 10000,
  spent: 4000,
  remaining: 6000,
  percentUsed: 40,
  projectedSpend: 8000,
  status: 'ON_TRACK',
  ...s,
})

describe('budget status helpers', () => {
  it('maps each state to a colour and label', () => {
    expect(budgetStatusColor('ON_TRACK')).toBe('success')
    expect(budgetStatusColor('WARNING')).toBe('warning')
    expect(budgetStatusColor('EXCEEDED')).toBe('error')
    expect(budgetStatusColor(undefined)).toBe('success')
    expect(budgetStatusLabel('ON_TRACK')).toBe('On track')
    expect(budgetStatusLabel('WARNING')).toBe('Warning')
    expect(budgetStatusLabel('EXCEEDED')).toBe('Exceeded')
    expect(budgetStatusLabel(undefined)).toBe('Unknown')
  })

  it('formats the month param as yyyy-MM, across year boundaries', () => {
    expect(statusQuery(new Date(2026, 0, 15))).toEqual({ month: '2026-01' })
    expect(statusQuery(shiftMonth(new Date(2026, 0, 31), -1))).toEqual({ month: '2025-12' })
    expect(statusQuery(shiftMonth(new Date(2025, 11, 1), 1))).toEqual({ month: '2026-01' })
  })

  it('builds the PUT body with a number limit and a whole threshold', () => {
    expect(budgetRequest(' 12500.5 ', 75)).toEqual({ monthlyLimit: 12500.5, alertThresholdPercent: 75 })
    expect(budgetRequest('8000', 82.4)).toEqual({ monthlyLimit: 8000, alertThresholdPercent: 82 })
    expect(() => budgetRequest('0', 80)).toThrow()
    expect(() => budgetRequest('abc', 80)).toThrow()
  })

  it('describes remaining and projected spend', () => {
    expect(remainingLabel(6000)).toBe('₹6,000 left')
    expect(remainingLabel(-1500)).toBe('₹1,500 over')
    expect(projectedLabel(status({ projectedSpend: 8000 }))).toBe('On pace for ₹8,000')
    expect(projectedLabel(status({ projectedSpend: 12000 }))).toBe('On pace for ₹12,000, over the cap')
    expect(projectedLabel(status({ projectedSpend: undefined }))).toBeNull()
  })

  it('sorts the most-used budget first', () => {
    const sorted = sortByUsage([status({ categoryId: 1, percentUsed: 10 }), status({ categoryId: 2, percentUsed: 90 })])
    expect(sorted.map((s) => s.categoryId)).toEqual([2, 1])
  })
})

describe('BudgetsView', () => {
  beforeAll(stubVisualViewport)
  afterEach(() => {
    document.body.innerHTML = ''
  })

  function routes() {
    return {
      'GET /api/budgets': [
        { categoryId: 1, category: 'Food', monthlyLimit: 10000, alertThresholdPercent: 80 },
        { categoryId: 2, category: 'Fuel', monthlyLimit: 3000, alertThresholdPercent: 90 },
        { categoryId: 3, category: 'Shopping', monthlyLimit: 5000, alertThresholdPercent: 80 },
      ],
      'GET /api/budgets/status': [
        status({ categoryId: 1, category: 'Food', percentUsed: 40, status: 'ON_TRACK' }),
        status({ categoryId: 2, category: 'Fuel', monthlyLimit: 3000, percentUsed: 85, spent: 2550, remaining: 450, projectedSpend: 3400, status: 'WARNING' }),
        status({ categoryId: 3, category: 'Shopping', monthlyLimit: 5000, percentUsed: 120, spent: 6000, remaining: -1000, projectedSpend: 9000, status: 'EXCEEDED' }),
      ],
      'GET /api/categories': [{ id: 1, name: 'Food' }, { id: 4, name: 'Travel' }],
      'PUT /api/budgets/2': (req: { body: unknown }) => ({ categoryId: 2, category: 'Fuel', ...(req.body as object) }),
    }
  }

  it('shows each status with its colour, label and projection, for the current month', async () => {
    const seen = installFakeApi(routes())
    const { wrapper } = await mountWithApp(Host)
    await settle()

    const statusReq = seen.find((r) => r.path === '/api/budgets/status')
    expect(statusReq?.search.get('month')).toBe(isoMonth(new Date()))

    const cards = wrapper.findAll('[data-test="budget-card"]')
    expect(cards).toHaveLength(3)
    // most-used first
    const chips = wrapper.findAll('[data-test="budget-status"]')
    expect(chips.map((c) => c.text())).toEqual(['Exceeded', 'Warning', 'On track'])
    expect(chips[0]!.classes()).toContain('text-error')
    expect(chips[1]!.classes()).toContain('text-warning')
    expect(chips[2]!.classes()).toContain('text-success')
    expect(cards[0]!.text()).toContain('₹1,000 over')
    expect(cards[0]!.find('[data-test="budget-projected"]').text()).toBe('On pace for ₹9,000, over the cap')
    expect(cards[2]!.text()).toContain('₹6,000 left')
    expect(cards[2]!.find('[data-test="budget-projected"]').text()).toBe('On pace for ₹8,000')
  })

  it('requests the previous month as yyyy-MM', async () => {
    const seen = installFakeApi(routes())
    const { wrapper } = await mountWithApp(Host)
    await settle()
    await wrapper.find('[data-test="prev-month"]').trigger('click')
    await settle()
    const months = seen.filter((r) => r.path === '/api/budgets/status').map((r) => r.search.get('month'))
    const now = new Date()
    expect(months).toEqual([isoMonth(now), isoMonth(new Date(now.getFullYear(), now.getMonth() - 1, 1))])
  })

  it('saves an edited budget with PUT {monthlyLimit, alertThresholdPercent}', async () => {
    const seen = installFakeApi(routes())
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()

    // Fuel (warning) is the second card; edit it
    await wrapper.findAll('[data-test="budget-card"]')[1]!.find('[data-test="edit-budget"]').trigger('click')
    await settle()
    const input = document.querySelector<HTMLInputElement>('[data-test="budget-limit"] input')!
    expect(input.value).toBe('3000')
    input.value = '4500'
    input.dispatchEvent(new Event('input'))
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="save-budget"]')!.click()
    await settle()

    const put = seen.find((r) => r.method === 'PUT')
    expect(put?.path).toBe('/api/budgets/2')
    expect(put?.body).toEqual({ monthlyLimit: 4500, alertThresholdPercent: 90 })
    wrapper.unmount()
  })
})
