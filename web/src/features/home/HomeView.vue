<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiBankOutline, mdiCellphoneText, mdiChartBar, mdiChartDonut, mdiRefresh, mdiThumbUpOutline, mdiTrayArrowUp, mdiTuneVariant } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAuthStore } from '@/core/stores/auth'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import MonthStepper from '@/shared/components/MonthStepper.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import { formatDate, formatINR, formatMonth, formatPercent, isoMonth } from '@/shared/utils/format'
import { greeting, highlights, isNewUser, monthRange, severityLabel, severityType, topTips } from './dashboard'
import { useHomeSections } from './useHomeSections'
import StatTile from './components/StatTile.vue'
import MonthlyChart from './components/MonthlyChart.vue'
import MonthlyBySourceChart from './components/MonthlyBySourceChart.vue'
import HighlightsStrip from './components/HighlightsStrip.vue'
import SourceBreakdown from './components/SourceBreakdown.vue'
import MethodBreakdown from './components/MethodBreakdown.vue'
import CategoryTree from './components/CategoryTree.vue'
import UpiBreakdown from './components/UpiBreakdown.vue'
import CustomizeDialog from './components/CustomizeDialog.vue'
import ComparisonCard from './components/ComparisonCard.vue'
import HealthCard from './components/HealthCard.vue'

const api = useApi()
const auth = useAuthStore()
const sections = useHomeSections()
const customizing = ref(false)

// The month everything month-specific is about; defaults to this month.
const now = new Date()
const month = ref(new Date(now.getFullYear(), now.getMonth(), 1))
const range = computed(() => monthRange(month.value))
const monthLabel = computed(() => formatMonth(isoMonth(month.value)))
const isCurrent = computed(() => isoMonth(month.value) === isoMonth(now))
/** A bar in "Month by month" was clicked: everything month-specific follows. */
function selectMonth(ym: string) {
  const [y, m] = ym.split('-').map(Number)
  if (y && m) month.value = new Date(y, m - 1, 1)
}

// Each card loads (and fails, and retries) on its own.
const summary = useAsync(() => unwrap(api.GET('/api/dashboard/summary', { params: { query: range.value } })))
const breakdown = useAsync(() => unwrap(api.GET('/api/dashboard/breakdown', { params: { query: range.value } })))
const networth = useAsync(() => unwrap(api.GET('/api/dashboard/networth')))
const monthly = useAsync(() => unwrap(api.GET('/api/dashboard/monthly')))
const bySource = useAsync(() => unwrap(api.GET('/api/dashboard/monthly-by-source', { params: { query: { months: 12 } } })))
const tips = useAsync(() => unwrap(api.GET('/api/insights/tips')))
const all = [summary, breakdown, networth, monthly, bySource, tips]

watch(month, () => {
  void summary.run()
  void breakdown.run()
})

const title = computed(() => greeting(auth.displayName, now.getHours()))
const newUser = computed(() => isNewUser(monthly.data.value))
const total = computed(() => Number(breakdown.data.value?.totalSpent ?? 0))
const shownTips = computed(() => topTips(tips.data.value ?? []))
const notes = computed(() =>
  highlights({
    month: isoMonth(month.value),
    monthLabel: monthLabel.value,
    current: isCurrent.value,
    summary: summary.data.value,
    monthly: monthly.data.value,
    breakdown: breakdown.data.value,
    formatMoney: (n) => formatINR(n, { whole: true }),
  }),
)
const chartView = ref<'sources' | 'flow'>('sources')
const palette = ['#2E7D5B', '#4F6B8A', '#B26A00', '#E07A5F', '#3D85C6', '#8E7CC3', '#C9A227', '#8A8F8C']

const signed = (n: number) => `${n > 0 ? '+' : ''}${formatINR(n)}`
const loading = computed(() => all.some((s) => s.loading.value))
function refresh() {
  for (const s of all) void s.run()
}
</script>

