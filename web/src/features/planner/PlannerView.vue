<script setup lang="ts">
import { computed, ref } from 'vue'
import { mdiRestart } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAction } from '@/shared/composables/useAction'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import GoalEtaList from './components/GoalEtaList.vue'
import ScenarioEditor from './components/ScenarioEditor.vue'
import ScenarioResults from './components/ScenarioResults.vue'
import { HORIZON_MONTHS, basedOnLabel, emptyScenario, hasChanges, sortCategories, whatIfRequest, type WhatIfResponse } from './planner'

const api = useApi()
const forecast = useAsync(() => unwrap(api.GET('/api/planner/forecast', { params: { query: { months: HORIZON_MONTHS } } })))

const inputs = ref(emptyScenario())
const result = ref<WhatIfResponse | null>(null)
const runAction = useAction()
const changed = computed(() => hasChanges(inputs.value))

const categories = computed(() => sortCategories(forecast.data.value?.categories))
const baseline = computed(() => result.value?.baseline ?? forecast.data.value?.baseline)
const goals = computed(() => result.value?.goals ?? forecast.data.value?.goals ?? [])
const basedOn = computed(() => basedOnLabel(forecast.data.value?.basedOn))

function reset() {
  inputs.value = emptyScenario()
  result.value = null
  runAction.reset()
}

async function run() {
  await runAction.run(async () => {
    result.value = await unwrap(api.POST('/api/planner/what-if', { body: whatIfRequest(inputs.value) }))
  })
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
        <ScenarioResults :baseline="baseline" :scenario="result?.scenario ?? null" :delta="result?.monthlySavingsDelta ?? null" :based-on="basedOn" class="mb-4" />
        <GoalEtaList :goals="goals" :show-scenario="result !== null" />
      </v-col>
      <v-col cols="12" md="5" order-md="1">
        <ScenarioEditor v-model:inputs="inputs" :categories="categories" :running="runAction.busy.value" :error="runAction.error.value" @run="run" />
      </v-col>
    </v-row>
  </AsyncView>
</template>
