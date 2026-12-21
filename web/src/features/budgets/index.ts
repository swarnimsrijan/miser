import { mdiWalletOutline } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'budgets',
  path: 'budgets',
  component: () => import('./BudgetsView.vue'),
  nav: { label: 'Budgets', icon: mdiWalletOutline, primary: true },
})
