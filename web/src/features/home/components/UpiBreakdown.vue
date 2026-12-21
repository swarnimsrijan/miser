<script setup lang="ts">
import { mdiCellphoneText } from '@mdi/js'
import { formatINR } from '@/shared/utils/format'
import type { UpiSourceSpend } from '../dashboard'

/**
 * UPI spend per account or card with the UPI IDs linked to it. Statements don't
 * say which of several UPI IDs on one account paid, so they share its total.
 */
defineProps<{ rows: UpiSourceSpend[] }>()
</script>

<template>
  <v-list class="pa-0 bg-transparent" lines="two" data-test="upi-list">
    <v-list-item v-for="r in rows" :key="r.sourceKey" class="px-0" :data-test="`upi-${r.sourceKey}`">
      <template #prepend>
        <v-avatar color="success" variant="tonal"><v-icon :icon="mdiCellphoneText" /></v-avatar>
      </template>
      <v-list-item-title>{{ r.sourceName }}</v-list-item-title>
      <div class="d-flex flex-wrap ga-1 mt-1">
        <v-chip v-for="u in r.upiIds" :key="u.id" size="x-small" label>{{ u.handle }}<template v-if="u.app"> · {{ u.app }}</template></v-chip>
        <span v-if="!r.upiIds?.length" class="text-body-small text-medium-emphasis">No UPI ID added for this one</span>
      </div>
      <template #append>
        <div class="text-end ms-3">
          <div class="text-title-small font-weight-medium">{{ formatINR(Number(r.spent ?? 0), { whole: true }) }}</div>
          <div class="text-body-small text-medium-emphasis">{{ r.transactionCount ?? 0 }} payments</div>
        </div>
      </template>
    </v-list-item>
  </v-list>
</template>
