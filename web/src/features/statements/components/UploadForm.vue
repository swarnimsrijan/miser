<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { mdiAlertCircle, mdiBankOutline, mdiCheckCircle, mdiClose, mdiCloudUploadOutline, mdiCreditCardOutline, mdiInformation, mdiPaperclip } from '@mdi/js'
import { useApi } from '@/core/api/client'
import type { AsyncState } from '@/shared/composables/useAsync'
import { useAction } from '@/shared/composables/useAction'
import { AccountDialog, CardDialog, accountLabel, cardLabel, type Account, type CreditCard } from '@/features/accounts/public'
import PasswordDialog from './PasswordDialog.vue'
import TargetPicker from './TargetPicker.vue'
import { uploadWithPasswordRetry, type PasswordPrompt, type Statement } from '../uploadStatement'
import { toApiError } from '@/core/api/errors'
import { usePasswordPrompt } from '../usePasswordPrompt'

type Target = 'account' | 'card'
type FileResult = { id: number; name: string; statement?: Statement; error?: string; skipped?: boolean }

/** Results close by themselves after this long, unless something failed. */
const AUTO_CLOSE_MS = 8000

/**
 * New upload: pick account or card, pick one or more files, upload them one by
 * one (asking for a password if needed). Emits `uploaded` after each success.
 */
const props = defineProps<{ accounts: AsyncState<Account[]>; cards: AsyncState<CreditCard[]> }>()
const emit = defineEmits<{ uploaded: [statement: Statement] }>()

const api = useApi()
const target = ref<Target>('account')
const accountId = ref<number | null>(null)
const cardId = ref<number | null>(null)
const files = ref<File[]>([])
const current = ref<File | null>(null)
const upload = useAction()
const results = ref<FileResult[]>([])
let resultSeq = 0
let closeTimer: ReturnType<typeof setTimeout> | undefined
const imported = computed(() => results.value.filter((r) => r.statement))
const skipped = computed(() => results.value.filter((r) => r.skipped))
const failed = computed(() => results.value.filter((r) => r.error && !r.skipped))
const summaryType = computed(() => (failed.value.length === 0 ? 'success' : imported.value.length > 0 ? 'warning' : 'error'))
const summary = computed(() => {
  const ok = imported.value
  const txns = ok.reduce((n, r) => n + (r.statement!.transactionCount ?? 0), 0)
  const parts: string[] = []
  if (results.value.length === 1 && ok.length === 1) {
    const s = ok[0]!.statement!
    parts.push(`Imported ${txns} transactions${s.issuer ? ` from ${s.issuer}` : ''}`)
  } else if (ok.length > 0) {
    parts.push(`Imported ${ok.length} statement${ok.length === 1 ? '' : 's'} · ${txns} transactions`)
  }
  if (skipped.value.length) parts.push(`${skipped.value.length} already uploaded`)
  if (failed.value.length) parts.push(`${failed.value.length} failed`)
  return parts.join(' · ')
})

function clearResults() {
  clearTimeout(closeTimer)
  results.value = []
}
function removeResult(id: number) {
  results.value = results.value.filter((r) => r.id !== id)
  if (results.value.length === 0) clearTimeout(closeTimer)
}
onBeforeUnmount(() => clearTimeout(closeTimer))
const addingAccount = ref(false)
const addingCard = ref(false)
const password = usePasswordPrompt()

// Auto-select when there is exactly one account / card; start on cards if there are only cards.
watch(
  () => props.accounts.data.value,
  (list) => {
    if (list?.length === 1 && accountId.value == null) accountId.value = list[0]!.id ?? null
  },
)
watch(
  () => props.cards.data.value,
  (list) => {
    if (list?.length === 1 && cardId.value == null) cardId.value = list[0]!.id ?? null
  },
)
watch([() => props.accounts.data.value, () => props.cards.data.value], ([a, c]) => {
  if (a?.length === 0 && c && c.length > 0 && target.value === 'account' && files.value.length === 0) target.value = 'card'
})

const selectedId = computed(() => (target.value === 'account' ? accountId.value : cardId.value))
const canUpload = computed(() => !upload.busy.value && files.value.length > 0 && selectedId.value != null)
const progress = computed(() => {
  const i = current.value ? files.value.indexOf(current.value) : -1
  return files.value.length > 1 && i >= 0 ? `Uploading ${i + 1} of ${files.value.length}: ${current.value!.name}` : null
})

function onFiles(value: File | File[] | null | undefined) {
  files.value = Array.isArray(value) ? value : value ? [value] : []
}
function onAccountCreated(a: Account) {
  accountId.value = a.id ?? null
  target.value = 'account'
  void props.accounts.run()
}
function onCardCreated(c: CreditCard) {
  cardId.value = c.id ?? null
  target.value = 'card'
  void props.cards.run()
}

