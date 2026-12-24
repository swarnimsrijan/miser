import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import HealthCard from '@/features/home/components/HealthCard.vue'
import { byCategory, healthSpans, itemName, shares } from '@/features/home/health'
import { mountWithApp } from '@/test/mount'
import { byTest, click, fakeApi, settle } from '@/test/fakeBackend'

// Made-up numbers.
const spending = {
  from: '2026-11-01', to: '2026-11-20', previousFrom: '2026-10-01', previousTo: '2026-10-20',
  healthy: 3500, unhealthy: 300, neutral: 600, total: 4400, unhealthyShare: 6.8,
  healthyChange: { amount: 2000, percent: 133.3 },
  unhealthyChange: { amount: 200, percent: 200 },
  topUnhealthy: [{ categoryId: 1, category: 'Tea & smokes', subCategoryId: 2, subCategory: 'Paan', spent: 300, previous: 100, transactionCount: 3 }],
  topHealthy: [{ categoryId: 3, category: 'Sports & hobbies', subCategoryId: 4, subCategory: 'Gym', spent: 3500, previous: 0, transactionCount: 1 }],
}

const labels = [
  { categoryId: 1, category: 'Tea & smokes', subCategoryId: 2, subCategory: 'Paan', defaultLabel: 'UNHEALTHY', label: 'UNHEALTHY', custom: false },
  { categoryId: 1, category: 'Tea & smokes', subCategoryId: 5, subCategory: 'Tea', defaultLabel: 'NEUTRAL', label: 'NEUTRAL', custom: false },
  { categoryId: 3, category: 'Sports & hobbies', subCategoryId: 4, subCategory: 'Gym', defaultLabel: 'HEALTHY', label: 'NEUTRAL', custom: true },
]

const Host = defineComponent({ props: { date: { type: String, required: true } }, setup: (p) => () => h(VApp, () => h(HealthCard, { date: p.date })) })

afterEach(() => {
  document.body.innerHTML = ''
  localStorage.clear()
})

describe('health helpers', () => {
  it('writes the spans and splits the bar', () => {
    expect(healthSpans(spending)).toBe('1–20 Nov vs 1–20 Oct')
    const s = shares(spending)
    expect(s.HEALTHY + s.NEUTRAL + s.UNHEALTHY).toBeCloseTo(100)
    expect(s.UNHEALTHY).toBeCloseTo(6.82, 1)
    expect(shares({ healthy: 0, neutral: 0, unhealthy: 0, total: 0 })).toEqual({ HEALTHY: 0, NEUTRAL: 0, UNHEALTHY: 0 })
  })

  it('names items and groups labels by category', () => {
    expect(itemName(spending.topUnhealthy[0]!)).toBe('Paan')
    expect(itemName({ category: 'Medical' })).toBe('Medical')
    expect(byCategory(labels as never).map((g) => [g.category, g.items.length])).toEqual([['Tea & smokes', 2], ['Sports & hobbies', 1]])
  })
})

describe('HealthCard', () => {
  it('shows healthy vs unhealthy and edits labels', async () => {
    const api = fakeApi({
      'GET /api/insights/health': { body: spending },
      'GET /api/health-labels': { body: labels },
      'PUT /api/health-labels/5': (req) => ({ body: { ...labels[1], label: (req.json as { label: string }).label, custom: true } }),
      'DELETE /api/health-labels/4': { body: { ...labels[2], label: 'HEALTHY', custom: false } },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body, props: { date: '2026-11-20' } })
    await settle()
    expect(api.calls('GET', '/api/insights/health')[0]!.url.search).toBe('?date=2026-11-20')
    expect(byTest('health-spans')!.textContent).toBe('1–20 Nov vs 1–20 Oct')
    expect(byTest('health-unhealthy')!.textContent).toContain('₹300')
    expect(byTest('health-healthy')!.textContent).toContain('₹3,500')
    expect(byTest('health-unhealthy-change')!.textContent).toContain('+200%')
    expect(byTest('health-share')!.textContent).toContain('7% of what you spent')
    expect(byTest('health-unhealthy-Paan')!.textContent).toContain('₹100 before')
    expect(byTest('health-healthy-Gym')!.textContent).toContain('new')

    await click('health-labels')
    await settle()
    expect(byTest('health-labels-dialog')).not.toBeNull()
    expect(byTest('reset-Tea & smokes-Tea')).toBeNull()
    expect(byTest('reset-Sports & hobbies-Gym')).not.toBeNull()

    await click('set-Tea & smokes-Tea-UNHEALTHY')
    expect(api.calls('PUT', '/api/health-labels/5')[0]!.json).toEqual({ label: 'UNHEALTHY' })
    expect(byTest('reset-Tea & smokes-Tea')).not.toBeNull()

    await click('reset-Sports & hobbies-Gym')
    expect(api.calls('DELETE', '/api/health-labels/4')).toHaveLength(1)
    expect(byTest('reset-Sports & hobbies-Gym')).toBeNull()
    // Each save refreshes the card.
    expect(api.calls('GET', '/api/insights/health')).toHaveLength(3)

    await wrapper.setProps({ date: '2026-12-24' })
    await settle()
    expect(api.calls('GET', '/api/insights/health').at(-1)!.url.searchParams.get('date')).toBe('2026-12-24')
    wrapper.unmount()
  })

  it('says so when nothing was spent', async () => {
    fakeApi({
      'GET /api/insights/health': { body: { ...spending, healthy: 0, unhealthy: 0, neutral: 0, total: 0, unhealthyShare: null,
        healthyChange: { amount: 0 }, unhealthyChange: { amount: 0 }, topUnhealthy: [], topHealthy: [] } },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body, props: { date: '2026-11-20' } })
    await settle()
    expect(byTest('health-card')!.textContent).toContain('Nothing spent this month or the one before.')
    expect(byTest('health-unhealthy')).toBeNull()
    wrapper.unmount()
  })
})
