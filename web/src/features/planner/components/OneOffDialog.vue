<script setup lang="ts">
import { computed, reactive, watch } from 'vue'
import FormDialog from '@/shared/components/FormDialog.vue'
import { formatMonth } from '@/shared/utils/format'
import { upcomingMonths, type OneOffDraft } from '../planner'

/** A one-off expense or income in a coming month (a trip, a bonus). Emits `add`. */
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ add: [oneOff: OneOffDraft] }>()

const months = upcomingMonths()
const monthItems = months.map((m) => ({ title: formatMonth(m), value: m }))
const draft = reactive({ isExpense: true, month: months[0] ?? '', amount: '', label: '' })
const amount = computed(() => {
  const n = Number(draft.amount.trim())
  return draft.amount.trim() && Number.isFinite(n) && n > 0 ? n : null
})
const amountRule = () => amount.value !== null || 'Enter an amount above zero'

watch(open, (isOpen) => {
  if (isOpen) Object.assign(draft, { isExpense: true, month: months[0] ?? '', amount: '', label: '' })
})

function submit() {
  if (amount.value === null) return
  emit('add', { month: draft.month, amount: amount.value, label: draft.label.trim(), isExpense: draft.isExpense })
  open.value = false
}
</script>

<template>
  <FormDialog v-model="open" title="One-off event" max-width="400" :disabled="amount === null" submit-label="Add" submit-test="save-one-off" @submit="submit">
    <v-btn-toggle v-model="draft.isExpense" mandatory color="primary" variant="outlined" divided class="mb-4">
      <v-btn :value="true" data-test="one-off-expense">Expense</v-btn>
      <v-btn :value="false" data-test="one-off-income">Income</v-btn>
    </v-btn-toggle>
    <v-select v-model="draft.month" :items="monthItems" label="Month" data-test="one-off-month" />
    <v-text-field v-model="draft.amount" label="Amount" prefix="₹" inputmode="decimal" :rules="[amountRule]" data-test="one-off-amount" />
    <v-text-field v-model="draft.label" label="Label" maxlength="100" :placeholder="draft.isExpense ? 'e.g. Goa trip' : 'e.g. Annual bonus'" data-test="one-off-label" />
  </FormDialog>
</template>