async function submit() {
  const picked = [...files.value]
  const id = selectedId.value
  if (picked.length === 0 || id == null) return
  clearResults()
  const t = target.value === 'account' ? { accountId: id } : { creditCardId: id }
  // Statements from one card usually share a password: offer the last one that
  // worked before asking again. Held only for this batch, never stored or logged.
  let lastPassword: string | null = null
  await upload.run(async () => {
    for (const f of picked) {
      current.value = f
      let offered = false
      const prompt: PasswordPrompt = async (incorrect) => {
        if (!incorrect && !offered && lastPassword) {
          offered = true
          return lastPassword
        }
        const typed = await password.ask(incorrect)
        if (typed !== null) lastPassword = typed
        return typed
      }
      try {
        const res = await uploadWithPasswordRetry(api, f, t, prompt)
        results.value.push(res === null ? { id: ++resultSeq, name: f.name, error: 'Upload cancelled.' } : { id: ++resultSeq, name: f.name, statement: res })
        if (res !== null) emit('uploaded', res)
      } catch (e) {
        const err = toApiError(e)
        // 409: same file uploaded before. Nothing went wrong, nothing to import.
        results.value.push({ id: ++resultSeq, name: f.name, error: err.status === 409 ? 'Already uploaded' : err.message, skipped: err.status === 409 })
      }
    }
  })
  lastPassword = null
  current.value = null
  if (results.value.length > 0 && failed.value.length === 0) closeTimer = setTimeout(clearResults, AUTO_CLOSE_MS)
  files.value = files.value.filter((f) => !results.value.some((r) => r.statement && r.name === f.name))
}
</script>

<template>
  <v-card>
    <v-card-item title="New upload" />
    <v-card-text>
      <v-btn-toggle v-model="target" mandatory color="primary" variant="outlined" divided class="mb-4" :disabled="upload.busy.value">
        <v-btn value="account" :prepend-icon="mdiBankOutline" data-test="target-account">Bank account</v-btn>
        <v-btn value="card" :prepend-icon="mdiCreditCardOutline" data-test="target-card">Credit card</v-btn>
      </v-btn-toggle>

      <TargetPicker v-if="target === 'account'" v-model="accountId" kind="account" :options="accounts" :label="accountLabel" :disabled="upload.busy.value" @add="addingAccount = true" />
      <TargetPicker v-else v-model="cardId" kind="card" :options="cards" :label="cardLabel" :disabled="upload.busy.value" @add="addingCard = true" />

      <v-file-input
        :model-value="files"
        label="Statement files"
        accept=".pdf,.csv,.xlsx,.xls"
        hint="PDF, CSV or XLSX. Pick several to upload them all to the same account or card."
        multiple
        chips
        persistent-hint
        :prepend-icon="mdiPaperclip"
        :disabled="upload.busy.value"
        show-size
        data-test="file-input"
        @update:model-value="onFiles"
      />

      <v-progress-linear v-if="upload.busy.value" indeterminate color="primary" class="my-3" />
      <div v-if="progress" class="text-body-medium mb-2" data-test="upload-progress">{{ progress }}</div>

      <v-alert v-if="upload.error.value" type="error" variant="tonal" class="my-3" closable data-test="upload-error" @click:close="upload.reset()">
        {{ upload.error.value }}
      </v-alert>
      <v-alert
        v-if="results.length"
        :type="summaryType"
        variant="tonal"
        density="compact"
        closable
        close-label="Dismiss"
        class="my-3"
        data-test="upload-summary"
        @click:close="clearResults"
      >
        <div class="font-weight-medium">{{ summary }}</div>
        <v-list density="compact" bg-color="transparent" class="pa-0">
          <v-list-item
            v-for="r in results"
            :key="r.id"
            class="px-0"
            min-height="32"
            :data-test="r.statement ? 'upload-result' : 'upload-error'"
          >
            <template #prepend>
              <v-icon
                :icon="r.statement ? mdiCheckCircle : r.skipped ? mdiInformation : mdiAlertCircle"
                :color="r.statement ? 'success' : r.skipped ? 'info' : 'error'"
                size="18"
                class="me-2"
              />
            </template>
            <div class="text-body-medium text-truncate">
              <span class="font-weight-medium">{{ r.name }}</span>
              <span class="text-medium-emphasis">
                ·
                <template v-if="r.statement">
                  {{ r.statement.transactionCount ?? 0 }} transactions · {{ r.statement.status ?? '—' }} · {{ r.statement.parserLayout ?? '—' }}
                </template>
                <template v-else>{{ r.error }}</template>
              </span>
            </div>
            <template #append>
              <v-btn :icon="mdiClose" size="x-small" variant="text" :aria-label="`Remove ${r.name}`" data-test="remove-result" @click="removeResult(r.id)" />
            </template>
          </v-list-item>
        </v-list>
      </v-alert>
    </v-card-text>
    <v-card-actions class="px-4 pb-4">
      <v-btn color="primary" variant="flat" :prepend-icon="mdiCloudUploadOutline" :disabled="!canUpload" :loading="upload.busy.value" data-test="upload" @click="submit">
        Upload
      </v-btn>
    </v-card-actions>
  </v-card>

  <PasswordDialog
    :open="password.prompt.value !== null"
    :incorrect="password.prompt.value?.incorrect ?? false"
    :filename="current?.name"
    @submit="password.answer"
    @cancel="password.answer(null)"
  />
  <AccountDialog v-model="addingAccount" @created="onAccountCreated" />
  <CardDialog v-model="addingCard" @created="onCardCreated" />
</template>
