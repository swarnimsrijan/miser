<script setup lang="ts">
import { ref } from 'vue'
import { mdiBankOutline, mdiCreditCardOutline, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { formatINR } from '@/shared/utils/format'
import AsyncView from '@/shared/components/AsyncView.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import AccountDialog from './components/AccountDialog.vue'
import CardDialog from './components/CardDialog.vue'
import { accountLabel, cardLabel, type CreditCard } from './labels'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
const cards = useAsync(() => unwrap(api.GET('/api/credit-cards')))
const addingAccount = ref(false)
const addingCard = ref(false)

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
</script>

<template>
  <PageHeader title="Accounts & cards" subtitle="Statements are uploaded to one of these." />

  <v-row>
    <v-col cols="12" md="6">
      <v-card>
        <v-card-item title="Bank accounts">
          <template #append>
            <v-btn variant="tonal" color="primary" :prepend-icon="mdiPlus" data-test="add-account" @click="addingAccount = true">Add</v-btn>
          </template>
        </v-card-item>
        <v-card-text>
          <AsyncView :data="accounts.data.value" :error="accounts.error.value" :loading="accounts.loading.value" compact @retry="accounts.run()">
            <template #default="{ data }">
              <EmptyState v-if="data.length === 0" :icon="mdiBankOutline" title="No bank accounts yet" text="Add a bank account to upload its statements." />
              <v-list v-else lines="two" class="pa-0" data-test="account-list">
                <v-list-item v-for="a in data" :key="a.id" :title="accountLabel(a)" :subtitle="[a.bankName, a.accountType, a.currency].filter(Boolean).join(' · ')" class="px-0">
                  <template #prepend><v-avatar color="primary" variant="tonal"><v-icon :icon="mdiBankOutline" /></v-avatar></template>
                  <template v-if="a.status" #append><v-chip size="small">{{ a.status }}</v-chip></template>
                </v-list-item>
              </v-list>
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="6">
      <v-card>
        <v-card-item title="Credit cards">
          <template #append>
            <v-btn variant="tonal" color="primary" :prepend-icon="mdiPlus" data-test="add-card" @click="addingCard = true">Add</v-btn>
          </template>
        </v-card-item>
        <v-card-text>
          <AsyncView :data="cards.data.value" :error="cards.error.value" :loading="cards.loading.value" compact @retry="cards.run()">
            <template #default="{ data }">
              <EmptyState v-if="data.length === 0" :icon="mdiCreditCardOutline" title="No credit cards yet" text="Add a credit card to upload its statements." />
              <v-list v-else lines="two" class="pa-0" data-test="card-list">
                <v-list-item v-for="c in data" :key="c.id" :title="cardLabel(c)" :subtitle="cardDetails(c)" class="px-0">
                  <template #prepend><v-avatar color="secondary" variant="tonal"><v-icon :icon="mdiCreditCardOutline" /></v-avatar></template>
                  <template v-if="c.status" #append><v-chip size="small">{{ c.status }}</v-chip></template>
                </v-list-item>
              </v-list>
            </template>
          </AsyncView>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>

  <AccountDialog v-model="addingAccount" @created="accounts.run()" />
  <CardDialog v-model="addingCard" @created="cards.run()" />
</template>
