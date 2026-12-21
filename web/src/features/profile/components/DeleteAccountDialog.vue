<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { mdiAlertOutline } from '@mdi/js'
import { DELETE_CONFIRMATION_WORD } from '../profile'

/** Typed confirmation: the Delete button only enables when the field is exactly "DELETE". */
const props = defineProps<{ busy?: boolean; error?: string | null }>()
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ confirm: [] }>()

const typed = ref('')
const matches = computed(() => typed.value === DELETE_CONFIRMATION_WORD)
watch(open, (v) => {
  if (v) typed.value = ''
})

function confirm() {
  if (matches.value && !props.busy) emit('confirm')
}
</script>

<template>
  <v-dialog v-model="open" max-width="480" :persistent="busy">
    <v-card :prepend-icon="mdiAlertOutline" title="Delete your account?">
      <v-card-text>
        <p class="mb-4">
          This permanently deletes your login, accounts, cards, uploaded statements, transactions, budgets and goals.
          It cannot be undone.
        </p>
        <v-text-field
          v-model="typed"
          :label="`Type ${DELETE_CONFIRMATION_WORD} to confirm`"
          autocomplete="off"
          autocapitalize="characters"
          spellcheck="false"
          :disabled="busy"
          data-test="delete-confirm-field"
          @keyup.enter="confirm"
        />
        <v-alert v-if="error" type="error" variant="tonal" density="compact" data-test="delete-error">{{ error }}</v-alert>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="busy" @click="open = false">Cancel</v-btn>
        <v-btn color="error" variant="flat" :disabled="!matches" :loading="busy" data-test="delete-confirm-button" @click="confirm">
          Delete account
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
