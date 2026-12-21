<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { mdiCalendarRange, mdiChartBar, mdiFormatListBulleted } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import { formatINR } from '@/shared/utils/format'
import { CategoryTree, MethodBreakdown, PeriodBars, SourceBreakdown, StatTile, UpiBreakdown, type BarPoint } from '@/features/home/public'
import { PRESETS, dayCount, parseRange, presetOf, type DateRange } from './ranges'

/**
 * Everything between two dates you choose, added up: no week, month or year
 * comparisons, just what happened in that stretch. The range lives in the URL,
 * so it survives a reload and can be bookmarked.
 */
const route = useRoute()
const router = useRouter()
const api = useApi()
const today = new Date()
const fallback = PRESETS.find((p) => p.id === '30d')!.range(today)
const range = computed<DateRange>(() => parseRange(route.query.from, route.query.to) ?? fallback)
const draft = ref<DateRange>({ ...range.value })
watch(range, (r) => (draft.value = { ...r }))
const active = computed(() => presetOf(range.value, today))
const draftError = computed(() => (parseRange(draft.value.from, draft.value.to) ? null : 'The start must be on or before the end'))

function show(r: DateRange) {
  void router.replace({ query: { ...route.query, from: r.from, to: r.to } })
}
function apply() {
  const r = parseRange(draft.value.from, draft.value.to)
  if (r) show(r)
}

const summary = useAsync(() => unwrap(api.GET('/api/dashboard/summary', { params: { query: range.value } })))
const breakdown = useAsync(() => unwrap(api.GET('/api/dashboard/breakdown', { params: { query: range.value } })))
const timeline = useAsync(() => unwrap(api.GET('/api/dashboard/timeline', { params: { query: range.value } })))
watch(range, () => {
  void summary.run()
  void breakdown.run()
  void timeline.run()
})

const palette = ['#2E7D5B', '#4F6B8A', '#B26A00', '#E07A5F', '#3D85C6', '#8E7CC3', '#C9A227', '#8A8F8C']
const money = (n?: number) => formatINR(Number(n ?? 0), { whole: true })
const total = computed(() => Number(breakdown.data.value?.totalSpent ?? 0))
const days = computed(() => dayCount(range.value))
const perDay = computed(() => (days.value > 0 ? total.value / days.value : 0))
const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
const bucketLabel = (from: string, step: string | undefined) => {
  const m = MONTHS[Number(from.slice(5, 7)) - 1]
  return step === 'MONTH' ? `${m} ${from.slice(2, 4)}` : `${Number(from.slice(8, 10))} ${m}`
}
// Salary days dwarf everyday spending, so money in is opt-in on the chart.
const withIncome = ref(false)
const points = computed<BarPoint[]>(() =>
  (timeline.data.value?.buckets ?? []).map((b) => ({
    label: bucketLabel(b.from ?? '', timeline.data.value?.granularity),
    spent: Number(b.spent ?? 0),
    ...(withIncome.value ? { income: Number(b.income ?? 0) } : {}),
  })),
)
const stepWord = computed(() => ({ DAY: 'day', WEEK: 'week', MONTH: 'month' })[timeline.data.value?.granularity ?? 'DAY'])
const transactionsLink = computed(() => ({ path: '/transactions', query: { from: range.value.from, to: range.value.to } }))
</script>

