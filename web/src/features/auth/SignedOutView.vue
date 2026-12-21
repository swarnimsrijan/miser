<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/core/stores/auth'
import { SIGN_IN } from '@/core/auth/redirect'

const auth = useAuthStore()
const router = useRouter()
onMounted(async () => {
  await auth.clearLocal()
  await router.replace(SIGN_IN)
})
</script>

<template>
  <v-main />
</template>
