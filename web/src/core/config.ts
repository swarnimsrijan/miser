/**
 * Build-time configuration (Vite env). Defaults target the local dev stack.
 *   VITE_API_BASE_URL=https://miser.example.com VITE_OIDC_ISSUER=https://auth.example.com/realms/miser npm run build
 */
export interface AppConfig {
  apiBaseUrl: string
  oidcIssuer: string
  oidcClientId: string
}

export const config: AppConfig = {
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080',
  oidcIssuer: import.meta.env.VITE_OIDC_ISSUER ?? 'http://localhost:8180/realms/miser',
  oidcClientId: import.meta.env.VITE_OIDC_CLIENT_ID ?? 'miser-app',
}
