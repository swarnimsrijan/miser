# Production deployment (single host)

One Linux VM with Docker runs everything: an EC2 or Lightsail instance (t4g.small or larger), or any VPS.
Only Caddy is published to the internet. Postgres, Redis, SeaweedFS and the API are
reachable only on the compose network, and Keycloak's admin port is bound to the host's loopback.

## What becomes public when you go live

With `PUBLIC_BIND=0.0.0.0`, the internet can reach ports 80/443 on the VM:
- `https://APP_DOMAIN`: the web app (static files) and `/api/*`. Every API route requires a
  valid Keycloak access token, and `/actuator/health` is the only open endpoint. API docs are blocked.
- `https://AUTH_DOMAIN`: Keycloak login, registration and password reset for the `miser` realm.
  The admin console and the master realm are blocked at Caddy.

Until you set `PUBLIC_BIND=0.0.0.0`, the stack binds to 127.0.0.1 and nothing is exposed.

## Steps

1. DNS: point `APP_DOMAIN` and `AUTH_DOMAIN` at the VM. Firewall / security group: allow 80 and 443
   from anywhere and 22 from your IP only. Never open 5432, 6379, 8333 or 8180.
2. On the VM: clone the repo, `cd deploy`, `cp .env.prod.example .env.prod`, and fill in random secrets
   (`openssl rand -hex 24`).
3. `docker compose --env-file .env.prod -f compose.prod.yaml up -d --build`
4. `./configure-prod-client.sh`: switches the Keycloak client to your domain and requires HTTPS.
5. Optional GitHub login: create a GitHub OAuth app with callback
   `https://AUTH_DOMAIN/realms/miser/broker/github/endpoint`, then add the identity provider in the
   admin console.
6. Set `PUBLIC_BIND=0.0.0.0` in `.env.prod` and re-run step 3 to go live.

Keycloak admin console: `ssh -L 8180:127.0.0.1:8180 you@vm`, then open http://localhost:8180.

## Using AWS services instead of self-hosted ones

- Files on S3: remove the `seaweedfs` service and set `S3_ENDPOINT=` (empty), `S3_REGION`, `S3_BUCKET`
  (a private bucket with Block Public Access on) and `S3_SSE=true`. Give the instance role
  `s3:GetObject/PutObject/DeleteObject` on that bucket only, and leave the S3 keys empty.
- Database on RDS: point `SPRING_DATASOURCE_*` at RDS in a private subnet. Its security group should
  allow 5432 from the VM's security group only.

## Observability (private)

Prometheus, Alertmanager, Grafana, Loki, Grafana Alloy (log shipping; Promtail's successor) and
node-exporter start with the stack. Nothing is public: the UIs bind to the server's loopback.

```sh
ssh -L 3000:127.0.0.1:3000 -L 9090:127.0.0.1:9090 -L 9093:127.0.0.1:9093 you@vm
```

- Grafana: http://localhost:3000 (user `admin`, password `GRAFANA_ADMIN_PASSWORD`). The **Miser / Miser
  backend** dashboard covers traffic, latency p50/p95/p99, 5xx ratio, uploads and parse failures by
  issuer/layout, reconciliation, deletions and exports, JVM heap, host CPU and memory, and backend
  warning/error logs.
- Logs: Grafana → Explore → Loki, e.g. `{service="backend"} | json | log_level="ERROR"`, or search for
  a user-reported `X-Request-Id`.
- Alerts (`observability/prometheus/rules.yml`): backend down, 5xx above 5%, slow API, statement parsing
  failing, high JVM heap, disk almost full, low memory. Add a receiver in
  `observability/alertmanager/alertmanager.yml` to get notified (email, Telegram, Slack...).
- Retention: metrics 30 days, logs 30 days, traces 7 days.
- Tracing (optional): set `TRACING_ENABLED=true` and start with
  `docker compose --profile tracing --env-file .env.prod -f compose.prod.yaml up -d`. Grafana →
  Explore → Tempo shows request traces; a log line's `trace.id` links to its trace and back.
- Alloy reads the Docker socket to discover containers. It publishes no ports. Treat the socket mount
  as root-equivalent and keep the image pinned.

## Crash reporting (optional, GlitchTip)

1. Set `GLITCHTIP_SECRET_KEY` (`openssl rand -hex 32`) and `GLITCHTIP_DB_PASSWORD` in `.env.prod`. On an
   existing database, create it once:
   `docker compose ... exec postgres psql -U miser -c "CREATE USER glitchtip WITH PASSWORD '<pw>'" -c "CREATE DATABASE glitchtip OWNER glitchtip"`.
2. `docker compose --profile crash-reporting --env-file .env.prod -f compose.prod.yaml up -d`
3. **Right away**, create the admin user: `docker compose ... exec glitchtip ./manage.py createsuperuser`.
   GlitchTip leaves sign-up open until the first user exists (that's how its first admin is created),
   even with `ENABLE_USER_REGISTRATION=false`. The UI only listens on the server's loopback, so no one
   else can reach it, but create the admin before step 5. Then open http://localhost:8000 through
   `ssh -L 8000:127.0.0.1:8000 you@vm`.
4. Create projects "miser-backend" and "miser-app". Put the backend DSN in `SENTRY_DSN`, replacing its
   host with `glitchtip:8080`, and restart the backend.
5. **Mobile apps** need to reach GlitchTip over the internet, which means publishing it. This is opt-in:
   uncomment the `ERRORS_DOMAIN` block in `Caddyfile`, which publishes only the two event-ingest
   endpoints and not the UI. Then build the app with `--dart-define=SENTRY_DSN=https://<key>@ERRORS_DOMAIN/<id>`.

**Web app:** create a GlitchTip project "miser-web" and set `WEB_SENTRY_DSN`, `GLITCHTIP_WEB_PROJECT_ID`
and `GLITCHTIP_WEB_PUBLIC_KEY` (all from its DSN `https://<key>@<host>/<id>`) in `.env.prod`. Rebuild the
web image. The browser sends reports to `/errors-tunnel` on the app domain, which Caddy forwards to
GlitchTip internally, so nothing extra is published.

All SDKs keep identifying data off (`send-default-pii=false`). They also strip auth headers, cookies,
request bodies, query strings and user info before sending. The DSN in the app is a public ingest key
by design.

## Statement encryption keys

Statement files are encrypted with AES-256-GCM before they reach storage. `STATEMENT_ENCRYPTION_KEYS` is
required (`k1:$(openssl rand -base64 32)`). **Back the key up separately from the data**: without it,
stored statements can't be read. To rotate, add a new key (`k1:...,k2:...`) and set
`STATEMENT_ENCRYPTION_ACTIVE_KEY=k2`. Keep `k1` for as long as old files exist.
Set `STATEMENT_RETAIN_ORIGINALS=false` to delete uploads once their transactions are saved.

## Backups

Back up `postgres-data` (e.g. a nightly `pg_dump` to S3) and `seaweedfs-data`, or use S3 versioning.

## Mobile apps

Build with production dart-defines (`app/README.md`) and add your app's redirect URI
(`com.miser.app:/oauthredirect`, already set) in Keycloak if you change the bundle id.
