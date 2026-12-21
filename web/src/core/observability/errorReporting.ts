import type { App } from 'vue'
import type { Breadcrumb, ErrorEvent } from '@sentry/vue'

/**
 * Error reporting to a self-hosted GlitchTip (Sentry protocol). Off unless a
 * DSN is baked in at build time (VITE_SENTRY_DSN); the SDK is only downloaded
 * when it's on. In production, events go to VITE_SENTRY_TUNNEL ("/errors-tunnel"
 * on our own origin), which Caddy forwards to GlitchTip on the private network,
 * so the CSP stays connect-src 'self' and GlitchTip needs no public address.
 */
export interface ErrorReportingConfig {
  dsn: string
  tunnel?: string
  environment: string
  release?: string
}

export function errorReportingConfig(env: ImportMetaEnv = import.meta.env): ErrorReportingConfig | null {
  const dsn = env.VITE_SENTRY_DSN?.trim()
  if (!dsn) return null
  return {
    dsn,
    tunnel: env.VITE_SENTRY_TUNNEL?.trim() || undefined,
    environment: env.VITE_SENTRY_ENVIRONMENT?.trim() || 'production',
    release: env.VITE_APP_VERSION ? `miser-web@${env.VITE_APP_VERSION}` : undefined,
  }
}

const SENSITIVE_HEADERS = new Set(['authorization', 'cookie', 'set-cookie', 'proxy-authorization', 'x-api-key'])

function stripQuery(url: unknown): unknown {
  if (typeof url !== 'string') return url
  const cut = url.search(/[?#]/)
  return cut === -1 ? url : url.slice(0, cut)
}

/** Removes credentials, bodies, query strings and user identity before an event leaves the browser. */
export function scrubEvent(event: ErrorEvent): ErrorEvent {
  if (event.request) {
    const headers = event.request.headers ?? {}
    event.request = {
      url: stripQuery(event.request.url) as string | undefined,
      method: event.request.method,
      headers: Object.fromEntries(Object.entries(headers).filter(([k]) => !SENSITIVE_HEADERS.has(k.toLowerCase()))),
    }
  }
  delete event.user
  delete event.server_name
  if (event.breadcrumbs) event.breadcrumbs = event.breadcrumbs.map(scrubBreadcrumb).filter((b): b is Breadcrumb => b !== null)
  return event
}

/** Drops console breadcrumbs (they may echo data) and query strings from fetch/navigation URLs. */
export function scrubBreadcrumb(crumb: Breadcrumb): Breadcrumb | null {
  if (crumb.category === 'console') return null
  if (crumb.data) {
    const data = { ...crumb.data }
    for (const key of ['url', 'from', 'to']) if (key in data) data[key] = stripQuery(data[key])
    crumb.data = data
  }
  return crumb
}

/** Initialises reporting if configured. Returns whether it is on. */
export async function initErrorReporting(app: App, config: ErrorReportingConfig | null = errorReportingConfig()): Promise<boolean> {
  if (!config) return false
  const Sentry = await import('@sentry/vue')
  Sentry.init({
    app,
    dsn: config.dsn,
    tunnel: config.tunnel,
    environment: config.environment,
    release: config.release,
    // Sentry 11: collect no user info, cookies, headers, bodies or query params.
    dataCollection: { userInfo: false, cookies: false, httpHeaders: false, httpBodies: [], urlQueryParams: false },
    tracesSampleRate: 0,
    beforeSend: scrubEvent,
    beforeBreadcrumb: (crumb) => scrubBreadcrumb(crumb),
  })
  return true
}
