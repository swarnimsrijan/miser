<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { useAction } from '@/shared/composables/useAction'
import FormDialog from '@/shared/components/FormDialog.vue'
import { isoDate } from '@/shared/utils/format'
import {
  DEFAULT_PRIORITY,
  GOAL_STATUSES,
  amountRule,
  goalCreateRequest,
  goalUpdateRequest,
  parseNumber,
  statusLabel,
  toIsoDate,
  type Goal,
  type GoalForm,
} from '../goals'

/** Create a goal ([goal] null) or edit one. Emits `saved` after the API call succeeds. */
const props = defineProps<{ goal: Goal | null }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [] }>()

const api = useApi()
const save = useAction()
const minDate = isoDate(new Date())
const statusItems = GOAL_STATUSES.map((s) => ({ title: statusLabel(s), value: s }))
const nameRule = (v: string) => (v ?? '').trim().length > 0 || 'Required'

const form = ref<GoalForm>(fromGoal(props.goal))
watch(open, (isOpen) => {
  if (!isOpen) return
  form.value = fromGoal(props.goal)
  save.reset()
})

const canSave = computed(
  () =>
    nameRule(form.value.name) === true &&
    amountRule(form.value.targetAmount) === true &&
    (props.goal !== null || amountRule(form.value.savedAmount, { required: false }) === true),
)

function fromGoal(goal: Goal | null): GoalForm {
  if (!goal) return { name: '', targetAmount: '', savedAmount: '', targetDate: null, priority: DEFAULT_PRIORITY, status: 'ACTIVE' }
  return {
    name: goal.name ?? '',
    targetAmount: goal.targetAmount != null ? String(goal.targetAmount) : '',
    savedAmount: '',
    targetDate: toIsoDate(goal.targetDate),
    priority: goal.priority ?? DEFAULT_PRIORITY,
    status: goal.status ?? 'ACTIVE',
  }
}

async function submit() {
  if (!canSave.value) return
  const f = form.value
  const goal = props.goal
  const ok = await save.run(() =>
    goal?.id != null
      ? unwrap(
          api.PATCH('/api/goals/{id}', {
            params: { path: { id: goal.id } },
            body: goalUpdateRequest({
              name: f.name.trim(),
              targetAmount: parseNumber(f.targetAmount) ?? 0,
              originalTargetDate: goal.targetDate,
              targetDate: f.targetDate,
              priority: f.priority,
              status: f.status,
            }),
          }),
        )
      : unwrap(api.POST('/api/goals', { body: goalCreateRequest(f) })),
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
    :title="goal ? 'Edit goal' : 'New goal'"
    max-width="460"
    :busy="save.busy.value"
    :disabled="!canSave"
    :error="save.error.value"
    :submit-label="goal ? 'Save' : 'Create'"
    submit-test="save-goal"
    @submit="submit"
  >
    <v-text-field v-model="form.name" label="Name" maxlength="255" :rules="[nameRule]" data-test="goal-name" />
    <v-text-field v-model="form.targetAmount" label="Target amount" prefix="₹" inputmode="decimal" :rules="[(v: string) => amountRule(v)]" data-test="goal-target" />
    <v-text-field
      v-if="!goal"
      v-model="form.savedAmount"
      label="Already saved (optional)"
      prefix="₹"
      inputmode="decimal"
      :rules="[(v: string) => amountRule(v, { required: false })]"
      data-test="goal-saved"
    />
    <v-text-field v-model="form.targetDate" label="Target date (optional)" type="date" :min="minDate" clearable persistent-clear data-test="goal-date" />
    <div class="d-flex align-center ga-2">
      <span>Priority</span>
      <v-slider v-model="form.priority" :min="1" :max="5" :step="1" show-ticks="always" hide-details color="primary" aria-label="Priority" />
      <span>{{ form.priority }}</span>
    </div>
    <v-select v-if="goal" v-model="form.status" :items="statusItems" label="Status" class="mt-4" data-test="goal-status-select" />
  </FormDialog>
</template>
