import { defineComponent, h } from 'vue'
import { VApp, VFileInput, VSelect } from 'vuetify/components'
import UploadView from '@/features/statements/UploadView.vue'
import AccountDialog from '@/features/accounts/components/AccountDialog.vue'
import CardDialog from '@/features/accounts/components/CardDialog.vue'
import PasswordDialog from '@/features/statements/components/PasswordDialog.vue'
import { mountWithApp } from '@/test/mount'
import { byTest, click, fakeApi, settle, type } from '@/test/fakeBackend'

const Host = defineComponent({ render: () => h(VApp, () => h(UploadView)) })
const account = { id: 1, bankName: 'HDFC Bank', nickname: 'Salary', accountNumberMasked: 'XXXX1234' }
const done = { id: 30, statementType: 'PDF', status: 'PROCESSED', issuer: 'HDFC', parserLayout: 'hdfc-savings-v2', transactionCount: 42, accountId: 1 }
const needsPassword = { status: 422, body: { status: 422, message: 'Statement is password protected', code: 'PASSWORD_REQUIRED' } }
const wrongPassword = { status: 422, body: { status: 422, message: 'Incorrect statement password', code: 'PASSWORD_INCORRECT' } }

function routes(upload: unknown, extra: Record<string, unknown> = {}) {
  return {
    'GET /api/accounts': { body: [account] },
    'GET /api/credit-cards': { body: [] },
    'GET /api/statements': { body: [] },
    'POST /api/statements/upload': upload,
    ...extra,
  } as Parameters<typeof fakeApi>[0]
}

async function mountUpload() {
  const { wrapper } = await mountWithApp(Host, { attachTo: document.body })
  await settle()
  return wrapper
}

async function chooseFiles(wrapper: Awaited<ReturnType<typeof mountUpload>>, names: string[]) {
  wrapper.findComponent(VFileInput).vm.$emit('update:modelValue', names.map((n) => new NodeFile(['%PDF-1.7 fake'], n, { type: 'application/pdf' })))
  await settle()
}

async function chooseFile(wrapper: Awaited<ReturnType<typeof mountUpload>>, name = 'march.pdf') {
  wrapper.findComponent(VFileInput).vm.$emit('update:modelValue', new NodeFile(['%PDF-1.7 fake'], name, { type: 'application/pdf' }))
  await settle()
}

// Vitest 5 + jsdom 31 cannot copy a jsdom File into the Node Request it builds
// ("cannot read the bytes of a jsdom Blob"), and would drop the filename anyway.
// Browsers are unaffected; in tests, use Node's own FormData, File and Blob instead.
// (node:buffer is imported dynamically because the app's tsconfig has no Node types.)
let NodeFormData: typeof FormData
let NodeBlob: typeof Blob
let NodeFile: typeof File
beforeAll(async () => {
  const buffer = (await import(/* @vite-ignore */ 'node:buffer' as string)) as { Blob: typeof Blob; File: typeof File }
  NodeBlob = buffer.Blob
  NodeFile = buffer.File
  const form = await new Response('a=1', { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }).formData()
  NodeFormData = form.constructor as typeof FormData
})
beforeEach(() => {
  vi.stubGlobal('FormData', NodeFormData)
  vi.stubGlobal('File', NodeFile)
  vi.stubGlobal('Blob', NodeBlob)
})
afterEach(() => {
  vi.unstubAllGlobals()
  document.body.innerHTML = ''
})

