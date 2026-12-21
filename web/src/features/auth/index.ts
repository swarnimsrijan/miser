import type { RouteRecordRaw } from 'vue-router'
import { AUTH_CALLBACK, AUTH_LOGOUT, SIGN_IN } from '@/core/auth/redirect'

/** Public routes, outside the app shell (no session needed). */
export const authRoutes: RouteRecordRaw[] = [
  { path: SIGN_IN, name: 'sign-in', component: () => import('./SignInView.vue') },
  { path: AUTH_CALLBACK, name: 'auth-callback', component: () => import('./AuthCallbackView.vue') },
  { path: AUTH_LOGOUT, name: 'auth-logout', component: () => import('./SignedOutView.vue') },
]
