import { mdiChartTimelineVariant } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'planner',
  path: 'planner',
  component: () => import('./PlannerView.vue'),
  nav: { label: 'Planner', icon: mdiChartTimelineVariant },
})
