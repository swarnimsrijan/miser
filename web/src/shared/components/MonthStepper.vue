<script setup lang="ts">
import { computed } from 'vue'
import { mdiChevronLeft, mdiChevronRight } from '@mdi/js'
import { formatMonth, isoMonth, shiftMonth } from '@/shared/utils/format'

/** ‹ Dec 2026 › month picker. v-model is the first day of the month; it can't go past [max]. */
const props = defineProps<{ max?: Date }>()
const month = defineModel<Date>({ required: true })
const atMax = computed(() => props.max !== undefined && isoMonth(month.value) >= isoMonth(props.max))
const shift = (delta: number) => (month.value = shiftMonth(month.value, delta))
</script>

<template>
  <div class="d-flex align-center justify-center ga-2">
    <v-btn :icon="mdiChevronLeft" variant="text" aria-label="Previous month" data-test="prev-month" @click="shift(-1)" />
    <span class="text-title-medium font-weight-medium" data-test="month-label">{{ formatMonth(isoMonth(month)) }}</span>
    <v-btn :icon="mdiChevronRight" variant="text" aria-label="Next month" :disabled="atMax" data-test="next-month" @click="shift(1)" />
  </div>
</template>
