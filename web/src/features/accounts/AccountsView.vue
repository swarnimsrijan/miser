<script setup lang="ts">
import { computed, ref } from 'vue'
import { mdiBankOutline, mdiCellphoneText, mdiCreditCardOutline, mdiDeleteOutline, mdiWalletOutline } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { useConfirm } from '@/shared/composables/useAction'
import { formatINR } from '@/shared/utils/format'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import AccountDialog from './components/AccountDialog.vue'
import CardDialog from './components/CardDialog.vue'
import UpiDialog from './components/UpiDialog.vue'
import ListCard, { type ListRow } from './components/ListCard.vue'
import { accountLabel, cardLabel, isWallet, type CreditCard, type UpiId } from './labels'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
const cards = useAsync(() => unwrap(api.GET('/api/credit-cards')))
const upiIds = useAsync(() => unwrap(api.GET('/api/upi-ids')))
const adding = ref<'BANK' | 'WALLET' | 'card' | 'upi' | null>(null)
const open = (what: typeof adding.value) => computed({ get: () => adding.value === what, set: (v: boolean) => (adding.value = v ? what : null) })
const addingBank = open('BANK')
const addingWallet = open('WALLET')
const addingCard = open('card')
const addingUpi = open('upi')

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
  })),
)
const walletRows = computed<ListRow[]>(() =>
  (accounts.data.value ?? []).filter(isWallet).map((a) => ({ key: a.id!, title: accountLabel(a), subtitle: [a.bankName, a.currency].filter(Boolean).join(' · '), chip: a.status })),
)
const cardRows = computed<ListRow[]>(() => (cards.data.value ?? []).map((c) => ({ key: c.id!, title: cardLabel(c), subtitle: cardDetails(c), chip: c.status })))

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
</script>

<template>
  <PageHeader title="Accounts & cards" subtitle="Bank accounts, wallets, credit cards and the UPI IDs that pay from them." />

  <v-row>
    <v-col cols="12" md="6">
      <ListCard
        name="account" title="Bank accounts" :icon="mdiBankOutline" color="primary" :state="accounts" :rows="bankRows"
        empty-title="No bank accounts yet" empty-text="Add a bank account to upload its statements." @add="adding = 'BANK'"
      />
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="card" title="Credit cards" :icon="mdiCreditCardOutline" color="secondary" :state="cards" :rows="cardRows"
        empty-title="No credit cards yet" empty-text="Add a credit card to upload its statements." @add="adding = 'card'"
      />
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="wallet" title="Wallets" :icon="mdiWalletOutline" color="tertiary" :state="accounts" :rows="walletRows"
        empty-title="No wallets yet" empty-text="Paytm, Amazon Pay, PhonePe and other wallets. Upload their statements like a bank's." @add="adding = 'WALLET'"
      />
    </v-col>
    <v-col cols="12" md="6">
      <ListCard
        name="upi" title="UPI IDs" :icon="mdiCellphoneText" color="success" :state="upiIds" :rows="upiRows" :add-disabled="!hasSource"
        empty-title="No UPI IDs yet"
        :empty-text="hasSource ? 'Add each UPI ID and the account, wallet or card it pays from.' : 'Add a bank account, wallet or card first.'"
        @add="adding = 'upi'"
      >
        <template #actions="{ row }">
          <v-btn :icon="mdiDeleteOutline" size="small" variant="text" :aria-label="`Remove ${row.title}`" data-test="remove-upi" @click="removing.ask(Number(row.key))" />
        </template>
      </ListCard>
    </v-col>
  </v-row>

  <AccountDialog v-model="addingBank" kind="BANK" @created="accounts.run()" />
  <AccountDialog v-model="addingWallet" kind="WALLET" @created="accounts.run()" />
  <CardDialog v-model="addingCard" @created="cards.run()" />
  <UpiDialog v-model="addingUpi" :accounts="accounts.data.value ?? []" :cards="cards.data.value ?? []" @created="upiIds.run()" />
  <ConfirmDialog
    v-model="removing.open.value"
    title="Remove UPI ID?"
    :message="`${removingName} will no longer show on Home. Your transactions stay as they are.`"
    confirm-label="Remove"
    :busy="removing.busy.value"
    :error="removing.error.value"
    @confirm="removeUpi"
  />
</template>
