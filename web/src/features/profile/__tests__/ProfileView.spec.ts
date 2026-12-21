import { defineComponent, h, nextTick } from 'vue'
import { flushPromises } from '@vue/test-utils'
import { VApp } from 'vuetify/components'
import type { User } from 'oidc-client-ts'
import { createMiserClient, setApi, type TokenSource } from '@/core/api/client'
import type { AuthClient } from '@/core/auth/auth'
import { useAuthStore } from '@/core/stores/auth'
import { usePreferencesStore } from '@/core/stores/preferences'
import { mountWithApp } from '@/test/mount'
import ProfileView from '../ProfileView.vue'
import { exportData, exportFileName } from '../profile'

const tokens: TokenSource = { accessToken: async () => 't', handleUnauthorized: async () => {} }
const zip = new Uint8Array([0x50, 0x4b, 0x03, 0x04, 0x00, 0xff, 0x80, 0x7f, 1, 2, 3]) // "PK.." + non-UTF-8 bytes
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })

interface Fake {
  me?: Response
  export?: () => Response
  delete?: () => Response
}

/** Fake backend for /api/me*; records every request. */
function fakeClient(fake: Fake = {}) {
  const requests: Request[] = []
  const fetchFn = (async (r: Request) => {
    requests.push(r)
    const { pathname } = new URL(r.url)
    if (pathname === '/api/me/export' && r.method === 'GET') return fake.export?.() ?? new Response(zip, { status: 200 })
    if (pathname === '/api/me' && r.method === 'DELETE') return fake.delete?.() ?? new Response(null, { status: 204 })
    if (pathname === '/api/me' && r.method === 'GET') return fake.me ?? json({ id: 1, email: 'test.user@example.com', name: 'Test User' })
    return json({ status: 404, message: 'Not found' }, 404)
  }) as typeof fetch
  const client = createMiserClient(tokens, 'http://api', fetchFn)
  return { client, requests }
}

const zipResponse = (disposition?: string) => () =>
  new Response(zip, { status: 200, headers: { 'Content-Type': 'application/zip', ...(disposition ? { 'Content-Disposition': disposition } : {}) } })

const Host = defineComponent({ render: () => h(VApp, () => h(ProfileView)) })

async function mountProfile(fake: Fake = {}) {
  const { client, requests } = fakeClient(fake)
  setApi(client)
  const { wrapper, router } = await mountWithApp(Host, { attachTo: document.body }, '/profile')
  const authClient = {
    getUser: async () => ({ profile: { sub: 'u1' }, access_token: 'fake-access-token' }) as unknown as User,
    onUserChanged() {},
    signIn: vi.fn(async () => {}),
    signOut: vi.fn(async () => {}),
    clearLocal: vi.fn(async () => {}),
    refresh: async () => null,
    completeSignIn: async () => ({ user: null, returnTo: undefined }),
  }
  const auth = useAuthStore()
  await auth.init(authClient as unknown as AuthClient)
  await flushPromises()
  return { wrapper, router, requests, auth, authClient }
}

const body = () => document.body
const q = <T extends Element = HTMLElement>(sel: string) => body().querySelector<T>(sel)

async function settle() {
  await flushPromises()
  await nextTick()
}

// jsdom has no visualViewport, which Vuetify overlays (dialogs, snackbars) read.
// Stubbed here rather than in the shared test-setup.ts.
const w = window as unknown as { visualViewport?: unknown }
w.visualViewport ??= {
  width: 1024, height: 768, offsetLeft: 0, offsetTop: 0, pageLeft: 0, pageTop: 0, scale: 1,
  addEventListener() {}, removeEventListener() {},
}

afterEach(() => {
  document.body.innerHTML = ''
  vi.restoreAllMocks()
})

describe('exportFileName', () => {
  const now = new Date(2026, 11, 16)
  it('uses a plain server .zip name', () => {
    expect(exportFileName('attachment; filename="miser-export-2026-11-30.zip"', now)).toBe('miser-export-2026-11-30.zip')
    expect(exportFileName('attachment; filename=export_v1.2.zip', now)).toBe('export_v1.2.zip')
  })
  it.each([
    'attachment; filename="../../etc/passwd.zip"',
    'attachment; filename="dir/evil.zip"',
    'attachment; filename="run.exe"',
    'attachment; filename="a b.zip"',
    'attachment; filename="x.zip.exe"',
    'inline',
    '',
    null,
  ])('rejects %j and falls back to a dated name', (disposition) => {
    expect(exportFileName(disposition, now)).toBe('miser-export-2026-12-16.zip')
  })
})

describe('exportData', () => {
  it('requests the ZIP with includeFiles and saves the bytes unchanged under the server name', async () => {
    const { client, requests } = fakeClient({ export: zipResponse('attachment; filename="miser-export-2026-11-30.zip"') })
    const save = vi.fn()
    const name = await exportData(client, true, save)
    expect(name).toBe('miser-export-2026-11-30.zip')
    expect(new URL(requests[0]!.url).searchParams.get('includeFiles')).toBe('true')
    const [savedName, blob] = save.mock.calls[0] as [string, Blob]
    expect(savedName).toBe('miser-export-2026-11-30.zip')
    expect(new Uint8Array(await blob.arrayBuffer())).toEqual(zip)
  })

  it('ignores an unsafe server name', async () => {
    const { client } = fakeClient({ export: zipResponse('attachment; filename="../evil.zip"') })
    const save = vi.fn()
    expect(await exportData(client, false, save, new Date(2026, 0, 5))).toBe('miser-export-2026-01-05.zip')
    expect(save).toHaveBeenCalledWith('miser-export-2026-01-05.zip', expect.anything())
  })

  it('throws the server message and saves nothing on failure', async () => {
    const { client } = fakeClient({ export: () => json({ status: 500, message: 'Export failed' }, 500) })
    const save = vi.fn()
    await expect(exportData(client, false, save)).rejects.toMatchObject({ status: 500, message: 'Export failed' })
    expect(save).not.toHaveBeenCalled()
  })
})

