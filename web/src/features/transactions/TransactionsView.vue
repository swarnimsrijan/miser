<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { mdiReceiptTextOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import EditTransactionDialog from './components/EditTransactionDialog.vue'
import TransactionFilters from './components/TransactionFilters.vue'
import TransactionRow from './components/TransactionRow.vue'
import { sortByName, toSearchQuery, type Transaction } from './filters'
import { useTransactionFilters } from './useTransactionFilters'

const api = useApi()
const route = useRoute()
const filterState = useTransactionFilters()
const { filters, active: filtered, page: pageNumber } = filterState

const page = useAsync(() => unwrap(api.GET('/api/transactions', { params: { query: toSearchQuery(filters.value) } })))
const categories = useAsync(async () => sortByName(await unwrap(api.GET('/api/categories'))))

// Rows edited in this page view (replaced in place, no refetch).
const edited = ref(new Map<number, Transaction>())
const rows = computed(() => (page.data.value?.content ?? []).map((t) => (t.id != null ? (edited.value.get(t.id) ?? t) : t)))
const totalPages = computed(() => page.data.value?.totalPages ?? 0)

watch(
  () => route.fullPath,
  () => {
    edited.value = new Map()
    void page.run()
    filterState.syncSearch()
  },
)

const editing = ref<Transaction | null>(null)
function onUpdated(t: Transaction) {
  if (t.id != null) edited.value = new Map(edited.value).set(t.id, t)
  editing.value = null
}
// A payee rule recategorized many rows (possibly on other pages): refetch.
const notice = ref<string | null>(null)
function onUpdatedMany(count: number) {
  editing.value = null
  edited.value = new Map()
  notice.value = `Updated ${count} transaction${count === 1 ? '' : 's'} from this payee. Future statements will follow.`
  void page.run()
}
</script>

<template>
  <PageHeader title="Transactions" />

  <TransactionFilters :state="filterState" :categories="categories.data.value ?? []" :categories-loading="categories.loading.value" class="mb-4" />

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
            <TransactionRow :transaction="t" @edit="editing = t" />
          </template>
        </v-list>
        <div v-if="totalPages > 1" class="pb-3">
          <v-pagination v-model="pageNumber" :length="totalPages" :total-visible="7" density="comfortable" data-test="pagination" />
        </div>
      </template>
    </AsyncView>
  </v-card>

  <EditTransactionDialog :transaction="editing" :categories="categories.data.value ?? []" @updated="onUpdated" @updated-many="onUpdatedMany" @close="editing = null" />
  <v-snackbar :model-value="notice !== null" timeout="5000" data-test="payee-notice" @update:model-value="(v: boolean) => !v && (notice = null)">{{ notice }}</v-snackbar>
</template>
