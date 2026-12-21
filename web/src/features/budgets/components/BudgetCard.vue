<script setup lang="ts">
import { mdiDeleteOutline, mdiPencilOutline } from '@mdi/js'
import { formatINR } from '@/shared/utils/format'
import { budgetStatusColor, budgetStatusLabel, onPaceToExceed, projectedLabel, remainingLabel, type BudgetStatus } from '../budgets'

/** One category's budget for the month. [editable] shows the edit button. */
defineProps<{ status: BudgetStatus; editable: boolean }>()
defineEmits<{ edit: []; delete: [] }>()
</script>

<template>
  <v-card data-test="budget-card">
    <v-card-item>
      <v-card-title class="text-title-medium">{{ status.category ?? 'Category' }}</v-card-title>
      <template #append>
        <v-chip size="small" variant="tonal" :color="budgetStatusColor(status.status)" data-test="budget-status">
          {{ budgetStatusLabel(status.status) }}
        </v-chip>
        <v-btn v-if="editable" :icon="mdiPencilOutline" variant="text" size="small" aria-label="Edit budget" data-test="edit-budget" @click="$emit('edit')" />
        <v-btn :icon="mdiDeleteOutline" variant="text" size="small" aria-label="Remove budget" data-test="delete-budget" @click="$emit('delete')" />
      </template>
    </v-card-item>
    <v-card-text>
      <v-progress-linear
        :model-value="Math.min(100, Math.max(0, status.percentUsed ?? 0))"
        :color="budgetStatusColor(status.status)"
        height="10"
        rounded
        :aria-label="`${status.category ?? 'Budget'} used`"
        data-test="budget-progress"
      />
      <div class="d-flex flex-wrap justify-space-between ga-2 mt-2">
        <span>
          {{ formatINR(status.spent ?? 0, { whole: true }) }} of {{ formatINR(status.monthlyLimit ?? 0, { whole: true }) }}
          ({{ Math.round(status.percentUsed ?? 0) }}%)
        </span>
        <span :class="{ 'text-error': (status.remaining ?? 0) < 0 }" data-test="budget-remaining">{{ remainingLabel(status.remaining) }}</span>
      </div>
      <div
        v-if="projectedLabel(status)"
        class="text-body-medium mt-1"
        :class="onPaceToExceed(status) ? 'text-error' : 'text-medium-emphasis'"
        data-test="budget-projected"
      >
        {{ projectedLabel(status) }}
      </div>
    </v-card-text>
  </v-card>
</template>
