import { mdiCalendarRange } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'explore',
  path: 'explore',
  component: () => import('./ExploreView.vue'),
  nav: { label: 'Any period', icon: mdiCalendarRange },
})
