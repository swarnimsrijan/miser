<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { accountKey, useSourceColors } from '@/shared/composables/useSourceColors'
import BankSelect from './BankSelect.vue'
import ColorPicker from './ColorPicker.vue'
import { ACCOUNT_TYPES, type Account } from '../labels'

/**
 * Add or edit a bank account or wallet. With `account` it edits that one (PUT),
 * otherwise it adds a new one (POST); either way it emits `saved`.
 */
const props = withDefaults(defineProps<{ kind?: 'BANK' | 'WALLET'; account?: Account | null }>(), { kind: 'BANK', account: null })
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [account: Account] }>()
const api = useApi()
const colors = useSourceColors()

const form = ref<{ validate: () => Promise<{ valid: boolean }> } | null>(null)
const bankId = ref<number | null>(null)
const nickname = ref('')
const masked = ref('')
const accountType = ref<(typeof ACCOUNT_TYPES)[number]>('SAVINGS')
const currency = ref('INR')
const closed = ref(false)
const color = ref<string | null>(null)
const saving = ref(false)
const error = ref<string | null>(null)
const required = (v: string) => !!v?.trim() || 'Required'

const editing = computed(() => props.account?.id != null)
const key = computed(() => accountKey(props.account?.id ?? 'new'))
const isWalletKind = computed(() => props.kind === 'WALLET')

watch(open, (isOpen) => {
  if (!isOpen) return
  const a = props.account
  bankId.value = a?.bankId ?? null
  nickname.value = a?.nickname ?? ''
  masked.value = a?.accountNumberMasked ?? ''
  accountType.value = a?.accountType && a.accountType !== 'WALLET' ? a.accountType : 'SAVINGS'
  currency.value = a?.currency ?? 'INR'
  closed.value = a?.status === 'CLOSED'
  color.value = a?.id != null && colors.isCustom(accountKey(a.id)) ? colors.color(accountKey(a.id)) : null
  error.value = null
})

async function save() {
  if (!(await form.value?.validate())?.valid || bankId.value == null) return
  saving.value = true
  error.value = null
  try {
    const body = {
      bankId: bankId.value,
      nickname: nickname.value.trim() || undefined,
      accountNumberMasked: masked.value.trim() || undefined,
      accountType: isWalletKind.value ? ('WALLET' as const) : accountType.value,
      currency: currency.value.trim().toUpperCase(),
    }
    const saved = editing.value
      ? await unwrap(api.PUT('/api/accounts/{id}', { params: { path: { id: props.account!.id! } }, body: { ...body, status: closed.value ? 'CLOSED' : 'ACTIVE' } }))
      : await unwrap(api.POST('/api/accounts', { body }))
    if (saved.id != null) colors.setColor(accountKey(saved.id), color.value)
    open.value = false
    emit('saved', saved)
  } catch (e) {
    error.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}

const title = computed(() => {
  if (isWalletKind.value) return editing.value ? 'Edit wallet' : 'Add wallet'
  return editing.value ? 'Edit bank account' : 'Add bank account'
})
</script>

<template>
  <v-dialog v-model="open" max-width="440">
    <v-card :title="title">
      <v-form ref="form" @submit.prevent="save">
        <v-card-text>
          <BankSelect v-if="open" v-model="bankId" :kind="kind" />
          <v-text-field v-model="nickname" label="Nickname (optional)" data-test="account-nickname" />
          <v-text-field v-model="masked" :label="isWalletKind ? 'Last 4 digits of the phone (optional)' : 'Last 4 digits (optional)'" placeholder="XXXX1234" data-test="account-masked" />
          <v-select v-if="!isWalletKind" v-model="accountType" label="Type" :items="[...ACCOUNT_TYPES]" data-test="account-type" />
          <v-text-field v-model="currency" label="Currency" :rules="[required]" data-test="account-currency" />
          <ColorPicker v-model="color" :source-key="key" />
          <v-switch
            v-if="editing"
            v-model="closed"
            color="primary"
            density="compact"
            hide-details
            label="Closed — keep its statements, stop offering it"
            data-test="account-closed"
          />
          <p v-if="error" class="text-error text-body-medium mb-0" role="alert">{{ error }}</p>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" :disabled="saving" @click="open = false">Cancel</v-btn>
          <v-btn color="primary" variant="flat" type="submit" :loading="saving" data-test="account-save">{{ editing ? 'Save' : 'Add' }}</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
