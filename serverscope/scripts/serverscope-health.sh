#!/bin/bash
set -euo pipefail

if [ -f /serverscope_mnt/config/app.env ]; then
  # shellcheck disable=SC1091
  . /serverscope_mnt/config/app.env
fi

PORT="${SERVERSCOPE_SERVER_PORT:-9495}"
HOST="${SERVERSCOPE_SERVER_BIND_ADDRESS:-127.0.0.1}"

curl -fsS "http://${HOST}:${PORT}/api/status" >/dev/null 2>&1
