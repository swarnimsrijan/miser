<script setup lang="ts">
import { computed } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import PageHeader from '@/shared/components/PageHeader.vue'
import { accountLabel, cardLabel } from '@/features/accounts/public'
import StatementList from './components/StatementList.vue'
import UploadForm from './components/UploadForm.vue'
import type { Statement } from './uploadStatement'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
const cards = useAsync(() => unwrap(api.GET('/api/credit-cards')))
const statements = useAsync(async () =>
  [...(await unwrap(api.GET('/api/statements')))].sort((a, b) => (b.uploadedAt ?? '').localeCompare(a.uploadedAt ?? '')),
)

const accountNames = computed(() => new Map((accounts.data.value ?? []).map((a) => [a.id, accountLabel(a)])))
const cardNames = computed(() => new Map((cards.data.value ?? []).map((c) => [c.id, cardLabel(c)])))
function targetName(s: Statement): string {
  if (s.accountId != null) return accountNames.value.get(s.accountId) ?? `Account #${s.accountId}`
  return cardNames.value.get(s.creditCardId) ?? `Card #${s.creditCardId}`
}
</script>

<template>
  <PageHeader title="Upload statement" subtitle="PDF, CSV or Excel statements from your bank or card." />
  <UploadForm :accounts="accounts" :cards="cards" class="mb-4" style="max-width: 900px" @uploaded="statements.run()" />
  <StatementList :statements="statements" :target-name="targetName" style="max-width: 900px" @deleted="statements.run()" />
</template>
