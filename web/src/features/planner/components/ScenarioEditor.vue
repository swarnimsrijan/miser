<script setup lang="ts">
import { ref } from 'vue'
import { mdiArrowBottomLeft, mdiArrowTopRight, mdiClose, mdiPlay, mdiPlus } from '@mdi/js'
import { formatINR, formatMonth } from '@/shared/utils/format'
import OneOffDialog from './OneOffDialog.vue'
import { CATEGORY_MAX, CATEGORY_MIN, INCOME_MAX, INCOME_MIN, categoryChangeLabel, type CategoryLine, type ScenarioInputs } from '../planner'

/** The "What if…" inputs: income change, per-category changes and one-off events. Edits [inputs] in place. */
defineProps<{ categories: CategoryLine[]; running: boolean; error: string | null }>()
const inputs = defineModel<ScenarioInputs>('inputs', { required: true })
defineEmits<{ run: [] }>()

const oneOffOpen = ref(false)
const percent = (v: number) => `${v > 0 ? '+' : ''}${Math.round(v)}%`
const categoryValue = (id: number | undefined) => inputs.value.categoryChanges.get(id ?? null) ?? 0
const setCategory = (id: number | undefined, v: number) => inputs.value.categoryChanges.set(id ?? null, v)
</script>

<template>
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
        <v-btn variant="text" :prepend-icon="mdiPlus" data-test="add-one-off" @click="oneOffOpen = true">Add</v-btn>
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

      <div v-if="error" class="text-error mt-2" role="alert">{{ error }}</div>
      <v-btn color="primary" block class="mt-4" :prepend-icon="mdiPlay" :loading="running" data-test="run-scenario" @click="$emit('run')">
        Run scenario
      </v-btn>
    </v-card-text>
  </v-card>

  <OneOffDialog v-model="oneOffOpen" @add="(o) => inputs.oneOffs.push(o)" />
</template>
