<script setup lang="ts">
import { computed, ref } from 'vue'
import { mdiBankOutline, mdiCellphoneText, mdiCreditCardOutline, mdiDeleteOutline, mdiWalletOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { useConfirm } from '@/shared/composables/useAction'
import { accountKey, cardKey, useSourceColors } from '@/shared/composables/useSourceColors'
import { formatINR } from '@/shared/utils/format'
import { toApiError } from '@/core/api/errors'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import AccountDialog from './components/AccountDialog.vue'
import CardDialog from './components/CardDialog.vue'
import UpiDialog from './components/UpiDialog.vue'
import ListCard, { type ListRow } from './components/ListCard.vue'
import { accountLabel, cardLabel, isWallet, type Account, type CreditCard, type UpiId } from './labels'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
const cards = useAsync(() => unwrap(api.GET('/api/credit-cards')))
const upiIds = useAsync(() => unwrap(api.GET('/api/upi-ids')))
const colors = useSourceColors()

/** Which dialog is open, and the row it is editing (null when adding). */
const dialog = ref<'BANK' | 'WALLET' | 'card' | 'upi' | null>(null)
const editingAccount = ref<Account | null>(null)
const editingCard = ref<CreditCard | null>(null)
const editingUpi = ref<UpiId | null>(null)
const open = (what: typeof dialog.value) =>
  computed({ get: () => dialog.value === what, set: (v: boolean) => (dialog.value = v ? what : null) })
const bankOpen = open('BANK')
const walletOpen = open('WALLET')
const cardOpen = open('card')
const upiOpen = open('upi')

function add(what: 'BANK' | 'WALLET' | 'card' | 'upi') {
  editingAccount.value = null
  editingCard.value = null
  editingUpi.value = null
  dialog.value = what
}
function editAccount(row: ListRow, kind: 'BANK' | 'WALLET') {
  editingAccount.value = accounts.data.value?.find((a) => a.id === Number(row.key)) ?? null
  dialog.value = kind
}
function editCard(row: ListRow) {
  editingCard.value = cards.data.value?.find((c) => c.id === Number(row.key)) ?? null
  dialog.value = 'card'
}
function editUpi(row: ListRow) {
  editingUpi.value = upiIds.data.value?.find((u) => u.id === Number(row.key)) ?? null
  dialog.value = 'upi'
}

function cardDetails(c: CreditCard): string {
  return [
    c.bankName,
    c.creditLimit != null ? `Limit ${formatINR(c.creditLimit, { whole: true })}` : null,
    c.billingDate != null ? `Bills on ${c.billingDate}` : null,
    c.dueDate != null ? `Due ${c.dueDate}` : null,
  ]
    .filter(Boolean)
    .join(' · ')
}

const bankRows = computed<ListRow[]>(() =>
  (accounts.data.value ?? []).filter((a) => !isWallet(a)).map((a) => ({
    key: a.id!,
    title: accountLabel(a),
    subtitle: [a.bankName, a.accountType, a.currency].filter(Boolean).join(' · '),
    chip: a.status,
    color: colors.color(accountKey(a.id!)),
  })),
)
const walletRows = computed<ListRow[]>(() =>
  (accounts.data.value ?? []).filter(isWallet).map((a) => ({
    key: a.id!,
    title: accountLabel(a),
    subtitle: [a.bankName, a.currency].filter(Boolean).join(' · '),
    chip: a.status,
    color: colors.color(accountKey(a.id!)),
  })),
)
const cardRows = computed<ListRow[]>(() =>
  (cards.data.value ?? []).map((c) => ({
    key: c.id!,
    title: cardLabel(c),
    subtitle: cardDetails(c),
    chip: c.status,
    color: colors.color(cardKey(c.id!)),
  })),
)

const sourceNames = computed(() => {
  const names = new Map<string, string>()
  for (const a of accounts.data.value ?? []) names.set(`ACCOUNT-${a.id}`, accountLabel(a))
  for (const c of cards.data.value ?? []) names.set(`CARD-${c.id}`, cardLabel(c))
  return names
})
const upiRows = computed<ListRow[]>(() =>
  (upiIds.data.value ?? []).map((u: UpiId) => ({
    key: u.id!,
    title: u.handle ?? '',
    subtitle: `${u.app ? `${u.app} · ` : ''}pays from ${sourceNames.value.get(u.sourceKey ?? '') ?? 'a removed account'}`,
    color: u.sourceKey ? colors.color(u.sourceKey) : undefined,
  })),
)
const hasSource = computed(() => (accounts.data.value?.length ?? 0) + (cards.data.value?.length ?? 0) > 0)

const removing = useConfirm<number>()
async function removeUpi() {
  await removing.confirm(async (id) => {
    await unwrap(api.DELETE('/api/upi-ids/{id}', { params: { path: { id } } }))
    await upiIds.run()
  })
}
const removingName = computed(() => upiIds.data.value?.find((u) => u.id === removing.target.value)?.handle ?? '')

/** Deleting an account or card takes its statements and transactions too, so say how many first. */
type Doomed = { kind: 'ACCOUNT' | 'CARD'; id: number; name: string; statements: number; transactions: number; upiIds: number }
const deleting = useConfirm<Doomed>()
const usageError = ref<string | null>(null)
async function askDelete(kind: 'ACCOUNT' | 'CARD', row: ListRow) {
  usageError.value = null
  const id = Number(row.key)
  try {
    const usage = kind === 'CARD'
      ? await unwrap(api.GET('/api/credit-cards/{id}/usage', { params: { path: { id } } }))
      : await unwrap(api.GET('/api/accounts/{id}/usage', { params: { path: { id } } }))
    deleting.ask({ kind, id, name: row.title, statements: usage.statements ?? 0, transactions: usage.transactions ?? 0, upiIds: usage.upiIds ?? 0 })
  } catch (e) {
    usageError.value = toApiError(e).message
  }
}
async function deleteSource() {
  await deleting.confirm(async (d) => {
    if (d.kind === 'CARD') {
      await unwrap(api.DELETE('/api/credit-cards/{id}', { params: { path: { id: d.id } } }))
      colors.setColor(cardKey(d.id), null)
      await cards.run()
    } else {
      await unwrap(api.DELETE('/api/accounts/{id}', { params: { path: { id: d.id } } }))
      colors.setColor(accountKey(d.id), null)
      await accounts.run()
    }
    await upiIds.run()
  })
}
const plural = (n: number, one: string) => `${n} ${one}${n === 1 ? '' : 's'}`
const deletingMessage = computed(() => {
  const d = deleting.target.value
  if (!d) return ''
  const parts = [d.statements && plural(d.statements, 'statement'), d.transactions && plural(d.transactions, 'transaction'), d.upiIds && plural(d.upiIds, 'UPI ID')].filter(Boolean)
  return parts.length
    ? `This also permanently deletes its ${parts.join(', ')}. Transfers matched to it on your other accounts count as spending or income again. This can't be undone.`
    : 'Nothing has been uploaded to it yet. This can\'t be undone.'
})
</script>

<template>
  <PageHeader title="Accounts & cards" subtitle="Bank accounts, wallets, credit cards and the UPI IDs that pay from them. Add one, or edit any of them." />

  <v-alert v-if="usageError" type="error" variant="tonal" density="compact" class="mb-4" closable @click:close="usageError = null">{{ usageError }}</v-alert>
  <v-row>
    <v-col cols="12" md="6">
      <ListCard
        name="account" title="Bank accounts" :icon="mdiBankOutline" color="primary" :state="accounts" :rows="bankRows" editable
        empty-title="No bank accounts yet" empty-text="Add a bank account to upload its statements."
        @add="add('BANK')" @edit="editAccount($event, 'BANK')"
      >
        <template #actions="{ row }">
          <v-btn :icon="mdiDeleteOutline" size="small" variant="text" :aria-label="`Delete ${row.title}`" data-test="delete-account" @click="askDelete('ACCOUNT', row)" />
        </template>
      </ListCard>
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="card" title="Credit cards" :icon="mdiCreditCardOutline" color="secondary" :state="cards" :rows="cardRows" editable
        empty-title="No credit cards yet" empty-text="Add a credit card to upload its statements."
        @add="add('card')" @edit="editCard"
      >
        <template #actions="{ row }">
          <v-btn :icon="mdiDeleteOutline" size="small" variant="text" :aria-label="`Delete ${row.title}`" data-test="delete-card" @click="askDelete('CARD', row)" />
        </template>
      </ListCard>
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="wallet" title="Wallets" :icon="mdiWalletOutline" color="tertiary" :state="accounts" :rows="walletRows" editable
        empty-title="No wallets yet" empty-text="Paytm, Amazon Pay, PhonePe and other wallets. Upload their statements like a bank's."
        @add="add('WALLET')" @edit="editAccount($event, 'WALLET')"
      >
        <template #actions="{ row }">
          <v-btn :icon="mdiDeleteOutline" size="small" variant="text" :aria-label="`Delete ${row.title}`" data-test="delete-wallet" @click="askDelete('ACCOUNT', row)" />
        </template>
      </ListCard>
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="upi" title="UPI IDs" :icon="mdiCellphoneText" color="success" :state="upiIds" :rows="upiRows" :add-disabled="!hasSource" editable
        empty-title="No UPI IDs yet"
        :empty-text="hasSource ? 'Add each UPI ID and the account, wallet or card it pays from.' : 'Add a bank account, wallet or card first.'"
        @add="add('upi')" @edit="editUpi"
      >
        <template #actions="{ row }">
          <v-btn :icon="mdiDeleteOutline" size="small" variant="text" :aria-label="`Remove ${row.title}`" data-test="remove-upi" @click="removing.ask(Number(row.key))" />
        </template>
      </ListCard>
    </v-col>
  </v-row>

  <AccountDialog v-model="bankOpen" kind="BANK" :account="editingAccount" @saved="accounts.run()" />
  <AccountDialog v-model="walletOpen" kind="WALLET" :account="editingAccount" @saved="accounts.run()" />
  <CardDialog v-model="cardOpen" :card="editingCard" @saved="cards.run()" />
  <UpiDialog
    v-model="upiOpen" :accounts="accounts.data.value ?? []" :cards="cards.data.value ?? []" :upi="editingUpi"
    @saved="upiIds.run()"
  />
  <ConfirmDialog
    v-model="removing.open.value"
    title="Remove UPI ID?"
    :message="`${removingName} will no longer show on Home. Your transactions stay as they are.`"
    confirm-label="Remove"
    :busy="removing.busy.value"
    :error="removing.error.value"
    @confirm="removeUpi"
  />
  <ConfirmDialog
    v-model="deleting.open.value"
    :title="`Delete ${deleting.target.value?.name ?? ''}?`"
    :message="deletingMessage"
    confirm-label="Delete"
    :busy="deleting.busy.value"
    :error="deleting.error.value"
    @confirm="deleteSource"
  />
</template>
