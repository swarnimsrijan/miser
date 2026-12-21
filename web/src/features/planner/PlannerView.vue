<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { mdiArrowBottomLeft, mdiArrowTopRight, mdiClose, mdiFlagOutline, mdiPlay, mdiPlus, mdiRestart } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import { formatDate, formatINR, formatMonth } from '@/shared/utils/format'
import SavingsChart from './SavingsChart.vue'
import {
  CATEGORY_MAX,
  CATEGORY_MIN,
  HORIZON_MONTHS,
  INCOME_MAX,
  INCOME_MIN,
  basedOnLabel,
  categoryChangeLabel,
  completionLabel,
  emptyScenario,
  goalEtaChange,
  hasChanges,
  savingsSeries,
  signedINR,
  sortCategories,
  upcomingMonths,
  whatIfRequest,
  type WhatIfResponse,
} from './planner'

const api = useApi()
const forecast = useAsync(() => unwrap(api.GET('/api/planner/forecast', { params: { query: { months: HORIZON_MONTHS } } })))

const inputs = reactive(emptyScenario())
const result = ref<WhatIfResponse | null>(null)
const running = ref(false)
const runError = ref<string | null>(null)
const changed = computed(() => hasChanges(inputs))

const categories = computed(() => sortCategories(forecast.data.value?.categories))
const baseScenario = computed(() => result.value?.baseline ?? forecast.data.value?.baseline)
const scenario = computed(() => result.value?.scenario ?? null)
const delta = computed(() => result.value?.monthlySavingsDelta ?? null)
const goals = computed(() => result.value?.goals ?? forecast.data.value?.goals ?? [])
const basedOn = computed(() => basedOnLabel(forecast.data.value?.basedOn))
const series = computed(() => savingsSeries(baseScenario.value?.months, scenario.value?.months))
const metrics = computed(() => {
  const b = baseScenario.value
  const s = scenario.value
  return [
    { label: 'Monthly income', base: b?.monthlyIncome, scen: s?.monthlyIncome },
    { label: 'Monthly expense', base: b?.monthlyExpense, scen: s?.monthlyExpense },
    { label: 'Monthly savings', base: b?.monthlySavings, scen: s?.monthlySavings },
    { label: `Saved in ${HORIZON_MONTHS} months`, base: b?.totalSavings, scen: s?.totalSavings },
  ]
})

const percent = (v: number) => `${v > 0 ? '+' : ''}${Math.round(v)}%`
const categoryValue = (id: number | undefined) => inputs.categoryChanges.get(id ?? null) ?? 0
const setCategory = (id: number | undefined, v: number) => inputs.categoryChanges.set(id ?? null, v)

function reset() {
  Object.assign(inputs, emptyScenario())
  result.value = null
  runError.value = null
}

async function run() {
  running.value = true
  runError.value = null
  try {
    result.value = await unwrap(api.POST('/api/planner/what-if', { body: whatIfRequest(inputs) }))
  } catch (e) {
    runError.value = toApiError(e).message
  } finally {
    running.value = false
  }
}

// ----- one-off dialog -----
const months = upcomingMonths()
const monthItems = months.map((m) => ({ title: formatMonth(m), value: m }))
const oneOffOpen = ref(false)
const draft = reactive({ isExpense: true, month: months[0] ?? '', amount: '', label: '' })
const draftAmount = computed(() => {
  const n = Number(draft.amount.trim())
  return draft.amount.trim() && Number.isFinite(n) && n > 0 ? n : null
})
const amountRule = () => draftAmount.value !== null || 'Enter an amount above zero'

function openOneOff() {
  Object.assign(draft, { isExpense: true, month: months[0] ?? '', amount: '', label: '' })
  oneOffOpen.value = true
}

function addOneOff() {
  if (draftAmount.value === null) return
  inputs.oneOffs.push({ month: draft.month, amount: draftAmount.value, label: draft.label.trim(), isExpense: draft.isExpense })
  oneOffOpen.value = false
}
</script>

