<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { mdiArrowBottomLeft, mdiArrowTopRight, mdiMagnify, mdiReceiptTextOutline, mdiSwapHorizontal } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { formatDate, formatINR, parseLocalDate } from '@/shared/utils/format'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import EditTransactionDialog from './EditTransactionDialog.vue'
import { dateParam, filtersToQuery, hasFilters, parseFilters, sortByName, toSearchQuery, type Transaction, type TxFilters, type TxType } from './filters'

const SEARCH_DEBOUNCE_MS = 400

const api = useApi()
const route = useRoute()
const router = useRouter()

// The URL query is the source of truth for the filters (shareable, survives refresh).
const filters = computed(() => parseFilters(route.query))
const page = useAsync(() => unwrap(api.GET('/api/transactions', { params: { query: toSearchQuery(filters.value) } })))
const categories = useAsync(async () => sortByName(await unwrap(api.GET('/api/categories'))))

// Rows edited in this page view (replaced in place, no refetch).
const edited = ref(new Map<number, Transaction>())
const rows = computed(() => (page.data.value?.content ?? []).map((t) => (t.id != null ? (edited.value.get(t.id) ?? t) : t)))

watch(
  () => route.fullPath,
  () => {
    edited.value = new Map()
    void page.run()
    if (!searchTimer && (search.value.trim() || undefined) !== filters.value.q) search.value = filters.value.q ?? ''
  },
)

/** Applies a filter change; any change other than paging goes back to page 1. */
function update(patch: Partial<TxFilters>) {
  const next: TxFilters = { ...filters.value, page: 1, ...patch }
  void router.replace({ query: filtersToQuery(next) })
}

// Debounced search box.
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

const typeFilter = computed({
  get: () => filters.value.type ?? null,
  set: (type: TxType | null) => update({ type: type ?? undefined }),
})
const categoryFilter = computed({
  get: () => filters.value.categoryId ?? null,
  set: (categoryId: number | null) => update({ categoryId: categoryId ?? undefined }),
})
const fromDate = computed({
  get: () => (filters.value.from ? parseLocalDate(filters.value.from) : null),
  set: (value: Date | string | null) => update({ from: dateParam(value) }),
})
const toDate = computed({
  get: () => (filters.value.to ? parseLocalDate(filters.value.to) : null),
  set: (value: Date | string | null) => update({ to: dateParam(value) }),
})
const pageNumber = computed({
  get: () => filters.value.page,
  set: (p: number) => update({ page: p }),
})
const categoryItems = computed(() => (categories.data.value ?? []).map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id as number })))
const filtered = computed(() => hasFilters(filters.value))
const totalPages = computed(() => page.data.value?.totalPages ?? 0)

function clearFilters() {
  search.value = ''
  clearTimeout(searchTimer)
  searchTimer = undefined
  void router.replace({ query: {} })
}

// Row presentation: money in green, out red; transfers muted and labelled.
const isCredit = (t: Transaction) => t.transactionType === 'CREDIT'
const amountText = (t: Transaction) => `${isCredit(t) ? '+' : '−'}${formatINR(t.amount)}`
const amountClass = (t: Transaction) => (t.transfer ? 'text-medium-emphasis' : isCredit(t) ? 'text-success' : 'text-error')
const rowIcon = (t: Transaction) => (t.transfer ? mdiSwapHorizontal : isCredit(t) ? mdiArrowBottomLeft : mdiArrowTopRight)
const rowTitle = (t: Transaction) => t.merchant?.trim() || t.description || 'Transaction'
const rowCategory = (t: Transaction) => [t.category, t.subCategory].filter(Boolean).join(' › ')

const editing = ref<Transaction | null>(null)
function onUpdated(t: Transaction) {
  if (t.id != null) edited.value = new Map(edited.value).set(t.id, t)
  editing.value = null
}
</script>

