// Module boundaries: a feature may use core/, shared/ and another feature's public.ts,
// but not another feature's internals; shared/ and core/ never import features or the app.
const sources = import.meta.glob<string>(['../../**/*.{ts,vue}', '!../../**/__tests__/**', '!../../core/api/schema.d.ts'], {
  query: '?raw',
  import: 'default',
  eager: true,
})

const imports = (text: string) => [...text.matchAll(/from '(@\/[^']+)'|import\('(@\/[^']+)'\)/g)].map((m) => m[1] ?? m[2]!)

it('scans the sources', () => {
  expect(Object.keys(sources).length).toBeGreaterThan(40)
})

it('features only use other features through their public.ts', () => {
  const offenders: string[] = []
  for (const [path, text] of Object.entries(sources)) {
    const own = /\/features\/([^/]+)\//.exec(path)?.[1]
    if (!own) continue
    for (const target of imports(text)) {
      const m = /^@\/features\/([^/]+)\/(.+)$/.exec(target)
      if (m && m[1] !== own && m[2] !== 'public') offenders.push(`${path} → ${target}`)
    }
  }
  expect(offenders).toEqual([])
})

it('shared and core do not depend on features or the app', () => {
  const offenders = Object.entries(sources)
    .filter(([path]) => /\/(shared|core)\//.test(path))
    .flatMap(([path, text]) => imports(text).filter((t) => /^@\/(features|app)(\/|$)/.test(t)).map((t) => `${path} → ${t}`))
  expect(offenders).toEqual([])
})
