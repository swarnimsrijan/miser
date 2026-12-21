<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { cardKey, useSourceColors } from '@/shared/composables/useSourceColors'
import BankSelect from './BankSelect.vue'
import ColorPicker from './ColorPicker.vue'
import type { CreditCard } from '../labels'

/**
 * Add or edit a credit card. With `card` it edits that one (PUT), otherwise it
 * adds a new one (POST); either way it emits `saved`.
 */
const props = defineProps<{ card?: CreditCard | null }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [card: CreditCard] }>()
const api = useApi()
const colors = useSourceColors()

const form = ref<{ validate: () => Promise<{ valid: boolean }> } | null>(null)
const bankId = ref<number | null>(null)
const cardName = ref('')
const masked = ref('')
const limit = ref('')
const billingDay = ref('')
const dueDay = ref('')
const currency = ref('INR')
const closed = ref(false)
const color = ref<string | null>(null)
const saving = ref(false)
const error = ref<string | null>(null)

const editing = computed(() => props.card?.id != null)
// A card being added has no id yet, so its colour is keyed once it is saved.
const key = computed(() => cardKey(props.card?.id ?? 'new'))

const required = (v: string) => !!v?.trim() || 'Required'
const optionalNumber = (v: string) => !v?.trim() || Number.isFinite(Number(v.trim())) || 'Not a number'
const optionalDay = (v: string) => {
  if (!v?.trim()) return true
  const d = Number(v.trim())
  return (Number.isInteger(d) && d >= 1 && d <= 31) || '1–31'
}
const toNumber = (v: string) => (v.trim() ? Number(v.trim()) : undefined)
const str = (v?: string | number | null) => (v == null ? '' : String(v))

watch(open, (isOpen) => {
  if (!isOpen) return
  const c = props.card
  bankId.value = c?.bankId ?? null
  cardName.value = c?.cardName ?? ''
  masked.value = c?.maskedNumber ?? ''
  limit.value = str(c?.creditLimit)
  billingDay.value = str(c?.billingDate)
  dueDay.value = str(c?.dueDate)
  currency.value = c?.currency ?? 'INR'
  closed.value = c?.status === 'CLOSED'
  color.value = c?.id != null && colors.isCustom(cardKey(c.id)) ? colors.color(cardKey(c.id)) : null
  error.value = null
})

async function save() {
  if (!(await form.value?.validate())?.valid || bankId.value == null) return
  saving.value = true
  error.value = null
  try {
    const body = {
      bankId: bankId.value,
      cardName: cardName.value.trim(),
      maskedNumber: masked.value.trim() || undefined,
      creditLimit: toNumber(limit.value),
      billingDate: toNumber(billingDay.value),
      dueDate: toNumber(dueDay.value),
      currency: currency.value.trim().toUpperCase(),
    }
    const saved = editing.value
      ? await unwrap(api.PUT('/api/credit-cards/{id}', { params: { path: { id: props.card!.id! } }, body: { ...body, status: closed.value ? 'CLOSED' : 'ACTIVE' } }))
      : await unwrap(api.POST('/api/credit-cards', { body }))
    if (saved.id != null) colors.setColor(cardKey(saved.id), color.value)
    open.value = false
    emit('saved', saved)
  } catch (e) {
    error.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <v-dialog v-model="open" max-width="440">
    <v-card :title="editing ? 'Edit credit card' : 'Add credit card'">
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
          <ColorPicker v-model="color" :source-key="key" />
          <v-switch
            v-if="editing"
            v-model="closed"
            color="primary"
            density="compact"
            hide-details
            label="Closed — keep its statements, stop offering it"
            data-test="card-closed"
          />
          <p v-if="error" class="text-error text-body-medium mb-0" role="alert">{{ error }}</p>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" :disabled="saving" @click="open = false">Cancel</v-btn>
          <v-btn color="primary" variant="flat" type="submit" :loading="saving" data-test="card-save">{{ editing ? 'Save' : 'Add' }}</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
