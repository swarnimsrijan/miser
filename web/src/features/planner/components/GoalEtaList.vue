<script setup lang="ts">
import { mdiFlagOutline } from '@mdi/js'
import { formatDate } from '@/shared/utils/format'
import { completionLabel, goalEtaChange, type GoalEta } from '../planner'

/** When each active goal completes; with [showScenario], also under the scenario and the change. */
defineProps<{ goals: GoalEta[]; showScenario: boolean }>()
</script>

<template>
  <v-card title="Goal ETAs">
    <v-card-text>
      <div v-if="goals.length === 0" class="text-medium-emphasis">No active goals.</div>
      <v-list v-else density="compact" class="pa-0">
        <v-list-item v-for="g in goals" :key="g.goalId" :prepend-icon="mdiFlagOutline" class="px-0" data-test="goal-eta">
          <v-list-item-title>{{ g.name ?? 'Goal' }}</v-list-item-title>
          <v-list-item-subtitle>
            Baseline: {{ completionLabel(g.baselineCompletion) }}
            <template v-if="showScenario"> · Scenario: {{ completionLabel(g.scenarioCompletion) }}</template>
            <template v-if="g.targetDate"> · Target {{ formatDate(g.targetDate) }}</template>
          </v-list-item-subtitle>
          <template v-if="showScenario && goalEtaChange(g)" #append>
            <span :class="goalEtaChange(g)?.tone ? `text-${goalEtaChange(g)?.tone}` : ''" data-test="goal-eta-change">
              {{ goalEtaChange(g)?.text }}
            </span>
          </template>
        </v-list-item>
      </v-list>
    </v-card-text>
  </v-card>
</template>