describe('UploadView', () => {
  it('auto-selects the only account', async () => {
    fakeApi(routes({ status: 201, body: done }))
    const wrapper = await mountUpload()
    const select = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'account-select')!
    expect(select.props('modelValue')).toBe(1)
    expect(byTest('upload')!.hasAttribute('disabled')).toBe(true) // no file yet
    await chooseFile(wrapper)
    expect(byTest('upload')!.hasAttribute('disabled')).toBe(false)
    wrapper.unmount()
  })

  it('shows Add account instead of a dead Upload button when there is no account', async () => {
    fakeApi({ 'GET /api/accounts': { body: [] }, 'GET /api/credit-cards': { body: [] }, 'GET /api/statements': { body: [] }, 'GET /api/banks': { body: [] } })
    const wrapper = await mountUpload()
    expect(byTest('no-target')!.textContent).toContain('no bank accounts yet')
    expect(byTest('add-target')!.textContent).toContain('Add account')
    await click('add-target')
    expect(wrapper.findComponent(AccountDialog).props('modelValue')).toBe(true)
    wrapper.unmount()
  })

  it('selects a newly added account from the empty state', async () => {
    fakeApi({
      'GET /api/accounts': [{ body: [] }, { body: [account] }],
      'GET /api/credit-cards': { body: [] },
      'GET /api/statements': { body: [] },
      'GET /api/banks': { body: [{ id: 2, name: 'HDFC Bank' }] },
      'POST /api/accounts': { status: 201, body: account },
    })
    const wrapper = await mountUpload()
    await click('add-target')
    await click('account-save')
    const select = wrapper.findAllComponents(VSelect).find((s) => s.attributes('data-test') === 'account-select')!
    expect(select.props('modelValue')).toBe(1)
    wrapper.unmount()
  })

  it('prompts on PASSWORD_REQUIRED, says "incorrect" on PASSWORD_INCORRECT, then succeeds', async () => {
    const api = fakeApi(routes([needsPassword, wrongPassword, { status: 201, body: done }]))
    const wrapper = await mountUpload()
    await chooseFile(wrapper)
    await click('upload')

    const dialog = () => wrapper.findComponent(PasswordDialog)
    expect(dialog().props('open')).toBe(true)
    expect(dialog().props('incorrect')).toBe(false)
    expect(byTest('password-message')!.textContent).toContain('password protected')
    expect(byTest('password-field')!.querySelector('input')!.type).toBe('password')
    await type('password-field', 'first-try')
    await click('password-submit')

    expect(dialog().props('open')).toBe(true)
    expect(dialog().props('incorrect')).toBe(true)
    expect(byTest('password-message')!.textContent).toContain('incorrect')
    await type('password-field', 'second-try')
    await click('password-submit')

    expect(dialog().props('open')).toBe(false)
    expect(byTest('upload-summary')!.textContent).toContain('Imported 42 transactions from HDFC')
    expect(byTest('upload-result')!.textContent).toContain('PROCESSED')
    expect(byTest('upload-result')!.textContent).toContain('hdfc-savings-v2')

    const uploads = api.calls('POST', '/api/statements/upload')
    expect(uploads).toHaveLength(3)
    for (const r of uploads) {
      // The password never goes in the URL.
      expect(r.url.search).toBe('')
      expect(r.url.href).toBe('http://api.test/api/statements/upload')
      expect((r.form!.get('file') as File).name).toBe('march.pdf')
      expect(r.form!.get('accountId')).toBe('1')
      expect(r.form!.has('creditCardId')).toBe(false)
    }
    expect(uploads.map((r) => r.form!.get('password'))).toEqual([null, 'first-try', 'second-try'])
    // Statement history refreshed after the upload.
    expect(api.calls('GET', '/api/statements')).toHaveLength(2)
    wrapper.unmount()
  })

  it('cancelling the password prompt stops without another request', async () => {
    const api = fakeApi(routes(needsPassword))
    const wrapper = await mountUpload()
    await chooseFile(wrapper)
    await click('upload')
    expect(wrapper.findComponent(PasswordDialog).props('open')).toBe(true)
    await click('password-cancel')
    expect(wrapper.findComponent(PasswordDialog).props('open')).toBe(false)
    expect(api.calls('POST', '/api/statements/upload')).toHaveLength(1)
    expect(byTest('upload-error')!.textContent).toContain('Upload cancelled')
    wrapper.unmount()
  })

  it('uploads to a credit card with creditCardId', async () => {
    const api = fakeApi(routes({ status: 201, body: { ...done, accountId: undefined, creditCardId: 7 } }, { 'GET /api/credit-cards': { body: [{ id: 7, cardName: 'Ace' }] } }))
    const wrapper = await mountUpload()
    await click('target-card')
    await chooseFile(wrapper, 'card.csv')
    await click('upload')
    const [r] = api.calls('POST', '/api/statements/upload')
    expect(r!.form!.get('creditCardId')).toBe('7')
    expect(r!.form!.has('accountId')).toBe(false)
    expect(r!.form!.has('password')).toBe(false)
    wrapper.unmount()
  })

  it('shows other upload errors', async () => {
    fakeApi(routes({ status: 422, body: { status: 422, message: 'Unsupported statement layout', code: 'UNSUPPORTED_LAYOUT' } }))
    const wrapper = await mountUpload()
    await chooseFile(wrapper)
    await click('upload')
    expect(wrapper.findComponent(PasswordDialog).props('open')).toBe(false)
    expect(byTest('upload-error')!.textContent).toContain('Unsupported statement layout')
    wrapper.unmount()
  })

  it('lists past statements and deletes one after confirming', async () => {
    const api = fakeApi(
      routes(undefined, {
        'GET /api/statements': [{ body: [{ ...done, fromDate: '2025-03-01', toDate: '2025-03-31', uploadedAt: '2025-04-02T10:00:00Z' }] }, { body: [] }],
        'DELETE /api/statements/30': { status: 204 },
      }),
    )
    const wrapper = await mountUpload()
    const list = byTest('statement-list')!.textContent!
    expect(list).toContain('HDFC · Salary · XXXX1234')
    expect(list).toContain('42 transactions')
    expect(list).toContain('Layout: hdfc-savings-v2')
    expect(list).toContain('PROCESSED')
    expect(list).toContain('1 Mar 2025')
    await click('delete-statement')
    expect(api.calls('DELETE', '/api/statements/30')).toHaveLength(0)
    expect(document.body.textContent).toContain('42 imported transactions')
    const confirm = [...document.body.querySelectorAll('button')].find((b) => b.textContent?.trim() === 'Delete')!
    confirm.click()
    await settle()
    expect(api.calls('DELETE', '/api/statements/30')).toHaveLength(1)
    expect(wrapper.text()).toContain('No statements uploaded yet')
    wrapper.unmount()
  })
  it('uploads several files to the same card, one by one, and reports each', async () => {
    const card = { id: 7, cardName: 'Ace' }
    const unsupported = { status: 422, body: { status: 422, message: 'Unsupported statement layout' } }
    const api = fakeApi(routes([{ status: 201, body: { ...done, id: 31 } }, unsupported, { status: 201, body: { ...done, id: 32, transactionCount: 7 } }], { 'GET /api/credit-cards': { body: [card] } }))
    const wrapper = await mountUpload()
    await click('target-card')
    await chooseFiles(wrapper, ['jun.pdf', 'jul.pdf', 'aug.pdf'])
    await click('upload')

    const uploads = api.calls('POST', '/api/statements/upload')
    expect(uploads.map((r) => (r.form!.get('file') as File).name)).toEqual(['jun.pdf', 'jul.pdf', 'aug.pdf'])
    expect(uploads.every((r) => r.form!.get('creditCardId') === '7')).toBe(true)
    const ok = [...document.querySelectorAll('[data-test="upload-result"]')].map((e) => e.textContent)
    expect(ok).toHaveLength(2)
    expect(ok[0]).toContain('jun.pdf · 42 transactions')
    expect(ok[1]).toContain('aug.pdf · 7 transactions')
    expect(byTest('upload-error')!.textContent).toContain('jul.pdf · Unsupported statement layout')
    expect(byTest('upload-summary')!.textContent).toContain('Imported 2 statements · 49 transactions · 1 failed')
    // Each success refreshes the history.
    expect(api.calls('GET', '/api/statements')).toHaveLength(3)
    wrapper.unmount()
  })

  it('offers the password that worked for the previous file before asking again', async () => {
    const api = fakeApi(routes([needsPassword, { status: 201, body: done }, needsPassword, { status: 201, body: done }]))
    const wrapper = await mountUpload()
    await chooseFiles(wrapper, ['a.pdf', 'b.pdf'])
    await click('upload')
    expect(wrapper.findComponent(PasswordDialog).props('open')).toBe(true)
    await type('password-field', 'shared')
    await click('password-submit')

    expect(wrapper.findComponent(PasswordDialog).props('open')).toBe(false)
    expect(api.calls('POST', '/api/statements/upload').map((r) => r.form!.get('password'))).toEqual([null, 'shared', null, 'shared'])
    expect(document.querySelectorAll('[data-test="upload-result"]')).toHaveLength(2)
    wrapper.unmount()
  })

  it('closes the results by itself when nothing failed, counting duplicates as skipped', async () => {
    const duplicate = { status: 409, body: { status: 409, message: 'This statement has already been uploaded' } }
    fakeApi(routes([{ status: 201, body: done }, duplicate]))
    const wrapper = await mountUpload()
    await chooseFiles(wrapper, ['a.pdf', 'b.pdf'])
    vi.useFakeTimers()
    try {
      await click('upload')
      expect(byTest('upload-summary')!.textContent).toContain('Imported 1 statement · 42 transactions · 1 already uploaded')
      expect(byTest('upload-error')!.textContent).toContain('Already uploaded')
      await vi.runOnlyPendingTimersAsync()
      expect(byTest('upload-summary')).toBeNull()
    } finally {
      vi.useRealTimers()
    }
    wrapper.unmount()
  })

  it('keeps failures until removed, one by one or all at once', async () => {
    const unsupported = { status: 422, body: { status: 422, message: 'Unsupported statement layout' } }
    fakeApi(routes([{ status: 201, body: done }, unsupported, unsupported]))
    const wrapper = await mountUpload()
    await chooseFiles(wrapper, ['a.pdf', 'b.pdf', 'c.pdf'])
    await click('upload')
    expect(document.querySelectorAll('[data-test="remove-result"]')).toHaveLength(3)
    ;(document.querySelector('[data-test="remove-result"]') as HTMLElement).click()
    await settle()
    expect(document.querySelectorAll('[data-test="upload-result"]')).toHaveLength(0)
    expect(document.querySelectorAll('[data-test="upload-error"]')).toHaveLength(2)
    ;(byTest('upload-summary')!.querySelector('button[aria-label="Dismiss"]') as HTMLElement).click()
    await settle()
    expect(byTest('upload-summary')).toBeNull()
    wrapper.unmount()
  })

  it('can add another card when one already exists', async () => {
    fakeApi(routes({ status: 201, body: done }, { 'GET /api/credit-cards': { body: [{ id: 7, cardName: 'Ace' }] }, 'GET /api/banks': { body: [] } }))
    const wrapper = await mountUpload()
    await click('target-card')
    await click('add-another')
    expect(wrapper.findComponent(CardDialog).props('modelValue')).toBe(true)
    wrapper.unmount()
  })
})
