import { createRouter, createWebHistory, type Router, type RouterHistory } from 'vue-router'
import type { Pinia } from 'pinia'
import AppShell from './AppShell.vue'
import { useAuthStore } from '@/core/stores/auth'
import { features } from '@/features'
import { authRoutes } from '@/features/auth'
import { authRedirect } from '@/core/auth/redirect'

/** Public auth routes, then every feature inside the app shell (see features/index.ts). */
export const routes = [
  ...authRoutes,
  {
    path: '/',
    component: AppShell,
    children: [
      ...features.map((f) => ({ path: f.path, name: f.name, component: f.component })),
      { path: 'more', name: 'more', component: () => import('./MoreView.vue') },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('./NotFoundView.vue') },
]

export function createAppRouter(pinia: Pinia, history: RouterHistory = createWebHistory()): Router {
  const router = createRouter({ history, routes })
  router.beforeEach((to) => {
    const auth = useAuthStore(pinia)
    return authRedirect(auth.status, to.path, to.fullPath, to.query.from) ?? true
  })
  return router
}
