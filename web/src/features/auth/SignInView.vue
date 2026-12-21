<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/core/stores/auth'
import { safeTarget } from '@/core/auth/redirect'

const auth = useAuthStore()
const route = useRoute()
const busy = ref(false)

async function signIn() {
  busy.value = true
  try {
    await auth.signIn(safeTarget(route.query.from) ?? undefined)
  } catch {
    auth.error = 'Could not reach the sign-in server. Is Keycloak running?'
    busy.value = false
  }
}
</script>

<template>
  <v-main>
    <v-container class="fill-height d-flex justify-center">
      <v-card max-width="420" class="pa-6 text-center" width="100%">
        <v-avatar color="primary" size="56" class="mb-4 text-headline-small font-weight-bold">₹</v-avatar>
        <h1 class="text-headline-small mb-1">Miser</h1>
        <p class="text-medium-emphasis mb-6">Track your spending, budgets and savings goals.</p>
        <v-alert v-if="auth.error" type="warning" variant="tonal" class="mb-4 text-left" :text="auth.error" />
        <v-btn color="primary" size="large" block :loading="busy" data-test="sign-in" @click="signIn">Sign in</v-btn>
        <p class="text-body-small text-medium-emphasis mt-4 mb-0">New here? Choose <strong>Register</strong> on the next page.</p>
      </v-card>
    </v-container>
  </v-main>
</template>