describe('ProfileView', () => {
  it('shows the name and email from /api/me and the connection info', async () => {
    const { wrapper } = await mountProfile()
    expect(wrapper.find('[data-test="me-card"]').text()).toContain('Test User')
    expect(wrapper.find('[data-test="me-card"]').text()).toContain('test.user@example.com')
    expect(wrapper.text()).toContain('API: http://localhost:8080')
    expect(wrapper.text()).toContain('Identity provider: http://localhost:8180/realms/miser')
  })

  it('downloads the export via an object URL under the server file name', async () => {
    const blobs: Blob[] = []
    const created = vi.fn((b: Blob) => {
      blobs.push(b)
      return 'blob:miser/1'
    })
    URL.createObjectURL = created as typeof URL.createObjectURL
    URL.revokeObjectURL = vi.fn()
    const clicked: Array<{ href: string; download: string }> = []
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function (this: HTMLAnchorElement) {
      clicked.push({ href: this.href, download: this.download })
    })
    const { wrapper, requests } = await mountProfile({ export: zipResponse('attachment; filename="miser-export-2026-11-30.zip"') })

    await wrapper.find('[data-test="export-include-files"] input').setValue(true)
    await wrapper.find('[data-test="export-button"]').trigger('click')
    await settle()

    expect(new URL(requests.find((r) => r.url.includes('/export'))!.url).searchParams.get('includeFiles')).toBe('true')
    expect(clicked).toEqual([{ href: 'blob:miser/1', download: 'miser-export-2026-11-30.zip' }])
    expect(new Uint8Array(await blobs[0]!.arrayBuffer())).toEqual(zip)
    expect(body().textContent).toContain('Saved miser-export-2026-11-30.zip')
  })

  it('updates the theme preference from the toggle', async () => {
    const { wrapper } = await mountProfile()
    const prefs = usePreferencesStore()
    await wrapper.find('[data-test="theme-dark"]').trigger('click')
    expect(prefs.theme).toBe('dark')
    await wrapper.find('[data-test="theme-light"]').trigger('click')
    expect(prefs.theme).toBe('light')
    await wrapper.find('[data-test="theme-system"]').trigger('click')
    expect(prefs.theme).toBe('system')
  })

  it('signs out only after confirming', async () => {
    const { wrapper, authClient } = await mountProfile()
    await wrapper.find('[data-test="sign-out-button"]').trigger('click')
    await settle()
    expect(authClient.signOut).not.toHaveBeenCalled()
    const confirm = [...body().querySelectorAll('.v-dialog button')].find((b) => b.textContent?.trim() === 'Sign out') as HTMLElement
    confirm.click()
    await settle()
    expect(authClient.signOut).toHaveBeenCalledOnce()
  })

  async function openDelete(fake: Fake = {}) {
    const mounted = await mountProfile(fake)
    await mounted.wrapper.find('[data-test="delete-account-button"]').trigger('click')
    await settle()
    const field = q<HTMLInputElement>('[data-test="delete-confirm-field"] input')!
    const button = q<HTMLButtonElement>('[data-test="delete-confirm-button"]')!
    const type = async (text: string) => {
      field.value = text
      field.dispatchEvent(new Event('input'))
      await settle()
    }
    return { ...mounted, field, button, type }
  }

  it('keeps Delete disabled until DELETE is typed exactly', async () => {
    const { button, type, requests } = await openDelete()
    expect(button.disabled).toBe(true)
    for (const wrong of ['delete', 'DELET', 'DELETE ', ' DELETE', 'DELETED']) {
      await type(wrong)
      expect(button.disabled, wrong).toBe(true)
    }
    await type('DELETE')
    expect(button.disabled).toBe(false)
    expect(requests.some((r) => r.method === 'DELETE')).toBe(false)
  })

  it('on success clears the local session (no remote logout) and goes to /sign-in', async () => {
    const { button, type, router, requests, authClient, auth } = await openDelete()
    await type('DELETE')
    button.click()
    await settle()
    expect(requests.filter((r) => r.method === 'DELETE').map((r) => new URL(r.url).pathname)).toEqual(['/api/me'])
    expect(authClient.clearLocal).toHaveBeenCalledOnce()
    expect(authClient.signOut).not.toHaveBeenCalled()
    expect(auth.status).toBe('signedOut')
    // The sign-in route is lazy-loaded, so navigation settles after the import.
    await vi.waitFor(() => expect(router.currentRoute.value.path).toBe('/sign-in'))
  })

  it('on failure keeps the session and shows the server message', async () => {
    const message = 'Your data was not fully deleted. Please try again. (identity provider unavailable)'
    const { button, type, router, authClient, auth } = await openDelete({
      delete: () => json({ status: 502, code: 'IDENTITY_DELETE_FAILED', message }, 502),
    })
    await type('DELETE')
    button.click()
    await settle()
    expect(authClient.clearLocal).not.toHaveBeenCalled()
    expect(authClient.signOut).not.toHaveBeenCalled()
    expect(auth.status).toBe('signedIn')
    await new Promise((r) => setTimeout(r, 50))
    expect(router.currentRoute.value.path).toBe('/profile')
    expect(q('[data-test="delete-error"]')?.textContent).toContain(message)
  })
})
