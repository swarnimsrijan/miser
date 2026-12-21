<script setup lang="ts">
import { computed } from 'vue'
import { mdiBankOutline, mdiChartBar, mdiChartDonut, mdiRefresh, mdiThumbUpOutline, mdiTrayArrowUp } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import { formatDate, formatINR, formatPercent } from '@/shared/utils/format'
import { categorySlices, isNewUser, severityLabel, severityType, topTips } from './dashboard'
import StatTile from './components/StatTile.vue'
import MonthlyChart from './components/MonthlyChart.vue'
import CategoryChart from './components/CategoryChart.vue'

const api = useApi()

// Each card loads (and fails, and retries) on its own. Backend defaults:
// summary and category = this month; monthly = the last 12 months.
const summary = useAsync(() => unwrap(api.GET('/api/dashboard/summary')))
const networth = useAsync(() => unwrap(api.GET('/api/dashboard/networth')))
const monthly = useAsync(() => unwrap(api.GET('/api/dashboard/monthly')))
const category = useAsync(() => unwrap(api.GET('/api/dashboard/category')))
const tips = useAsync(() => unwrap(api.GET('/api/insights/tips')))

const newUser = computed(() => isNewUser(monthly.data.value))
const slices = computed(() => categorySlices(category.data.value ?? []))
const shownTips = computed(() => topTips(tips.data.value ?? []))
const palette = ['#2E7D5B', '#4F6B8A', '#B26A00', '#E07A5F', '#3D85C6', '#8E7CC3', '#C9A227', '#8A8F8C']

const signed = (n: number) => `${n > 0 ? '+' : ''}${formatINR(n)}`
const loading = computed(() => [summary, networth, monthly, category, tips].some((s) => s.loading.value))

function refresh() {
  for (const s of [summary, networth, monthly, category, tips]) void s.run()
}
</script>

<template>
  <PageHeader title="Home" subtitle="Your money at a glance">
    <template #actions>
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

  <h2 class="text-title-medium mb-2">This month</h2>
  <section data-test="summary-card" class="mb-3">
    <AsyncView :data="summary.data.value" :error="summary.error.value" :loading="summary.loading.value" compact @retry="summary.run">
      <template #default="{ data: s }">
        <v-row dense>
          <v-col cols="12" sm="6" lg="3">
            <StatTile label="Income" :value="formatINR(s.totalIncome ?? 0)" color="success" />
          </v-col>
          <v-col cols="12" sm="6" lg="3">
            <StatTile label="Expense" :value="formatINR(s.totalExpense ?? 0)" color="error" />
          </v-col>
          <v-col cols="12" sm="6" lg="3">
            <StatTile label="Net" :value="signed(s.net ?? 0)" :color="(s.net ?? 0) >= 0 ? 'success' : 'error'" />
          </v-col>
          <v-col cols="12" sm="6" lg="3">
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

  <section data-test="networth-card" class="mb-4">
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
    <v-col cols="12" md="7">
      <v-card class="h-100" title="Income vs expense (12 months)" data-test="monthly-card">
        <v-card-text>
          <AsyncView :data="monthly.data.value" :error="monthly.error.value" :loading="monthly.loading.value" compact @retry="monthly.run">
            <template #default="{ data: months }">
              <EmptyState v-if="newUser" :icon="mdiChartBar" title="No transactions yet" text="Upload a statement to see your monthly trend." />
              <MonthlyChart v-else :months="months" />
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="5">
      <v-card class="h-100" title="Spend by category (this month)" data-test="category-card">
        <v-card-text>
          <AsyncView :data="category.data.value" :error="category.error.value" :loading="category.loading.value" compact @retry="category.run">
            <EmptyState v-if="slices.length === 0" :icon="mdiChartDonut" title="No spending recorded this month yet." />
            <template v-else>
              <CategoryChart :slices="slices" :colors="palette" />
              <v-list density="compact" class="mt-2 bg-transparent">
                <v-list-item v-for="(s, i) in slices" :key="s.category" class="px-0">
                  <template #prepend>
                    <span class="mr-3" :style="{ background: palette[i % palette.length], width: '10px', height: '10px', borderRadius: '50%', display: 'inline-block' }" />
                  </template>
                  <v-list-item-title>{{ s.category }}</v-list-item-title>
                  <template #append>
                    <span class="text-body-small text-medium-emphasis mr-3">{{ Math.round(s.percent) }}%</span>
                    <span>{{ formatINR(s.totalSpent, { whole: true }) }}</span>
                  </template>
                </v-list-item>
              </v-list>
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12">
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
</template>
