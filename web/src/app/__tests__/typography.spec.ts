// Vuetify 4 uses the Material 3 type scale (text-headline-small, text-body-medium, ...).
// The Vuetify 3 names render unstyled, so keep them out of the code.
const OLD = /\btext-(h[1-6]|subtitle-[12]|body-[12]|caption|overline|button)\b/

const sources = import.meta.glob<string>(['../../**/*.vue', '!../../**/__tests__/**'], { query: '?raw', import: 'default', eager: true })

it('scans the app components', () => {
  expect(Object.keys(sources).length).toBeGreaterThan(10)
})

it('uses only Vuetify 4 typography classes', () => {
  const offenders = Object.entries(sources).filter(([, text]) => OLD.test(text)).map(([path]) => path)
  expect(offenders).toEqual([])
})
