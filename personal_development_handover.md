# Personal development handover

How work on **miser** is done: identity, git and PR conventions, running, testing, adding code,
and what's left. Written for a new Claude Code session (or a new contributor). Read it before
changing anything.

> This repo is **public**. Never commit secrets, real statements, AWS account ids or internal
> employer details. Secrets live in gitignored `.env` files.

---

## 1. Ground rules

1. **Personal project, personal identity only.** Use the personal GitHub account and the
   personal email for every commit and PR. Never use employer systems (internal code review
   tools, internal repos, corporate identities) for this repo.
2. **One PR per feature or fix**, titled:
   - `feat(<feature-name>): <one line description>` for something new
   - `fix(<feature-name>): <one line description>` for a fix

   Commit subjects use the same format.
3. **Base PRs on `main`.** See §3 for the stacking gotcha that has already bitten us once.
4. **Verify before claiming.** Run the tests, build, and where possible a live check against the
   local stack. PR descriptions list what was tested and what was **not** verified.
5. **Private by default.** Bind to `127.0.0.1`, publish no new ports, keep auth on. Anything that
   makes something reachable from the internet is the owner's explicit decision; ask first.
6. **Ask before** creating or changing cloud resources, deleting data, or force-pushing.

---

## 2. Identity and GitHub setup

| What | Value |
|---|---|
| GitHub account | `swarnimsrijan` |
| Repo | `github.com/swarnimsrijan/miser` (public) |
| Jenkins shared library | `github.com/swarnimsrijan/devops-jenkins-shared-library` |
| SSH host alias | `github-personal` → `~/.ssh/id_ed25519_personal` (`IdentitiesOnly yes`) |
| Remote URL format | `git@github-personal:swarnimsrijan/<repo>.git` |
| Commit identity | `swarnimsrijan <1142srijan2002@gmail.com>` |

**The global git email on this machine is the employer one.** Set the identity per repo every time
you clone a personal repo:

```sh
git clone git@github-personal:swarnimsrijan/<repo>.git
cd <repo>
git config user.name swarnimsrijan
git config user.email 1142srijan2002@gmail.com
git config user.email        # check before the first commit
```

Plain `git@github.com:` is **not** the personal key; always use the `github-personal` alias.

Check access:

```sh
ssh -T git@github-personal               # "Hi swarnimsrijan!"
gh auth status                           # active account: swarnimsrijan
gh auth switch -u swarnimsrijan          # if another account is active
```

`gh` can hold several accounts, but only one is active at a time. PRs are created by whichever is active.

---

## 3. Branch, commit, PR, merge

```sh
git checkout main && git pull --ff-only
git checkout -b feat/<feature-name>          # or fix/<feature-name>
# ... change, test (§6) ...
git add -A && git status --short             # review: no .env, tfvars, build output
git commit -m "feat(<feature-name>): <one line>" -m "- bullet details"
git push -u origin feat/<feature-name>
gh pr create -R swarnimsrijan/miser --base main --head feat/<feature-name> \
  --title "feat(<feature-name>): <one line>" --body-file /tmp/pr.md
```

PR body template:

```markdown
<why: one or two sentences>

## What
- ...

## Testing
- `./gradlew test`: N passed (new: ...)
- `flutter analyze` clean, `flutter test`: N passed, `flutter build web` OK
- Live: ... (what was actually exercised against the local stack)

## Not verified
- ...
```

### Stacking gotcha (happened with #8–#16)

GitHub does **not** re-target a child PR to `main` when its parent merges; it only does that when
the parent branch is deleted. The owner merges PRs into whatever base they show, so stacked PRs
ended up on feature branches, and the catch-up PR #18 was needed.

- Prefer independent PRs based on `main`.
- If a stack is unavoidable (for example, several PRs regenerate the Dart API client), re-target
  the next PR right after its parent merges, and tell the owner the merge order:
  `gh pr edit <N> --base main`
