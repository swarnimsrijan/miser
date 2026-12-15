# Miser web (Vue)

The web UI: Vue 3, TypeScript, Vite, Vuetify (Material Design), Pinia, Vue Router. The Flutter
app in `../app` remains the Android/iOS client. Both use the same backend API and Keycloak login.

## Run

Node 22.12+ (`.nvmrc` → 24). The backend and Keycloak must be running (see the root README).

```sh
npm install
npm run dev            # http://localhost:5000 (port fixed by the Keycloak redirect URIs)
```

On macOS, turn off AirPlay Receiver if it holds port 5000.

Config (Vite env, all optional; defaults target the local stack):

| Variable | Default |
|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8080` |
| `VITE_OIDC_ISSUER` | `http://localhost:8180/realms/miser` |
| `VITE_OIDC_CLIENT_ID` | `miser-app` |

## Check

```sh
npm run typecheck && npm run lint && npm test && npm run build
```

## Structure

| Path | What |
|---|---|
| `src/auth/` | Keycloak sign-in (oidc-client-ts, code + PKCE). Tokens in sessionStorage, refreshed silently. |
| `src/api/` | `schema.d.ts` (generated), `client.ts` (openapi-fetch with a bearer token, one refresh-and-retry on 401), `errors.ts` |
| `src/router/` | Routes, the auth guard (`redirect.ts`, pure and tested), navigation destinations |
| `src/layouts/AppShell.vue` | Navigation rail on wide screens, bottom bar plus More on phones |
| `src/components/` | `AsyncView`, `PageHeader`, `EmptyState`, `ConfirmDialog` |
| `src/composables/useAsync.ts` | Load data with loading and error state |
| `src/utils/format.ts` | INR with Indian grouping (₹1,23,456), compact K/L/Cr, local dates |
| `src/views/<feature>/` | One folder per screen; routes are already wired |

Call the API like this:

```ts
import { useApi, unwrap } from '@/api/client'
const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
```

After a backend API change, re-export `../api/openapi.json` (see the handover) and run `npm run gen:api`.
