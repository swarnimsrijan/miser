<script setup lang="ts">
import { watchEffect } from 'vue'
import { useTheme } from 'vuetify'
import { useAuthStore } from '@/core/stores/auth'
import { resolveTheme, systemPrefersDark, usePreferencesStore } from '@/core/stores/preferences'

const auth = useAuthStore()
const prefs = usePreferencesStore()
const theme = useTheme()
watchEffect(() => theme.change(resolveTheme(prefs.theme, systemPrefersDark())))
</script>

<template>
  <v-app>
    <div v-if="auth.status === 'initializing'" class="d-flex justify-center align-center" style="min-height: 100vh">
      <v-progress-circular indeterminate color="primary" aria-label="Loading" />
    </div>
    <router-view v-else />
  </v-app>
</template>
