<script setup lang="ts">
import { computed } from 'vue'
import { formatINR } from '@/shared/utils/format'
import { categorySlices, share, type CategoryBreakdown } from '../dashboard'
import CategoryChart from './CategoryChart.vue'

/** Donut plus category › subcategory › brand, each category opening to its parts. */
const props = defineProps<{ categories: CategoryBreakdown[]; total: number; colors: string[]; from: string; to: string }>()
const slices = computed(() => categorySlices(props.categories.map((c) => ({ category: c.category, totalSpent: c.spent, transactionCount: c.transactionCount }))))
const color = (i: number) => props.colors[i % props.colors.length]
const money = (n?: number) => formatINR(Number(n ?? 0), { whole: true })
const link = (c: CategoryBreakdown) => ({ path: '/transactions', query: { categoryId: String(c.categoryId), from: props.from, to: props.to, type: 'DEBIT' } })
</script>

<template>
  <CategoryChart :slices="slices" :colors="colors" />
  <v-list class="pa-0 mt-2 bg-transparent" density="compact" open-strategy="multiple" data-test="category-tree">
    <v-list-group v-for="(c, i) in categories" :key="c.category" :value="c.category">
      <template #activator="{ props: activator }">
        <v-list-item v-bind="activator" class="px-0" :data-test="`category-${c.category}`">
          <template #prepend>
            <span class="me-3 dot" :style="{ background: i < 7 ? color(i) : '#8A8F8C' }" />
          </template>
          <v-list-item-title>{{ c.category }}</v-list-item-title>
          <template #append>
            <span class="text-body-small text-medium-emphasis me-3">{{ share(Number(c.spent ?? 0), total) }}%</span>
            <span class="me-2">{{ money(c.spent) }}</span>
          </template>
        </v-list-item>
      </template>
      <v-list-item v-for="s in c.subCategories" :key="s.subCategory" class="ps-8" :data-test="`sub-${c.category}-${s.subCategory}`">
        <v-list-item-title class="text-body-medium">{{ s.subCategory }}</v-list-item-title>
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
  </v-list>
</template>

<style scoped>
.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}
</style>
