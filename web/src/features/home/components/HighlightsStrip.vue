<script setup lang="ts">
import { mdiChartDonut, mdiCellphoneText, mdiCreditCardOutline, mdiPiggyBankOutline, mdiTrendingDown, mdiTrendingUp } from '@mdi/js'
import type { Highlight } from '../dashboard'

/** Personal one-liners about the chosen month. */
defineProps<{ items: Highlight[] }>()
const ICONS: Record<Highlight['icon'], string> = {
  'trend-down': mdiTrendingDown,
  'trend-up': mdiTrendingUp,
  category: mdiChartDonut,
  source: mdiCreditCardOutline,
  upi: mdiCellphoneText,
  savings: mdiPiggyBankOutline,
}
</script>

<template>
  <v-row density="compact">
    <v-col v-for="h in items" :key="h.id" cols="12" sm="6" lg="4">
      <v-card variant="tonal" :color="h.tone" class="h-100" :data-test="`highlight-${h.id}`">
        <v-card-text class="d-flex align-center ga-3">
          <v-icon :icon="ICONS[h.icon]" />
          <span class="text-body-medium text-high-emphasis">{{ h.text }}</span>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>
