<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/core/stores/auth'
import { SIGN_IN, safeTarget } from '@/core/auth/redirect'

const auth = useAuthStore()
const router = useRouter()

onMounted(async () => {
  const returnTo = await auth.completeSignIn()
  await router.replace(auth.status === 'signedIn' ? (safeTarget(returnTo) ?? '/') : SIGN_IN)
})
</script>

<template>
  <v-main>
    <div class="d-flex justify-center align-center" style="min-height: 60vh">
      <v-progress-circular indeterminate color="primary" aria-label="Signing in" />
    </div>
  </v-main>
</template>
