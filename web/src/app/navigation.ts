import { mdiDotsHorizontal } from '@mdi/js'
import { features } from '@/features'
import type { NavEntry } from './feature'

export interface Destination extends NavEntry {
  path: string
}

/** Navigation entries, built from the feature list (see features/index.ts). */
export const destinations: Destination[] = features.flatMap((f) => (f.nav ? [{ path: `/${f.path}`, ...f.nav }] : []))

export const moreDestination: Destination = { path: '/more', label: 'More', icon: mdiDotsHorizontal }
