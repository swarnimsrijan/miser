import { createMiserClient, setApi } from '@/core/api/client'

export interface SeenRequest {
  method: string
  path: string
  search: URLSearchParams
  body: unknown
}

type Handler = (req: SeenRequest) => unknown

/**
 * Installs an API client backed by a fake fetch. `routes` maps "METHOD /path" to a
 * JSON body (or a function of the request). Every request is recorded in `seen`.
 */
export function installFakeApi(routes: Record<string, unknown | Handler>) {
  const seen: SeenRequest[] = []
  const fetchFn = async (request: Request) => {
    const url = new URL(request.url)
    const text = await request.text()
    const req: SeenRequest = { method: request.method, path: url.pathname, search: url.searchParams, body: text ? JSON.parse(text) : undefined }
    seen.push(req)
    const route = routes[`${req.method} ${req.path}`]
    if (route === undefined) return new Response(JSON.stringify({ status: 404, message: 'no route' }), { status: 404, headers: { 'Content-Type': 'application/json' } })
    const data = typeof route === 'function' ? (route as Handler)(req) : route
    if (data === null) return new Response(null, { status: 204 })
    return new Response(JSON.stringify(data), { status: 200, headers: { 'Content-Type': 'application/json' } })
  }
  const tokens = { accessToken: async () => 'test-token', handleUnauthorized: async () => {} }
  setApi(createMiserClient(tokens, 'http://api.test', fetchFn as unknown as typeof fetch))
  return seen
}

/** Waits for pending promises and Vue re-renders. */
export async function settle() {
  for (let i = 0; i < 5; i++) await new Promise((r) => setTimeout(r, 0))
}

/** jsdom has no visualViewport, which Vuetify overlays (dialogs, menus) read. */
export function stubVisualViewport() {
  if (!('visualViewport' in globalThis) || !globalThis.visualViewport) {
    const target = new EventTarget()
    vi.stubGlobal('visualViewport', Object.assign(target, { width: 1024, height: 768, offsetLeft: 0, offsetTop: 0, pageLeft: 0, pageTop: 0, scale: 1 }))
  }
}
