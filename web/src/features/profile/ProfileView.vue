<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { mdiBrightnessAuto, mdiDeleteForever, mdiDownload, mdiLogout, mdiWeatherNight, mdiWhiteBalanceSunny } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import { config } from '@/core/config'
import { SIGN_IN } from '@/core/auth/redirect'
import { useAuthStore } from '@/core/stores/auth'
import { usePreferencesStore } from '@/core/stores/preferences'
import DeleteAccountDialog from './components/DeleteAccountDialog.vue'
import { deleteAccount, exportData } from './profile'

const api = useApi()
const auth = useAuthStore()
const prefs = usePreferencesStore()
const router = useRouter()

const me = useAsync(() => unwrap(api.GET('/api/me')))
const initial = (name?: string, email?: string) => (name || email || '?').charAt(0).toUpperCase()

const snackbar = ref({ show: false, text: '', color: undefined as string | undefined })
function notify(text: string, color?: string) {
  snackbar.value = { show: true, text, color }
}

// Export
const includeFiles = ref(false)
const exporting = ref(false)
async function onExport() {
  exporting.value = true
  try {
    const name = await exportData(api, includeFiles.value)
    notify(`Saved ${name}`)
  } catch (e) {
    notify(toApiError(e).message, 'error')
  } finally {
    exporting.value = false
  }
}

// Sign out
const signOutOpen = ref(false)
const signingOut = ref(false)
async function onSignOut() {
  signingOut.value = true
  try {
    await auth.signOut()
  } catch {
    notify('Sign-out did not complete. Please try again.', 'error')
    signingOut.value = false
    signOutOpen.value = false
  }
}

// Delete account
const deleteOpen = ref(false)
const deleting = ref(false)
const deleteError = ref<string | null>(null)
function openDelete() {
  deleteError.value = null
  deleteOpen.value = true
}
async function onDelete() {
  deleting.value = true
  deleteError.value = null
  try {
    await deleteAccount(api)
  } catch (e) {
    // Keep the session so the user can retry (e.g. 502 IDENTITY_DELETE_FAILED).
    deleteError.value = toApiError(e).message
    deleting.value = false
    return
  }
  // The Keycloak identity (and its session) is gone: drop the local session only.
  await auth.clearLocal()
  deleting.value = false
  deleteOpen.value = false
  await router.replace(SIGN_IN)
}
</script>

<template>
  <div class="mx-auto" style="max-width: 720px">
    <PageHeader title="Profile" />

    <v-card class="mb-4" data-test="me-card">
      <AsyncView :data="me.data.value" :error="me.error.value" :loading="me.loading.value" compact @retry="me.run">
        <template #default="{ data: m }">
          <v-list-item class="py-4" :title="m.name || 'Miser user'" :subtitle="m.email">
            <template #prepend>
              <v-avatar color="primary" size="48" class="text-title-large">{{ initial(m.name, m.email) }}</v-avatar>
            </template>
          </v-list-item>
        </template>
      </AsyncView>
    </v-card>

    <v-card class="mb-4" title="Appearance">
      <v-card-text>
        <v-btn-toggle v-model="prefs.theme" mandatory divided variant="outlined" color="primary" aria-label="Theme" data-test="theme-toggle">
          <v-btn value="system" :prepend-icon="mdiBrightnessAuto" data-test="theme-system">System</v-btn>
          <v-btn value="light" :prepend-icon="mdiWhiteBalanceSunny" data-test="theme-light">Light</v-btn>
          <v-btn value="dark" :prepend-icon="mdiWeatherNight" data-test="theme-dark">Dark</v-btn>
        </v-btn-toggle>
      </v-card-text>
    </v-card>

    <v-card class="mb-4" title="Your data">
      <v-card-text>
        <p>Download everything Miser stores about you as a ZIP (JSON files plus transactions.csv).</p>
        <v-checkbox v-model="includeFiles" label="Include original statement files" :disabled="exporting" hide-details data-test="export-include-files" />
        <v-btn :prepend-icon="mdiDownload" variant="tonal" color="primary" :loading="exporting" data-test="export-button" @click="onExport">
          Export my data
        </v-btn>
      </v-card-text>
    </v-card>

    <v-card class="mb-4" title="Connection">
      <v-card-text>
        <div class="text-break">API: {{ config.apiBaseUrl }}</div>
        <div class="text-break">Identity provider: {{ config.oidcIssuer }}</div>
      </v-card-text>
    </v-card>

    <div class="d-flex flex-wrap ga-3 mb-6">
      <v-btn :prepend-icon="mdiLogout" variant="tonal" data-test="sign-out-button" @click="signOutOpen = true">Sign out</v-btn>
      <v-spacer />
      <v-btn :prepend-icon="mdiDeleteForever" variant="outlined" color="error" data-test="delete-account-button" @click="openDelete">
        Delete account
      </v-btn>
    </div>

    <ConfirmDialog
      v-model="signOutOpen"
      title="Sign out?"
      message="You will need to sign in again to see your data."
      confirm-label="Sign out"
      :destructive="false"
      :busy="signingOut"
      @confirm="onSignOut"
    />
    <DeleteAccountDialog v-model="deleteOpen" :busy="deleting" :error="deleteError" @confirm="onDelete" />

    <v-snackbar v-model="snackbar.show" :color="snackbar.color" timeout="4000">{{ snackbar.text }}</v-snackbar>
  </div>
</template>
