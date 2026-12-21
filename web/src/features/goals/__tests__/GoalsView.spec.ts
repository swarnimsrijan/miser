import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import GoalsView from '@/features/goals/GoalsView.vue'
import {
  contributionRequest,
  contributionRule,
  goalCreateRequest,
  goalState,
  goalUpdateRequest,
  sortByPriority,
  toIsoDate,
  type Goal,
} from '@/features/goals/goals'
import { formatMonth } from '@/shared/utils/format'
import { mountWithApp } from '@/test/mount'
import { installFakeApi, settle, stubVisualViewport } from '@/test/fakeApi'

const Host = defineComponent({ render: () => h(VApp, () => h(GoalsView)) })

const base = { name: 'Trip', targetAmount: 50000, priority: 2, status: 'ACTIVE' as const }

describe('goalUpdateRequest (port of goal_requests.dart)', () => {
  it('removing an existing date sends clearTargetDate: true and no targetDate', () => {
    const body = goalUpdateRequest({ ...base, originalTargetDate: '2027-06-30', targetDate: null })
    expect(body.clearTargetDate).toBe(true)
    expect(body).not.toHaveProperty('targetDate')
  })

  it('changing a date sends the new date and does not clear', () => {
    const body = goalUpdateRequest({ ...base, originalTargetDate: '2027-06-30', targetDate: new Date(2027, 11, 5, 23, 59) })
    expect(body).toMatchObject({ targetDate: '2027-12-05', clearTargetDate: false })
  })

  it('keeping a date resends it and does not clear', () => {
    const body = goalUpdateRequest({ ...base, originalTargetDate: '2027-06-30', targetDate: '2027-06-30' })
    expect(body).toMatchObject({ targetDate: '2027-06-30', clearTargetDate: false })
  })

  it('a goal that never had a date does not clear', () => {
    const body = goalUpdateRequest({ ...base, originalTargetDate: undefined, targetDate: null })
    expect(body.clearTargetDate).toBe(false)
    expect(body).not.toHaveProperty('targetDate')
  })

  it('carries the other fields through', () => {
    expect(goalUpdateRequest({ ...base, status: 'PAUSED', originalTargetDate: null, targetDate: null })).toEqual({
      name: 'Trip',
      targetAmount: 50000,
      priority: 2,
      status: 'PAUSED',
      clearTargetDate: false,
    })
  })
})

describe('goal request helpers', () => {
  it('sends dates as yyyy-MM-dd (local calendar day, zero-padded)', () => {
    expect(toIsoDate(new Date(2027, 0, 3))).toBe('2027-01-03')
    expect(toIsoDate('2027-01-03')).toBe('2027-01-03')
    expect(toIsoDate('2027-01-03T00:00:00Z')).toBe('2027-01-03')
    expect(toIsoDate('')).toBeNull()
    expect(toIsoDate(null)).toBeNull()
    expect(
      goalCreateRequest({ name: ' Car ', targetAmount: '300000', savedAmount: '', targetDate: new Date(2028, 2, 9), priority: 1, status: 'ACTIVE' }),
    ).toEqual({ name: 'Car', targetAmount: 300000, targetDate: '2028-03-09', priority: 1 })
  })

  it('withdrawals are negative, contributions positive', () => {
    expect(contributionRequest(500, false, '')).toEqual({ amount: 500 })
    expect(contributionRequest(500, true, ' ATM ')).toEqual({ amount: -500, note: 'ATM' })
    expect(contributionRequest(-500, false, '')).toEqual({ amount: 500 })
  })

  it('a withdrawal cannot exceed what is saved', () => {
    expect(contributionRule('600', true, 500)).not.toBe(true)
    expect(contributionRule('500', true, 500)).toBe(true)
    expect(contributionRule('600', false, 500)).toBe(true)
    expect(contributionRule('0', false, 500)).not.toBe(true)
  })

  it('labels the goal state', () => {
    const g = (x: Partial<Goal>): Goal => ({ id: 1, ...x })
    expect(goalState(g({ status: 'ACHIEVED', onTrack: false })).label).toBe('Achieved')
    expect(goalState(g({ status: 'PAUSED' })).label).toBe('Paused')
    expect(goalState(g({ status: 'ACTIVE', onTrack: true }))).toEqual({ label: 'On track', color: 'success' })
    expect(goalState(g({ status: 'ACTIVE', onTrack: false }))).toEqual({ label: 'Behind', color: 'warning' })
    expect(goalState(g({ status: 'ACTIVE' })).label).toBe('No target date')
    expect(sortByPriority([g({ id: 1, priority: 4 }), g({ id: 2, priority: 1 }), g({ id: 3 })]).map((x) => x.id)).toEqual([2, 3, 1])
  })
})

