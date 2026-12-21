<script setup lang="ts">
import { mdiAutorenew, mdiBankTransfer, mdiCash, mdiCellphoneText, mdiCreditCardOutline, mdiDotsHorizontal } from '@mdi/js'
import { formatINR } from '@/shared/utils/format'
import { methodLabel, share, type MethodSpend } from '../dashboard'

/** Spend by payment method: UPI, card, bank transfer, cash, autopay. */
defineProps<{ methods: MethodSpend[]; total: number }>()
const ICONS: Record<string, string> = {
  UPI: mdiCellphoneText,
  CARD: mdiCreditCardOutline,
  BANK_TRANSFER: mdiBankTransfer,
  CASH: mdiCash,
  AUTOPAY: mdiAutorenew,
}
</script>

<template>
  <v-list class="pa-0 bg-transparent" density="compact" data-test="method-list">
    <v-list-item v-for="m in methods" :key="m.method" class="px-0" :data-test="`method-${m.method}`">
      <template #prepend>
        <v-icon :icon="ICONS[m.method ?? ''] ?? mdiDotsHorizontal" class="me-3" />
      </template>
      <v-list-item-title>{{ methodLabel(m.method) }}</v-list-item-title>
      <v-progress-linear :model-value="share(Number(m.spent ?? 0), total)" color="primary" rounded height="4" class="mt-1" />
      <template #append>
        <div class="text-end ms-3">
          <div class="text-body-medium font-weight-medium">{{ formatINR(Number(m.spent ?? 0), { whole: true }) }}</div>
          <div class="text-body-small text-medium-emphasis">{{ share(Number(m.spent ?? 0), total) }}% · {{ m.transactionCount ?? 0 }}</div>
        </div>
      </template>
    </v-list-item>
  </v-list>
</template>
