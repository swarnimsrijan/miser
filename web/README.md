# Miser web (Vue)

The web UI: Vue 3, TypeScript, Vite, Vuetify (Material Design), Pinia, Vue Router. The Flutter
app in `../app` remains the Android/iOS client. Both use the same backend API and Keycloak login.

## Run

Node 22.12+ (`.nvmrc` → 24). The backend and Keycloak must be running (see the root README).

```sh
npm install
npm run dev            # http://localhost:5173 (matches the Keycloak redirect URIs)
```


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

```
src/
  main.ts            bootstraps Pinia, Vuetify, the API client, auth and the router
  app/               App.vue, AppShell (rail on wide screens, bottom bar + More on phones), router,
                     navigation, the Feature type, Vuetify setup
  core/              app-wide services, no UI: api/ (generated schema, client, errors),
                     auth/ (Keycloak PKCE, route guard), stores/ (auth, preferences), observability/, config
  shared/            reusable UI and helpers, no feature knowledge:
                     components/ (AsyncView, PageHeader, EmptyState, ConfirmDialog, FormDialog,
                     LabeledValue, MonthStepper), composables/ (useAsync, useAction, useConfirm), utils/format
  features/<name>/   one folder per screen:
                     index.ts       route + nav entry (defineFeature)
                     <Name>View.vue the page: loads data, wires components together
                     components/    the page's pieces (cards, dialogs, forms)
                     <name>.ts      pure logic (formatting, requests, rules), unit tested
                     public.ts      optional: what other features may import
                     __tests__/
  test/              mount (Vuetify + Pinia + router), fakeApi / fakeBackend (fake fetch), setup
```

Rules, enforced by `app/__tests__/boundaries.spec.ts`:
- `shared/` and `core/` never import `features/` or `app/`.
- A feature uses another feature only through its `public.ts`.

**Adding a screen:** create `features/<name>/` with `index.ts` and the view, then add it to the list in
`features/index.ts` (that list is the navigation order). The router and navigation come from it.

**Patterns:**

```ts
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { useAction, useConfirm } from '@/shared/composables/useAction'

const api = useApi()
const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))   // load: pairs with <AsyncView>
const save = useAction()                                            // busy + error for a save
if (await save.run(() => unwrap(api.POST('/api/accounts', { body })))) open.value = false
const remove = useConfirm<Account>()                                // pairs with <ConfirmDialog>
```

Dialogs with a form use `<FormDialog>` (title, error line, Cancel / submit).

After a backend API change, re-export `../api/openapi.json` (see the handover) and run `npm run gen:api`.
