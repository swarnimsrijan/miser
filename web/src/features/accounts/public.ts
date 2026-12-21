// Public API of the accounts feature: other features import from '@/features/accounts/public' only.
// (Kept out of index.ts, which the router loads eagerly, so these stay in lazily loaded chunks.)
export { default as AccountDialog } from './components/AccountDialog.vue'
export { default as CardDialog } from './components/CardDialog.vue'
export { accountLabel, cardLabel, type Account, type CreditCard } from './labels'
