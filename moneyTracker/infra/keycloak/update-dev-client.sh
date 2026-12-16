#!/bin/sh
# Syncs the miser-app client's local-dev URLs into an existing Keycloak (the
# realm file is only imported into a fresh volume). Run from moneyTracker/
# while the compose stack is up.
set -eu
. ./.env
docker-compose exec -T -e KC_PW="$KEYCLOAK_ADMIN_PASSWORD" keycloak sh -c '
B=/opt/keycloak/bin/kcadm.sh
$B config credentials --server http://localhost:8080 --realm master --user admin --password "$KC_PW" >/dev/null
ID=$($B get clients -r miser -q clientId=miser-app --fields id --format csv --noquotes)
$B update clients/$ID -r miser \
  -s "redirectUris=[\"http://localhost:5173/*\",\"http://localhost:5000/*\",\"com.miser.app:/oauthredirect\"]" \
  -s "webOrigins=[\"http://localhost:5173\",\"http://localhost:5000\"]" \
  -s "attributes.\"post.logout.redirect.uris\"=http://localhost:5173/*##http://localhost:5000/*##com.miser.app:/logout"'
echo "miser-app client updated for http://localhost:5173 and :5000"
