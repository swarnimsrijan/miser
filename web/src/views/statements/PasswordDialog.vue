<script setup lang="ts">
import { ref, watch } from 'vue'
import { mdiEye, mdiEyeOff } from '@mdi/js'

/**
 * Obscured password prompt for encrypted statements. The value lives only in
 * this component and the upload call; it is cleared on close and never logged.
 */
const props = defineProps<{ open: boolean; incorrect: boolean; filename?: string }>()
const emit = defineEmits<{ submit: [password: string]; cancel: [] }>()
const password = ref('')
const visible = ref(false)

watch(
  () => props.open,
  () => {
    password.value = ''
    visible.value = false
  },
)

function submit() {
  if (!password.value) return
  const value = password.value
  password.value = ''
  emit('submit', value)
}

function cancel() {
  password.value = ''
  emit('cancel')
}
</script>

<template>
  <v-dialog :model-value="open" max-width="420" persistent>
    <v-card :title="incorrect ? 'Incorrect password' : 'Password required'" data-test="password-dialog">
      <v-form @submit.prevent="submit">
        <v-card-text>
          <p v-if="incorrect" class="text-error mb-4" data-test="password-message">
            That password is incorrect: it did not unlock {{ filename ?? 'the statement' }}. Try again.
          </p>
          <p v-else class="mb-4" data-test="password-message">
            {{ filename ?? 'This statement' }} is password protected. Banks often use your date of birth or part of your account number.
          </p>
          <v-text-field
            v-model="password"
            label="Statement password"
            :type="visible ? 'text' : 'password'"
            autocomplete="off"
            autocapitalize="off"
            spellcheck="false"
            autofocus
            :append-inner-icon="visible ? mdiEyeOff : mdiEye"
            data-test="password-field"
            @click:append-inner="visible = !visible"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" data-test="password-cancel" @click="cancel">Cancel</v-btn>
          <v-btn color="primary" variant="flat" type="submit" :disabled="!password" data-test="password-submit">Unlock</v-btn>
        </v-card-actions>
      </v-form>
    </v-card>
  </v-dialog>
</template>
