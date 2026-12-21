<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiBankOutline, mdiCloudUploadOutline, mdiCreditCardOutline, mdiDeleteOutline, mdiFileDocumentOutline, mdiPaperclip, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { useAsync } from '@/shared/composables/useAsync'
import { formatDate } from '@/shared/utils/format'
import AsyncView from '@/shared/components/AsyncView.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import AccountDialog from '@/features/accounts/AccountDialog.vue'
import CardDialog from '@/features/accounts/CardDialog.vue'
import { accountLabel, cardLabel, type Account, type CreditCard } from '@/features/accounts/labels'
import PasswordDialog from './PasswordDialog.vue'
import { uploadWithPasswordRetry, type Statement } from './uploadStatement'

type Target = 'account' | 'card'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
const cards = useAsync(() => unwrap(api.GET('/api/credit-cards')))
const statements = useAsync(async () =>
  [...(await unwrap(api.GET('/api/statements')))].sort((a, b) => (b.uploadedAt ?? '').localeCompare(a.uploadedAt ?? '')),
)

const target = ref<Target>('account')
const accountId = ref<number | null>(null)
const cardId = ref<number | null>(null)
const file = ref<File | null>(null)
const uploading = ref(false)
const uploadError = ref<string | null>(null)
const result = ref<Statement | null>(null)
const addingAccount = ref(false)
const addingCard = ref(false)

// Auto-select when there is exactly one account / card.
watch(
  () => accounts.data.value,
  (list) => {
    if (list?.length === 1 && accountId.value == null) accountId.value = list[0]!.id ?? null
  },
)
watch(
  () => cards.data.value,
  (list) => {
    if (list?.length === 1 && cardId.value == null) cardId.value = list[0]!.id ?? null
  },
)
// If the user has only cards, start on the card tab.
watch([() => accounts.data.value, () => cards.data.value], ([a, c]) => {
  if (a?.length === 0 && c && c.length > 0 && target.value === 'account' && !file.value) target.value = 'card'
})

const accountItems = computed(() => (accounts.data.value ?? []).map((a) => ({ title: accountLabel(a), value: a.id as number })))
const cardItems = computed(() => (cards.data.value ?? []).map((c) => ({ title: cardLabel(c), value: c.id as number })))
const accountNames = computed(() => new Map((accounts.data.value ?? []).map((a) => [a.id, accountLabel(a)])))
const cardNames = computed(() => new Map((cards.data.value ?? []).map((c) => [c.id, cardLabel(c)])))

const selectedId = computed(() => (target.value === 'account' ? accountId.value : cardId.value))
const canUpload = computed(() => !uploading.value && file.value != null && selectedId.value != null)

function onFile(value: File | File[] | null | undefined) {
  file.value = Array.isArray(value) ? (value[0] ?? null) : (value ?? null)
}

function onAccountCreated(a: Account) {
  accountId.value = a.id ?? null
  target.value = 'account'
  void accounts.run()
}
function onCardCreated(c: CreditCard) {
  cardId.value = c.id ?? null
  target.value = 'card'
  void cards.run()
}

// Password prompt: a promise resolved by the dialog's submit/cancel.
const prompt = ref<{ incorrect: boolean } | null>(null)
let resolvePrompt: ((password: string | null) => void) | null = null
function askPassword(incorrect: boolean): Promise<string | null> {
  return new Promise((resolve) => {
    resolvePrompt = resolve
    prompt.value = { incorrect }
  })
}
function answerPrompt(password: string | null) {
  prompt.value = null
  resolvePrompt?.(password)
  resolvePrompt = null
}

async function upload() {
  const picked = file.value
  if (!picked || selectedId.value == null) return
  uploading.value = true
  uploadError.value = null
  result.value = null
  try {
    const t = target.value === 'account' ? { accountId: selectedId.value } : { creditCardId: selectedId.value }
    const res = await uploadWithPasswordRetry(api, picked, t, askPassword)
    if (res === null) {
      uploadError.value = 'Upload cancelled.'
    } else {
      result.value = res
      file.value = null
      void statements.run()
    }
  } catch (e) {
    uploadError.value = toApiError(e).message
  } finally {
    uploading.value = false
  }
}