- After merges, check that the work is really on `main`. Squash merges change commit ids, so
  check files rather than ancestry:
  `git fetch && git cat-file -e origin/main:<path-of-a-new-file> && echo ok`

---

## 4. Repository map

| Path | What |
|---|---|
| `moneyTracker/` | Backend: Spring Boot 4.1, Java 21. **New code in Kotlin** (`src/main/kotlin`); older code in Java (`src/main/java`). Gradle Kotlin DSL. |
| `moneyTracker/src/main/resources/db/migration` | Flyway migrations, **latest is `V6__optional_statement_file.sql`** |
| `moneyTracker/compose.yaml` | Local stack: Postgres, Redis, Keycloak (realm baked into an image), SeaweedFS (S3). All bound to 127.0.0.1. |
| `moneyTracker/infra/keycloak` | Keycloak image and realm (`miser-realm.json`), plus a GitHub-login script |
| `app/` | Flutter client (web, Android, iOS). Riverpod, go_router, dio, the `oidc` package. |
| `app/packages/miser_api` | **Generated** Dart client. Don't hand-edit; regenerate (§6.3). |
| `api/openapi.json` | API contract exported from the running backend |
| `deploy/` | Production single-host compose (Caddy, backend, Keycloak, Postgres, SeaweedFS, observability) and its docs |
| `deploy/observability/` | Prometheus rules, Alertmanager, Loki, Alloy, Tempo, Grafana provisioning and dashboard |
| `infra/aws/` | OpenTofu, account-agnostic: VPC, private host via SSM, S3, ECR, IAM |
| `ci/`, `*/Jenkinsfile` | Jenkins pipelines that use the shared library |

Backend feature packages (Kotlin): `appconfig` (version check), `budget`, `goal`, `insights`
(analytics, recurring, tips), `planner` (forecast and what-if), `reconciliation`, `storage` (local, S3,
encryption), `metrics`, `user` (current user, deletion, export), `config` (security, OpenAPI,
request id, error reporting). Java: `parser` (CSV/XLSX/PDF, multi-issuer), `statement`,
`transaction`, `dashboard`, `report`, `account`, `creditcard`, `category`, `bank`.

---

## 5. Local environment and running

### Machine facts and quirks

- macOS on Apple Silicon (arm64), 48 GB RAM. **Disk is nearly full** (a few GB free), so check
  `df -h /` before big downloads (simulators, LLMs, Docker images).
- Docker is **Colima**:
  - Start it with `colima start --memory 6`. The default 2 GB is too small for Gradle builds.
  - Colima only mounts `/Volumes/workplace`, so **bind mounts from `~/Documents` come up empty**.
    Bake files into images instead (see `moneyTracker/infra/keycloak/Dockerfile`).
  - The VM **can't reach `services.gradle.org`**, so in-container Gradle builds fail locally. To
    check a backend image locally, build the jar on the host and copy it into the runtime stage.
- Compose is `docker-compose` (v5 standalone), not the `docker compose` plugin.
- Spring Boot's compose support **skips startup if any compose service is already running**.
  Start all of them or none.
- macOS **AirPlay Receiver also listens on :5000**. If the web app shows a blank page or a 403,
  turn it off (System Settings → General → AirDrop & Handoff).
- Installed: JDK 25 (the project targets 21 via a toolchain), Flutter 3.50, Node, OpenTofu, AWS CLI
  and the SSM plugin, `gh`, `groovy`, Xcode (not yet selected or set up for iOS). The Android SDK is
  **not** installed.

### First-time setup

```sh
cd moneyTracker
cp .env.example .env     # replace every change-me with a random value (openssl rand -hex 24)
```

