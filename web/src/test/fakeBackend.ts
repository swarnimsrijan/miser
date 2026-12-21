import { flushPromises } from '@vue/test-utils'
import { createMiserClient, setApi, type TokenSource } from '@/core/api/client'

// jsdom has no visualViewport; Vuetify's menu/dialog positioning reads it.
// (Kept here rather than in the shared test-setup.ts.)
if (!('visualViewport' in globalThis)) {
  const viewport = Object.assign(new EventTarget(), { width: 1024, height: 768, offsetLeft: 0, offsetTop: 0, pageLeft: 0, pageTop: 0, scale: 1 })
  ;(globalThis as { visualViewport?: unknown }).visualViewport = viewport
}

/** A request the fake backend saw (body already read). */
export interface SeenRequest {
  method: string
  url: URL
  json?: unknown
  form?: FormData
}

type Reply = { status?: number; body?: unknown } | ((req: SeenRequest) => { status?: number; body?: unknown })

/**
 * Fake backend: `routes['GET /api/accounts'] = { body: [...] }`. A route may be an array to
 * answer successive calls differently (the last entry repeats). Unknown routes answer 404.
 */
export function fakeApi(routes: Record<string, Reply | Reply[]>) {
  const requests: SeenRequest[] = []
  const counts = new Map<string, number>()
  const tokens: TokenSource = { accessToken: async () => 'test-token', handleUnauthorized: async () => {} }
  const fetchFn = (async (req: Request) => {
    const url = new URL(req.url)
    const seen: SeenRequest = { method: req.method, url }
    const type = req.headers.get('Content-Type') ?? ''
    if (type.includes('multipart/form-data')) seen.form = await req.formData()
    else if (type.includes('json')) seen.json = await req.json()
    requests.push(seen)
    const key = `${req.method} ${url.pathname}`
    const route = routes[key]
    if (!route) return new Response(JSON.stringify({ status: 404, message: `No fake for ${key}` }), { status: 404, headers: { 'Content-Type': 'application/json' } })
    const n = counts.get(key) ?? 0
    counts.set(key, n + 1)
    const entry = Array.isArray(route) ? route[Math.min(n, route.length - 1)]! : route
    const { status = 200, body } = typeof entry === 'function' ? entry(seen) : entry
    if (status === 204 || body === undefined) return new Response(null, { status })
    return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
  }) as typeof fetch
  setApi(createMiserClient(tokens, 'http://api.test', fetchFn))
  return {
    requests,
    calls: (method: string, path: string) => requests.filter((r) => r.method === method && r.url.pathname === path),
  }
}

/** Waits for pending fetches, promise chains and re-renders. */
export async function settle() {
  for (let i = 0; i < 5; i++) await flushPromises()
}

/** Teleported dialogs render into document.body, outside the wrapper. */
export function byTest(name: string): HTMLElement | null {
  return document.body.querySelector(`[data-test="${name}"]`)
}

export async function click(name: string) {
  const el = byTest(name)
  if (!el) throw new Error(`no [data-test="${name}"]`)
  const target = el.tagName === 'BUTTON' || el.tagName === 'INPUT' ? el : (el.querySelector('button') ?? el)
  target.click()
  await settle()
}

/** Types into the <input> inside a Vuetify field. */
export async function type(name: string, value: string) {
  const el = byTest(name)
  const input = (el?.tagName === 'INPUT' ? el : el?.querySelector('input')) as HTMLInputElement | null
  if (!input) throw new Error(`no input in [data-test="${name}"]`)
  input.value = value
  input.dispatchEvent(new Event('input', { bubbles: true }))
  await settle()
}
