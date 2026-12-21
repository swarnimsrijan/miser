import { defineComponent, h } from 'vue'
import { VApp, VCombobox, VDateInput, VSelect, VSwitch } from 'vuetify/components'
import TransactionsView from '@/features/transactions/TransactionsView.vue'
import EditTransactionDialog from '@/features/transactions/components/EditTransactionDialog.vue'
import { mountWithApp } from '@/test/mount'
import { byTest, click, fakeApi, settle, type } from '@/test/fakeBackend'

const Host = defineComponent({ render: () => h(VApp, () => h(TransactionsView)) })
const swiggy = { id: 11, transactionDate: '2025-03-04', merchant: 'Swiggy', description: 'UPI/SWIGGY', categoryId: 1, category: 'Food', amount: 420.5, transactionType: 'DEBIT', transfer: false }
const salary = { id: 12, transactionDate: '2025-03-01', description: 'SALARY MAR', categoryId: 3, category: 'Income', amount: 85000, transactionType: 'CREDIT', transfer: false }
const toSavings = { id: 13, transactionDate: '2025-03-02', description: 'IMPS to own savings', amount: 20000, transactionType: 'DEBIT', transfer: true }
const pageOf = (content: unknown[], totalPages = 1) => ({ content, totalElements: content.length, totalPages, number: 0, size: 50 })
const categories = [
  { id: 3, name: 'Income' },
  { id: 1, name: 'Food' },
  { id: 2, name: 'Travel' },
]

function routes(extra: Parameters<typeof fakeApi>[0] = {}) {
  return {
    'GET /api/transactions': { body: pageOf([swiggy, salary, toSavings], 3) },
    'GET /api/categories': { body: categories },
    'GET /api/categories/1/subcategories': { body: [] },
    'GET /api/categories/2/subcategories': { body: [{ id: 21, name: 'Cabs' }, { id: 20, name: 'Air' }] },
    ...extra,
  }
}

async function mountTx(path = '/transactions') {
  const { wrapper, router } = await mountWithApp(Host, { attachTo: document.body }, path)
  await settle()
  return { wrapper, router }
}
const lastSearch = (api: ReturnType<typeof fakeApi>) => api.calls('GET', '/api/transactions').at(-1)!.url.searchParams
const select = (wrapper: Awaited<ReturnType<typeof mountTx>>['wrapper'], name: string) =>
  wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === name)!

afterEach(() => {
  document.body.innerHTML = ''
})

