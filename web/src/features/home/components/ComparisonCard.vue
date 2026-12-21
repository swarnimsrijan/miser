<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiArrowDown, mdiArrowUp, mdiChartBar, mdiMinus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import { formatINR } from '@/shared/utils/format'
import { PERIODS, biggestMovers, changeLabel, changeTone, pointLabel, spansLabel, type CategoryComparison, type Change, type ComparePeriod } from '../compare'
import PeriodBars from './PeriodBars.vue'

/**
 * This week, month or year so far against the same stretch of the one before,
 * overall and per category. `date` is the last day to count (today, or the end
 * of a month picked on Home).
 */
const props = defineProps<{ date: string }>()
const KEY = 'miser.home.compare'
const stored = localStorage.getItem(KEY)
const period = ref<ComparePeriod>(PERIODS.some((p) => p.value === stored) ? (stored as ComparePeriod) : 'MONTH')
watch(period, (p) => localStorage.setItem(KEY, p))

const api = useApi()
const comparison = useAsync(() => unwrap(api.GET('/api/dashboard/compare', { params: { query: { period: period.value, date: props.date } } })))
watch([period, () => props.date], () => void comparison.run())

const money = (n?: number) => formatINR(Number(n ?? 0), { whole: true })
const arrow = (c?: Change) => (Number(c?.amount ?? 0) > 0 ? mdiArrowUp : Number(c?.amount ?? 0) < 0 ? mdiArrowDown : mdiMinus)
const word = computed(() => ({ WEEK: 'week', MONTH: 'month', YEAR: 'year' })[period.value])
const open = ref<Set<string>>(new Set())
function toggle(c: CategoryComparison) {
  const next = new Set(open.value)
  if (next.has(c.category!)) next.delete(c.category!)
  else next.add(c.category!)
  open.value = next
}
const subName = (s: string | undefined) => (s === 'No subcategory' ? 'Uncategorized' : (s ?? ''))
</script>

<template>
  <v-card data-test="compare-card">
    <v-card-item title="Compared with before">
      <template #subtitle>
        <span v-if="comparison.data.value" data-test="compare-spans">{{ spansLabel(comparison.data.value) }}</span>
      </template>
      <template #append>
        <v-btn-toggle v-model="period" mandatory density="compact" variant="outlined" divided color="primary" data-test="compare-period">
          <v-btn v-for="p in PERIODS" :key="p.value" :value="p.value" size="small" :aria-label="p.label" :data-test="`period-${p.value}`">{{ p.short }}</v-btn>
        </v-btn-toggle>
      </template>
    </v-card-item>
    <v-card-text>
      <AsyncView :data="comparison.data.value" :error="comparison.error.value" :loading="comparison.loading.value" compact @retry="comparison.run">
        <template #default="{ data: c }">
          <EmptyState
            v-if="!Number(c.current?.spent ?? 0) && !Number(c.previous?.spent ?? 0)"
            :icon="mdiChartBar"
            :title="`Nothing spent this ${word} or the one before.`"
          />
          <template v-else>
            <v-row density="compact" class="mb-2">
              <v-col cols="12" sm="6">
                <div class="text-body-small text-medium-emphasis">Spent this {{ word }}{{ c.current?.to === c.previous?.to ? '' : ' so far' }}</div>
                <div class="d-flex align-baseline ga-2 flex-wrap">
                  <span class="text-headline-small" data-test="compare-spent">{{ money(c.current?.spent) }}</span>
                  <v-chip size="small" :color="changeTone(c.spentChange)" label data-test="compare-spent-change">
                    <v-icon :icon="arrow(c.spentChange)" start size="14" />{{ changeLabel(c.spentChange, Number(c.current?.spent ?? 0)) }}
                  </v-chip>
                </div>
                <div class="text-body-small text-medium-emphasis">{{ money(c.previous?.spent) }} the {{ word }} before</div>
              </v-col>
              <v-col cols="12" sm="6">
                <div class="text-body-small text-medium-emphasis">Money in</div>
                <div class="d-flex align-baseline ga-2 flex-wrap">
                  <span class="text-title-large">{{ money(c.current?.income) }}</span>
                  <v-chip size="small" :color="changeTone(c.incomeChange, 'income')" label data-test="compare-income-change">
                    <v-icon :icon="arrow(c.incomeChange)" start size="14" />{{ changeLabel(c.incomeChange, Number(c.current?.income ?? 0)) }}
                  </v-chip>
                </div>
                <div class="text-body-small text-medium-emphasis">{{ money(c.previous?.income) }} the {{ word }} before</div>
              </v-col>
            </v-row>

            <PeriodBars
              :points="(c.history ?? []).map((p) => ({ label: pointLabel(period, p.from), spent: Number(p.spent ?? 0) }))"
              last-is-partial
              :height="140"
              :label="`Spend per ${word}, the last ${(c.history ?? []).length}`"
            />

            <div class="text-title-small mt-4 mb-1">By category</div>
            <v-table density="compact" class="bg-transparent" data-test="compare-categories">
              <thead>
                <tr>
                  <th>Category</th>
                  <th class="text-end">Now</th>
                  <th class="text-end">Before</th>
                  <th class="text-end">Change</th>
                </tr>
              </thead>
              <tbody>
                <template v-for="cat in biggestMovers(c.categories ?? [])" :key="cat.category">
                  <tr class="cursor-pointer" :data-test="`compare-cat-${cat.category}`" @click="toggle(cat)">
                    <td>
                      <button type="button" class="cat-toggle" :aria-expanded="open.has(cat.category!)" :aria-label="`Show ${cat.category} by subcategory`">
                        {{ cat.category }}
                      </button>
                    </td>
                    <td class="text-end">{{ money(cat.current) }}</td>
                    <td class="text-end text-medium-emphasis">{{ money(cat.previous) }}</td>
                    <td class="text-end" :class="`text-${changeTone(cat.change)}`">{{ changeLabel(cat.change, Number(cat.current ?? 0)) }}</td>
                  </tr>
                  <template v-if="open.has(cat.category!)">
                    <tr v-for="s in cat.subCategories" :key="s.subCategory" class="text-body-small" :data-test="`compare-sub-${cat.category}-${subName(s.subCategory)}`">
                      <td class="ps-6">{{ subName(s.subCategory) }}</td>
                      <td class="text-end">{{ money(s.current) }}</td>
                      <td class="text-end text-medium-emphasis">{{ money(s.previous) }}</td>
                      <td class="text-end" :class="`text-${changeTone(s.change)}`">{{ changeLabel(s.change, Number(s.current ?? 0)) }}</td>
                    </tr>
                  </template>
                </template>
              </tbody>
            </v-table>
          </template>
        </template>
      </AsyncView>
    </v-card-text>
  </v-card>
</template>

<style scoped>
.cat-toggle {
  background: none;
  border: 0;
  padding: 0;
  font: inherit;
  color: inherit;
  text-align: start;
  cursor: pointer;
}
</style>
