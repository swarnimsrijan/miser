# Jenkins pipelines

Four pipelines, all built on the shared library
[`devops-jenkins-shared-library`](https://github.com/swarnimsrijan/devops-jenkins-shared-library)
(`gradle_build`, `flutter_ci`, `docker_build`, `docker_push`, `trivy_scan_image`,
`compose_deploy`, `generate_reports`, `clean_ws`).

| Job (Multibranch Pipeline) | Script path | Runs on | Does |
|---|---|---|---|
| `miser-backend` | `moneyTracker/Jenkinsfile` | every branch / PR | Gradle tests (Testcontainers) + bootJar, Trivy fs + image scan, image build; pushes `miser-backend:<sha>` on `main` |
| `miser-web` | `web/Jenkinsfile` | every branch / PR | Vue web via the library's `node_ci`: `npm ci`, type-check, lint, Vitest, production build (`dist/` archived), then `npm audit --omit=dev --audit-level=high` |
| `miser-app` | `app/Jenkinsfile` | every branch / PR | Flutter mobile: `flutter analyze`, `flutter test`; on `main` the Android APK; artifacts archived |
| `miser-images` | `deploy/Jenkinsfile.images` | `main` | Builds, scans, pushes `miser-keycloak` and `miser-web` (Vue web + Caddy) |
| `miser-deploy` | `deploy/Jenkinsfile` | manual | Approval step, then SSH to the server: check out the ref, `compose pull`, `up -d --no-build` |

Tip: in each multibranch job, add the "Changeset" or path filter for its folder
(`moneyTracker/`, `app/`, `deploy/`) so unrelated changes don't trigger it.

## Jenkins setup

1. **Plugins**: Pipeline, Pipeline: Declarative, Git, GitHub Branch Source, Docker Pipeline,
   JUnit, Credentials Binding, SSH Agent, Workspace Cleanup, Timestamper.
2. **Shared library** (Manage Jenkins → System → Global Trusted Pipeline Libraries):
   name `jenkins-shared-library`, default version `main`, retrieval: Git,
   `https://github.com/swarnimsrijan/devops-jenkins-shared-library.git`.
3. **Credentials** (Manage Jenkins → Credentials):
   | ID | Type | Used by |
   |---|---|---|
   | `github-creds` | Username + fine-grained token (Contents: read, Commit statuses / Checks: write) | Multibranch source |
   | `dockerhub-creds` | Username + Docker Hub access token (not your password) | image pushes |
   | `miser-deploy-ssh` | SSH private key for a dedicated deploy user on the server | deploy |
   | `miser-deploy-known-hosts` *(optional)* | Secret file with the server's `known_hosts` line | strict host key checking |
4. **Global environment variables** (Manage Jenkins → System):
   `DOCKER_NAMESPACE` (Docker Hub user/org, default `swarnimsrijan`), `APP_DOMAIN`, `AUTH_DOMAIN`,
   `MISER_DEPLOY_HOST` (e.g. `deploy@203.0.113.10`), and optionally
   `MISER_DEPLOY_KNOWN_HOSTS=miser-deploy-known-hosts`.
5. **Agents**:
   - backend / images / deploy: Linux agent with JDK 21, Docker (the agent user in the `docker`
     group) and [Trivy](https://github.com/aquasecurity/trivy).
   - app: any agent with Docker; the job runs inside `ghcr.io/cirruslabs/flutter:stable` (x86_64).
   - iOS (optional): a macOS agent with Xcode; call `flutter_ci(dir: 'app', builds: ['ios'])`.
     Signed App Store builds need an Apple developer account and signing credentials.

## Server prerequisites for `miser-deploy`

- The repo cloned at `/opt/miser`, `deploy/.env.prod` filled in (see `deploy/README.md`).
- A `deploy` user that can run `docker compose` and whose `authorized_keys` holds the
  public half of `miser-deploy-ssh`. SSH open only to the Jenkins agent's IP.
- Docker logged in to Docker Hub if the images are private.

## Security notes

- Secrets come only from Jenkins credentials (`withCredentials` / `sshagent`); none are echoed.
- `--dart-define` values and Docker build args are baked into artifacts: never pass secrets there.
- Deploys are manual and need explicit approval; the deploy step validates the ref and image
  tags before running anything on the server.
- Expose Jenkins itself only behind authentication (it can run code on its agents).
