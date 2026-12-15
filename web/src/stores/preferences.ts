import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export type ThemePreference = 'system' | 'light' | 'dark'
const KEY = 'miser.theme'

export function resolveTheme(pref: ThemePreference, prefersDark: boolean): 'light' | 'dark' {
  return pref === 'system' ? (prefersDark ? 'dark' : 'light') : pref
}

export function systemPrefersDark(): boolean {
  return typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-color-scheme: dark)').matches
}

/** UI preferences kept in localStorage (no personal data). */
export const usePreferencesStore = defineStore('preferences', () => {
  const stored = typeof localStorage !== 'undefined' ? localStorage.getItem(KEY) : null
  const theme = ref<ThemePreference>(stored === 'light' || stored === 'dark' ? stored : 'system')
  watch(theme, (v) => localStorage.setItem(KEY, v))
  return { theme }
})