describe('TransactionsView', () => {
  it('colours amounts by direction and labels transfers', async () => {
    fakeApi(routes())
    const { wrapper } = await mountTx()
    const row = (id: number) => byTest(`tx-${id}`)!
    expect(row(11).querySelector('[data-test="amount"]')!.classList).toContain('text-error')
    expect(row(11).textContent).toContain('−₹420.50')
    expect(row(12).querySelector('[data-test="amount"]')!.classList).toContain('text-success')
    expect(row(12).textContent).toContain('+₹85,000')
    expect(row(13).querySelector('[data-test="transfer-label"]')!.textContent).toContain('Transfer')
    expect(row(13).classList).toContain('tx-transfer')
    expect(row(13).querySelector('[data-test="amount"]')!.classList).toContain('text-medium-emphasis')
    expect(row(11).querySelector('[data-test="transfer-label"]')).toBeNull()
    wrapper.unmount()
  })

  it('reads filters from the URL and sends them as query params', async () => {
    const api = fakeApi(routes())
    const { wrapper } = await mountTx('/transactions?q=swiggy&type=DEBIT&categoryId=1&from=2025-03-01&to=2025-03-31&page=2&accountId=5')
    expect(Object.fromEntries(lastSearch(api))).toEqual({
      page: '1',
      size: '50',
      q: 'swiggy',
      type: 'DEBIT',
      categoryId: '1',
      from: '2025-03-01',
      to: '2025-03-31',
      accountId: '5',
    })
    expect((byTest('search')!.querySelector('input') as HTMLInputElement).value).toBe('swiggy')
    wrapper.unmount()
  })

  it('maps filter changes to the URL and the API (yyyy-MM-dd dates, back to page 1)', async () => {
    const api = fakeApi(routes())
    const { wrapper, router } = await mountTx('/transactions?page=2')
    expect(lastSearch(api).get('page')).toBe('1')

    await click('type-credit')
    expect(router.currentRoute.value.query).toEqual({ type: 'CREDIT' })
    expect(lastSearch(api).get('type')).toBe('CREDIT')
    expect(lastSearch(api).get('page')).toBe('0')

    await select(wrapper, 'category-filter').setValue(2)
    await settle()
    expect(lastSearch(api).get('categoryId')).toBe('2')

    const [from, to] = wrapper.findAllComponents(VDateInput)
    from!.vm.$emit('update:modelValue', new Date(2025, 2, 1))
    await settle()
    to!.vm.$emit('update:modelValue', new Date(2025, 2, 31, 18, 30))
    await settle()
    expect(router.currentRoute.value.query).toEqual({ type: 'CREDIT', categoryId: '2', from: '2025-03-01', to: '2025-03-31' })
    expect(Object.fromEntries(lastSearch(api))).toEqual({ page: '0', size: '50', type: 'CREDIT', categoryId: '2', from: '2025-03-01', to: '2025-03-31' })

    await click('clear-filters')
    expect(router.currentRoute.value.query).toEqual({})
    expect(Object.fromEntries(lastSearch(api))).toEqual({ page: '0', size: '50' })
    wrapper.unmount()
  })

  it('debounces the search box', async () => {
    const api = fakeApi(routes())
    const { wrapper, router } = await mountTx()
    const before = api.calls('GET', '/api/transactions').length
    await type('search', 'swi')
    await type('search', 'swiggy ')
    expect(api.calls('GET', '/api/transactions')).toHaveLength(before)
    await new Promise((r) => setTimeout(r, 450))
    await settle()
    expect(api.calls('GET', '/api/transactions')).toHaveLength(before + 1)
    expect(lastSearch(api).get('q')).toBe('swiggy')
    expect(router.currentRoute.value.query).toEqual({ q: 'swiggy' })
    wrapper.unmount()
  })

  it('pages through results via the URL', async () => {
    const api = fakeApi(routes())
    const { wrapper, router } = await mountTx()
    const pages = [...byTest('pagination')!.querySelectorAll('button')]
    pages.find((b) => b.textContent?.trim() === '2')!.click()
    await settle()
    expect(router.currentRoute.value.query).toEqual({ page: '2' })
    expect(lastSearch(api).get('page')).toBe('1')
    wrapper.unmount()
  })

  it('clicking a row recategorizes it with PATCH /category', async () => {
    const updated = { ...swiggy, categoryId: 2, category: 'Travel', subCategoryId: 21, subCategory: 'Cabs' }
    const api = fakeApi(routes({ 'PATCH /api/transactions/11/category': { body: updated } }))
    const { wrapper } = await mountTx()
    byTest('tx-11')!.click()
    await settle()
    expect(wrapper.findComponent(EditTransactionDialog).props('transaction')).toMatchObject({ id: 11 })

    await select(wrapper, 'edit-category').setValue(2)
    await settle()
    expect(api.calls('GET', '/api/categories/2/subcategories')).toHaveLength(1)
    await select(wrapper, 'edit-subcategory').setValue(21)
    await click('edit-save')

    expect(api.calls('PATCH', '/api/transactions/11/category').map((r) => r.json)).toEqual([{ categoryId: 2, subCategoryId: 21 }])
    expect(api.calls('PATCH', '/api/transactions/11/transfer')).toHaveLength(0)
    expect(wrapper.findComponent(EditTransactionDialog).props('transaction')).toBeNull()
    expect(byTest('tx-11')!.textContent).toContain('Travel › Cabs')
    wrapper.unmount()
  })

  it('applies the category, subcategory and brand to every transaction from the payee', async () => {
    const food = [{ id: 10, name: 'Delivery' }]
    const after = { ...swiggy, subCategoryId: 10, subCategory: 'Delivery', brand: 'Zomato' }
    const api = fakeApi(
      routes({
        'GET /api/transactions': [{ body: pageOf([swiggy, salary]) }, { body: pageOf([after, salary]) }],
        'GET /api/categories/1/subcategories': { body: food },
        'GET /api/payee-rules/preview': { body: { pattern: 'swiggy', matchingTransactions: 4 } },
        'POST /api/payee-rules': { body: { rule: { id: 1, pattern: 'swiggy' }, updatedTransactions: 4 } },
      }),
    )
    const { wrapper } = await mountTx()
    byTest('tx-11')!.click()
    await settle()
    expect(api.calls('GET', '/api/payee-rules/preview')[0]!.url.searchParams.get('transactionId')).toBe('11')
    expect(byTest('edit-apply-payee')!.textContent).toContain('Apply to all 4 transactions from “swiggy”')

    await select(wrapper, 'edit-subcategory').setValue(10)
    await settle()
    const brand = wrapper.findAllComponents(VCombobox).find((c) => c.attributes('data-test') === 'edit-brand')!
    expect(brand.props('items')).toContain('Zomato')
    await brand.setValue('Zomato')
    await click('edit-save')

    expect(api.calls('POST', '/api/payee-rules').map((r) => r.json)).toEqual([{ transactionId: 11, categoryId: 1, subCategoryId: 10, brand: 'Zomato' }])
    expect(api.calls('PATCH', '/api/transactions/11/category')).toHaveLength(0)
    expect(api.calls('GET', '/api/transactions')).toHaveLength(2) // refetched: other rows changed too
    expect(byTest('tx-11')!.textContent).toContain('Food › Delivery › Zomato')
    expect(document.body.textContent).toContain('Updated 4 transactions from this payee')
    wrapper.unmount()
  })

  it('updates only this transaction when "apply to payee" is switched off', async () => {
    const api = fakeApi(
      routes({
        'GET /api/payee-rules/preview': { body: { pattern: 'swiggy', matchingTransactions: 4 } },
        'PATCH /api/transactions/11/category': { body: { ...swiggy, categoryId: 2, category: 'Travel' } },
      }),
    )
    const { wrapper } = await mountTx()
    byTest('tx-11')!.click()
    await settle()
    await select(wrapper, 'edit-category').setValue(2)
    await settle()
    const toggle = wrapper.findAllComponents(VSwitch).find((c) => c.attributes('data-test') === 'edit-apply-payee')!
    await toggle.setValue(false)
    await click('edit-save')
    expect(api.calls('POST', '/api/payee-rules')).toHaveLength(0)
    expect(api.calls('PATCH', '/api/transactions/11/category').map((r) => r.json)).toEqual([{ categoryId: 2 }])
    wrapper.unmount()
  })

  it('sends no subCategoryId when none is chosen', async () => {
    const api = fakeApi(routes({ 'PATCH /api/transactions/12/category': { body: { ...salary, categoryId: 1, category: 'Food' } } }))
    const { wrapper } = await mountTx()
    byTest('tx-12')!.click()
    await settle()
    await select(wrapper, 'edit-category').setValue(1)
    await settle()
    await click('edit-save')
    expect(api.calls('PATCH', '/api/transactions/12/category').map((r) => r.json)).toEqual([{ categoryId: 1 }])
    wrapper.unmount()
  })

  it('toggles transfer with PATCH /transfer', async () => {
    const api = fakeApi(routes({ 'PATCH /api/transactions/11/transfer': { body: { ...swiggy, transfer: true } } }))
    const { wrapper } = await mountTx()
    byTest('tx-11')!.click()
    await settle()
    await wrapper.findComponent(VSwitch).setValue(true)
    await click('edit-save')
    expect(api.calls('PATCH', '/api/transactions/11/transfer').map((r) => r.json)).toEqual([{ transfer: true }])
    expect(api.calls('PATCH', '/api/transactions/11/category')).toHaveLength(0)
    expect(byTest('tx-11')!.querySelector('[data-test="transfer-label"]')).not.toBeNull()
    wrapper.unmount()
  })

  it('shows a save error and keeps the dialog open', async () => {
    fakeApi(routes({ 'PATCH /api/transactions/13/transfer': { status: 404, body: { status: 404, message: 'Transaction not found' } } }))
    const { wrapper } = await mountTx()
    byTest('tx-13')!.click()
    await settle()
    await wrapper.findComponent(VSwitch).setValue(false)
    await click('edit-save')
    expect(document.body.textContent).toContain('Transaction not found')
    expect(wrapper.findComponent(EditTransactionDialog).props('transaction')).toMatchObject({ id: 13 })
    wrapper.unmount()
  })

  it('says when nothing matches the filters', async () => {
    fakeApi(routes({ 'GET /api/transactions': { body: pageOf([]) } }))
    const { wrapper } = await mountTx('/transactions?type=CREDIT')
    expect(wrapper.text()).toContain('No transactions match these filters')
    wrapper.unmount()
  })
})
