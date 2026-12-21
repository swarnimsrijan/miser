import { createRouter, createWebHistory, type Router, type RouterHistory } from 'vue-router'
import type { Pinia } from 'pinia'
import AppShell from '@/app/AppShell.vue'
import { useAuthStore } from '@/core/stores/auth'
import { AUTH_CALLBACK, AUTH_LOGOUT, SIGN_IN, authRedirect } from './redirect'

/**
 * Every feature has its own view file under views/<feature>/, so feature
 * work only touches that folder (routes and navigation are fixed here).
 */
export const routes = [
  { path: SIGN_IN, name: 'sign-in', component: () => import('@/features/auth/SignInView.vue') },
  { path: AUTH_CALLBACK, name: 'auth-callback', component: () => import('@/features/auth/AuthCallbackView.vue') },
  { path: AUTH_LOGOUT, name: 'auth-logout', component: () => import('@/features/auth/SignedOutView.vue') },
  {
    path: '/',
    component: AppShell,
    children: [
      { path: '', name: 'home', component: () => import('@/features/home/HomeView.vue') },
      { path: 'upload', name: 'upload', component: () => import('@/features/statements/UploadView.vue') },
      { path: 'transactions', name: 'transactions', component: () => import('@/features/transactions/TransactionsView.vue') },
      { path: 'budgets', name: 'budgets', component: () => import('@/features/budgets/BudgetsView.vue') },
      { path: 'goals', name: 'goals', component: () => import('@/features/goals/GoalsView.vue') },
      { path: 'planner', name: 'planner', component: () => import('@/features/planner/PlannerView.vue') },
      { path: 'recurring', name: 'recurring', component: () => import('@/features/recurring/RecurringView.vue') },
      { path: 'accounts', name: 'accounts', component: () => import('@/features/accounts/AccountsView.vue') },
      { path: 'profile', name: 'profile', component: () => import('@/features/profile/ProfileView.vue') },
      { path: 'more', name: 'more', component: () => import('@/app/MoreView.vue') },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/app/NotFoundView.vue') },
]

export function createAppRouter(pinia: Pinia, history: RouterHistory = createWebHistory()): Router {
  const router = createRouter({ history, routes })
  router.beforeEach((to) => {
    const auth = useAuthStore(pinia)
    return authRedirect(auth.status, to.path, to.fullPath, to.query.from) ?? true
  })
  return router
}
