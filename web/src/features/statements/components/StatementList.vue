<script setup lang="ts">
import { mdiDeleteOutline, mdiFileDocumentOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import type { AsyncState } from '@/shared/composables/useAsync'
import { useConfirm } from '@/shared/composables/useAction'
import AsyncView from '@/shared/components/AsyncView.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import { formatDate } from '@/shared/utils/format'
import type { Statement } from '../uploadStatement'

/** Past uploads with their status; deleting one emits `deleted`. [targetName] names the account or card. */
defineProps<{ statements: AsyncState<Statement[]>; targetName: (s: Statement) => string }>()
const emit = defineEmits<{ deleted: [] }>()

const api = useApi()
const remove = useConfirm<Statement>()
async function confirmDelete() {
  if (await remove.confirm((s) => unwrap(api.DELETE('/api/statements/{id}', { params: { path: { id: s.id! } } })))) emit('deleted')
}

function details(s: Statement): string {
  return [
    s.fromDate ? `${formatDate(s.fromDate)} – ${formatDate(s.toDate)}` : null,
    `${s.transactionCount ?? 0} transactions`,
    s.parserLayout ? `Layout: ${s.parserLayout}` : null,
    s.uploadedAt ? `Uploaded ${formatDate(new Date(s.uploadedAt))}` : null,
  ]
    .filter(Boolean)
    .join(' · ')
}
const failed = (s: Statement) => (s.status ?? '').toUpperCase().includes('FAIL')
</script>

<template>
  <v-card>
    <v-card-item title="Past statements" />
    <v-card-text>
      <AsyncView :data="statements.data.value" :error="statements.error.value" :loading="statements.loading.value" compact @retry="statements.run()">
        <template #default="{ data }">
          <EmptyState v-if="data.length === 0" :icon="mdiFileDocumentOutline" title="No statements uploaded yet" />
          <v-list v-else lines="three" class="pa-0" data-test="statement-list">
            <v-list-item v-for="s in data" :key="s.id" class="px-0" :title="`${s.issuer ?? 'Unknown issuer'} · ${targetName(s)}`" :subtitle="details(s)">
              <template #prepend>
                <v-avatar color="primary" variant="tonal"><span class="text-body-small font-weight-bold">{{ s.statementType ?? '?' }}</span></v-avatar>
              </template>
              <template #append>
                <v-chip v-if="s.status" size="small" class="mr-1" :color="failed(s) ? 'error' : undefined">{{ s.status }}</v-chip>
                <v-btn :icon="mdiDeleteOutline" variant="text" aria-label="Delete statement" data-test="delete-statement" @click="remove.ask(s)" />
              </template>
            </v-list-item>
          </v-list>
        </template>
      </AsyncView>
    </v-card-text>
  </v-card>

  <ConfirmDialog
    v-model="remove.open.value"
    title="Delete statement?"
    :message="`This removes the statement and its ${remove.target.value?.transactionCount ?? 0} imported transactions. This cannot be undone.`"
    :busy="remove.busy.value"
    :error="remove.error.value"
    @confirm="confirmDelete"
  />
</template>
