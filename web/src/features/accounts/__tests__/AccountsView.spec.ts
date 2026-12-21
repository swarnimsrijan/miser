import { defineComponent, h } from 'vue'
import { VApp, VCombobox, VSelect } from 'vuetify/components'
import AccountsView from '@/features/accounts/AccountsView.vue'
import AccountDialog from '@/features/accounts/components/AccountDialog.vue'
import { accountLabel, cardLabel } from '@/features/accounts/labels'
import { mountWithApp } from '@/test/mount'
import { byTest, click, fakeApi, settle, type } from '@/test/fakeBackend'

const Host = defineComponent({ render: () => h(VApp, () => h(AccountsView)) })
const banks = [
  { id: 2, name: 'HDFC Bank' },
  { id: 1, name: 'Axis Bank' },
]

afterEach(() => {
  document.body.innerHTML = ''
  localStorage.clear()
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

  it('keeps wallets apart from bank accounts and only offers wallet providers for them', async () => {
    const wallet = { id: 9, bankId: 30, bankName: 'Paytm Wallet', bankKind: 'WALLET', nickname: 'Paytm', accountType: 'WALLET', currency: 'INR' }
    const api = fakeApi({
      'GET /api/accounts': [{ body: [] }, { body: [wallet] }],
      'GET /api/credit-cards': { body: [] },
      'GET /api/upi-ids': { body: [] },
      'GET /api/banks': { body: [...banks, { id: 30, name: 'Paytm Wallet', kind: 'WALLET' }, { id: 31, name: 'Amazon Pay', kind: 'WALLET' }] },
      'POST /api/accounts': { status: 201, body: wallet },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('add-wallet')
    const bankSelect = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'bank-select')!
    expect((bankSelect.props('items') as Array<{ title: string }>).map((i) => i.title)).toEqual(['Amazon Pay', 'Paytm Wallet'])
    expect(wrapper.findAllComponents(VSelect).some((s) => s.attributes('data-test') === 'account-type')).toBe(false)
    await bankSelect.setValue(30)
    await type('account-nickname', 'Paytm')
    await click('account-save')
    expect(api.calls('POST', '/api/accounts')[0]!.json).toMatchObject({ bankId: 30, accountType: 'WALLET' })
    expect(document.querySelector('[data-test="wallet-list"]')!.textContent).toContain('Paytm')
    expect(document.querySelector('[data-test="account-list"]')).toBeNull()
    wrapper.unmount()
  })

  it('adds a UPI ID linked to what it pays from, and removes one after confirming', async () => {
    const account = { id: 1, bankName: 'HDFC Bank', nickname: 'Salary', accountType: 'SALARY', currency: 'INR' }
    const card = { id: 7, bankName: 'slice', cardName: 'slice' }
    const upi = { id: 3, handle: 'asha@okbank', app: 'Google Pay', accountId: 1, sourceKey: 'ACCOUNT-1' }
    const api = fakeApi({
      'GET /api/accounts': { body: [account] },
      'GET /api/credit-cards': { body: [card] },
      'GET /api/upi-ids': [{ body: [] }, { body: [upi] }, { body: [] }],
      'POST /api/upi-ids': { status: 201, body: upi },
      'DELETE /api/upi-ids/3': { status: 204 },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('add-upi')
    const source = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'upi-source')!
    expect((source.props('items') as Array<{ title: string }>).map((i) => i.title)).toEqual(['Salary', 'slice (card)'])
    await type('upi-handle', 'not a vpa')
    await click('upi-save')
    expect(api.calls('POST', '/api/upi-ids')).toHaveLength(0)
    await type('upi-handle', 'asha@okbank')
    await wrapper.findAllComponents(VCombobox).find((c) => c.attributes('data-test') === 'upi-app')!.setValue('Google Pay')
    await source.setValue('ACCOUNT-1')
    await click('upi-save')
    expect(api.calls('POST', '/api/upi-ids').map((r) => r.json)).toEqual([{ handle: 'asha@okbank', app: 'Google Pay', accountId: 1 }])
    expect(document.querySelector('[data-test="upi-list"]')!.textContent).toContain('Google Pay · pays from Salary')

    await click('remove-upi')
    expect(api.calls('DELETE', '/api/upi-ids/3')).toHaveLength(0)
    await click('confirm')
    expect(api.calls('DELETE', '/api/upi-ids/3')).toHaveLength(1)
    expect(wrapper.text()).toContain('No UPI IDs yet')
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

  it('edits a card in place, keeping what was not touched, and can close it', async () => {
    const card = { id: 7, bankId: 1, bankName: 'Axis Bank', cardName: 'Ace', maskedNumber: 'XXXX9876', creditLimit: 150000, billingDate: 5, dueDate: 25, currency: 'INR', status: 'ACTIVE' }
    const edited = { ...card, cardName: 'Ace Rewards', status: 'CLOSED' }
    const api = fakeApi({
      'GET /api/accounts': { body: [] },
      'GET /api/credit-cards': [{ body: [card] }, { body: [edited] }],
      'GET /api/upi-ids': { body: [] },
      'GET /api/banks': { body: banks },
      'PUT /api/credit-cards/7': { body: edited },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('edit-card')
    expect(document.body.textContent).toContain('Edit credit card')
    // The form opens with the card's current values.
    expect((byTest('card-name')!.querySelector('input') as HTMLInputElement).value).toBe('Ace')
    expect((byTest('card-billing')!.querySelector('input') as HTMLInputElement).value).toBe('5')
    await type('card-name', 'Ace Rewards')
    ;(byTest('card-closed')!.querySelector('input') as HTMLInputElement).click()
    await settle()
    await click('card-save')
    expect(api.calls('POST', '/api/credit-cards')).toHaveLength(0)
    expect(api.calls('PUT', '/api/credit-cards/7').map((r) => r.json)).toEqual([
      { bankId: 1, cardName: 'Ace Rewards', maskedNumber: 'XXXX9876', creditLimit: 150000, billingDate: 5, dueDate: 25, currency: 'INR', status: 'CLOSED' },
    ])
    expect(wrapper.text()).toContain('Ace Rewards · XXXX9876')
    wrapper.unmount()
  })

  it('edits a bank account, then Add opens an empty form again', async () => {
    const account = { id: 1, bankId: 2, bankName: 'HDFC Bank', nickname: 'Salry', accountType: 'SALARY', currency: 'INR', status: 'ACTIVE' }
    const api = fakeApi({
      'GET /api/accounts': [{ body: [account] }, { body: [{ ...account, nickname: 'Salary' }] }],
      'GET /api/credit-cards': { body: [] },
      'GET /api/upi-ids': { body: [] },
      'GET /api/banks': { body: banks },
      'PUT /api/accounts/1': { body: { ...account, nickname: 'Salary' } },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('edit-account')
    expect((byTest('account-nickname')!.querySelector('input') as HTMLInputElement).value).toBe('Salry')
    await type('account-nickname', 'Salary')
    await click('account-save')
    expect(api.calls('PUT', '/api/accounts/1')[0]!.json).toEqual({ bankId: 2, nickname: 'Salary', accountType: 'SALARY', currency: 'INR', status: 'ACTIVE' })
    expect(wrapper.text()).toContain('Salary')

    await click('add-account')
    expect(document.body.textContent).toContain('Add bank account')
    expect((byTest('account-nickname')!.querySelector('input') as HTMLInputElement).value).toBe('')
    wrapper.unmount()
  })

  it('re-points a UPI ID at another source', async () => {
    const account = { id: 1, bankName: 'HDFC Bank', nickname: 'Salary', accountType: 'SALARY', currency: 'INR' }
    const card = { id: 7, bankName: 'Axis Bank', cardName: 'Ace' }
    const upi = { id: 3, handle: 'asha@okbank', app: 'Google Pay', accountId: 1, sourceKey: 'ACCOUNT-1' }
    const moved = { ...upi, accountId: undefined, creditCardId: 7, sourceKey: 'CARD-7' }
    const api = fakeApi({
      'GET /api/accounts': { body: [account] },
      'GET /api/credit-cards': { body: [card] },
      'GET /api/upi-ids': [{ body: [upi] }, { body: [moved] }],
      'PUT /api/upi-ids/3': { body: moved },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('edit-upi')
    expect(document.body.textContent).toContain('Edit UPI ID')
    const source = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'upi-source')!
    expect(source.props('modelValue')).toBe('ACCOUNT-1')
    await source.setValue('CARD-7')
    await click('upi-save')
    expect(api.calls('POST', '/api/upi-ids')).toHaveLength(0)
    expect(api.calls('PUT', '/api/upi-ids/3').map((r) => r.json)).toEqual([{ handle: 'asha@okbank', app: 'Google Pay', creditCardId: 7 }])
    expect(document.querySelector('[data-test="upi-list"]')!.textContent).toContain('pays from Ace')
    wrapper.unmount()
  })

  it('gives each card its own colour, and a picked colour is kept in the browser only', async () => {
    const cards = [
      { id: 7, bankId: 1, bankName: 'Axis Bank', cardName: 'Ace', currency: 'INR', status: 'ACTIVE' },
      { id: 8, bankId: 1, bankName: 'Axis Bank', cardName: 'Neo', currency: 'INR', status: 'ACTIVE' },
    ]
    const api = fakeApi({
      'GET /api/accounts': { body: [] },
      'GET /api/credit-cards': { body: cards },
      'GET /api/upi-ids': { body: [] },
      'GET /api/banks': { body: banks },
      'PUT /api/credit-cards/7': { body: cards[0] },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    const avatars = () => [...document.querySelectorAll('[data-test="card-list"] .v-avatar')].map((a) => (a as HTMLElement).style.color)
    const [first, second] = avatars()
    expect(first).toBeTruthy()
    expect(first).not.toBe(second)

    await click('edit-card')
    await click('color-#8A4F6D')
    await click('card-save')
    // The server never hears about colours.
    expect(JSON.stringify(api.calls('PUT', '/api/credit-cards/7')[0]!.json)).not.toMatch(/colou?r/i)
    expect(JSON.parse(localStorage.getItem('miser.source.colors')!)).toEqual({ 'CARD-7': '#8A4F6D' })
    expect(avatars()[0]).toBe('rgb(138, 79, 109)')
    wrapper.unmount()
  })

  it('deletes a card only after saying what goes with it', async () => {
    const card = { id: 7, bankId: 1, bankName: 'Axis Bank', cardName: 'Old card', maskedNumber: '1234', currency: 'INR', status: 'CLOSED' }
    const api = fakeApi({
      'GET /api/accounts': { body: [] },
      'GET /api/credit-cards': [{ body: [card] }, { body: [] }],
      'GET /api/upi-ids': { body: [] },
      'GET /api/credit-cards/7/usage': { body: { statements: 2, transactions: 41, upiIds: 1 } },
      'DELETE /api/credit-cards/7': { status: 204 },
    })
    const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
    await settle()
    await click('delete-card')
    expect(document.body.textContent).toContain('Delete Old card · 1234?')
    expect(document.body.textContent).toContain('2 statements, 41 transactions, 1 UPI ID')
    expect(api.calls('DELETE', '/api/credit-cards/7')).toHaveLength(0)
    await click('confirm')
    expect(api.calls('DELETE', '/api/credit-cards/7')).toHaveLength(1)
    expect(wrapper.text()).toContain('No credit cards yet')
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
