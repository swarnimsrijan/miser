import type { RouteComponent } from 'vue-router'

/** How a feature appears in the navigation rail, bottom bar and More list. */
export interface NavEntry {
  label: string
  icon: string
  /** Shown in the phone bottom bar (the rest live under More). */
  primary?: boolean
}

/**
 * A screen of the signed-in app. Each feature folder exports one from its
 * index.ts; features/index.ts lists them in navigation order, and the router
 * and navigation are built from that list. Adding a screen = a new folder plus
 * one line there.
 */
export interface Feature {
  /** Route name. */
  name: string
  /** Path under the app shell, without the leading slash ('' for home). */
  path: string
  /** Lazily loaded so each screen is its own chunk. */
  component: () => Promise<RouteComponent | { default: RouteComponent }>
  /** Omit for screens reached only by link. */
  nav?: NavEntry
}

export const defineFeature = (feature: Feature): Feature => feature
