<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { UPI_APPS, accountLabel, cardLabel, isWallet, type Account, type CreditCard, type UpiId } from '../labels'

/**
 * Add or edit a UPI ID: the VPA, the app, and the bank account, wallet or card
 * it pays from. With `upi` it edits that one (PUT), otherwise it adds one (POST).
 */
const props = defineProps<{ accounts: Account[]; cards: CreditCard[]; upi?: UpiId | null }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [upi: UpiId] }>()
const api = useApi()

const form = ref<{ validate: () => Promise<{ valid: boolean }> } | null>(null)
const handle = ref('')
const app = ref<string | null>(null)
const source = ref<string | null>(null) // "ACCOUNT-3" / "CARD-7"
const saving = ref(false)
const error = ref<string | null>(null)

const sources = computed(() => [
  ...props.accounts.map((a) => ({ title: `${accountLabel(a)}${isWallet(a) ? ' (wallet)' : ''}`, value: `ACCOUNT-${a.id}` })),
  ...props.cards.map((c) => ({ title: `${cardLabel(c)} (card)`, value: `CARD-${c.id}` })),
])
const editing = computed(() => props.upi?.id != null)
const vpa = (v: string) => /^[A-Za-z0-9._-]{2,64}@[A-Za-z0-9.-]{2,32}$/.test(v?.trim() ?? '') || 'Looks like name@bank'

watch(open, (isOpen) => {
  if (!isOpen) return
  const u = props.upi
  handle.value = u?.handle ?? ''
  app.value = u?.app ?? null
  source.value = u?.sourceKey ?? (sources.value.length === 1 ? sources.value[0]!.value : null)
  error.value = null
})

async function save() {
  if (!(await form.value?.validate())?.valid || !source.value) return
  const [type, id] = source.value.split('-')
  saving.value = true
  error.value = null
  try {
    const body = {
      handle: handle.value.trim(),
      ...(app.value?.trim() ? { app: app.value.trim() } : {}),
      ...(type === 'CARD' ? { creditCardId: Number(id) } : { accountId: Number(id) }),
    }
    const saved = editing.value
      ? await unwrap(api.PUT('/api/upi-ids/{id}', { params: { path: { id: props.upi!.id! } }, body }))
      : await unwrap(api.POST('/api/upi-ids', { body }))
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
    <v-card :title="editing ? 'Edit UPI ID' : 'Add UPI ID'" subtitle="Payments made with it come out of the account or card you pick.">
      <v-form ref="form" @submit.prevent="save">
        <v-card-text>
          <v-text-field v-model="handle" label="UPI ID" placeholder="name@okhdfcbank" :rules="[vpa]" autocomplete="off" data-test="upi-handle" />
          <v-combobox v-model="app" label="App (optional)" :items="[...UPI_APPS]" data-test="upi-app" />
          <v-select
            v-model="source"
            label="Pays from"
            :items="sources"
            :rules="[(v: unknown) => !!v || 'Choose an account, wallet or card']"
            no-data-text="Add a bank account, wallet or card first"
            data-test="upi-source"
          />
          <p v-if="error" class="text-error text-body-medium mb-0" role="alert">{{ error }}</p>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" :disabled="saving" @click="open = false">Cancel</v-btn>
          <v-btn type="submit" color="primary" variant="flat" :loading="saving" data-test="upi-save">Save</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
