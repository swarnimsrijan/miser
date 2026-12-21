<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiBankOutline, mdiCloudUploadOutline, mdiCreditCardOutline, mdiPaperclip } from '@mdi/js'
import { useApi } from '@/core/api/client'
import type { AsyncState } from '@/shared/composables/useAsync'
import { useAction } from '@/shared/composables/useAction'
import AccountDialog from '@/features/accounts/AccountDialog.vue'
import CardDialog from '@/features/accounts/CardDialog.vue'
import { accountLabel, cardLabel, type Account, type CreditCard } from '@/features/accounts/labels'
import PasswordDialog from './PasswordDialog.vue'
import TargetPicker from './TargetPicker.vue'
import { uploadWithPasswordRetry, type Statement } from '../uploadStatement'
import { usePasswordPrompt } from '../usePasswordPrompt'

type Target = 'account' | 'card'

/** New upload: pick account or card, pick a file, upload (asking for a password if needed). Emits `uploaded`. */
const props = defineProps<{ accounts: AsyncState<Account[]>; cards: AsyncState<CreditCard[]> }>()
const emit = defineEmits<{ uploaded: [statement: Statement] }>()

const api = useApi()
const target = ref<Target>('account')
const accountId = ref<number | null>(null)
const cardId = ref<number | null>(null)
const file = ref<File | null>(null)
const upload = useAction()
const result = ref<Statement | null>(null)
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
  if (a?.length === 0 && c && c.length > 0 && target.value === 'account' && !file.value) target.value = 'card'
})

const selectedId = computed(() => (target.value === 'account' ? accountId.value : cardId.value))
const canUpload = computed(() => !upload.busy.value && file.value != null && selectedId.value != null)

function onFile(value: File | File[] | null | undefined) {
  file.value = Array.isArray(value) ? (value[0] ?? null) : (value ?? null)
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
  const picked = file.value
  const id = selectedId.value
  if (!picked || id == null) return
  result.value = null
  let cancelled = false
  await upload.run(async () => {
    const t = target.value === 'account' ? { accountId: id } : { creditCardId: id }
    const res = await uploadWithPasswordRetry(api, picked, t, password.ask)
    if (res === null) {
      cancelled = true
      return
    }
    result.value = res
    file.value = null
    emit('uploaded', res)
  })
  if (cancelled) upload.error.value = 'Upload cancelled.'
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
        :model-value="file"
        label="Statement file"
        accept=".pdf,.csv,.xlsx,.xls"
        hint="PDF, CSV or XLSX"
        persistent-hint
        :prepend-icon="mdiPaperclip"
        :disabled="upload.busy.value"
        show-size
        data-test="file-input"
        @update:model-value="onFile"
      />

      <v-progress-linear v-if="upload.busy.value" indeterminate color="primary" class="my-3" />

      <v-alert v-if="upload.error.value" type="error" variant="tonal" class="my-3" closable data-test="upload-error" @click:close="upload.reset()">
        {{ upload.error.value }}
      </v-alert>
      <v-alert v-if="result" type="success" variant="tonal" class="my-3" data-test="upload-result">
        <div class="font-weight-medium">Imported {{ result.transactionCount ?? 0 }} transactions{{ result.issuer ? ` from ${result.issuer}` : '' }}.</div>
        <div class="text-body-medium">
          Status: {{ result.status ?? '—' }} · Issuer: {{ result.issuer ?? 'Unknown' }} · Layout: {{ result.parserLayout ?? '—' }}
        </div>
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
    :filename="file?.name"
    @submit="password.answer"
    @cancel="password.answer(null)"
  />
  <AccountDialog v-model="addingAccount" @created="onAccountCreated" />
  <CardDialog v-model="addingCard" @created="onCardCreated" />
</template>