`.env` holds `POSTGRES_PASSWORD`, `KEYCLOAK_ADMIN_PASSWORD`, `KEYCLOAK_BACKEND_CLIENT_SECRET`,
`S3_ACCESS_KEY` / `S3_SECRET_KEY` and `STATEMENT_ENCRYPTION_KEYS` (`k1:<base64 32 bytes>`). It's
read by both docker-compose and Spring (`spring.config.import=optional:file:.env[.properties]`).

### Run

```sh
colima start --memory 6
cd moneyTracker && ./gradlew bootRun          # terminal 1; "85% EXECUTING" means it's running
cd app && flutter run -d web-server --web-port 5000 --web-hostname localhost   # terminal 2
```

Open http://localhost:5000, then Sign in → Register (on the Keycloak page). **Add a bank account
or card under Accounts before uploading**, because uploads must target one.

| URL | What |
|---|---|
| http://127.0.0.1:8080 | API (`/readyz`, `/livez` public) |
| http://127.0.0.1:8080/swagger-ui.html | API docs |
| http://127.0.0.1:8081/actuator/prometheus | Metrics (management port, never published) |
| http://localhost:8180 | Keycloak (admin / `KEYCLOAK_ADMIN_PASSWORD`) |
| http://127.0.0.1:8333 | SeaweedFS S3 |

**Realm changes** (`miser-realm.json`) only apply to a fresh Keycloak volume, because the import
skips existing realms. Check for real users before recreating:
`docker-compose rm -sf keycloak && docker volume rm moneytracker_keycloak-data && docker-compose up -d --build keycloak`.

iOS, once there's disk space: `sudo xcode-select -s /Applications/Xcode.app/Contents/Developer`,
`sudo xcodebuild -license accept`, `sudo xcodebuild -runFirstLaunch`, `xcodebuild -downloadPlatform iOS`,
`brew install cocoapods`, then `cd app && flutter run -d ios`.

Stop: Ctrl+C both, then `colima stop`.

---

## 6. Testing

### 6.1 Backend

```sh
cd moneyTracker && ./gradlew test
```

- Uses Testcontainers (Postgres, Redis), so Colima must be running.
- `build.gradle.kts` makes tests self-contained: `STORAGE_TYPE=local`, `S3_CREATE_BUCKET=false`,
  `MANAGEMENT_PORT=0`. Tests never use your `.env` stack.
- Auth in tests: `TestJwtConfiguration.token(subject, email, name)` mints Keycloak-shaped JWTs and
  replaces the `JwtDecoder`. Import `{TestcontainersConfiguration.class, TestJwtConfiguration.class}`.
- Kotlin unit tests go in `src/test/kotlin`; end-to-end tests are Java in `src/test/java` (e.g.
  `PlannerE2ETest`, `AccountDeletionE2ETest`, `OpenApiContractTest`).
- Count results:
  ```sh
  python3 - <<'EOF'
  import re,glob; t=f=0
  for p in glob.glob('build/test-results/test/*.xml'):
      s=open(p).read(); g=re.search(r'tests="(\d+)" skipped="\d+" failures="(\d+)" errors="(\d+)"',s).groups()
      t+=int(g[0]); f+=int(g[1])+int(g[2])
  print("tests",t,"failed",f)
  EOF
  ```
  Delete `build/test-results` first, or old results get counted.
- Jackson is **v3** (`tools.jackson.*`). For example, use `JsonNode.propertyNames()`, not `fieldNames()`.

### 6.2 App

```sh
cd app
flutter analyze          # must be "No issues found!"
flutter test
flutter build web
```

Fakes live in `test/helpers/fakes.dart`: `FakeAuthService`, `FakeAdapter` / `fakeDio` (the adapter
JSON-encodes bodies; write a small adapter for raw bytes).

### 6.3 After changing the API (regenerate the client)

```sh
# with the backend running on the new code:
curl -s http://127.0.0.1:8080/v3/api-docs | python3 -m json.tool > api/openapi.json
cd app && ./tool/generate_api.sh      # openapi-generator dart-dio + build_runner
flutter analyze && flutter test
```

