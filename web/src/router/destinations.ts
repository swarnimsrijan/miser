import { mdiAccountCircle, mdiBankOutline, mdiCalendarSync, mdiChartTimelineVariant, mdiDotsHorizontal, mdiFlagCheckered, mdiFormatListBulleted, mdiHomeOutline, mdiTrayArrowUp, mdiWalletOutline } from '@mdi/js'

export interface Destination {
  path: string
  label: string
  icon: string
  /** Shown in the phone bottom bar (the rest live under More). */
  primary?: boolean
}

export const destinations: Destination[] = [
  { path: '/', label: 'Home', icon: mdiHomeOutline, primary: true },
  { path: '/upload', label: 'Upload', icon: mdiTrayArrowUp, primary: true },
  { path: '/transactions', label: 'Transactions', icon: mdiFormatListBulleted, primary: true },
  { path: '/budgets', label: 'Budgets', icon: mdiWalletOutline, primary: true },
  { path: '/goals', label: 'Goals', icon: mdiFlagCheckered },
  { path: '/planner', label: 'Planner', icon: mdiChartTimelineVariant },
  { path: '/recurring', label: 'Recurring', icon: mdiCalendarSync },
  { path: '/accounts', label: 'Accounts', icon: mdiBankOutline },
  { path: '/profile', label: 'Profile', icon: mdiAccountCircle },
]

export const moreDestination: Destination = { path: '/more', label: 'More', icon: mdiDotsHorizontal }
