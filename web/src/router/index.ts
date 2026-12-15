import { createRouter, createWebHistory, type Router, type RouterHistory } from 'vue-router'
import type { Pinia } from 'pinia'
import AppShell from '@/layouts/AppShell.vue'
import { useAuthStore } from '@/stores/auth'
import { AUTH_CALLBACK, AUTH_LOGOUT, SIGN_IN, authRedirect } from './redirect'

/**
 * Every feature has its own view file under views/<feature>/, so feature
 * work only touches that folder (routes and navigation are fixed here).
 */
export const routes = [
  { path: SIGN_IN, name: 'sign-in', component: () => import('@/views/auth/SignInView.vue') },
  { path: AUTH_CALLBACK, name: 'auth-callback', component: () => import('@/views/auth/AuthCallbackView.vue') },
  { path: AUTH_LOGOUT, name: 'auth-logout', component: () => import('@/views/auth/SignedOutView.vue') },
  {
    path: '/',
    component: AppShell,
    children: [
      { path: '', name: 'home', component: () => import('@/views/home/HomeView.vue') },
      { path: 'upload', name: 'upload', component: () => import('@/views/statements/UploadView.vue') },
      { path: 'transactions', name: 'transactions', component: () => import('@/views/transactions/TransactionsView.vue') },
      { path: 'budgets', name: 'budgets', component: () => import('@/views/budgets/BudgetsView.vue') },
      { path: 'goals', name: 'goals', component: () => import('@/views/goals/GoalsView.vue') },
      { path: 'planner', name: 'planner', component: () => import('@/views/planner/PlannerView.vue') },
      { path: 'recurring', name: 'recurring', component: () => import('@/views/recurring/RecurringView.vue') },
      { path: 'accounts', name: 'accounts', component: () => import('@/views/accounts/AccountsView.vue') },
      { path: 'profile', name: 'profile', component: () => import('@/views/profile/ProfileView.vue') },
      { path: 'more', name: 'more', component: () => import('@/views/MoreView.vue') },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFoundView.vue') },
]

export function createAppRouter(pinia: Pinia, history: RouterHistory = createWebHistory()): Router {
  const router = createRouter({ history, routes })
  router.beforeEach((to) => {
    const auth = useAuthStore(pinia)
    return authRedirect(auth.status, to.path, to.fullPath, to.query.from) ?? true
  })
  return router
}
