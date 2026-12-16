/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL?: string
  readonly VITE_OIDC_ISSUER?: string
  readonly VITE_OIDC_CLIENT_ID?: string
  /** Error reporting (GlitchTip/Sentry DSN); empty = off */
  readonly VITE_SENTRY_DSN?: string
  /** Same-origin path that forwards reports to GlitchTip, e.g. /errors-tunnel */
  readonly VITE_SENTRY_TUNNEL?: string
  readonly VITE_SENTRY_ENVIRONMENT?: string
  /** Set from package.json at build time */
  readonly VITE_APP_VERSION?: string
}
interface ImportMeta {
  readonly env: ImportMetaEnv
}
