import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import RecurringView from '@/features/recurring/RecurringView.vue'
import { activeMonthlyTotal, activityLabel, frequencyLabel, sortByMonthly, type RecurringPayment } from '@/features/recurring/recurring'
import { mountWithApp } from '@/test/mount'
import { installFakeApi, settle } from '@/test/fakeApi'

const Host = defineComponent({ render: () => h(VApp, () => h(RecurringView)) })

const payments: RecurringPayment[] = [
  { name: 'Netflix', category: 'Entertainment', frequency: 'MONTHLY', typicalAmount: 649, monthlyEquivalent: 649, occurrences: 6, nextExpectedDate: '2027-01-05', active: true },
  { name: 'Car EMI', category: 'Loan EMI', frequency: 'MONTHLY', typicalAmount: 15000, monthlyEquivalent: 15000, occurrences: 12, nextExpectedDate: '2027-01-10', active: true },
  { name: 'Old gym', category: 'Health', frequency: 'QUARTERLY', typicalAmount: 4500, monthlyEquivalent: 1500, occurrences: 3, lastDate: '2026-05-01', active: false },
  { name: 'Insurance', category: 'Insurance', frequency: 'YEARLY', typicalAmount: 12000, monthlyEquivalent: 1000, occurrences: 2, nextExpectedDate: '2027-03-01' },
]

describe('recurring helpers', () => {
  it('totals the monthly equivalents of active payments only (missing active counts as active)', () => {
    expect(activeMonthlyTotal(payments)).toBe(649 + 15000 + 1000)
    expect(activeMonthlyTotal([])).toBe(0)
  })

  it('labels inactive payments as probably cancelled', () => {
    expect(activityLabel(payments[0]!)).toBe('Active')
    expect(activityLabel(payments[2]!)).toBe('Probably cancelled')
    expect(activityLabel(payments[3]!)).toBe('Active')
  })

  it('labels frequencies and sorts by monthly equivalent', () => {
    expect(['WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY', undefined].map((f) => frequencyLabel(f as RecurringPayment['frequency']))).toEqual([
      'Weekly',
      'Monthly',
      'Quarterly',
      'Yearly',
      'Recurring',
    ])
    expect(sortByMonthly(payments).map((p) => p.name)).toEqual(['Car EMI', 'Old gym', 'Insurance', 'Netflix'])
  })
})

describe('RecurringView', () => {
  it('shows the active total and marks inactive payments', async () => {
    const seen = installFakeApi({ 'GET /api/insights/recurring': payments })
    const { wrapper } = await mountWithApp(Host)
    await settle()

    expect(seen.map((r) => r.path)).toContain('/api/insights/recurring')
    expect(wrapper.find('[data-test="active-total"]').text()).toBe('₹16,649')
    expect(wrapper.find('[data-test="active-count"]').text()).toBe('3 active of 4 detected')

    const items = wrapper.findAll('[data-test="recurring-item"]')
    expect(items).toHaveLength(4)
    const gym = items.find((i) => i.text().includes('Old gym'))!
    expect(gym.find('[data-test="recurring-state"]').text()).toBe('Probably cancelled')
    expect(gym.classes()).toContain('opacity-60')
    expect(gym.text()).toContain('Quarterly')
    expect(gym.text()).toContain('₹1,500')
    const netflix = items.find((i) => i.text().includes('Netflix'))!
    expect(netflix.find('[data-test="recurring-state"]').text()).toBe('Active')
    expect(netflix.text()).toContain('Entertainment')
    expect(netflix.text()).toContain('₹649 each')
    expect(netflix.text()).toContain('next')
    expect(netflix.classes()).not.toContain('opacity-60')
  })

  it('shows an empty state when nothing is detected', async () => {
    installFakeApi({ 'GET /api/insights/recurring': [] })
    const { wrapper } = await mountWithApp(Host)
    await settle()
    expect(wrapper.text()).toContain('Nothing detected yet')
  })
})
