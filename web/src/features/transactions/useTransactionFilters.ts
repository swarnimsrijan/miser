import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { parseLocalDate } from '@/shared/utils/format'
import { dateParam, filtersToQuery, hasFilters, parseFilters, type TxFilters, type TxType } from './filters'

export const SEARCH_DEBOUNCE_MS = 400

/**
 * Transaction filters backed by the URL query (shareable, survives refresh):
 * v-model-able refs for each control, a debounced search box, and paging.
 * Any change other than paging goes back to page 1.
 */
export function useTransactionFilters() {
  const route = useRoute()
  const router = useRouter()
  const filters = computed(() => parseFilters(route.query))

  function update(patch: Partial<TxFilters>) {
    const next: TxFilters = { ...filters.value, page: 1, ...patch }
    void router.replace({ query: filtersToQuery(next) })
  }

  const search = ref(filters.value.q ?? '')
  let searchTimer: ReturnType<typeof setTimeout> | undefined
  watch(search, (value) => {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(() => {
      searchTimer = undefined
      const q = value.trim() || undefined
      if (q !== filters.value.q) update({ q })
    }, SEARCH_DEBOUNCE_MS)
  })
  onBeforeUnmount(() => clearTimeout(searchTimer))

  /** Keeps the search box in step when the URL changes from outside (back/forward). */
  function syncSearch() {
    if (!searchTimer && (search.value.trim() || undefined) !== filters.value.q) search.value = filters.value.q ?? ''
  }

  const field = <K extends keyof TxFilters, V>(key: K, get: (f: TxFilters) => V, set: (v: V) => TxFilters[K]) =>
    computed({ get: () => get(filters.value), set: (v: V) => update({ [key]: set(v) } as Partial<TxFilters>) })

  const type = field('type', (f) => f.type ?? null, (t: TxType | null) => t ?? undefined)
  const categoryId = field('categoryId', (f) => f.categoryId ?? null, (id: number | null) => id ?? undefined)
  const from = field('from', (f) => (f.from ? parseLocalDate(f.from) : null), (d: Date | string | null) => dateParam(d))
  const to = field('to', (f) => (f.to ? parseLocalDate(f.to) : null), (d: Date | string | null) => dateParam(d))
  const page = computed({ get: () => filters.value.page, set: (p: number) => update({ page: p }) })

  function clear() {
    search.value = ''
    clearTimeout(searchTimer)
    searchTimer = undefined
    void router.replace({ query: {} })
  }

  return { filters, active: computed(() => hasFilters(filters.value)), search, type, categoryId, from, to, page, clear, syncSearch }
}

export type TransactionFilterState = ReturnType<typeof useTransactionFilters>
