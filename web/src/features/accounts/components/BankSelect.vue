<script setup lang="ts">
import { computed, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { sortBanks } from '../labels'

/** Bank (or wallet provider) picker for the create dialogs (GET /api/banks). Picks it when there is only one. */
const props = withDefaults(defineProps<{ kind?: 'BANK' | 'WALLET' }>(), { kind: 'BANK' })
const bankId = defineModel<number | null>({ required: true })
const api = useApi()
const banks = useAsync(() => unwrap(api.GET('/api/banks')))
const items = computed(() => sortBanks(banks.data.value)
    .filter((b) => (b.kind ?? 'BANK') === props.kind)
    .map((b) => ({ title: b.name ?? `#${b.id}`, value: b.id as number })))
watch(items, (list) => {
  if (bankId.value == null && list.length === 1) bankId.value = list[0]!.value
})
</script>

<template>
  <div v-if="banks.error.value" class="d-flex align-center ga-2 text-error mb-4" role="alert">
    <span>{{ banks.error.value.message }}</span>
    <v-btn variant="text" size="small" @click="banks.run()">Retry</v-btn>
  </div>
  <v-select
    v-else
    v-model="bankId"
    :label="kind === 'WALLET' ? 'Wallet provider' : 'Bank'"
    :items="items"
    :loading="banks.loading.value"
    :rules="[(v: unknown) => v != null || (kind === 'WALLET' ? 'Choose a provider' : 'Choose a bank')]"
    data-test="bank-select"
  />
</template>
