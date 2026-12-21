<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiChevronLeft, mdiChevronRight, mdiChartDonut, mdiDeleteOutline, mdiPencilOutline, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import { formatINR, formatMonth, isoMonth } from '@/shared/utils/format'
import {
  DEFAULT_THRESHOLD,
  budgetRequest,
  budgetStatusColor,
  budgetStatusLabel,
  onPaceToExceed,
  parseAmount,
  projectedLabel,
  remainingLabel,
  shiftMonth,
  sortByUsage,
  statusQuery,
  type BudgetResponse,
  type BudgetStatus,
} from './budgets'

const api = useApi()

const today = new Date()
const currentMonth = new Date(today.getFullYear(), today.getMonth(), 1)
const month = ref(currentMonth)
const isCurrent = computed(() => isoMonth(month.value) === isoMonth(currentMonth))

const budgets = useAsync(() => unwrap(api.GET('/api/budgets')))
const status = useAsync(() => unwrap(api.GET('/api/budgets/status', { params: { query: statusQuery(month.value) } })))
const categories = useAsync(() => unwrap(api.GET('/api/categories')), { immediate: false })
watch(month, () => void status.run())

const sorted = computed(() => sortByUsage(status.data.value ?? []))
const byCategory = computed(() => new Map((budgets.data.value ?? []).map((b) => [b.categoryId, b])))

function reload() {
  void budgets.run()
  void status.run()
}

// ----- create / edit -----
const dialog = ref(false)
const editing = ref<BudgetResponse | null>(null)
const categoryId = ref<number | null>(null)
const limitText = ref('')
const threshold = ref(DEFAULT_THRESHOLD)
const saving = ref(false)
const saveError = ref<string | null>(null)

const categoryItems = computed(() => {
  const taken = new Set((budgets.data.value ?? []).map((b) => b.categoryId))
  return (categories.data.value ?? [])
    .filter((c) => !taken.has(c.id))
    .map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id }))
})
const limitRule = (v: string) => parseAmount(v ?? '') !== null || 'Enter an amount above zero'
const canSave = computed(() => categoryId.value !== null && parseAmount(limitText.value) !== null)

function openEditor(existing?: BudgetResponse) {
  editing.value = existing ?? null
  categoryId.value = existing?.categoryId ?? null
  limitText.value = existing?.monthlyLimit != null ? String(existing.monthlyLimit) : ''
  threshold.value = existing?.alertThresholdPercent ?? DEFAULT_THRESHOLD
  saveError.value = null
  if (!existing && categories.data.value === undefined) void categories.run()
  dialog.value = true
}