<template>
  <PageHeader title="Transactions" />

  <v-card class="mb-4">
    <v-card-text>
      <v-text-field
        v-model="search"
        :prepend-inner-icon="mdiMagnify"
        label="Search description or merchant"
        clearable
        hide-details
        class="mb-3"
        data-test="search"
        @click:clear="search = ''"
      />
      <div class="d-flex flex-wrap align-center ga-3">
        <v-btn-toggle v-model="typeFilter" color="primary" variant="outlined" density="comfortable" divided data-test="type-filter">
          <v-btn value="DEBIT" data-test="type-debit">Money out</v-btn>
          <v-btn value="CREDIT" data-test="type-credit">Money in</v-btn>
        </v-btn-toggle>
        <v-select
          v-model="categoryFilter"
          label="Category"
          :items="categoryItems"
          :loading="categories.loading.value"
          clearable
          hide-details
          density="compact"
          style="min-width: 200px; max-width: 280px"
          data-test="category-filter"
        />
        <v-date-input
          v-model="fromDate"
          label="From"
          clearable
          hide-details
          density="compact"
          :max="toDate ?? undefined"
          style="min-width: 170px; max-width: 220px"
          data-test="from-date"
        />
        <v-date-input
          v-model="toDate"
          label="To"
          clearable
          hide-details
          density="compact"
          :min="fromDate ?? undefined"
          style="min-width: 170px; max-width: 220px"
          data-test="to-date"
        />
        <v-btn v-if="filtered" variant="text" data-test="clear-filters" @click="clearFilters">Clear filters</v-btn>
      </div>
    </v-card-text>
  </v-card>

  <v-card>
    <AsyncView :data="page.data.value" :error="page.error.value" :loading="page.loading.value" @retry="page.run()">
      <template #default="{ data }">
        <v-progress-linear v-if="page.loading.value" indeterminate color="primary" />
        <div class="px-4 pt-3 text-body-small text-medium-emphasis" data-test="total">
          {{ (data.totalElements ?? 0).toLocaleString('en-IN') }} transactions
        </div>
        <EmptyState
          v-if="rows.length === 0"
          :icon="mdiReceiptTextOutline"
          :title="filtered ? 'No transactions match these filters' : 'No transactions yet'"
          :text="filtered ? undefined : 'Upload a statement to get started.'"
        />
        <v-list v-else lines="two" data-test="tx-list">
          <template v-for="(t, i) in rows" :key="t.id ?? i">
            <v-divider v-if="i > 0" inset />
            <v-list-item
              :class="{ 'tx-transfer': t.transfer }"
              :data-test="`tx-${t.id}`"
              :aria-label="`Edit ${rowTitle(t)}`"
              link
              @click="editing = t"
            >
              <template #prepend>
                <v-avatar :color="t.transfer ? undefined : isCredit(t) ? 'success' : 'error'" variant="tonal">
                  <v-icon :icon="rowIcon(t)" size="20" />
                </v-avatar>
              </template>
              <v-list-item-title>{{ rowTitle(t) }}</v-list-item-title>
              <v-list-item-subtitle class="d-flex flex-wrap align-center ga-2">
                <span>{{ formatDate(t.transactionDate) }}</span>
                <span v-if="rowCategory(t)">{{ rowCategory(t) }}</span>
                <v-chip v-if="t.transfer" size="x-small" label data-test="transfer-label">Transfer</v-chip>
              </v-list-item-subtitle>
              <template #append>
                <span class="text-title-small font-weight-medium" :class="[amountClass(t), { 'text-decoration-line-through': t.transfer }]" data-test="amount">
                  {{ amountText(t) }}
                </span>
              </template>
            </v-list-item>
          </template>
        </v-list>
        <div v-if="totalPages > 1" class="pb-3">
          <v-pagination v-model="pageNumber" :length="totalPages" :total-visible="7" density="comfortable" data-test="pagination" />
        </div>
      </template>
    </AsyncView>
  </v-card>

  <EditTransactionDialog :transaction="editing" :categories="categories.data.value ?? []" @updated="onUpdated" @close="editing = null" />
</template>

<style scoped>
/* Transfers between own accounts don't count as income or spend. */
.tx-transfer {
  opacity: 0.6;
}
</style>
