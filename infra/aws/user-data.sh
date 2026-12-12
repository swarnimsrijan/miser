#!/bin/bash
# First boot: Docker + compose plugin + git. The app itself is deployed later
# (see infra/aws/README.md); nothing listens on a public port.
set -euxo pipefail
dnf -y update
dnf -y install docker git
systemctl enable --now docker
usermod -aG docker ssm-user 2>/dev/null || true
mkdir -p /usr/local/lib/docker/cli-plugins
ARCH=$(uname -m)
curl -fsSL "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-${ARCH}" \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
docker compose version
