<script setup lang="ts">
import { mdiPencilOutline, mdiPlus } from '@mdi/js'
import type { AsyncState } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'

export interface ListRow {
  key: string | number
  title: string
  subtitle?: string
  chip?: string | null
  /** The row's own colour, so two cards from one bank still look different. */
  color?: string
}

/** One section of Accounts & cards: a titled list with Add, Edit and an empty state. */
defineProps<{
  title: string
  icon: string
  color: string
  state: AsyncState<unknown>
  rows: ListRow[]
  emptyTitle: string
  emptyText: string
  name: string
  addDisabled?: boolean
  /** Show a pencil on every row, emitting `edit`. */
  editable?: boolean
}>()
defineEmits<{ add: []; edit: [row: ListRow] }>()
</script>

<template>
  <v-card class="h-100">
    <v-card-item :title="title">
      <template #append>
        <v-btn variant="tonal" color="primary" :prepend-icon="mdiPlus" :disabled="addDisabled" :data-test="`add-${name}`" @click="$emit('add')">Add</v-btn>
      </template>
    </v-card-item>
    <v-card-text>
      <AsyncView :data="state.data.value" :error="state.error.value" :loading="state.loading.value" compact @retry="state.run()">
        <EmptyState v-if="rows.length === 0" :icon="icon" :title="emptyTitle" :text="emptyText" />
        <v-list v-else lines="two" class="pa-0" :data-test="`${name}-list`">
          <v-list-item v-for="r in rows" :key="r.key" :title="r.title" :subtitle="r.subtitle" class="px-0">
            <template #prepend>
              <v-avatar v-if="r.color" :style="{ background: `${r.color}26`, color: r.color }">
                <v-icon :icon="icon" />
              </v-avatar>
              <v-avatar v-else :color="color" variant="tonal"><v-icon :icon="icon" /></v-avatar>
            </template>
            <template #append>
              <v-chip v-if="r.chip" size="small" class="me-1">{{ r.chip }}</v-chip>
              <v-btn
                v-if="editable"
                :icon="mdiPencilOutline"
                size="small"
                variant="text"
                :aria-label="`Edit ${r.title}`"
                :data-test="`edit-${name}`"
                @click="$emit('edit', r)"
              />
              <slot name="actions" :row="r" />
            </template>
          </v-list-item>
        </v-list>
      </AsyncView>
    </v-card-text>
  </v-card>
</template>