<template>
  <PageHeader title="Planner" :subtitle="`Forecast the next ${HORIZON_MONTHS} months and try what-if scenarios`">
    <template #actions>
      <v-btn v-if="changed || result" variant="text" :prepend-icon="mdiRestart" data-test="reset" @click="reset">Reset</v-btn>
    </template>
  </PageHeader>

  <AsyncView :data="forecast.data.value" :error="forecast.error.value" :loading="forecast.loading.value" @retry="forecast.run()">
    <v-row>
      <!-- Results: right on wide screens, first on phones -->
      <v-col cols="12" md="7" order-md="2">
        <v-card class="mb-4">
          <v-card-item>
            <v-card-title>{{ scenario ? 'Baseline vs scenario' : `Baseline forecast (${HORIZON_MONTHS} months)` }}</v-card-title>
            <v-card-subtitle v-if="basedOn" data-test="based-on">{{ basedOn }}</v-card-subtitle>
          </v-card-item>
          <v-card-text>
            <v-row dense>
              <v-col v-for="m in metrics" :key="m.label" cols="6" sm="3">
                <div class="text-body-small text-medium-emphasis">{{ m.label }}</div>
                <div class="text-title-medium font-weight-medium">{{ formatINR(m.base, { whole: true }) }}</div>
                <div v-if="scenario" class="text-title-small text-primary">→ {{ formatINR(m.scen, { whole: true }) }}</div>
              </v-col>
            </v-row>
            <v-sheet
              v-if="delta !== null"
              rounded
              class="pa-3 mt-3 text-title-medium font-weight-medium"
              :color="delta >= 0 ? 'success' : 'error'"
              variant="tonal"
              data-test="savings-delta"
            >
              Monthly savings change: {{ signedINR(delta) }}
            </v-sheet>
            <div class="mt-4">
              <SavingsChart v-if="series.labels.length" :series="series" />
              <div v-else class="text-medium-emphasis py-8 text-center">Not enough history to forecast yet.</div>
            </div>
          </v-card-text>
        </v-card>

        <v-card title="Goal ETAs">
          <v-card-text>
            <div v-if="goals.length === 0" class="text-medium-emphasis">No active goals.</div>
            <v-list v-else density="compact" class="pa-0">
              <v-list-item v-for="g in goals" :key="g.goalId" :prepend-icon="mdiFlagOutline" class="px-0" data-test="goal-eta">
                <v-list-item-title>{{ g.name ?? 'Goal' }}</v-list-item-title>
                <v-list-item-subtitle>
                  Baseline: {{ completionLabel(g.baselineCompletion) }}
                  <template v-if="result"> · Scenario: {{ completionLabel(g.scenarioCompletion) }}</template>
                  <template v-if="g.targetDate"> · Target {{ formatDate(g.targetDate) }}</template>
                </v-list-item-subtitle>
                <template v-if="result && goalEtaChange(g)" #append>
                  <span :class="goalEtaChange(g)?.tone ? `text-${goalEtaChange(g)?.tone}` : ''" data-test="goal-eta-change">
                    {{ goalEtaChange(g)?.text }}
                  </span>
                </template>
              </v-list-item>
            </v-list>
          </v-card-text>
        </v-card>
      </v-col>

      <!-- Scenario editor -->
      <v-col cols="12" md="5" order-md="1">
        <v-card title="What if…">
          <v-card-text>
            <div>Income change: <span data-test="income-label">{{ percent(inputs.incomeChangePercent) }}</span></div>
            <v-slider
              v-model="inputs.incomeChangePercent"
              :min="INCOME_MIN"
              :max="INCOME_MAX"
              :step="5"
              color="primary"
              hide-details
              aria-label="Income change percent"
              data-test="income-change"
            />
            <v-text-field
              v-model="inputs.extraMonthlyIncome"
              label="Extra monthly income"
              prefix="₹"
              inputmode="decimal"
              hint="e.g. a side gig or rent received"
              persistent-hint
              class="mt-2"
              data-test="extra-income"
            />

            <div class="text-title-small mt-4">Category spending</div>
            <div v-if="categories.length === 0" class="text-medium-emphasis py-2">No spending history yet.</div>
            <div v-for="c in categories" :key="c.categoryId ?? 'none'" data-test="category-row">
              <div class="d-flex justify-space-between ga-2 text-body-medium mt-2">
                <span class="text-truncate">{{ c.category ?? 'Uncategorized' }}</span>
                <span class="text-medium-emphasis">{{ categoryChangeLabel(c.baselineMonthly, categoryValue(c.categoryId)) }}</span>
              </div>
              <v-slider
                :model-value="categoryValue(c.categoryId)"
                :min="CATEGORY_MIN"
                :max="CATEGORY_MAX"
                :step="5"
                color="primary"
                hide-details
                :aria-label="`${c.category ?? 'Uncategorized'} change percent`"
                @update:model-value="(v: number) => setCategory(c.categoryId, v)"
              />
            </div>

            <div class="d-flex align-center mt-4">
              <span class="text-title-small flex-grow-1">One-off events</span>
              <v-btn variant="text" :prepend-icon="mdiPlus" data-test="add-one-off" @click="openOneOff">Add</v-btn>
            </div>
            <v-list v-if="inputs.oneOffs.length" density="compact" class="pa-0">
              <v-list-item
                v-for="(o, i) in inputs.oneOffs"
                :key="i"
                class="px-0"
                :prepend-icon="o.isExpense ? mdiArrowTopRight : mdiArrowBottomLeft"
                :title="o.label || 'Event'"
                :subtitle="`${formatMonth(o.month)} · ${o.isExpense ? 'Expense' : 'Income'} ${formatINR(o.amount, { whole: true })}`"
                data-test="one-off"
              >
                <template #append>
                  <v-btn :icon="mdiClose" variant="text" size="small" aria-label="Remove event" @click="inputs.oneOffs.splice(i, 1)" />
                </template>
              </v-list-item>
            </v-list>

            <div v-if="runError" class="text-error mt-2" role="alert">{{ runError }}</div>
            <v-btn color="primary" block class="mt-4" :prepend-icon="mdiPlay" :loading="running" data-test="run-scenario" @click="run">
              Run scenario
            </v-btn>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </AsyncView>

  <v-dialog v-model="oneOffOpen" max-width="400">
    <v-card title="One-off event">
      <v-card-text>
        <v-btn-toggle v-model="draft.isExpense" mandatory color="primary" variant="outlined" divided class="mb-4">
          <v-btn :value="true" data-test="one-off-expense">Expense</v-btn>
          <v-btn :value="false" data-test="one-off-income">Income</v-btn>
        </v-btn-toggle>
        <v-select v-model="draft.month" :items="monthItems" label="Month" data-test="one-off-month" />
        <v-text-field v-model="draft.amount" label="Amount" prefix="₹" inputmode="decimal" :rules="[amountRule]" data-test="one-off-amount" />
        <v-text-field
          v-model="draft.label"
          label="Label"
          maxlength="100"
          :placeholder="draft.isExpense ? 'e.g. Goa trip' : 'e.g. Annual bonus'"
          data-test="one-off-label"
        />
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" @click="oneOffOpen = false">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :disabled="draftAmount === null" data-test="save-one-off" @click="addOneOff">Add</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
