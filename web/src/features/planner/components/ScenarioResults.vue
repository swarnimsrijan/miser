<script setup lang="ts">
import { computed } from 'vue'
import { formatINR } from '@/shared/utils/format'
import SavingsChart from './SavingsChart.vue'
import { HORIZON_MONTHS, savingsSeries, signedINR, type WhatIfResponse } from '../planner'

type Scenario = WhatIfResponse['baseline']

/** Baseline (and, once run, scenario) totals, the savings change and the savings chart. */
const props = defineProps<{ baseline: Scenario | undefined; scenario: Scenario | null; delta: number | null; basedOn: string | null }>()

const series = computed(() => savingsSeries(props.baseline?.months, props.scenario?.months))
const metrics = computed(() => {
  const b = props.baseline
  const s = props.scenario
  return [
    { label: 'Monthly income', base: b?.monthlyIncome, scen: s?.monthlyIncome },
    { label: 'Monthly expense', base: b?.monthlyExpense, scen: s?.monthlyExpense },
    { label: 'Monthly savings', base: b?.monthlySavings, scen: s?.monthlySavings },
    { label: `Saved in ${HORIZON_MONTHS} months`, base: b?.totalSavings, scen: s?.totalSavings },
  ]
})
</script>

<template>
  <v-card>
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
</template>