<template>
  <PageHeader :title="title" :subtitle="isCurrent ? 'Here’s how this month is going' : `Looking back at ${monthLabel}`">
    <template #actions>
      <v-btn :icon="mdiTuneVariant" variant="text" aria-label="Customize Home" data-test="customize" @click="customizing = true" />
      <v-btn :icon="mdiRefresh" variant="text" aria-label="Refresh" :loading="loading" @click="refresh" />
    </template>
  </PageHeader>

  <v-card v-if="newUser" class="mb-4" variant="tonal" color="primary" data-test="welcome">
    <EmptyState
      :icon="mdiTrayArrowUp"
      title="Welcome to Miser"
      text="Add your bank account or card, then upload a statement to see your income, spending and tips here."
    >
      <div class="d-flex justify-center flex-wrap ga-2">
        <v-btn :prepend-icon="mdiBankOutline" color="primary" variant="flat" to="/accounts" data-test="go-accounts">Add an account</v-btn>
        <v-btn :prepend-icon="mdiTrayArrowUp" color="primary" variant="outlined" to="/upload" data-test="go-upload">Upload a statement</v-btn>
      </div>
    </EmptyState>
  </v-card>

  <MonthStepper v-model="month" :max="now" class="mb-3" />

  <section v-if="sections.visible('highlights') && notes.length" class="mb-3" data-test="highlights">
    <HighlightsStrip :items="notes" />
  </section>

  <section v-if="sections.visible('summary')" data-test="summary-card" class="mb-3">
    <AsyncView :data="summary.data.value" :error="summary.error.value" :loading="summary.loading.value" compact @retry="summary.run">
      <template #default="{ data: s }">
        <v-row density="compact">
          <v-col cols="6" lg="3">
            <StatTile label="Money in" :value="formatINR(s.totalIncome ?? 0)" color="success" />
          </v-col>
          <v-col cols="6" lg="3">
            <StatTile label="Spent" :value="formatINR(s.totalExpense ?? 0)" color="error" />
          </v-col>
          <v-col cols="6" lg="3">
            <StatTile label="Net" :value="signed(s.net ?? 0)" :color="(s.net ?? 0) >= 0 ? 'success' : 'error'" />
          </v-col>
          <v-col cols="6" lg="3">
            <StatTile
              label="Savings rate"
              :value="formatPercent(s.savingsRatePercent ?? 0)"
              :caption="s.from ? `${formatDate(s.from)} – ${formatDate(s.to)}` : undefined"
            />
          </v-col>
        </v-row>
      </template>
    </AsyncView>
  </section>

  <section v-if="sections.visible('compare')" class="mb-4">
    <!-- Up to today, or the whole of a past month picked above. -->
    <ComparisonCard :date="range.to" />
  </section>

  <section v-if="sections.visible('health')" class="mb-4">
    <HealthCard :date="range.to" />
  </section>

  <section v-if="sections.visible('networth')" data-test="networth-card" class="mb-4">
    <AsyncView :data="networth.data.value" :error="networth.error.value" :loading="networth.loading.value" compact @retry="networth.run">
      <template #default="{ data: n }">
        <StatTile
          label="Net worth"
          :value="formatINR(n.networth ?? 0)"
          :color="(n.networth ?? 0) < 0 ? 'error' : undefined"
          :caption="`Bank balances ${formatINR(n.bankBalances ?? 0)} · Card outstanding ${formatINR(n.creditCardOutstanding ?? 0)}`"
        />
      </template>
    </AsyncView>
  </section>

  <v-row>
    <v-col v-if="sections.visible('sources')" cols="12" md="6">
      <v-card class="h-100" :title="`Spend by account, wallet & card`" :subtitle="monthLabel" data-test="sources-card">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <EmptyState v-if="!b.sources?.length" :icon="mdiBankOutline" title="No accounts or cards yet." />
              <SourceBreakdown v-else :sources="b.sources" :total="total" :from="range.from" :to="range.to" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col v-if="sections.visible('methods')" cols="12" md="6">
      <v-card class="h-100" title="How you paid" :subtitle="monthLabel" data-test="methods-card">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <EmptyState v-if="!b.methods?.length" :icon="mdiChartBar" title="No spending recorded this month yet." />
              <MethodBreakdown v-else :methods="b.methods" :total="total" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col v-if="sections.visible('categories')" cols="12" md="5">
      <v-card class="h-100" title="Categories" :subtitle="`${monthLabel} · tap one to see what’s inside`" data-test="category-card">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <EmptyState v-if="!b.categories?.length" :icon="mdiChartDonut" title="No spending recorded this month yet." />
              <CategoryTree v-else :categories="b.categories" :total="total" :colors="palette" :from="range.from" :to="range.to" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col v-if="sections.visible('monthly')" cols="12" md="7">
      <v-card class="h-100" title="Month by month" subtitle="Last 12 months · click a month to see it above" data-test="monthly-card">
        <template #append>
          <v-btn-toggle v-model="chartView" mandatory density="compact" variant="outlined" divided color="primary">
            <v-btn value="sources" size="small" data-test="view-sources">By account</v-btn>
            <v-btn value="flow" size="small" data-test="view-flow">In vs out</v-btn>
          </v-btn-toggle>
        </template>
        <v-card-text>
          <AsyncView v-if="chartView === 'sources'" :data="bySource.data.value" :error="bySource.error.value" :loading="bySource.loading.value" compact @retry="bySource.run">
            <template #default="{ data: m }">
              <EmptyState v-if="newUser" :icon="mdiChartBar" title="No transactions yet" text="Upload a statement to see your monthly trend." />
              <MonthlyBySourceChart v-else :data="m" :selected="isoMonth(month)" @select="selectMonth" />
            </template>
          </AsyncView>
          <AsyncView v-else :data="monthly.data.value" :error="monthly.error.value" :loading="monthly.loading.value" compact @retry="monthly.run">
            <template #default="{ data: months }">
              <EmptyState v-if="newUser" :icon="mdiChartBar" title="No transactions yet" text="Upload a statement to see your monthly trend." />
              <MonthlyChart v-else :months="months" :selected="isoMonth(month)" @select="selectMonth" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col v-if="sections.visible('upi')" cols="12">
      <v-card title="UPI by account" :subtitle="`${monthLabel} · which account or card your UPI payments came from`" data-test="upi-card">
        <v-card-text>
          <AsyncView :data="breakdown.data.value" :error="breakdown.error.value" :loading="breakdown.loading.value" compact @retry="breakdown.run">
            <template #default="{ data: b }">
              <EmptyState v-if="!b.upi?.length" :icon="mdiCellphoneText" title="No UPI payments this month." />
              <template v-else>
                <UpiBreakdown :rows="b.upi" />
                <p v-if="b.upi.every((r) => !r.upiIds?.length)" class="text-body-small text-medium-emphasis mt-2 mb-0">
                  Add your UPI IDs in <router-link to="/accounts">Accounts &amp; cards</router-link> to see them here.
                </p>
              </template>
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col v-if="sections.visible('tips')" cols="12">
      <v-card title="Tips" data-test="tips-card">
        <v-card-text>
          <AsyncView :data="tips.data.value" :error="tips.error.value" :loading="tips.loading.value" compact @retry="tips.run">
            <EmptyState v-if="shownTips.length === 0" :icon="mdiThumbUpOutline" title="Nothing to flag right now." />
            <div v-else class="d-flex flex-column ga-2">
              <div v-for="(tip, i) in shownTips" :key="`${tip.type}-${i}`" data-test="tip" :data-severity="tip.severity ?? 'INFO'">
                <v-alert :type="severityType(tip.severity)" variant="tonal" border="start" :title="tip.title || tip.type || 'Tip'">
                  <div class="d-flex align-center flex-wrap ga-2">
                    <span class="flex-grow-1">{{ tip.message }}</span>
                    <v-chip size="small" :color="severityType(tip.severity)" label>{{ severityLabel(tip.severity) }}</v-chip>
                    <strong v-if="tip.amount !== undefined && tip.amount !== null">{{ formatINR(tip.amount, { whole: true }) }}</strong>
                  </div>
                </v-alert>
              </div>
            </div>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>

  <CustomizeDialog v-model="customizing" :visible="sections.visible" @toggle="sections.setVisible" @reset="sections.reset" />
</template>
