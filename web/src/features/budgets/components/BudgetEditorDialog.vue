<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { useAction } from '@/shared/composables/useAction'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import FormDialog from '@/shared/components/FormDialog.vue'
import { DEFAULT_THRESHOLD, budgetRequest, parseAmount, type BudgetResponse } from '../budgets'

/**
 * Set a budget for a new category ([budget] null: pick from categories without one,
 * listed in [taken]) or edit an existing one. Emits `saved` after the API call succeeds.
 */
const props = defineProps<{ budget: BudgetResponse | null; taken: number[] }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [] }>()

const api = useApi()
const save = useAction()
const categories = useAsync(() => unwrap(api.GET('/api/categories')), { immediate: false })
const categoryId = ref<number | null>(null)
const limitText = ref('')
const threshold = ref(DEFAULT_THRESHOLD)

watch(open, (isOpen) => {
  if (!isOpen) return
  categoryId.value = props.budget?.categoryId ?? null
  limitText.value = props.budget?.monthlyLimit != null ? String(props.budget.monthlyLimit) : ''
  threshold.value = props.budget?.alertThresholdPercent ?? DEFAULT_THRESHOLD
  save.reset()
  if (!props.budget && categories.data.value === undefined) void categories.run()
})

const categoryItems = computed(() => {
  const taken = new Set(props.taken)
  return (categories.data.value ?? []).filter((c) => !taken.has(c.id!)).map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id }))
})
const limitRule = (v: string) => parseAmount(v ?? '') !== null || 'Enter an amount above zero'
const canSave = computed(() => categoryId.value !== null && parseAmount(limitText.value) !== null)

async function submit() {
  const id = categoryId.value
  if (!canSave.value || id === null) return
  const ok = await save.run(() =>
    unwrap(api.PUT('/api/budgets/{categoryId}', { params: { path: { categoryId: id } }, body: budgetRequest(limitText.value, threshold.value) })),
  )
  if (ok) {
    open.value = false
    emit('saved')
  }
}
</script>

<template>
  <FormDialog
    v-model="open"
    :title="budget ? `Edit ${budget.category ?? 'budget'}` : 'Set budget'"
    :busy="save.busy.value"
    :disabled="!canSave"
    :error="save.error.value"
    submit-test="save-budget"
    @submit="submit"
  >
    <AsyncView v-if="!budget" :data="categories.data.value" :error="categories.error.value" :loading="categories.loading.value" compact @retry="categories.run()">
      <v-select v-model="categoryId" :items="categoryItems" label="Category" data-test="budget-category" />
    </AsyncView>
    <v-text-field v-model="limitText" label="Monthly limit" prefix="₹" inputmode="decimal" :rules="[limitRule]" data-test="budget-limit" />
    <div class="d-flex align-center ga-2">
      <span>Warn at</span>
      <v-slider v-model="threshold" :min="10" :max="100" :step="5" hide-details color="primary" aria-label="Warn at percent" />
      <span style="width: 44px">{{ Math.round(threshold) }}%</span>
    </div>
  </FormDialog>
</template>
