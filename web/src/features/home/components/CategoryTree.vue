<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { formatINR } from '@/shared/utils/format'
import { categorySlices, share, subCategoryLabel, subCategorySlices, type CategoryBreakdown } from '../dashboard'
import CategoryChart from './CategoryChart.vue'

/** Donut plus category › subcategory › brand; picking a category drills the donut into its parts. */
const props = defineProps<{ categories: CategoryBreakdown[]; total: number; colors: string[]; from: string; to: string }>()
const drill = ref<string | null>(null)
const drilled = computed(() => props.categories.find((c) => c.category === drill.value) ?? null)
const slices = computed(() =>
  drilled.value
    ? subCategorySlices(drilled.value)
    : categorySlices(props.categories.map((c) => ({ category: c.category, totalSpent: c.spent, transactionCount: c.transactionCount }))),
)
const chartLabel = computed(() => (drilled.value ? `Spend in ${drilled.value.category} by subcategory` : 'Spend by category'))
const color = (i: number) => props.colors[i % props.colors.length]
const money = (n?: number) => formatINR(Number(n ?? 0), { whole: true })
const link = (c: CategoryBreakdown) => ({ path: '/transactions', query: { categoryId: String(c.categoryId), from: props.from, to: props.to, type: 'DEBIT' } })

/** Only a category with parts of its own is worth drilling into; "Other" isn't a category at all. */
const hasParts = (c: CategoryBreakdown) => (c.subCategories ?? []).some((s) => Number(s.spent ?? 0) > 0)
function drillInto(category?: string) {
  const c = props.categories.find((x) => x.category === category)
  if (c && hasParts(c)) drill.value = category ?? null
}

// Another month means another set of categories, so start back at the top level.
watch(() => props.categories, () => (drill.value = null))
</script>

<template>
  <div v-if="drilled" class="d-flex align-center justify-space-between mb-2" data-test="drill-header">
    <span class="text-title-small">{{ drilled.category }}</span>
    <v-btn variant="text" size="small" aria-label="Back to all categories" data-test="drill-back" @click="drill = null">Back to all categories</v-btn>
  </div>
  <CategoryChart :slices="slices" :colors="colors" :label="chartLabel" @select="drillInto" />
  <v-list class="pa-0 mt-2 bg-transparent" density="compact" open-strategy="multiple" data-test="category-tree">
    <template v-if="drilled">
      <v-list-item v-for="(s, i) in drilled.subCategories" :key="s.subCategory" class="px-0" :data-test="`sub-${drilled.category}-${s.subCategory}`">
        <template #prepend>
          <span class="me-3 dot" :style="{ background: i < 7 ? color(i) : '#8A8F8C' }" />
        </template>
        <v-list-item-title class="text-body-medium">{{ subCategoryLabel(s.subCategory) }}</v-list-item-title>
        <div v-if="s.brands?.length" class="d-flex flex-wrap ga-1 mt-1">
          <v-chip v-for="b in s.brands" :key="b.brand" size="x-small" label>{{ b.brand }} · {{ money(b.spent) }}</v-chip>
        </div>
        <template #append>
          <span class="text-body-small text-medium-emphasis me-3">{{ s.transactionCount ?? 0 }}</span>
          <span class="text-body-medium">{{ money(s.spent) }}</span>
        </template>
      </v-list-item>
      <v-list-item v-if="drilled.categoryId != null" class="px-0" :to="link(drilled)" density="compact">
        <v-list-item-title class="text-body-small text-primary">View {{ drilled.transactionCount ?? 0 }} transactions</v-list-item-title>
      </v-list-item>
    </template>
    <template v-else>
      <v-list-group v-for="(c, i) in categories" :key="c.category" :value="c.category">
        <template #activator="{ props: activator }">
          <v-list-item v-bind="activator" class="px-0" :data-test="`category-${c.category}`">
            <template #prepend>
              <button
                type="button"
                class="me-3 dot"
                :style="{ background: i < 7 ? color(i) : '#8A8F8C' }"
                :disabled="!hasParts(c)"
                :aria-label="`Show ${c.category} by subcategory`"
                :data-test="`drill-${c.category}`"
                @click.stop.prevent="drillInto(c.category)"
              />
            </template>
            <v-list-item-title>{{ c.category }}</v-list-item-title>
            <template #append>
              <span class="text-body-small text-medium-emphasis me-3">{{ share(Number(c.spent ?? 0), total) }}%</span>
              <span class="me-2">{{ money(c.spent) }}</span>
            </template>
          </v-list-item>
        </template>
        <v-list-item v-for="s in c.subCategories" :key="s.subCategory" class="ps-8" :data-test="`sub-${c.category}-${s.subCategory}`">
          <v-list-item-title class="text-body-medium">{{ subCategoryLabel(s.subCategory) }}</v-list-item-title>
          <div v-if="s.brands?.length" class="d-flex flex-wrap ga-1 mt-1">
            <v-chip v-for="b in s.brands" :key="b.brand" size="x-small" label>{{ b.brand }} · {{ money(b.spent) }}</v-chip>
          </div>
          <template #append>
            <span class="text-body-small text-medium-emphasis me-3">{{ s.transactionCount ?? 0 }}</span>
            <span class="text-body-medium">{{ money(s.spent) }}</span>
          </template>
        </v-list-item>
        <v-list-item v-if="c.categoryId != null" class="ps-8" :to="link(c)" density="compact">
          <v-list-item-title class="text-body-small text-primary">View {{ c.transactionCount ?? 0 }} transactions</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </template>
  </v-list>
</template>

<style scoped>
.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
  border: 0;
  padding: 0;
}

button.dot:not(:disabled) {
  cursor: pointer;
}
</style>
