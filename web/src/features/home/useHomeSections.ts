import { ref, watch } from 'vue'

/** Home sections the user can show or hide (Customize). Stored in localStorage; no personal data. */
export const HOME_SECTIONS = [
  { id: 'highlights', label: 'Highlights' },
  { id: 'summary', label: 'Income, spend and savings' },
  { id: 'compare', label: 'Compared with before (WoW, MoM, YoY)' },
  { id: 'health', label: 'Healthy vs unhealthy' },
  { id: 'networth', label: 'Net worth' },
  { id: 'sources', label: 'Spend by account & card' },
  { id: 'methods', label: 'How you paid' },
  { id: 'upi', label: 'UPI by account' },
  { id: 'categories', label: 'Categories' },
  { id: 'monthly', label: 'Month by month' },
  { id: 'tips', label: 'Tips' },
] as const
export type HomeSection = (typeof HOME_SECTIONS)[number]['id']

const KEY = 'miser.home.hidden'

export function useHomeSections() {
  const known = new Set<string>(HOME_SECTIONS.map((s) => s.id))
  let stored: string[] = []
  try {
    const raw = JSON.parse(localStorage.getItem(KEY) ?? '[]')
    if (Array.isArray(raw)) stored = raw.filter((v): v is string => typeof v === 'string' && known.has(v))
  } catch {
    // Corrupt value: show everything.
  }
  const hidden = ref<Set<string>>(new Set(stored))
  watch(hidden, (h) => localStorage.setItem(KEY, JSON.stringify([...h])), { deep: true })

  const visible = (id: HomeSection) => !hidden.value.has(id)
  function setVisible(id: HomeSection, show: boolean) {
    const next = new Set(hidden.value)
    if (show) next.delete(id)
    else next.add(id)
    hidden.value = next
  }
  const reset = () => (hidden.value = new Set())
  return { visible, setVisible, reset }
}
