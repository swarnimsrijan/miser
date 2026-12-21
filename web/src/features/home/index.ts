import { mdiHomeOutline } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'home',
  path: '',
  component: () => import('./HomeView.vue'),
  nav: { label: 'Home', icon: mdiHomeOutline, primary: true },
})
