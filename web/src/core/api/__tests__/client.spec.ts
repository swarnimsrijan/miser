import { authFetch, createMiserClient, unwrap, type TokenSource } from '@/core/api/client'
import { ApiError } from '@/core/api/errors'

function tokens(sequence: Array<string | null>) {
  const calls: boolean[] = []
  let unauthorized = 0
  const source: TokenSource = {
    async accessToken(force = false) {
      calls.push(force)
      return (force ? sequence[1] : sequence[0]) ?? null
    },
    async handleUnauthorized() {
      unauthorized++
    },
  }
  return { source, calls, get unauthorized() { return unauthorized } }
}

describe('authFetch', () => {
  it('adds the bearer token', async () => {
    const seen: string[] = []
    const fetchFn = vi.fn(async (r: Request) => {
      seen.push(r.headers.get('Authorization') ?? '')
      return new Response('{}', { status: 200 })
    })
    await authFetch(tokens(['t1']).source, fetchFn as unknown as typeof fetch)(new Request('http://x/api/me'))
    expect(seen).toEqual(['Bearer t1'])
  })

  it('refreshes once on 401 and re-sends the same multipart body', async () => {
    const bodies: string[] = []
    const auths: string[] = []
    const fetchFn = vi.fn(async (r: Request) => {
      auths.push(r.headers.get('Authorization') ?? '')
      bodies.push(await r.text())
      return new Response(null, { status: auths.length === 1 ? 401 : 201 })
    })
    const t = tokens(['old', 'new'])
    const form = new FormData()
    form.append('password', 'pdf-pass')
    const res = await authFetch(t.source, fetchFn as unknown as typeof fetch)(new Request('http://x/upload', { method: 'POST', body: form }))
    expect(res.status).toBe(201)
    expect(auths).toEqual(['Bearer old', 'Bearer new'])
    expect(bodies[1]).toContain('pdf-pass')
    expect(bodies[1]).toBe(bodies[0])
    expect(t.unauthorized).toBe(0)
  })

  it('signs out locally when refresh fails', async () => {
    const t = tokens(['old', null])
    const res = await authFetch(t.source, (async () => new Response(null, { status: 401 })) as typeof fetch)(new Request('http://x/api/me'))
    expect(res.status).toBe(401)
    expect(t.unauthorized).toBe(1)
  })
})

describe('unwrap', () => {
  it('returns data or throws ApiError with the server message and code', async () => {
    const api = createMiserClient(tokens(['t']).source, 'http://x', (async (r: Request) =>
      r.url.endsWith('/api/me')
        ? new Response(JSON.stringify({ id: 1, email: 'a@b.c', name: 'A' }), { status: 200, headers: { 'Content-Type': 'application/json' } })
        : new Response(JSON.stringify({ status: 422, message: 'Statement is password protected', code: 'PASSWORD_REQUIRED' }), { status: 422, headers: { 'Content-Type': 'application/json' } })) as typeof fetch)

    expect((await unwrap(api.GET('/api/me'))).email).toBe('a@b.c')
    await expect(unwrap(api.GET('/api/statements'))).rejects.toMatchObject({ status: 422, code: 'PASSWORD_REQUIRED', message: 'Statement is password protected' })
    await expect(unwrap(Promise.reject(new TypeError('fetch failed')))).rejects.toBeInstanceOf(ApiError)
  })
})