<template>
  <PageHeader title="Any period" subtitle="Pick any two dates and see everything in between, added up." />

  <v-card class="mb-4" data-test="range-card">
    <v-card-text>
      <div class="d-flex flex-wrap ga-2 mb-3" role="group" aria-label="Quick ranges">
        <v-chip
          v-for="p in PRESETS"
          :key="p.id"
          :color="active === p.id ? 'primary' : undefined"
          :variant="active === p.id ? 'flat' : 'outlined'"
          :data-test="`preset-${p.id}`"
          @click="show(p.range(today))"
        >
          {{ p.label }}
        </v-chip>
      </div>
      <v-form class="d-flex flex-wrap ga-3 align-start" @submit.prevent="apply">
        <v-text-field v-model="draft.from" type="date" label="From" :max="draft.to" density="compact" hide-details="auto" style="max-width: 200px" data-test="range-from" />
        <v-text-field v-model="draft.to" type="date" label="To" :min="draft.from" density="compact" hide-details="auto" style="max-width: 200px" data-test="range-to" />
        <v-btn type="submit" color="primary" variant="flat" :prepend-icon="mdiCalendarRange" :disabled="!!draftError" data-test="range-apply">Show</v-btn>
        <span v-if="draftError" class="text-error text-body-small align-self-center" role="alert">{{ draftError }}</span>
      </v-form>
    </v-card-text>
  </v-card>

  <section class="mb-3" data-test="range-totals">
    <AsyncView :data="summary.data.value" :error="summary.error.value" :loading="summary.loading.value" compact @retry="summary.run">
      <template #default="{ data: s }">
        <v-row density="compact">
          <v-col cols="6" lg="3"><StatTile label="Spent" :value="money(s.totalExpense)" color="error" :caption="`${money(perDay)} a day over ${days} days`" /></v-col>
          <v-col cols="6" lg="3"><StatTile label="Money in" :value="money(s.totalIncome)" color="success" /></v-col>
          <v-col cols="6" lg="3"><StatTile label="Net" :value="money(s.net)" :color="Number(s.net ?? 0) >= 0 ? 'success' : 'error'" /></v-col>
          <v-col cols="6" lg="3">
            <StatTile label="Payments" :value="String(breakdown.data.value?.sources?.reduce((n, x) => n + Number(x.transactionCount ?? 0), 0) ?? 0)" />
          </v-col>
        </v-row>
      </template>
    </AsyncView>
  </section>

  <v-row>
    <v-col cols="12">
      <v-card :title="withIncome ? `Spent and received, per ${stepWord}` : `Spent per ${stepWord}`" data-test="timeline-card">
        <template #append>
          <v-switch v-model="withIncome" color="success" density="compact" hide-details label="Show money in" class="me-2" data-test="timeline-income" />
          <v-btn variant="text" :prepend-icon="mdiFormatListBulleted" :to="transactionsLink" data-test="range-transactions">All transactions</v-btn>
        </template>
        <v-card-text>
          <AsyncView :data="timeline.data.value" :error="timeline.error.value" :loading="timeline.loading.value" compact @retry="timeline.run">
            <EmptyState v-if="(timeline.data.value?.buckets ?? []).every((b) => !Number(b.spent ?? 0) && !Number(b.income ?? 0))" :icon="mdiChartBar" title="Nothing in this period." />
            <PeriodBars v-else :points="points" :height="220" :label="`Spent and received per ${stepWord} from ${range.from} to ${range.to}`" />
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="5">
      <v-card class="h-100" title="Categories" subtitle="Tap one to see what’s inside" data-test="range-categories">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <EmptyState v-if="!b.categories?.length" :icon="mdiChartBar" title="No spending in this period." />
              <CategoryTree v-else :categories="b.categories" :total="total" :colors="palette" :from="range.from" :to="range.to" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="7">
      <v-card class="mb-4" title="By account, wallet & card" data-test="range-sources">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <SourceBreakdown :sources="(b.sources ?? []).filter((s) => Number(s.spent ?? 0) > 0 || Number(s.received ?? 0) > 0)" :total="total" :from="range.from" :to="range.to" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
      <v-card class="mb-4" title="How you paid" data-test="range-methods">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <MethodBreakdown :methods="b.methods ?? []" :total="total" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
      <v-card v-if="breakdown.data.value?.upi?.length" title="UPI by account" data-test="range-upi">
        <v-card-text>
          <UpiBreakdown :rows="breakdown.data.value.upi" />
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>