async function save() {
  if (!canSave.value || categoryId.value === null) return
  saving.value = true
  saveError.value = null
  try {
    await unwrap(
      api.PUT('/api/budgets/{categoryId}', {
        params: { path: { categoryId: categoryId.value } },
        body: budgetRequest(limitText.value, threshold.value),
      }),
    )
    dialog.value = false
    reload()
  } catch (e) {
    saveError.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}

// ----- delete -----
const confirmOpen = ref(false)
const deleting = ref<BudgetStatus | null>(null)
const deleteBusy = ref(false)
const deleteError = ref<string | null>(null)

function askDelete(s: BudgetStatus) {
  deleting.value = s
  deleteError.value = null
  confirmOpen.value = true
}

async function confirmDelete() {
  const id = deleting.value?.categoryId
  if (id == null) return
  deleteBusy.value = true
  try {
    await unwrap(api.DELETE('/api/budgets/{categoryId}', { params: { path: { categoryId: id } } }))
    confirmOpen.value = false
    reload()
  } catch (e) {
    deleteError.value = toApiError(e).message
  } finally {
    deleteBusy.value = false
  }
}
</script>

<template>
  <PageHeader title="Budgets" subtitle="Monthly caps per category">
    <template #actions>
      <v-btn color="primary" :prepend-icon="mdiPlus" data-test="add-budget" @click="openEditor()">Set budget</v-btn>
    </template>
  </PageHeader>

  <div class="d-flex align-center justify-center ga-2 mb-4">
    <v-btn :icon="mdiChevronLeft" variant="text" aria-label="Previous month" data-test="prev-month" @click="month = shiftMonth(month, -1)" />
    <span class="text-title-medium font-weight-medium" data-test="month-label">{{ formatMonth(isoMonth(month)) }}</span>
    <v-btn :icon="mdiChevronRight" variant="text" aria-label="Next month" :disabled="isCurrent" data-test="next-month" @click="month = shiftMonth(month, 1)" />
  </div>

  <v-alert v-if="deleteError" type="error" variant="tonal" class="mb-4" closable @click:close="deleteError = null">{{ deleteError }}</v-alert>

  <AsyncView :data="status.data.value" :error="status.error.value" :loading="status.loading.value" @retry="reload">
    <EmptyState v-if="sorted.length === 0" :icon="mdiChartDonut" title="No budgets yet" text="Set a monthly cap for a category to track it here.">
      <v-btn variant="tonal" color="primary" @click="openEditor()">Set budget</v-btn>
    </EmptyState>
    <v-row v-else>
      <v-col v-for="s in sorted" :key="s.categoryId" cols="12" md="6">
        <v-card data-test="budget-card">
          <v-card-item>
            <v-card-title class="text-title-medium">{{ s.category ?? 'Category' }}</v-card-title>
            <template #append>
              <v-chip size="small" variant="tonal" :color="budgetStatusColor(s.status)" data-test="budget-status">
                {{ budgetStatusLabel(s.status) }}
              </v-chip>
              <v-btn
                v-if="byCategory.get(s.categoryId)"
                :icon="mdiPencilOutline"
                variant="text"
                size="small"
                aria-label="Edit budget"
                data-test="edit-budget"
                @click="openEditor(byCategory.get(s.categoryId))"
              />
              <v-btn :icon="mdiDeleteOutline" variant="text" size="small" aria-label="Remove budget" data-test="delete-budget" @click="askDelete(s)" />
            </template>
          </v-card-item>
          <v-card-text>
            <v-progress-linear
              :model-value="Math.min(100, Math.max(0, s.percentUsed ?? 0))"
              :color="budgetStatusColor(s.status)"
              height="10"
              rounded
              :aria-label="`${s.category ?? 'Budget'} used`"
              data-test="budget-progress"
            />
            <div class="d-flex flex-wrap justify-space-between ga-2 mt-2">
              <span>
                {{ formatINR(s.spent ?? 0, { whole: true }) }} of {{ formatINR(s.monthlyLimit ?? 0, { whole: true }) }}
                ({{ Math.round(s.percentUsed ?? 0) }}%)
              </span>
              <span :class="{ 'text-error': (s.remaining ?? 0) < 0 }" data-test="budget-remaining">{{ remainingLabel(s.remaining) }}</span>
            </div>
            <div
              v-if="projectedLabel(s)"
              class="text-body-medium mt-1"
              :class="onPaceToExceed(s) ? 'text-error' : 'text-medium-emphasis'"
              data-test="budget-projected"
            >
              {{ projectedLabel(s) }}
            </div>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </AsyncView>

  <v-dialog v-model="dialog" max-width="440">
    <v-card :title="editing ? `Edit ${editing.category ?? 'budget'}` : 'Set budget'">
      <v-card-text>
        <template v-if="!editing">
          <AsyncView :data="categories.data.value" :error="categories.error.value" :loading="categories.loading.value" compact @retry="categories.run()">
            <v-select v-model="categoryId" :items="categoryItems" label="Category" data-test="budget-category" />
          </AsyncView>
        </template>
        <v-text-field
          v-model="limitText"
          label="Monthly limit"
          prefix="₹"
          inputmode="decimal"
          :rules="[limitRule]"
          data-test="budget-limit"
        />
        <div class="d-flex align-center ga-2">
          <span>Warn at</span>
          <v-slider v-model="threshold" :min="10" :max="100" :step="5" hide-details color="primary" aria-label="Warn at percent" />
          <span style="width: 44px">{{ Math.round(threshold) }}%</span>
        </div>
        <div v-if="saveError" class="text-error mt-2" role="alert">{{ saveError }}</div>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="saving" @click="dialog = false">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :loading="saving" :disabled="!canSave" data-test="save-budget" @click="save">Save</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <ConfirmDialog
    v-model="confirmOpen"
    title="Remove budget?"
    :message="`Stop tracking a monthly cap for ${deleting?.category ?? 'this category'}?`"
    confirm-label="Remove"
    :busy="deleteBusy"
    @confirm="confirmDelete"
  />
</template>
