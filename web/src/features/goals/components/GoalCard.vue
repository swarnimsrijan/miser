<script setup lang="ts">
import { mdiDotsVertical, mdiPiggyBankOutline } from '@mdi/js'
import LabeledValue from '@/shared/components/LabeledValue.vue'
import { formatDate, formatINR, formatMonth } from '@/shared/utils/format'
import { goalState, statusLabel, type Goal } from '../goals'

/** One goal: progress, key dates and its actions. */
defineProps<{ goal: Goal }>()
defineEmits<{ edit: []; delete: []; contribute: [] }>()
</script>

<template>
  <v-card data-test="goal-card">
    <v-card-item>
      <v-card-title class="text-title-medium">{{ goal.name ?? 'Goal' }}</v-card-title>
      <template #append>
        <v-chip size="small" variant="tonal" :color="goalState(goal).color" data-test="goal-state">{{ goalState(goal).label }}</v-chip>
        <v-menu>
          <template #activator="{ props }">
            <v-btn v-bind="props" :icon="mdiDotsVertical" variant="text" size="small" aria-label="Goal actions" data-test="goal-menu" />
          </template>
          <v-list density="compact">
            <v-list-item title="Edit" data-test="edit-goal" @click="$emit('edit')" />
            <v-list-item title="Delete" data-test="delete-goal" @click="$emit('delete')" />
          </v-list>
        </v-menu>
      </template>
    </v-card-item>
    <v-card-text>
      <v-progress-linear
        :model-value="Math.min(100, Math.max(0, goal.percentComplete ?? 0))"
        :color="goal.status === 'ACHIEVED' ? 'success' : 'primary'"
        height="10"
        rounded
        :aria-label="`${goal.name ?? 'Goal'} progress`"
      />
      <div class="mt-2" data-test="goal-progress">
        {{ formatINR(goal.savedAmount ?? 0, { whole: true }) }} of {{ formatINR(goal.targetAmount ?? 0, { whole: true }) }} ·
        {{ Math.round(goal.percentComplete ?? 0) }}%
      </div>
      <div class="d-flex flex-wrap ga-4 mt-2 text-body-medium">
        <LabeledValue label="Status" :value="statusLabel(goal.status)" value-test="goal-status" />
        <LabeledValue v-if="goal.targetDate" label="Target date" :value="formatDate(goal.targetDate)" />
        <LabeledValue
          v-if="goal.requiredMonthly != null && goal.status !== 'ACHIEVED'"
          label="Needed / month"
          :value="formatINR(goal.requiredMonthly, { whole: true })"
          value-test="goal-required"
        />
        <LabeledValue
          v-if="goal.projectedCompletion && goal.status !== 'ACHIEVED'"
          label="Projected"
          :value="formatMonth(goal.projectedCompletion)"
          value-test="goal-projected"
        />
        <LabeledValue label="Priority" :value="goal.priority ?? '-'" />
      </div>
    </v-card-text>
    <v-card-actions>
      <v-spacer />
      <v-btn variant="tonal" color="primary" :prepend-icon="mdiPiggyBankOutline" data-test="contribute" @click="$emit('contribute')">
        Add / withdraw
      </v-btn>
    </v-card-actions>
  </v-card>
</template>