describe('GoalsView', () => {
  beforeAll(stubVisualViewport)
  afterEach(() => {
    document.body.innerHTML = ''
  })

  const goal: Goal = {
    id: 7,
    name: 'Emergency fund',
    targetAmount: 100000,
    savedAmount: 25000,
    remaining: 75000,
    percentComplete: 25,
    targetDate: '2027-06-30',
    priority: 1,
    status: 'ACTIVE',
    requiredMonthly: 12500,
    projectedCompletion: '2027-09',
    onTrack: false,
  }

  function routes() {
    return {
      'GET /api/goals': [goal],
      'PATCH /api/goals/7': goal,
      'POST /api/goals/7/contributions': goal,
    }
  }

  async function mountView() {
    const seen = installFakeApi(routes())
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    return { seen, wrapper }
  }

  function typeInto(selector: string, value: string) {
    const input = document.querySelector<HTMLInputElement>(`${selector} input`)!
    input.value = value
    input.dispatchEvent(new Event('input'))
  }

  it('shows progress, required monthly, projection, on-track state and status', async () => {
    const { wrapper } = await mountView()
    const card = wrapper.find('[data-test="goal-card"]')
    expect(card.text()).toContain('Emergency fund')
    expect(card.find('[data-test="goal-progress"]').text()).toContain('25%')
    expect(card.find('[data-test="goal-required"]').text()).toBe('₹12,500')
    expect(card.find('[data-test="goal-projected"]').text()).toBe(formatMonth('2027-09'))
    expect(card.find('[data-test="goal-state"]').text()).toBe('Behind')
    expect(card.find('[data-test="goal-status"]').text()).toBe('Active')
    wrapper.unmount()
  })

  it('clearing the date in the editor PATCHes clearTargetDate: true without targetDate', async () => {
    const { seen, wrapper } = await mountView()
    await wrapper.find('[data-test="goal-menu"]').trigger('click')
    await settle()
    document.querySelector<HTMLElement>('[data-test="edit-goal"]')!.click()
    await settle()
    expect(document.querySelector<HTMLInputElement>('[data-test="goal-date"] input')!.value).toBe('2027-06-30')
    typeInto('[data-test="goal-date"]', '')
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="save-goal"]')!.click()
    await settle()

    const patch = seen.find((r) => r.method === 'PATCH')
    expect(patch?.path).toBe('/api/goals/7')
    expect(patch?.body).toEqual({ name: 'Emergency fund', targetAmount: 100000, priority: 1, status: 'ACTIVE', clearTargetDate: true })
    wrapper.unmount()
  })

  it('a withdrawal is POSTed as a negative contribution', async () => {
    const { seen, wrapper } = await mountView()
    await wrapper.find('[data-test="contribute"]').trigger('click')
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="mode-withdraw"]')!.click()
    await settle()
    typeInto('[data-test="contribution-amount"]', '2000')
    typeInto('[data-test="contribution-note"]', 'Car repair')
    await settle()
    document.querySelector<HTMLButtonElement>('[data-test="save-contribution"]')!.click()
    await settle()

    const post = seen.find((r) => r.method === 'POST')
    expect(post?.path).toBe('/api/goals/7/contributions')
    expect(post?.body).toEqual({ amount: -2000, note: 'Car repair' })
    wrapper.unmount()
  })
})
