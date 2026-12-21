<script setup lang="ts">
import { computed } from 'vue'
import { mdiMagnify } from '@mdi/js'
import type { Category } from '../filters'
import type { TransactionFilterState } from '../useTransactionFilters'

/** Search box, money in/out toggle, category and date range. State lives in useTransactionFilters(). */
const props = defineProps<{ state: TransactionFilterState; categories: Category[]; categoriesLoading: boolean }>()
const items = computed(() => props.categories.map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id as number })))
// Destructured so v-model binds the refs themselves.
const { search, type, categoryId, from, to, active, clear } = props.state
</script>

<template>
  <v-card>
    <v-card-text>
      <v-text-field
        v-model="search"
        :prepend-inner-icon="mdiMagnify"
        label="Search description or merchant"
        clearable
        hide-details
        class="mb-3"
        data-test="search"
        @click:clear="search = ''"
      />
      <div class="d-flex flex-wrap align-center ga-3">
        <v-btn-toggle v-model="type" color="primary" variant="outlined" density="comfortable" divided data-test="type-filter">
          <v-btn value="DEBIT" data-test="type-debit">Money out</v-btn>
          <v-btn value="CREDIT" data-test="type-credit">Money in</v-btn>
        </v-btn-toggle>
        <v-select
          v-model="categoryId"
          label="Category"
          :items="items"
          :loading="categoriesLoading"
          clearable
          hide-details
          density="compact"
          style="min-width: 200px; max-width: 280px"
          data-test="category-filter"
        />
        <v-date-input v-model="from" label="From" clearable hide-details density="compact" :max="to ?? undefined" style="min-width: 170px; max-width: 220px" data-test="from-date" />
        <v-date-input v-model="to" label="To" clearable hide-details density="compact" :min="from ?? undefined" style="min-width: 170px; max-width: 220px" data-test="to-date" />
        <v-btn v-if="active" variant="text" data-test="clear-filters" @click="clear">Clear filters</v-btn>
      </div>
    </v-card-text>
  </v-card>
</template>
