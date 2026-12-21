import { defineComponent, h } from 'vue'
import { VApp, VSelect } from 'vuetify/components'
import AccountsView from '@/features/accounts/AccountsView.vue'
import AccountDialog from '@/features/accounts/components/AccountDialog.vue'
import { accountLabel, cardLabel } from '@/features/accounts/labels'
import { mountWithApp } from '@/test/mount'
import { click, fakeApi, settle, type } from '@/test/fakeBackend'

const Host = defineComponent({ render: () => h(VApp, () => h(AccountsView)) })
const banks = [
  { id: 2, name: 'HDFC Bank' },
  { id: 1, name: 'Axis Bank' },
]

afterEach(() => {
  document.body.innerHTML = ''
})

describe('AccountsView', () => {
  it('lists accounts and cards', async () => {
    fakeApi({
      'GET /api/accounts': { body: [{ id: 1, bankName: 'HDFC Bank', nickname: 'Salary', accountNumberMasked: 'XXXX1234', accountType: 'SALARY', currency: 'INR' }] },
      'GET /api/credit-cards': { body: [{ id: 7, bankName: 'Axis Bank', cardName: 'Ace', maskedNumber: 'XXXX9876', creditLimit: 150000 }] },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    expect(wrapper.text()).toContain('Salary · XXXX1234')
    expect(wrapper.text()).toContain('Ace · XXXX9876')
    expect(wrapper.text()).toContain('Limit ₹1,50,000')
    wrapper.unmount()
  })

  it('creating an account posts the right body and refreshes the list', async () => {
    const created = { id: 5, bankId: 1, bankName: 'Axis Bank', nickname: 'Joint', accountNumberMasked: '4321', accountType: 'CURRENT', currency: 'INR' }
    const api = fakeApi({
      'GET /api/accounts': [{ body: [] }, { body: [created] }],
      'GET /api/credit-cards': { body: [] },
      'GET /api/banks': { body: banks },
      'POST /api/accounts': { status: 201, body: created },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    expect(wrapper.text()).toContain('No bank accounts yet')

    await click('add-account')
    // Two banks: the user has to choose one (sorted by name).
    const bankSelect = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'bank-select')!
    expect((bankSelect.props('items') as Array<{ title: string }>).map((i) => i.title)).toEqual(['Axis Bank', 'HDFC Bank'])
    await bankSelect.setValue(1)
    const typeSelect = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'account-type')!
    await typeSelect.setValue('CURRENT')
    await type('account-nickname', '  Joint ')
    await type('account-masked', '4321')
    await type('account-currency', 'inr')
    await click('account-save')

    expect(api.calls('POST', '/api/accounts').map((r) => r.json)).toEqual([
      { bankId: 1, nickname: 'Joint', accountNumberMasked: '4321', accountType: 'CURRENT', currency: 'INR' },
    ])
    expect(api.calls('GET', '/api/accounts')).toHaveLength(2)
    expect(wrapper.text()).toContain('Joint · 4321')
    expect(wrapper.findComponent(AccountDialog).props('modelValue')).toBe(false)
    wrapper.unmount()
  })

  it('creating a card posts numbers for limit and days, and omits empty fields', async () => {
    const api = fakeApi({
      'GET /api/accounts': { body: [] },
      'GET /api/credit-cards': [{ body: [] }, { body: [{ id: 9, cardName: 'Ace' }] }],
      'GET /api/banks': { body: [banks[0]] },
      'POST /api/credit-cards': { status: 201, body: { id: 9, cardName: 'Ace' } },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('add-card')
    // One bank: picked automatically.
    await type('card-name', 'Ace')
    await type('card-limit', '150000')
    await type('card-billing', '5')
    await click('card-save')
    expect(api.calls('POST', '/api/credit-cards').map((r) => r.json)).toEqual([
      { bankId: 2, cardName: 'Ace', creditLimit: 150000, billingDate: 5, currency: 'INR' },
    ])
    expect(api.calls('GET', '/api/credit-cards')).toHaveLength(2)
    wrapper.unmount()
  })

  it('does not post without a card name', async () => {
    const api = fakeApi({ 'GET /api/accounts': { body: [] }, 'GET /api/credit-cards': { body: [] }, 'GET /api/banks': { body: [banks[0]] } })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('add-card')
    await click('card-save')
    expect(api.calls('POST', '/api/credit-cards')).toHaveLength(0)
    expect(document.body.textContent).toContain('Required')
    wrapper.unmount()
  })
})

describe('labels', () => {
  it('falls back to the bank name and skips an empty mask', () => {
    expect(accountLabel({ bankName: 'HDFC Bank', nickname: '', accountNumberMasked: '' })).toBe('HDFC Bank')
    expect(cardLabel({})).toBe('Card')
  })
})