function statementTarget(s: Statement): string {
  if (s.accountId != null) return accountNames.value.get(s.accountId) ?? `Account #${s.accountId}`
  return cardNames.value.get(s.creditCardId) ?? `Card #${s.creditCardId}`
}
function statementDetails(s: Statement): string {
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

const deleting = ref<Statement | null>(null)
const confirmOpen = ref(false)
const deleteBusy = ref(false)
const deleteError = ref<string | null>(null)
function askDelete(s: Statement) {
  deleting.value = s
  deleteError.value = null
  confirmOpen.value = true
}
async function confirmDelete() {
  const s = deleting.value
  if (!s?.id) return
  deleteBusy.value = true
  try {
    await unwrap(api.DELETE('/api/statements/{id}', { params: { path: { id: s.id } } }))
    confirmOpen.value = false
    void statements.run()
  } catch (e) {
    deleteError.value = toApiError(e).message
  } finally {
    deleteBusy.value = false
  }
}
</script>

<template>
  <PageHeader title="Upload statement" subtitle="PDF, CSV or Excel statements from your bank or card." />

  <v-card class="mb-4" max-width="900">
    <v-card-item title="New upload" />
    <v-card-text>
      <v-btn-toggle v-model="target" mandatory color="primary" variant="outlined" divided class="mb-4" :disabled="uploading">
        <v-btn value="account" :prepend-icon="mdiBankOutline" data-test="target-account">Bank account</v-btn>
        <v-btn value="card" :prepend-icon="mdiCreditCardOutline" data-test="target-card">Credit card</v-btn>
      </v-btn-toggle>

      <template v-if="target === 'account'">
        <AsyncView :data="accounts.data.value" :error="accounts.error.value" :loading="accounts.loading.value" compact @retry="accounts.run()">
          <template #default="{ data }">
            <v-alert v-if="data.length === 0" type="info" variant="tonal" class="mb-4" data-test="no-target">
              You have no bank accounts yet. Add one to upload its statements.
              <template #append>
                <v-btn color="primary" variant="flat" :prepend-icon="mdiPlus" data-test="add-target" @click="addingAccount = true">Add account</v-btn>
              </template>
            </v-alert>
            <v-select v-else v-model="accountId" label="Account" :items="accountItems" :disabled="uploading" data-test="account-select" />
          </template>
        </AsyncView>
      </template>
      <template v-else>
        <AsyncView :data="cards.data.value" :error="cards.error.value" :loading="cards.loading.value" compact @retry="cards.run()">
          <template #default="{ data }">
            <v-alert v-if="data.length === 0" type="info" variant="tonal" class="mb-4" data-test="no-target">
              You have no credit cards yet. Add one to upload its statements.
              <template #append>
                <v-btn color="primary" variant="flat" :prepend-icon="mdiPlus" data-test="add-target" @click="addingCard = true">Add card</v-btn>
              </template>
            </v-alert>
            <v-select v-else v-model="cardId" label="Card" :items="cardItems" :disabled="uploading" data-test="card-select" />
          </template>
        </AsyncView>
      </template>

      <v-file-input
        :model-value="file"
        label="Statement file"
        accept=".pdf,.csv,.xlsx,.xls"
        hint="PDF, CSV or XLSX"
        persistent-hint
        :prepend-icon="mdiPaperclip"
        :disabled="uploading"
        show-size
        data-test="file-input"
        @update:model-value="onFile"
      />

      <v-progress-linear v-if="uploading" indeterminate color="primary" class="my-3" />

      <v-alert v-if="uploadError" type="error" variant="tonal" class="my-3" closable data-test="upload-error" @click:close="uploadError = null">
        {{ uploadError }}
      </v-alert>
      <v-alert v-if="result" type="success" variant="tonal" class="my-3" data-test="upload-result">
        <div class="font-weight-medium">Imported {{ result.transactionCount ?? 0 }} transactions{{ result.issuer ? ` from ${result.issuer}` : '' }}.</div>
        <div class="text-body-medium">
          Status: {{ result.status ?? '—' }} · Issuer: {{ result.issuer ?? 'Unknown' }} · Layout: {{ result.parserLayout ?? '—' }}
        </div>
      </v-alert>
    </v-card-text>
    <v-card-actions class="px-4 pb-4">
      <v-btn color="primary" variant="flat" :prepend-icon="mdiCloudUploadOutline" :disabled="!canUpload" :loading="uploading" data-test="upload" @click="upload">
        Upload
      </v-btn>
    </v-card-actions>
  </v-card>

  <v-card max-width="900">
    <v-card-item title="Past statements" />
    <v-card-text>
      <AsyncView :data="statements.data.value" :error="statements.error.value" :loading="statements.loading.value" compact @retry="statements.run()">
        <template #default="{ data }">
          <EmptyState v-if="data.length === 0" :icon="mdiFileDocumentOutline" title="No statements uploaded yet" />
          <v-list v-else lines="three" class="pa-0" data-test="statement-list">
            <v-list-item v-for="s in data" :key="s.id" class="px-0" :title="`${s.issuer ?? 'Unknown issuer'} · ${statementTarget(s)}`" :subtitle="statementDetails(s)">
              <template #prepend>
                <v-avatar color="primary" variant="tonal"><span class="text-body-small font-weight-bold">{{ s.statementType ?? '?' }}</span></v-avatar>
              </template>
              <template #append>
                <v-chip v-if="s.status" size="small" class="mr-1" :color="failed(s) ? 'error' : undefined">{{ s.status }}</v-chip>
                <v-btn :icon="mdiDeleteOutline" variant="text" aria-label="Delete statement" data-test="delete-statement" @click="askDelete(s)" />
              </template>
            </v-list-item>
          </v-list>
        </template>
      </AsyncView>
    </v-card-text>
  </v-card>

  <PasswordDialog :open="prompt !== null" :incorrect="prompt?.incorrect ?? false" :filename="file?.name" @submit="answerPrompt" @cancel="answerPrompt(null)" />
  <ConfirmDialog
    v-model="confirmOpen"
    title="Delete statement?"
    :message="`This removes the statement and its ${deleting?.transactionCount ?? 0} imported transactions. This cannot be undone.`"
    :busy="deleteBusy"
    @confirm="confirmDelete"
  >
    <v-card-text v-if="deleteError" class="text-error pt-0" role="alert">{{ deleteError }}</v-card-text>
  </ConfirmDialog>
  <AccountDialog v-model="addingAccount" @created="onAccountCreated" />
  <CardDialog v-model="addingCard" @created="onCardCreated" />
</template>