`OpenApiContractTest` guards the spec: multipart upload, bearer scheme, typed responses.
Binary downloads need `@ApiResponse(... schema = Schema(type = "string", format = "binary"))`.
Generated model names can clash with hand-written ones; hide them on import.

### 6.4 Live check against the local stack

1. Create a throwaway Keycloak user with `kcadm.sh`, run inside the container with
   `docker-compose exec -T -e KC_PW=... keycloak sh -c '...'`. Pass passwords through env vars,
   never on the host command line.
2. Get a real token with a small PKCE script (authorize, then log in, then exchange the code).
   Python's cookie jar won't send Keycloak's `Secure` cookies over `http://localhost`, so send the
   `Cookie` header manually.
3. Call the API with `Authorization: Bearer <token>`.
4. **Clean up afterwards** with `DELETE /api/me` (it deletes the data and the Keycloak user). Remove
   temp files.

### 6.5 Infra and config checks

- **Compose**: `docker-compose -f deploy/compose.prod.yaml --env-file <dummy env> [--profile ...] config -q`,
  then confirm every published port is `127.0.0.1`.
- **Tools inside their own images** (pipe the config in with tar, because there are no bind
  mounts): `promtool check config`, `amtool check-config`, `loki -verify-config`, `alloy fmt`,
  `caddy validate`.
- **OpenTofu**: `cd infra/aws && tofu fmt -check && tofu validate && tofu plan`. `plan` is read-only;
  **never `apply` without the owner's go-ahead.**
- **Jenkinsfiles**: lint with Jenkins's `/pipeline-model-converter/validate` on a throwaway local
  Jenkins, and compile-check the library with `groovyc`.

---

## 7. Adding things ("making a package")

**Backend feature (Kotlin)**
1. `moneyTracker/src/main/kotlin/com/miser/moneyTracker/<feature>/`: data classes for requests and
   responses (validated with `@field:` annotations), a `@Service`, and a `@RestController` under
   `/api/<feature>`.
2. For new tables, use `JdbcClient` with SQL (no new JPA entities needed). Get the user from
   `CurrentUserService.getCurrentUserId()` and **scope every query by user id**.
3. Schema changes go in a new migration, `V7__<what>.sql` (never edit applied migrations).
4. Test: a Kotlin unit test, plus a Java end-to-end test that also proves another user can't see
   the data.
5. If you emit metrics, add them to `MiserMetrics` with low-cardinality tags only.
6. Then regenerate the Dart client (§6.3).

Kotlin compiles before Java and sees Lombok members through the `kotlin("plugin.lombok")` compiler
plugin. Spring Boot 4 property names: check the jars' `spring-configuration-metadata.json` rather
than guessing.

**App feature (Flutter)**: add `app/lib/features/<feature>/` with a screen, Riverpod providers, and
pure functions kept separate for unit tests. Add a route in `lib/core/router/app_router.dart` and a
destination in `features/shell/destinations.dart`. Use the generated client via `miserApiProvider`.

**Dependencies**: backend in `build.gradle.kts` (check that the artifact exists on Maven Central);
app with `flutter pub add <pkg>`; container images pinned to explicit tags, with a test pull first.

**Jenkins step**: add `vars/<step>.groovy` in the shared-library repo with **additive** changes only.
Don't shadow pipeline steps with local variable names (e.g. `dir`). Then `groovyc` it.

---

## 8. Security conventions in this codebase

- **Login and identity**:
  - Keycloak OIDC with PKCE. The backend is a resource server that checks the issuer and the
    `miser-api` audience.
  - **Tokens without a `sub` are rejected.** Spring Data turns `findByExternalId(null)` into
    `IS NULL`, so a missing `sub` would match legacy users. Keycloak 26 needs the `basic` scope to
    include `sub`.
