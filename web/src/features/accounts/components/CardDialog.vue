<script setup lang="ts">
import { ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import BankSelect from './BankSelect.vue'
import type { CreditCard } from '../labels'

/** "Add credit card" dialog: POST /api/credit-cards, then emits `created`. */
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ created: [card: CreditCard] }>()
const api = useApi()

const form = ref<{ validate: () => Promise<{ valid: boolean }> } | null>(null)
const bankId = ref<number | null>(null)
const cardName = ref('')
const masked = ref('')
const limit = ref('')
const billingDay = ref('')
const dueDay = ref('')
const currency = ref('INR')
const saving = ref(false)
const error = ref<string | null>(null)

const required = (v: string) => !!v?.trim() || 'Required'
const optionalNumber = (v: string) => !v?.trim() || Number.isFinite(Number(v.trim())) || 'Not a number'
const optionalDay = (v: string) => {
  if (!v?.trim()) return true
  const d = Number(v.trim())
  return (Number.isInteger(d) && d >= 1 && d <= 31) || '1–31'
}
const toNumber = (v: string) => (v.trim() ? Number(v.trim()) : undefined)

watch(open, (isOpen) => {
  if (!isOpen) return
  bankId.value = null
  cardName.value = masked.value = limit.value = billingDay.value = dueDay.value = ''
  currency.value = 'INR'
  error.value = null
})

async function save() {
  if (!(await form.value?.validate())?.valid || bankId.value == null) return
  saving.value = true
  error.value = null
  try {
    const created = await unwrap(
      api.POST('/api/credit-cards', {
        body: {
          bankId: bankId.value,
          cardName: cardName.value.trim(),
          maskedNumber: masked.value.trim() || undefined,
          creditLimit: toNumber(limit.value),
          billingDate: toNumber(billingDay.value),
          dueDate: toNumber(dueDay.value),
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
    <v-card title="Add credit card">
      <v-form ref="form" @submit.prevent="save">
        <v-card-text>
          <BankSelect v-if="open" v-model="bankId" />
          <v-text-field v-model="cardName" label="Card name" :rules="[required]" data-test="card-name" />
          <v-text-field v-model="masked" label="Last 4 digits (optional)" data-test="card-masked" />
          <v-text-field v-model="limit" label="Credit limit (optional)" prefix="₹" inputmode="decimal" :rules="[optionalNumber]" data-test="card-limit" />
          <div class="d-flex ga-3">
            <v-text-field v-model="billingDay" label="Billing day" inputmode="numeric" :rules="[optionalDay]" data-test="card-billing" />
            <v-text-field v-model="dueDay" label="Due day" inputmode="numeric" :rules="[optionalDay]" data-test="card-due" />
          </div>
          <v-text-field v-model="currency" label="Currency" :rules="[required]" data-test="card-currency" />
          <p v-if="error" class="text-error text-body-medium mb-0" role="alert">{{ error }}</p>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" :disabled="saving" @click="open = false">Cancel</v-btn>
          <v-btn color="primary" variant="flat" type="submit" :loading="saving" data-test="card-save">Add</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
