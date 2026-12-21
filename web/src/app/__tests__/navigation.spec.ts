import { destinations } from '@/app/navigation'
import { routes } from '@/app/router'
import { features } from '@/features'

describe('feature registry', () => {
  it('gives every feature a unique name and path', () => {
    expect(new Set(features.map((f) => f.name)).size).toBe(features.length)
    expect(new Set(features.map((f) => f.path)).size).toBe(features.length)
  })

  it('routes every feature inside the app shell', () => {
    const shell = routes.find((r) => r.path === '/')
    const children = (shell && 'children' in shell ? shell.children : []) ?? []
    for (const f of features) expect(children.some((c) => c.path === f.path && c.name === f.name)).toBe(true)
  })

  it('builds the navigation in feature order with four primary entries', () => {
    expect(destinations.map((d) => d.path)).toEqual(['/', '/explore', '/upload', '/transactions', '/budgets', '/goals', '/planner', '/recurring', '/accounts', '/profile'])
    expect(destinations.filter((d) => d.primary).map((d) => d.label)).toEqual(['Home', 'Upload', 'Transactions', 'Budgets'])
  })
})
