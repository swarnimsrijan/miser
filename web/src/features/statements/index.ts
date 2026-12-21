import { mdiTrayArrowUp } from '@mdi/js'
import { defineFeature } from '@/app/feature'

export default defineFeature({
  name: 'upload',
  path: 'upload',
  component: () => import('./UploadView.vue'),
  nav: { label: 'Upload', icon: mdiTrayArrowUp, primary: true },
})
