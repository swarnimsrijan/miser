import { defineStore } from 'pinia'
import { computed, ref, shallowRef } from 'vue'
import type { User } from 'oidc-client-ts'
import type { AuthClient } from '@/core/auth/auth'
import type { AuthStatus } from '@/core/auth/redirect'

/** Session state the UI and router care about. Never exposes tokens to templates. */
export const useAuthStore = defineStore('auth', () => {
  const status = ref<AuthStatus>('initializing')
  const user = shallowRef<User | null>(null)
  const error = ref<string | null>(null)
  let client: AuthClient | null = null

  const displayName = computed(() => {
    const p = user.value?.profile
    return (p?.name as string | undefined) ?? (p?.preferred_username as string | undefined) ?? (p?.email as string | undefined) ?? ''
  })
  const email = computed(() => (user.value?.profile?.email as string | undefined) ?? '')

  function setUser(next: User | null) {
    user.value = next
    status.value = next ? 'signedIn' : 'signedOut'
  }

  async function init(authClient: AuthClient) {
    client = authClient
    client.onUserChanged(setUser)
    try {
      setUser(await client.getUser())
    } catch {
      setUser(null)
    }
  }

  function requireClient(): AuthClient {
    if (!client) throw new Error('Auth not initialised')
    return client
  }

  async function signIn(returnTo?: string) {
    error.value = null
    await requireClient().signIn(returnTo)
  }

  async function completeSignIn(): Promise<string | undefined> {
    try {
      const { user: u, returnTo } = await requireClient().completeSignIn()
      setUser(u)
      return returnTo
    } catch {
      error.value = 'Sign-in did not complete. Please try again.'
      setUser(null)
      return undefined
    }
  }

  async function signOut() {
    await requireClient().signOut()
  }

  /** The API rejected our token and refreshing didn't help: back to sign-in. */
  async function handleUnauthorized() {
    await client?.clearLocal()
    error.value = 'Your session expired. Please sign in again.'
    setUser(null)
  }

  async function clearLocal() {
    await client?.clearLocal()
    setUser(null)
  }

  /** A valid access token, refreshing if needed; null when signed out. */
  async function accessToken(forceRefresh = false): Promise<string | null> {
    if (!client) return null
    const u = forceRefresh ? await client.refresh() : await client.getUser()
    if (forceRefresh || u !== user.value) setUser(u)
    return u?.access_token ?? null
  }

  return { status, user, error, displayName, email, init, signIn, completeSignIn, signOut, handleUnauthorized, clearLocal, accessToken }
})
