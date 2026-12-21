<script setup lang="ts">
import { mdiBankOutline, mdiCreditCardOutline } from '@mdi/js'
import { formatINR } from '@/shared/utils/format'
import { share, sourceLabel, type SpendSource } from '../dashboard'

/** Spend per bank account and card, each linking to its transactions for the period. */
const props = defineProps<{ sources: SpendSource[]; total: number; from: string; to: string }>()
const link = (s: SpendSource) => ({
  path: '/transactions',
  query: { [s.type === 'CARD' ? 'creditCardId' : 'accountId']: String(s.id), from: props.from, to: props.to, type: 'DEBIT' },
})
</script>

<template>
  <v-list class="pa-0 bg-transparent" lines="two" data-test="source-list">
    <v-list-item v-for="s in sources" :key="s.key" :to="link(s)" class="px-0" :data-test="`source-${s.key}`">
      <template #prepend>
        <v-avatar :color="s.type === 'CARD' ? 'secondary' : 'primary'" variant="tonal">
          <v-icon :icon="s.type === 'CARD' ? mdiCreditCardOutline : mdiBankOutline" />
        </v-avatar>
      </template>
      <v-list-item-title>{{ sourceLabel(s) }}</v-list-item-title>
      <v-list-item-subtitle>
        {{ s.transactionCount ?? 0 }} payments<template v-if="s.bank && s.bank !== s.name"> · {{ s.bank }}</template>
        <template v-if="s.type === 'ACCOUNT' && Number(s.received ?? 0) > 0"> · {{ formatINR(Number(s.received), { whole: true }) }} in</template>
      </v-list-item-subtitle>
      <v-progress-linear :model-value="share(Number(s.spent ?? 0), total)" :color="s.type === 'CARD' ? 'secondary' : 'primary'" rounded height="4" class="mt-1" />
      <template #append>
        <div class="text-end ms-3">
          <div class="text-title-small font-weight-medium">{{ formatINR(Number(s.spent ?? 0), { whole: true }) }}</div>
          <div class="text-body-small text-medium-emphasis">{{ share(Number(s.spent ?? 0), total) }}%</div>
        </div>
      </template>
    </v-list-item>
  </v-list>
</template>
