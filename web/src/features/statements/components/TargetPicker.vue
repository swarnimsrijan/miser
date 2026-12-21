<script setup lang="ts" generic="T extends { id?: number }">
import { computed } from 'vue'
import { mdiPlus } from '@mdi/js'
import type { AsyncState } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'

/** Pick the bank account or card a statement belongs to, or add one (the first, or another). */
const props = defineProps<{
  kind: 'account' | 'card'
  options: AsyncState<T[]>
  label: (item: T) => string
  disabled?: boolean
}>()
const selected = defineModel<number | null>({ required: true })
defineEmits<{ add: [] }>()

const items = computed(() => (props.options.data.value ?? []).map((o) => ({ title: props.label(o), value: o.id as number })))
const noun = computed(() => (props.kind === 'account' ? 'bank accounts' : 'credit cards'))
</script>

<template>
  <AsyncView :data="options.data.value" :error="options.error.value" :loading="options.loading.value" compact @retry="options.run()">
    <template #default="{ data }">
      <v-alert v-if="data.length === 0" type="info" variant="tonal" class="mb-4" data-test="no-target">
        You have no {{ noun }} yet. Add one to upload its statements.
        <template #append>
          <v-btn color="primary" variant="flat" :prepend-icon="mdiPlus" data-test="add-target" @click="$emit('add')">
            {{ kind === 'account' ? 'Add account' : 'Add card' }}
          </v-btn>
        </template>
      </v-alert>
      <v-select
        v-else
        v-model="selected"
        :label="kind === 'account' ? 'Account' : 'Card'"
        :items="items"
        :disabled="disabled"
        :data-test="kind === 'account' ? 'account-select' : 'card-select'"
      >
        <template #append>
          <v-btn variant="tonal" color="primary" :prepend-icon="mdiPlus" :disabled="disabled" data-test="add-another" @click="$emit('add')">
            {{ kind === 'account' ? 'Add account' : 'Add card' }}
          </v-btn>
        </template>
      </v-select>
    </template>
  </AsyncView>
</template>
