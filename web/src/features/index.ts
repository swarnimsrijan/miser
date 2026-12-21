import type { Feature } from '@/app/feature'
import home from './home'
import statements from './statements'
import transactions from './transactions'
import budgets from './budgets'
import goals from './goals'
import planner from './planner'
import recurring from './recurring'
import accounts from './accounts'
import profile from './profile'

/** Every screen of the signed-in app, in navigation order. */
export const features: Feature[] = [home, statements, transactions, budgets, goals, planner, recurring, accounts, profile]
