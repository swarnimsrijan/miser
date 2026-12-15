import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import { createAppVuetify } from './plugins/vuetify'
import { createAppRouter } from './router'
import { createAuthClient } from './auth/auth'
import { createMiserClient, setApi } from './api/client'
import { useAuthStore } from './stores/auth'
import { resolveTheme, systemPrefersDark, usePreferencesStore } from './stores/preferences'
import { initErrorReporting } from './observability/errorReporting'

const pinia = createPinia()
const app = createApp(App).use(pinia)

const auth = useAuthStore(pinia)
setApi(createMiserClient(auth))
app.use(createAppVuetify(resolveTheme(usePreferencesStore(pinia).theme, systemPrefersDark())))

// Restore any stored session before the first navigation guard runs.
// /auth/callback is public; its view completes the sign-in itself.
void Promise.all([auth.init(createAuthClient()), initErrorReporting(app).catch(() => false)]).then(() => {
  app.use(createAppRouter(pinia))
  app.mount('#app')
})
