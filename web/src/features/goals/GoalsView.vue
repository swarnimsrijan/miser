<script setup lang="ts">
import { computed, ref } from 'vue'
import { mdiDotsVertical, mdiFlagOutline, mdiMinus, mdiPlus, mdiPiggyBankOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import { formatDate, formatINR, formatMonth, isoDate } from '@/shared/utils/format'
import {
  DEFAULT_PRIORITY,
  GOAL_STATUSES,
  amountRule,
  contributionRequest,
  contributionRule,
  goalCreateRequest,
  goalState,
  goalUpdateRequest,
  parseNumber,
  sortByPriority,
  statusLabel,
  toIsoDate,
  type Goal,
  type GoalForm,
} from './goals'

const api = useApi()
const goals = useAsync(async () => sortByPriority(await unwrap(api.GET('/api/goals'))))
const reload = () => void goals.run()
const minDate = isoDate(new Date())

// ----- create / edit -----
const editorOpen = ref(false)
const editing = ref<Goal | null>(null)
const form = ref<GoalForm>(emptyForm())
const saving = ref(false)
const saveError = ref<string | null>(null)
const statusItems = GOAL_STATUSES.map((s) => ({ title: statusLabel(s), value: s }))
const nameRule = (v: string) => (v ?? '').trim().length > 0 || 'Required'
const canSave = computed(
  () =>
    nameRule(form.value.name) === true &&
    amountRule(form.value.targetAmount) === true &&
    (editing.value !== null || amountRule(form.value.savedAmount, { required: false }) === true),
)

function emptyForm(): GoalForm {
  return { name: '', targetAmount: '', savedAmount: '', targetDate: null, priority: DEFAULT_PRIORITY, status: 'ACTIVE' }
}

function openEditor(goal?: Goal) {
  editing.value = goal ?? null
  form.value = goal
    ? {
        name: goal.name ?? '',
        targetAmount: goal.targetAmount != null ? String(goal.targetAmount) : '',
        savedAmount: '',
        targetDate: toIsoDate(goal.targetDate),
        priority: goal.priority ?? DEFAULT_PRIORITY,
        status: goal.status ?? 'ACTIVE',
      }
    : emptyForm()
  saveError.value = null
  editorOpen.value = true
}

async function saveGoal() {
  if (!canSave.value) return
  saving.value = true
  saveError.value = null
  const f = form.value
  try {
    const goal = editing.value
    if (goal?.id != null) {
      await unwrap(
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
    } else {
      await unwrap(api.POST('/api/goals', { body: goalCreateRequest(f) }))
    }
    editorOpen.value = false
    reload()
  } catch (e) {
    saveError.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}

// ----- contributions -----
const contributeOpen = ref(false)
const contributing = ref<Goal | null>(null)
const withdraw = ref(false)
const amountText = ref('')
const note = ref('')
const contributeBusy = ref(false)
const contributeError = ref<string | null>(null)
const contributionCheck = computed(() => contributionRule(amountText.value, withdraw.value, contributing.value?.savedAmount))

function openContribute(goal: Goal) {
  contributing.value = goal
  withdraw.value = false
  amountText.value = ''
  note.value = ''
  contributeError.value = null
  contributeOpen.value = true
}

async function saveContribution() {
  const id = contributing.value?.id
  const amount = parseNumber(amountText.value)
  if (id == null || amount === null || contributionCheck.value !== true) return
  contributeBusy.value = true
  contributeError.value = null
  try {
    await unwrap(
      api.POST('/api/goals/{id}/contributions', {
        params: { path: { id } },
        body: contributionRequest(amount, withdraw.value, note.value),
      }),
    )
    contributeOpen.value = false
    reload()
  } catch (e) {
    contributeError.value = toApiError(e).message
  } finally {
    contributeBusy.value = false
  }
}

// ----- delete -----
const confirmOpen = ref(false)
const deleting = ref<Goal | null>(null)
const deleteBusy = ref(false)
const deleteError = ref<string | null>(null)

function askDelete(goal: Goal) {
  deleting.value = goal
  deleteError.value = null
  confirmOpen.value = true
}

async function confirmDelete() {
  const id = deleting.value?.id
  if (id == null) return
  deleteBusy.value = true
  try {
    await unwrap(api.DELETE('/api/goals/{id}', { params: { path: { id } } }))
    confirmOpen.value = false
    reload()
  } catch (e) {
    deleteError.value = toApiError(e).message
    confirmOpen.value = false
  } finally {
    deleteBusy.value = false
  }
}
</script>

<template>
  <PageHeader title="Goals" subtitle="Savings targets and progress">
    <template #actions>
      <v-btn color="primary" :prepend-icon="mdiPlus" data-test="add-goal" @click="openEditor()">New goal</v-btn>
    </template>
  </PageHeader>

  <v-alert v-if="deleteError" type="error" variant="tonal" class="mb-4" closable @click:close="deleteError = null">{{ deleteError }}</v-alert>

  <AsyncView :data="goals.data.value" :error="goals.error.value" :loading="goals.loading.value" @retry="reload">
    <template #default="{ data }">
      <EmptyState
        v-if="data.length === 0"
        :icon="mdiFlagOutline"
        title="No goals yet"
        text="Create a savings goal (emergency fund, trip, gadget…) to track progress."
      />
      <v-row v-else>
        <v-col v-for="g in data" :key="g.id" cols="12" md="6">
          <v-card data-test="goal-card">
            <v-card-item>
              <v-card-title class="text-title-medium">{{ g.name ?? 'Goal' }}</v-card-title>
              <template #append>
                <v-chip size="small" variant="tonal" :color="goalState(g).color" data-test="goal-state">{{ goalState(g).label }}</v-chip>
                <v-menu>
                  <template #activator="{ props }">
                    <v-btn v-bind="props" :icon="mdiDotsVertical" variant="text" size="small" aria-label="Goal actions" data-test="goal-menu" />
                  </template>
                  <v-list density="compact">
                    <v-list-item title="Edit" data-test="edit-goal" @click="openEditor(g)" />
                    <v-list-item title="Delete" data-test="delete-goal" @click="askDelete(g)" />
                  </v-list>
                </v-menu>
              </template>
            </v-card-item>
            <v-card-text>
              <v-progress-linear
                :model-value="Math.min(100, Math.max(0, g.percentComplete ?? 0))"
                :color="g.status === 'ACHIEVED' ? 'success' : 'primary'"
                height="10"
                rounded
                :aria-label="`${g.name ?? 'Goal'} progress`"
              />
              <div class="mt-2" data-test="goal-progress">
                {{ formatINR(g.savedAmount ?? 0, { whole: true }) }} of {{ formatINR(g.targetAmount ?? 0, { whole: true }) }} ·
                {{ Math.round(g.percentComplete ?? 0) }}%
              </div>
              <div class="d-flex flex-wrap ga-4 mt-2 text-body-medium">
                <div>
                  <div class="text-body-small text-medium-emphasis">Status</div>
                  <div data-test="goal-status">{{ statusLabel(g.status) }}</div>
                </div>
                <div v-if="g.targetDate">
                  <div class="text-body-small text-medium-emphasis">Target date</div>
                  <div>{{ formatDate(g.targetDate) }}</div>
                </div>
                <div v-if="g.requiredMonthly != null && g.status !== 'ACHIEVED'">
                  <div class="text-body-small text-medium-emphasis">Needed / month</div>
                  <div data-test="goal-required">{{ formatINR(g.requiredMonthly, { whole: true }) }}</div>
                </div>
                <div v-if="g.projectedCompletion && g.status !== 'ACHIEVED'">
                  <div class="text-body-small text-medium-emphasis">Projected</div>
                  <div data-test="goal-projected">{{ formatMonth(g.projectedCompletion) }}</div>
                </div>
                <div>
                  <div class="text-body-small text-medium-emphasis">Priority</div>
                  <div>{{ g.priority ?? '-' }}</div>
                </div>
              </div>
            </v-card-text>
            <v-card-actions>
              <v-spacer />
              <v-btn variant="tonal" color="primary" :prepend-icon="mdiPiggyBankOutline" data-test="contribute" @click="openContribute(g)">
                Add / withdraw
              </v-btn>
            </v-card-actions>
          </v-card>
        </v-col>
      </v-row>
    </template>
  </AsyncView>

  <v-dialog v-model="editorOpen" max-width="460">
    <v-card :title="editing ? 'Edit goal' : 'New goal'">
      <v-card-text>
        <v-text-field v-model="form.name" label="Name" maxlength="255" :rules="[nameRule]" data-test="goal-name" />
        <v-text-field v-model="form.targetAmount" label="Target amount" prefix="₹" inputmode="decimal" :rules="[(v: string) => amountRule(v)]" data-test="goal-target" />
        <v-text-field
          v-if="!editing"
          v-model="form.savedAmount"
          label="Already saved (optional)"
          prefix="₹"
          inputmode="decimal"
          :rules="[(v: string) => amountRule(v, { required: false })]"
          data-test="goal-saved"
        />
        <v-text-field
          v-model="form.targetDate"
          label="Target date (optional)"
          type="date"
          :min="minDate"
          clearable
          persistent-clear
          data-test="goal-date"
        />
        <div class="d-flex align-center ga-2">
          <span>Priority</span>
          <v-slider v-model="form.priority" :min="1" :max="5" :step="1" show-ticks="always" hide-details color="primary" aria-label="Priority" />
          <span>{{ form.priority }}</span>
        </div>
        <v-select v-if="editing" v-model="form.status" :items="statusItems" label="Status" class="mt-4" data-test="goal-status-select" />
        <div v-if="saveError" class="text-error mt-2" role="alert">{{ saveError }}</div>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="saving" @click="editorOpen = false">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :loading="saving" :disabled="!canSave" data-test="save-goal" @click="saveGoal">
          {{ editing ? 'Save' : 'Create' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <v-dialog v-model="contributeOpen" max-width="400">
    <v-card :title="contributing?.name ?? 'Goal'">
      <v-card-text>
        <v-btn-toggle v-model="withdraw" mandatory color="primary" variant="outlined" divided class="mb-4">
          <v-btn :value="false" :prepend-icon="mdiPlus" data-test="mode-add">Add</v-btn>
          <v-btn :value="true" :prepend-icon="mdiMinus" data-test="mode-withdraw">Withdraw</v-btn>
        </v-btn-toggle>
        <v-text-field
          v-model="amountText"
          label="Amount"
          prefix="₹"
          inputmode="decimal"
          :rules="[() => contributionCheck]"
          :hint="withdraw ? `${formatINR(contributing?.savedAmount ?? 0)} saved` : undefined"
          data-test="contribution-amount"
        />
        <v-text-field v-model="note" label="Note (optional)" maxlength="255" data-test="contribution-note" />
        <div v-if="contributeError" class="text-error mt-2" role="alert">{{ contributeError }}</div>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="contributeBusy" @click="contributeOpen = false">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :loading="contributeBusy" :disabled="contributionCheck !== true" data-test="save-contribution" @click="saveContribution">
          Save
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <ConfirmDialog
    v-model="confirmOpen"
    title="Delete goal?"
    :message="`Delete &quot;${deleting?.name ?? 'this goal'}&quot; and its contribution history?`"
    :busy="deleteBusy"
    @confirm="confirmDelete"
  />
</template>
