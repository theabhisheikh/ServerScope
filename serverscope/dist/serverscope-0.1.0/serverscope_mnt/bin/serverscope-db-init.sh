#!/bin/bash
set -euo pipefail

SCHEMA_FILE="/serverscope_mnt/db/schema.sql"

# Optionally load DB env vars (host etc.)
if [ -f /serverscope_mnt/config/app.env ]; then
  # shellcheck disable=SC1091
  . /serverscope_mnt/config/app.env
fi

DB_HOST="${SERVERSCOPE_DB_HOST:-127.0.0.1}"
DB_NAME="${SERVERSCOPE_DB_NAME:-serverscope}"
DB_USER="${SERVERSCOPE_DB_USER:-postgres}"

if [ ! -f "${SCHEMA_FILE}" ]; then
  echo "Schema file not found at ${SCHEMA_FILE}" >&2
  exit 1
fi

echo "Initializing ServerScope database schema on ${DB_HOST}/${DB_NAME} as ${DB_USER}..."
psql -U "${DB_USER}" -h "${DB_HOST}" -d "${DB_NAME}" -f "${SCHEMA_FILE}"

echo "Database initialization complete."
