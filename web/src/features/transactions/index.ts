import { mdiFormatListBulleted } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'transactions',
  path: 'transactions',
  component: () => import('./TransactionsView.vue'),
  nav: { label: 'Transactions', icon: mdiFormatListBulleted, primary: true },
})