- **Secrets and logs**:
  - No literal secrets in config; use `${VAR:?...}` fail-fast in compose.
  - The statement password goes **only** as a multipart form field; a password in the query string
    is rejected.
  - Logs never contain passwords, tokens, statement text or emails (`LoggingE2ETest`). Crash
    reports are scrubbed the same way.
- **Data protection**:
  - Statement files are encrypted with AES-256-GCM (`STATEMENT_ENCRYPTION_KEYS`, rotation by key id).
  - Users can delete their account (`DELETE /api/me`) and export their data (`/api/me/export`).
    These are store requirements; don't regress them.
- **Exposure**:
  - The production stack publishes only Caddy, and only when `PUBLIC_BIND=0.0.0.0`.
  - Admin and observability UIs are loopback-only, reached over an SSH or SSM tunnel.

---

## 9. Cloud and deploy

- **Development AWS account**: an employer-owned account the owner chose to use for **development
  only**. Its id is **not** in the repo; it's pinned locally in `infra/aws/terraform.tfvars`
  (gitignored) via `allowed_account_ids`.
  - Use **synthetic data only** there, and **nothing public** (`public_ingress_cidrs = []`).
  - Ask before every `tofu apply`, and prefer read-only credentials for checks.
- `infra/aws` works with any account: set the region and profile, `tofu init`, `tofu plan`, then
  (after approval) `tofu apply`. Access the host through `aws ssm start-session` (outputs print the
  commands).
- **Production compose**: `deploy/README.md`. The optional profiles are `tracing` (Tempo) and
  `crash-reporting` (GlitchTip). Create the GlitchTip admin right after first start, because sign-up
  stays open until the first user exists.
- **Jenkins**: see `ci/README.md` for the credentials (`dockerhub-creds`, `miser-deploy-ssh`) and
  the global env vars.

---

## 10. Status and backlog (as of 2026-12-16)

**Merged to `main`**:
- Statements and auth: multi-bank and card PDF/CSV/XLSX parsing; Keycloak auth; data and account
  deletion; data export; statement encryption.
- Planning features: reconciliation, budgets, goals, recurring payments, forecast and what-if, tips.
- App: Flutter screens; app version check.
- Platform: OpenAPI contract fixes; metrics, JSON logs and request ids; observability stack;
  tracing; GlitchTip; Jenkins pipelines; AWS OpenTofu stack (#19, not applied).

**Next, roughly in order**:
1. `fix(upload)`: guide users who have no account or card (an Add-account button, auto-select when
   there's only one). Currently the Upload button just stays disabled.
2. **AWS dev apply**: waiting on the owner to confirm the region (proposed `ap-south-1`), synthetic
   data only, and the apply itself. Then `feat(deploy-aws)`: build images to ECR and start the stack
   over SSM.
3. **AI chat and suggestions**: the owner wants **free, local models first**.
   - Shortlist (all Apache-2.0, on Ollama): `qwen3.5:9b`, `gemma4:12b`, `ministral-3:8b`; if disk
     allows, `qwen3.6:35b-a3b`, `gemma4:26b`, `gpt-oss:20b`.
   - Plan: an `AssistantProvider` interface (Ollama first; a paid model as a config switch later),
     read-only tools scoped to the user, numbers computed by the backend, an opt-in consent
     toggle, and a ~30-question eval to pick the model.
   - Still undecided: SQLite (on the device, for chat history and offline use; not replacing
     Postgres) and the "personal model".
4. **Store readiness**:
   - Unique app id (proposed `com.swarnimsrijan.miser`, permanent once published), Keycloak SMTP and
     email verification, Sign in with Apple or hide GitHub login on iOS.
   - App icon and splash, privacy policy, store listings, fastlane, signed builds in CI.
5. **Toolchains**: Android SDK (command-line tools), iOS setup in Xcode, and freeing disk space first.
6. Small follow-ups: move the home screen to the generated dashboard client; real-statement parser
   fixtures, using the owner's statements (redacted), kept outside the repo.
