import { readdirSync } from 'node:fs'
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import vuetify from 'vite-plugin-vuetify'
import pkg from './package.json' with { type: 'json' }

// Pre-bundle every Vuetify component and the lazily loaded libraries at dev
// server start. Otherwise Vite discovers them one screen at a time and does a
// full page reload ("optimized dependencies changed"), which can land in the
// middle of the Keycloak callback and break sign-in.
const vuetifyComponents = readdirSync(fileURLToPath(new URL('./node_modules/vuetify/lib/components', import.meta.url)), {
  withFileTypes: true,
})
  .filter((d) => d.isDirectory() && /^V[A-Z]/.test(d.name))
  .map((d) => `vuetify/components/${d.name}`)

export default defineConfig({
  optimizeDeps: {
    include: [
      'vuetify',
      'vuetify/directives',
      ...vuetifyComponents,
      'chart.js',
      'vue-chartjs',
      'oidc-client-ts',
      'openapi-fetch',
      '@sentry/vue',
    ],
  },
  define: { 'import.meta.env.VITE_APP_VERSION': JSON.stringify(pkg.version) },
  plugins: [vue(), vuetify({ autoImport: true })],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) },
  },
  server: {
    // localhost only. 5173 (not 5000: macOS AirPlay Receiver holds *:5000) matches the
    // Keycloak redirect URIs and the backend's CORS origins for local dev.
    host: 'localhost',
    port: 5173,
    strictPort: true,
  },
  preview: { host: 'localhost', port: 5173, strictPort: true },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: ['src/test/setup.ts'],
    server: { deps: { inline: ['vuetify'] } },
  },
})
