<script setup lang="ts">
import { ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import BankSelect from './BankSelect.vue'
import { ACCOUNT_TYPES, type Account } from '../labels'

/** "Add bank account" / "Add wallet" dialog: POST /api/accounts, then emits `created`. */
const props = withDefaults(defineProps<{ kind?: 'BANK' | 'WALLET' }>(), { kind: 'BANK' })
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ created: [account: Account] }>()
const api = useApi()

const form = ref<{ validate: () => Promise<{ valid: boolean }> } | null>(null)
const bankId = ref<number | null>(null)
const nickname = ref('')
const masked = ref('')
const accountType = ref<(typeof ACCOUNT_TYPES)[number]>('SAVINGS')
const currency = ref('INR')
const saving = ref(false)
const error = ref<string | null>(null)
const required = (v: string) => !!v?.trim() || 'Required'

watch(open, (isOpen) => {
  if (!isOpen) return
  bankId.value = null
  nickname.value = ''
  masked.value = ''
  accountType.value = 'SAVINGS'
  currency.value = 'INR'
  error.value = null
})

async function save() {
  if (!(await form.value?.validate())?.valid || bankId.value == null) return
  saving.value = true
  error.value = null
  try {
    const created = await unwrap(
      api.POST('/api/accounts', {
        body: {
          bankId: bankId.value,
          nickname: nickname.value.trim() || undefined,
          accountNumberMasked: masked.value.trim() || undefined,
          accountType: props.kind === 'WALLET' ? 'WALLET' : accountType.value,
          currency: currency.value.trim().toUpperCase(),
        },
      }),
    )
    open.value = false
    emit('created', created)
  } catch (e) {
    error.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <v-dialog v-model="open" max-width="440">
    <v-card :title="kind === 'WALLET' ? 'Add wallet' : 'Add bank account'">
      <v-form ref="form" @submit.prevent="save">
        <v-card-text>
          <BankSelect v-if="open" v-model="bankId" :kind="kind" />
          <v-text-field v-model="nickname" label="Nickname (optional)" data-test="account-nickname" />
          <v-text-field v-model="masked" :label="kind === 'WALLET' ? 'Last 4 digits of the phone (optional)' : 'Last 4 digits (optional)'" placeholder="XXXX1234" data-test="account-masked" />
          <v-select v-if="kind === 'BANK'" v-model="accountType" label="Type" :items="[...ACCOUNT_TYPES]" data-test="account-type" />
          <v-text-field v-model="currency" label="Currency" :rules="[required]" data-test="account-currency" />
          <p v-if="error" class="text-error text-body-medium mb-0" role="alert">{{ error }}</p>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" :disabled="saving" @click="open = false">Cancel</v-btn>
          <v-btn color="primary" variant="flat" type="submit" :loading="saving" data-test="account-save">Add</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
