import type { ErrorEvent } from '@sentry/vue'
import { errorReportingConfig, scrubBreadcrumb, scrubEvent } from '@/core/observability/errorReporting'

describe('errorReportingConfig', () => {
  it('is off without a DSN', () => {
    expect(errorReportingConfig({} as ImportMetaEnv)).toBeNull()
    expect(errorReportingConfig({ VITE_SENTRY_DSN: '  ' } as ImportMetaEnv)).toBeNull()
  })
  it('picks up tunnel, environment and release', () => {
    expect(
      errorReportingConfig({ VITE_SENTRY_DSN: 'https://key@errors.example/3', VITE_SENTRY_TUNNEL: '/errors-tunnel', VITE_APP_VERSION: '0.1.0' } as ImportMetaEnv),
    ).toEqual({ dsn: 'https://key@errors.example/3', tunnel: '/errors-tunnel', environment: 'production', release: 'miser-web@0.1.0' })
  })
})

describe('scrubbing', () => {
  it('removes credentials, bodies, query strings and the user', () => {
    const event = {
      type: undefined,
      request: {
        url: 'https://miser.example.com/transactions?q=salary#x',
        method: 'GET',
        headers: { Authorization: 'Bearer eyJ.secret', Cookie: 's=1', Accept: 'application/json' },
        data: 'password=hunter2',
        cookies: { s: '1' },
        query_string: 'q=salary',
      },
      user: { email: 'user@example.com', ip_address: '203.0.113.9' },
      server_name: 'host',
      breadcrumbs: [
        { category: 'console', message: 'token=abc' },
        { category: 'fetch', data: { url: 'https://miser.example.com/api/transactions?q=salary', status_code: 200 } },
        { category: 'navigation', data: { from: '/budgets?month=2025-04', to: '/goals' } },
      ],
    } as unknown as ErrorEvent

    const out = scrubEvent(event)
    expect(out.request).toEqual({ url: 'https://miser.example.com/transactions', method: 'GET', headers: { Accept: 'application/json' } })
    expect(out.user).toBeUndefined()
    expect(out.server_name).toBeUndefined()
    expect(out.breadcrumbs).toHaveLength(2)
    expect(out.breadcrumbs?.[0]?.data?.url).toBe('https://miser.example.com/api/transactions')
    expect(out.breadcrumbs?.[1]?.data).toEqual({ from: '/budgets', to: '/goals' })
    expect(JSON.stringify(out)).not.toMatch(/hunter2|eyJ\.secret|salary|user@example\.com/)
  })

  it('drops console breadcrumbs', () => {
    expect(scrubBreadcrumb({ category: 'console', message: 'x' })).toBeNull()
  })
})
