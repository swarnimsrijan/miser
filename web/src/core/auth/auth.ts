import { User, UserManager, WebStorageStateStore, type UserManagerSettings } from 'oidc-client-ts'
import { config } from '@/core/config'
import { AUTH_CALLBACK, AUTH_LOGOUT } from '@/core/auth/redirect'

/**
 * Keycloak sign-in with the authorization code flow + PKCE (oidc-client-ts).
 * Tokens stay in sessionStorage (cleared when the tab closes) and are never
 * logged. The access token is refreshed with the refresh token before it expires.
 */
export interface AuthClient {
  getUser(): Promise<User | null>
  signIn(returnTo?: string): Promise<void>
  completeSignIn(): Promise<{ user: User; returnTo?: string }>
  signOut(): Promise<void>
  /** Drops the local session without contacting Keycloak (e.g. after account deletion). */
  clearLocal(): Promise<void>
  refresh(): Promise<User | null>
  onUserChanged(listener: (user: User | null) => void): void
}

export function oidcSettings(origin: string = window.location.origin): UserManagerSettings {
  return {
    authority: config.oidcIssuer,
    client_id: config.oidcClientId,
    redirect_uri: origin + AUTH_CALLBACK,
    post_logout_redirect_uri: origin + AUTH_LOGOUT,
    response_type: 'code',
    scope: 'openid profile email offline_access',
    automaticSilentRenew: true,
    userStore: new WebStorageStateStore({ store: window.sessionStorage }),
    stateStore: new WebStorageStateStore({ store: window.sessionStorage }),
  }
}

export function createAuthClient(manager: UserManager = new UserManager(oidcSettings())): AuthClient {
  return {
    async getUser() {
      const user = await manager.getUser()
      return user && !user.expired ? user : user?.refresh_token ? this.refresh() : null
    },
    signIn(returnTo) {
      return manager.signinRedirect({ state: returnTo ? { returnTo } : undefined })
    },
    async completeSignIn() {
      const user = await manager.signinRedirectCallback()
      const state = user.state as { returnTo?: string } | undefined
      return { user, returnTo: state?.returnTo }
    },
    async signOut() {
      const user = await manager.getUser()
      await manager.removeUser()
      await manager.signoutRedirect({ id_token_hint: user?.id_token })
    },
    async clearLocal() {
      await manager.removeUser()
    },
    async refresh() {
      try {
        return await manager.signinSilent()
      } catch {
        await manager.removeUser()
        return null
      }
    },
    onUserChanged(listener) {
      manager.events.addUserLoaded((u) => listener(u))
      manager.events.addUserUnloaded(() => listener(null))
      manager.events.addSilentRenewError(() => listener(null))
    },
  }
}
