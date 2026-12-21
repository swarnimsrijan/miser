import { ref, watch } from 'vue'

/**
 * The colour of each account, wallet and card. Two cards from the same bank look
 * alike in a list, so every source gets its own colour: one derived from its id
 * by default, or one the user picked. This is a display choice, so it lives in
 * the browser and never goes to the server — no account data is stored here,
 * only "CARD-7 is teal".
 */

/** Distinct at a glance and legible on both themes. */
export const SOURCE_PALETTE = [
  '#2E7D5B',
  '#3D85C6',
  '#B26A00',
  '#E07A5F',
  '#8E7CC3',
  '#C9A227',
  '#4F6B8A',
  '#A3543B',
  '#5B8C5A',
  '#8A4F6D',
] as const

const KEY = 'miser.source.colors'

/** "ACCOUNT-3" / "CARD-7", the same keys the home breakdown uses for its sources. */
export const accountKey = (id: number | string) => `ACCOUNT-${id}`
export const cardKey = (id: number | string) => `CARD-${id}`

const HEX = /^#[0-9a-fA-F]{6}$/

/** The same key always gets the same colour, so an unpicked card looks like itself everywhere. */
export function derivedColor(key: string): string {
  let hash = 0
  for (let i = 0; i < key.length; i += 1) hash = (hash * 31 + key.charCodeAt(i)) >>> 0
  return SOURCE_PALETTE[hash % SOURCE_PALETTE.length]!
}

function load(): Record<string, string> {
  try {
    const raw: unknown = JSON.parse(localStorage.getItem(KEY) ?? '{}')
    if (!raw || typeof raw !== 'object' || Array.isArray(raw)) return {}
    return Object.fromEntries(Object.entries(raw as Record<string, unknown>).filter(([, v]) => typeof v === 'string' && HEX.test(v)) as [string, string][])
  } catch {
    // Corrupt value: fall back to the derived colours.
    return {}
  }
}

// One store for the whole app, so picking a colour on Accounts shows up on Home.
const overrides = ref<Record<string, string>>(load())
watch(overrides, (v) => localStorage.setItem(KEY, JSON.stringify(v)), { deep: true })

export function useSourceColors() {
  /** The colour to paint this source with: the user's pick, else the derived one. */
  const color = (key: string | null | undefined) => (key ? (overrides.value[key] ?? derivedColor(key)) : derivedColor(''))

  /** True when the user chose this colour rather than letting it be derived. */
  const isCustom = (key: string) => overrides.value[key] != null

  /** Pick a colour, or pass null to go back to the derived one. */
  function setColor(key: string, hex: string | null) {
    const next = { ...overrides.value }
    if (hex && HEX.test(hex)) next[key] = hex
    else delete next[key]
    overrides.value = next
  }

  return { color, isCustom, setColor }
}
