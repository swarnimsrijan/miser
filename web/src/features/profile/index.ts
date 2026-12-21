import { mdiAccountCircle } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'profile',
  path: 'profile',
  component: () => import('./ProfileView.vue'),
  nav: { label: 'Profile', icon: mdiAccountCircle },
})
