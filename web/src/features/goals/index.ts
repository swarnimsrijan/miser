import { mdiFlagCheckered } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'goals',
  path: 'goals',
  component: () => import('./GoalsView.vue'),
  nav: { label: 'Goals', icon: mdiFlagCheckered },
})
