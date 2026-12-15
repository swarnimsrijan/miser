# Builds the Vue web app (web/) and serves it, plus TLS and reverse proxying, with Caddy.
# Build context: ../web (see compose.prod.yaml). Mobile apps are built from app/ separately.
FROM node:24-alpine AS build
ARG APP_DOMAIN
ARG AUTH_DOMAIN
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
ENV VITE_API_BASE_URL=https://${APP_DOMAIN} \
    VITE_OIDC_ISSUER=https://${AUTH_DOMAIN}/realms/miser \
    VITE_OIDC_CLIENT_ID=miser-app
RUN npm run build

FROM caddy:2
COPY --from=build /src/dist /srv
