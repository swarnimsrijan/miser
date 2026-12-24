<script setup lang="ts">
import { ref, watch } from 'vue'
import { mdiArrowDown, mdiArrowUp, mdiHeartPulse, mdiMinus, mdiTagMultipleOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import { formatINR } from '@/shared/utils/format'
import { changeLabel, changeTone, type Change } from '../compare'
import { healthSpans, itemName, shares, type HealthItem } from '../health'
import HealthLabelsDialog from './HealthLabelsDialog.vue'

/** Healthy vs unhealthy spending this month so far (or a finished month), against the same days of the month before. */
const props = defineProps<{ date: string }>()

const api = useApi()
const health = useAsync(() => unwrap(api.GET('/api/insights/health', { params: { query: { date: props.date } } })))
watch(() => props.date, () => void health.run())
const editing = ref(false)

const money = (n?: number) => formatINR(Number(n ?? 0), { whole: true })
const arrow = (c?: Change) => (Number(c?.amount ?? 0) > 0 ? mdiArrowUp : Number(c?.amount ?? 0) < 0 ? mdiArrowDown : mdiMinus)
const before = (i: HealthItem) => (Number(i.previous ?? 0) > 0 ? `${money(i.previous)} before` : 'new')
</script>

<template>
  <v-card data-test="health-card">
    <v-card-item title="Healthy vs unhealthy">
      <template #subtitle>
        <span v-if="health.data.value" data-test="health-spans">{{ healthSpans(health.data.value) }}</span>
      </template>
      <template #append>
        <v-btn :prepend-icon="mdiTagMultipleOutline" size="small" variant="text" data-test="health-labels" @click="editing = true">Labels</v-btn>
      </template>
    </v-card-item>
    <v-card-text>
      <AsyncView :data="health.data.value" :error="health.error.value" :loading="health.loading.value" compact @retry="health.run">
        <template #default="{ data: h }">
          <EmptyState
            v-if="!Number(h.total ?? 0) && !Number(h.unhealthyChange?.amount ?? 0) && !Number(h.healthyChange?.amount ?? 0)"
            :icon="mdiHeartPulse"
            title="Nothing spent this month or the one before."
          />
          <template v-else>
            <v-row density="compact" class="mb-2">
              <v-col cols="12" sm="6">
                <div class="text-body-small text-medium-emphasis">Unhealthy</div>
                <div class="d-flex align-baseline ga-2 flex-wrap">
                  <span class="text-headline-small text-error" data-test="health-unhealthy">{{ money(h.unhealthy) }}</span>
                  <v-chip size="small" :color="changeTone(h.unhealthyChange)" label data-test="health-unhealthy-change">
                    <v-icon :icon="arrow(h.unhealthyChange)" start size="14" />{{ changeLabel(h.unhealthyChange, Number(h.unhealthy ?? 0)) }}
                  </v-chip>
                </div>
                <div v-if="h.unhealthyShare != null" class="text-body-small text-medium-emphasis" data-test="health-share">
                  {{ Math.round(Number(h.unhealthyShare)) }}% of what you spent
                </div>
              </v-col>
              <v-col cols="12" sm="6">
                <div class="text-body-small text-medium-emphasis">Healthy</div>
                <div class="d-flex align-baseline ga-2 flex-wrap">
                  <span class="text-headline-small text-success" data-test="health-healthy">{{ money(h.healthy) }}</span>
                  <v-chip size="small" :color="changeTone(h.healthyChange, 'income')" label data-test="health-healthy-change">
                    <v-icon :icon="arrow(h.healthyChange)" start size="14" />{{ changeLabel(h.healthyChange, Number(h.healthy ?? 0)) }}
                  </v-chip>
                </div>
                <div class="text-body-small text-medium-emphasis">{{ money(h.neutral) }} neither</div>
              </v-col>
            </v-row>

            <div
              v-if="Number(h.total ?? 0) > 0"
              class="health-bar mb-4"
              role="img"
              :aria-label="`Healthy ${money(h.healthy)}, neutral ${money(h.neutral)}, unhealthy ${money(h.unhealthy)}`"
            >
              <div class="bg-success" :style="{ width: `${shares(h).HEALTHY}%` }" />
              <div class="bg-surface-variant" :style="{ width: `${shares(h).NEUTRAL}%` }" />
              <div class="bg-error" :style="{ width: `${shares(h).UNHEALTHY}%` }" />
            </div>

            <v-row density="compact">
              <v-col v-for="side in [{ title: 'Top unhealthy', items: h.topUnhealthy ?? [], test: 'unhealthy' }, { title: 'Top healthy', items: h.topHealthy ?? [], test: 'healthy' }]" :key="side.test" cols="12" sm="6">
                <div class="text-title-small mb-1">{{ side.title }}</div>
                <div v-if="!side.items.length" class="text-body-small text-medium-emphasis">None this month.</div>
                <div v-for="i in side.items" :key="`${i.categoryId}-${i.subCategoryId}`" class="d-flex justify-space-between text-body-medium py-1" :data-test="`health-${side.test}-${itemName(i)}`">
                  <span>{{ itemName(i) }}</span>
                  <span>{{ money(i.spent) }} <span class="text-body-small text-medium-emphasis">· {{ before(i) }}</span></span>
                </div>
              </v-col>
            </v-row>
          </template>
        </template>
      </AsyncView>
    </v-card-text>
    <HealthLabelsDialog v-model="editing" @saved="health.run" />
  </v-card>
</template>

<style scoped>
.health-bar {
  display: flex;
  height: 10px;
  border-radius: 5px;
  overflow: hidden;
}
</style>
