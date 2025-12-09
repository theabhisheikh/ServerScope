#!/usr/bin/env bash
set -euo pipefail

VERSION=0.1.0
ROOT="$HOME/serverscope"
DIST_DIR="$ROOT/dist"
TAR_DIR="$DIST_DIR/serverscope-${VERSION}"
INSTALL_ROOT="$TAR_DIR/serverscope_mnt"
SYSTEMD_DIR="$TAR_DIR/systemd"

echo "[build-rpm] Preparing tree at ${TAR_DIR}"
rm -rf "$TAR_DIR"
mkdir -p "$INSTALL_ROOT" "$SYSTEMD_DIR"

# --------------------------------------------------------------------
# Create runtime-like layout under INSTALL_ROOT (NOT /serverscope_mnt)
# --------------------------------------------------------------------
mkdir -p "$INSTALL_ROOT"/{bin,backend/server,backend/agent,web/css,web/js/core,web/js/sections,db/migrations,config,logs/web,logs/agent,logs/core,reports}

# Config templates
cp "$ROOT/config/app.env"                 "$INSTALL_ROOT/config/app.env"
cp "$ROOT/config/application-server.yml"  "$INSTALL_ROOT/config/application-server.yml"
cp "$ROOT/config/application-agent.yml"   "$INSTALL_ROOT/config/application-agent.yml"

# Wrapper scripts
cp "$ROOT/scripts/serverscope-server.sh"  "$INSTALL_ROOT/bin/serverscope-server.sh"
cp "$ROOT/scripts/serverscope-agent.sh"   "$INSTALL_ROOT/bin/serverscope-agent.sh"
cp "$ROOT/scripts/serverscope-db-init.sh" "$INSTALL_ROOT/bin/serverscope-db-init.sh"
cp "$ROOT/scripts/serverscope-health.sh"  "$INSTALL_ROOT/bin/serverscope-health.sh"
chmod 755 "$INSTALL_ROOT"/bin/serverscope-*.sh

# DB schema/migrations
cp "$ROOT/db/schema.sql" "$INSTALL_ROOT/db/schema.sql"
cp "$ROOT/db/migrations/"*.sql "$INSTALL_ROOT/db/migrations/" 2>/dev/null || true

# Web frontend
cp -r "$ROOT/web/"* "$INSTALL_ROOT/web/"

# JARs (adjust artifact names if you change pom.xml)
cp "$ROOT/backend/server/target/serverscope-server-0.1.0-SNAPSHOT.jar" "$INSTALL_ROOT/backend/server/serverscope-server.jar"
cp "$ROOT/backend/agent/target/serverscope-agent-0.1.0-SNAPSHOT.jar"   "$INSTALL_ROOT/backend/agent/serverscope-agent.jar"

# Systemd units (from source tree)
cp "$ROOT/systemd/serverscope-server.service" "$SYSTEMD_DIR/serverscope-server.service"
cp "$ROOT/systemd/serverscope-agent.service"  "$SYSTEMD_DIR/serverscope-agent.service"

# --------------------------------------------------------------------
# Create tarball expected by serverscope.spec
# --------------------------------------------------------------------
mkdir -p "$DIST_DIR"
echo "[build-rpm] Creating tarball ${DIST_DIR}/serverscope-${VERSION}.tar.gz"
tar -C "$DIST_DIR" -czf "$DIST_DIR/serverscope-${VERSION}.tar.gz" "serverscope-${VERSION}"

# rpmbuild tree
mkdir -p "$HOME/rpmbuild"/{BUILD,RPMS,SOURCES,SPECS,SRPMS}
if [ ! -f "$HOME/.rpmmacros" ]; then
  echo "%_topdir %(echo \$HOME)/rpmbuild" > "$HOME/.rpmmacros"
fi

cp "$DIST_DIR/serverscope-${VERSION}.tar.gz" "$HOME/rpmbuild/SOURCES/"
cp "$ROOT/packaging/serverscope.spec"        "$HOME/rpmbuild/SPECS/"

echo "[build-rpm] Running rpmbuild"
rpmbuild -ba "$HOME/rpmbuild/SPECS/serverscope.spec"

echo "[build-rpm] Done. RPMs are under \$HOME/rpmbuild/RPMS/"
