import { mdiBankOutline } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'accounts',
  path: 'accounts',
  component: () => import('./AccountsView.vue'),
  nav: { label: 'Accounts', icon: mdiBankOutline },
})

