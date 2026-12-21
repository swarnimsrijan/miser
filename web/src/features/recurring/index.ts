import { mdiCalendarSync } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'recurring',
  path: 'recurring',
  component: () => import('./RecurringView.vue'),
  nav: { label: 'Recurring', icon: mdiCalendarSync },
})
