// Public API of the home feature: other features import from '@/features/home/public' only.
// (Kept out of index.ts, which the router loads eagerly, so these stay in lazily loaded chunks.)
export { default as CategoryTree } from './components/CategoryTree.vue'
export { default as MethodBreakdown } from './components/MethodBreakdown.vue'
export { default as PeriodBars, type BarPoint } from './components/PeriodBars.vue'
export { default as SourceBreakdown } from './components/SourceBreakdown.vue'
export { default as StatTile } from './components/StatTile.vue'
export { default as UpiBreakdown } from './components/UpiBreakdown.vue'
