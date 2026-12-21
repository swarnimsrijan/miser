import createClient, { type Client } from 'openapi-fetch'
import type { paths } from './schema'
import { apiErrorFrom, toApiError } from './errors'
import { config } from '@/core/config'

export type MiserClient = Client<paths>

export interface TokenSource {
  /** Current access token (refreshing if about to expire), or null when signed out. */
  accessToken(forceRefresh?: boolean): Promise<string | null>
  /** Called when the API still says 401 after a forced refresh. */
  handleUnauthorized(): Promise<void>
}

/**
 * fetch wrapper: adds the bearer token, and on 401 refreshes once and retries.
 * The request is cloned before sending so multipart bodies can be re-sent.
 * Never logs requests, headers or bodies (they carry tokens and statement passwords).
 */
export function authFetch(tokens: TokenSource, baseFetch: typeof fetch = (...a) => globalThis.fetch(...a)) {
  return async (input: Request): Promise<Response> => {
    const retry = input.clone()
    const token = await tokens.accessToken()
    const first = await baseFetch(withToken(input, token))
    if (first.status !== 401) return first
    const fresh = await tokens.accessToken(true)
    if (!fresh) {
      await tokens.handleUnauthorized()
      return first
    }
    const second = await baseFetch(withToken(retry, fresh))
    if (second.status === 401) await tokens.handleUnauthorized()
    return second
  }
}

function withToken(request: Request, token: string | null): Request {
  if (!token) return request
  const headers = new Headers(request.headers)
  headers.set('Authorization', `Bearer ${token}`)
  return new Request(request, { headers })
}

export function createMiserClient(tokens: TokenSource, baseUrl = config.apiBaseUrl, baseFetch?: typeof fetch): MiserClient {
  return createClient<paths>({ baseUrl, fetch: authFetch(tokens, baseFetch) })
}

/**
 * Unwraps an openapi-fetch result: returns `data`, throws ApiError otherwise.
 *   const me = await unwrap(api.GET('/api/me'))
 */
export async function unwrap<T>(
  call: Promise<{ data?: T; error?: unknown; response: Response }>,
): Promise<T> {
  let result: { data?: T; error?: unknown; response: Response }
  try {
    result = await call
  } catch (e) {
    throw toApiError(e)
  }
  if (!result.response.ok) throw apiErrorFrom(result.response.status, result.error)
  return result.data as T
}

let instance: MiserClient | null = null

/** App-wide client (set once in main.ts). */
export function setApi(client: MiserClient) {
  instance = client
}

export function useApi(): MiserClient {
  if (!instance) throw new Error('API client not initialised')
  return instance
}
