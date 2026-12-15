/** Paths reachable without a session. */
export const SIGN_IN = '/sign-in'
export const AUTH_CALLBACK = '/auth/callback'
export const AUTH_LOGOUT = '/auth/logout'

export function isPublicPath(path: string): boolean {
  return path === SIGN_IN || path.startsWith('/auth/')
}

/** Only same-app, path-absolute targets (no `//host`, schemes or auth paths). */
export function safeTarget(target: unknown): string | null {
  if (typeof target !== 'string' || target === '' || !target.startsWith('/') || target.startsWith('//')) return null
  if (target.includes('\\') || /^\/[^/]*:/.test(target)) return null
  try {
    const url = new URL(target, 'http://app.invalid')
    if (url.origin !== 'http://app.invalid' || isPublicPath(url.pathname)) return null
    return url.pathname + url.search + url.hash
  } catch {
    return null
  }
}

export type AuthStatus = 'initializing' | 'signedOut' | 'signedIn'

/**
 * The navigation guard as a pure function: returns where to go instead, or
 * null to continue. Signed-out users go to sign-in (remembering the target);
 * signed-in users skip the auth pages.
 */
export function authRedirect(status: AuthStatus, path: string, fullPath: string, from?: unknown): string | null {
  if (status === 'initializing') return null // App.vue shows a splash until init finishes
  if (status === 'signedOut') {
    if (isPublicPath(path)) return null
    const back = safeTarget(fullPath)
    return back && back !== '/' ? `${SIGN_IN}?from=${encodeURIComponent(back)}` : SIGN_IN
  }
  if (path === SIGN_IN) return safeTarget(from) ?? '/'
  return null
}
