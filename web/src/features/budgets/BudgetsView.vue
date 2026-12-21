<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiChartDonut, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { useConfirm } from '@/shared/composables/useAction'
import AsyncView from '@/shared/components/AsyncView.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import MonthStepper from '@/shared/components/MonthStepper.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import BudgetCard from './components/BudgetCard.vue'
import BudgetEditorDialog from './components/BudgetEditorDialog.vue'
import { sortByUsage, statusQuery, type BudgetResponse, type BudgetStatus } from './budgets'

const api = useApi()
const today = new Date()
const currentMonth = new Date(today.getFullYear(), today.getMonth(), 1)
const month = ref(currentMonth)

const budgets = useAsync(() => unwrap(api.GET('/api/budgets')))
const status = useAsync(() => unwrap(api.GET('/api/budgets/status', { params: { query: statusQuery(month.value) } })))
watch(month, () => void status.run())

const sorted = computed(() => sortByUsage(status.data.value ?? []))
const byCategory = computed(() => new Map((budgets.data.value ?? []).map((b) => [b.categoryId, b])))
const taken = computed(() => (budgets.data.value ?? []).flatMap((b) => (b.categoryId != null ? [b.categoryId] : [])))

function reload() {
  void budgets.run()
  void status.run()
}

const editorOpen = ref(false)
const editing = ref<BudgetResponse | null>(null)
function openEditor(budget: BudgetResponse | null = null) {
  editing.value = budget
  editorOpen.value = true
}

const remove = useConfirm<BudgetStatus>()
async function confirmDelete() {
  const ok = await remove.confirm((s) => unwrap(api.DELETE('/api/budgets/{categoryId}', { params: { path: { categoryId: s.categoryId! } } })))
  if (ok) reload()
}
</script>

<template>
  <PageHeader title="Budgets" subtitle="Monthly caps per category">
    <template #actions>
      <v-btn color="primary" :prepend-icon="mdiPlus" data-test="add-budget" @click="openEditor()">Set budget</v-btn>
    </template>
  </PageHeader>

  <MonthStepper v-model="month" :max="currentMonth" class="mb-4" />

  <AsyncView :data="status.data.value" :error="status.error.value" :loading="status.loading.value" @retry="reload">
    <EmptyState v-if="sorted.length === 0" :icon="mdiChartDonut" title="No budgets yet" text="Set a monthly cap for a category to track it here.">
      <v-btn variant="tonal" color="primary" @click="openEditor()">Set budget</v-btn>
    </EmptyState>
    <v-row v-else>
      <v-col v-for="s in sorted" :key="s.categoryId" cols="12" md="6">
        <BudgetCard
          :status="s"
          :editable="byCategory.has(s.categoryId)"
          @edit="openEditor(byCategory.get(s.categoryId) ?? null)"
          @delete="remove.ask(s)"
        />
      </v-col>
    </v-row>
  </AsyncView>

  <BudgetEditorDialog v-model="editorOpen" :budget="editing" :taken="taken" @saved="reload" />
  <ConfirmDialog
    v-model="remove.open.value"
    title="Remove budget?"
    :message="`Stop tracking a monthly cap for ${remove.target.value?.category ?? 'this category'}?`"
    confirm-label="Remove"
    :busy="remove.busy.value"
    :error="remove.error.value"
    @confirm="confirmDelete"
  />
</template>
