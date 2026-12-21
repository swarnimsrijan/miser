<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiMinus, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAction } from '@/shared/composables/useAction'
import FormDialog from '@/shared/components/FormDialog.vue'
import { formatINR } from '@/shared/utils/format'
import { contributionRequest, contributionRule, parseNumber, type Goal } from '../goals'

/** Add money to, or withdraw from, a goal. Emits `saved` after the API call succeeds. */
const props = defineProps<{ goal: Goal | null }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [] }>()

const api = useApi()
const save = useAction()
const withdraw = ref(false)
const amountText = ref('')
const note = ref('')
const check = computed(() => contributionRule(amountText.value, withdraw.value, props.goal?.savedAmount))

watch(open, (isOpen) => {
  if (!isOpen) return
  withdraw.value = false
  amountText.value = ''
  note.value = ''
  save.reset()
})

async function submit() {
  const id = props.goal?.id
  const amount = parseNumber(amountText.value)
  if (id == null || amount === null || check.value !== true) return
  const ok = await save.run(() =>
    unwrap(api.POST('/api/goals/{id}/contributions', { params: { path: { id } }, body: contributionRequest(amount, withdraw.value, note.value) })),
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
    :title="goal?.name ?? 'Goal'"
    max-width="400"
    :busy="save.busy.value"
    :disabled="check !== true"
    :error="save.error.value"
    submit-test="save-contribution"
    @submit="submit"
  >
    <v-btn-toggle v-model="withdraw" mandatory color="primary" variant="outlined" divided class="mb-4">
      <v-btn :value="false" :prepend-icon="mdiPlus" data-test="mode-add">Add</v-btn>
      <v-btn :value="true" :prepend-icon="mdiMinus" data-test="mode-withdraw">Withdraw</v-btn>
    </v-btn-toggle>
    <v-text-field
      v-model="amountText"
      label="Amount"
      prefix="₹"
      inputmode="decimal"
      :rules="[() => check]"
      :hint="withdraw ? `${formatINR(goal?.savedAmount ?? 0)} saved` : undefined"
      data-test="contribution-amount"
    />
    <v-text-field v-model="note" label="Note (optional)" maxlength="255" data-test="contribution-note" />
  </FormDialog>
</template>
