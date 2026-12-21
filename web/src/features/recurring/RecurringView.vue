<script setup lang="ts">
import { computed } from 'vue'
import { mdiAutorenew, mdiBankOutline, mdiPlayBoxMultipleOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import { formatDate, formatINR } from '@/shared/utils/format'
import { activeMonthlyTotal, activityLabel, frequencyLabel, isActive, looksLikeLoan, sortByMonthly } from './recurring'

const api = useApi()
const recurring = useAsync(async () => sortByMonthly(await unwrap(api.GET('/api/insights/recurring'))))
const list = computed(() => recurring.data.value ?? [])
const activeCount = computed(() => list.value.filter(isActive).length)
const total = computed(() => activeMonthlyTotal(list.value))
</script>

<template>
  <PageHeader title="Recurring payments" subtitle="Subscriptions and EMIs detected from your statements" />

  <AsyncView :data="recurring.data.value" :error="recurring.error.value" :loading="recurring.loading.value" @retry="recurring.run()">
    <EmptyState
      v-if="list.length === 0"
      :icon="mdiAutorenew"
      title="Nothing detected yet"
      text="Subscriptions and EMIs appear after a few months of statements."
    />
    <template v-else>
      <v-card class="mb-4">
        <v-card-text>
          <div class="text-title-small">Active commitments per month</div>
          <div class="text-headline-small font-weight-medium" data-test="active-total">{{ formatINR(total, { whole: true }) }}</div>
          <div class="text-body-medium text-medium-emphasis" data-test="active-count">{{ activeCount }} active of {{ list.length }} detected</div>
        </v-card-text>
      </v-card>

      <v-card>
        <v-list lines="two">
          <v-list-item
            v-for="(r, i) in list"
            :key="`${r.name}-${i}`"
            :class="{ 'opacity-60': !isActive(r) }"
            data-test="recurring-item"
          >
            <template #prepend>
              <v-avatar color="primary" variant="tonal">
                <v-icon :icon="looksLikeLoan(r) ? mdiBankOutline : mdiPlayBoxMultipleOutline" />
              </v-avatar>
            </template>
            <v-list-item-title class="d-flex align-center ga-2 flex-wrap">
              <span>{{ r.name ?? 'Payment' }}</span>
              <v-chip size="x-small" variant="tonal" :color="isActive(r) ? 'success' : 'grey'" data-test="recurring-state">
                {{ activityLabel(r) }}
              </v-chip>
            </v-list-item-title>
            <v-list-item-subtitle>
              {{ frequencyLabel(r.frequency) }}
              <template v-if="r.category"> · {{ r.category }}</template>
              <template v-if="r.typicalAmount != null"> · {{ formatINR(r.typicalAmount) }} each</template>
              · {{ r.occurrences ?? 0 }} seen
              <template v-if="isActive(r) && r.nextExpectedDate"> · next {{ formatDate(r.nextExpectedDate) }}</template>
              <template v-else-if="!isActive(r) && r.lastDate"> · last {{ formatDate(r.lastDate) }}</template>
            </v-list-item-subtitle>
            <template #append>
              <div class="text-right">
                <div class="text-title-small" data-test="recurring-monthly">{{ formatINR(r.monthlyEquivalent, { whole: true }) }}</div>
                <div class="text-body-small text-medium-emphasis">/ month</div>
              </div>
            </template>
          </v-list-item>
        </v-list>
      </v-card>
    </template>
  </AsyncView>
</template>
