import { authRedirect, safeTarget } from '@/core/auth/redirect'

describe('safeTarget', () => {
  it('accepts same-app paths only', () => {
    expect(safeTarget('/budgets?month=2025-04')).toBe('/budgets?month=2025-04')
    for (const bad of ['//evil.com', 'https://evil.com', '/\\evil.com', 'javascript:alert(1)', '/sign-in', '/auth/callback', '', 42]) {
      expect(safeTarget(bad)).toBeNull()
    }
  })
})

describe('authRedirect', () => {
  it('sends signed-out users to sign-in, remembering where they were', () => {
    expect(authRedirect('signedOut', '/budgets', '/budgets?month=2025-04')).toBe('/sign-in?from=%2Fbudgets%3Fmonth%3D2025-04')
    expect(authRedirect('signedOut', '/', '/')).toBe('/sign-in')
    expect(authRedirect('signedOut', '/sign-in', '/sign-in')).toBeNull()
    expect(authRedirect('signedOut', '/auth/callback', '/auth/callback?code=x')).toBeNull()
  })
  it('lets signed-in users through and skips the sign-in page', () => {
    expect(authRedirect('signedIn', '/budgets', '/budgets')).toBeNull()
    expect(authRedirect('signedIn', '/sign-in', '/sign-in', '/goals')).toBe('/goals')
    expect(authRedirect('signedIn', '/sign-in', '/sign-in', '//evil.com')).toBe('/')
  })
})
