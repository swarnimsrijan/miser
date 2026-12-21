<script setup lang="ts">
import { computed } from 'vue'
import { mdiArrowBottomLeft, mdiArrowTopRight, mdiSwapHorizontal } from '@mdi/js'
import { formatDate, formatINR } from '@/shared/utils/format'
import type { Transaction } from '../filters'

/** One transaction: money in green, out red; transfers between own accounts muted and labelled. */
const props = defineProps<{ transaction: Transaction }>()
defineEmits<{ edit: [] }>()

const t = computed(() => props.transaction)
const credit = computed(() => t.value.transactionType === 'CREDIT')
const title = computed(() => t.value.merchant?.trim() || t.value.description || 'Transaction')
const category = computed(() => [t.value.category, t.value.subCategory].filter(Boolean).join(' › '))
const icon = computed(() => (t.value.transfer ? mdiSwapHorizontal : credit.value ? mdiArrowBottomLeft : mdiArrowTopRight))
const amountClass = computed(() => (t.value.transfer ? 'text-medium-emphasis' : credit.value ? 'text-success' : 'text-error'))
</script>

<template>
  <v-list-item :class="{ 'tx-transfer': t.transfer }" :data-test="`tx-${t.id}`" :aria-label="`Edit ${title}`" link @click="$emit('edit')">
    <template #prepend>
      <v-avatar :color="t.transfer ? undefined : credit ? 'success' : 'error'" variant="tonal">
        <v-icon :icon="icon" size="20" />
      </v-avatar>
    </template>
    <v-list-item-title>{{ title }}</v-list-item-title>
    <v-list-item-subtitle class="d-flex flex-wrap align-center ga-2">
      <span>{{ formatDate(t.transactionDate) }}</span>
      <span v-if="category">{{ category }}</span>
      <v-chip v-if="t.transfer" size="x-small" label data-test="transfer-label">Transfer</v-chip>
    </v-list-item-subtitle>
    <template #append>
      <span class="text-title-small font-weight-medium" :class="[amountClass, { 'text-decoration-line-through': t.transfer }]" data-test="amount">
        {{ credit ? '+' : '−' }}{{ formatINR(t.amount) }}
      </span>
    </template>
  </v-list-item>
</template>

<style scoped>
/* Transfers between own accounts don't count as income or spend. */
.tx-transfer {
  opacity: 0.6;
}
</style>
