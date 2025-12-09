#!/bin/bash
set -euo pipefail

JAR_PATH="/serverscope_mnt/backend/server/serverscope-server.jar"
CONFIG_FILE="/serverscope_mnt/config/application-server.yml"
LOG_DIR="/serverscope_mnt/logs/web"

mkdir -p "${LOG_DIR}"

# Load configuration and EXPORT all variables so Java can see them.
if [ -f /serverscope_mnt/config/app.env ]; then
  set -a
  # shellcheck disable=SC1091
  . /serverscope_mnt/config/app.env
  set +a
fi

JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx512m}"

exec java ${JAVA_OPTS} \
  -Dspring.config.additional-location="file:${CONFIG_FILE}" \
  -jar "${JAR_PATH}"
