#!/usr/bin/env bash
set -euo pipefail

# Local PostgreSQL restore script for Wedding Gift Management System

if [ $# -lt 1 ]; then
  echo "Usage: $0 <path-to-backup.sql>" >&2
  exit 1
fi

BACKUP_FILE="$1"
if [ ! -f "${BACKUP_FILE}" ]; then
  echo "Error: Backup file not found: ${BACKUP_FILE}" >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

if [ -f "${PROJECT_ROOT}/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "${PROJECT_ROOT}/.env"
  set +a
fi

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-wedding_gifts}"
DB_USERNAME="${DB_USERNAME:-wedding_admin}"
DB_PASSWORD="${DB_PASSWORD:-wedding_secret}"
CONTAINER_NAME="${CONTAINER_NAME:-wedding-gift-postgres}"

echo "Restoring '${BACKUP_FILE}' into database '${DB_NAME}'..."

if command -v docker >/dev/null 2>&1 && docker ps --format '{{.Names}}' | grep -qx "${CONTAINER_NAME}"; then
  docker exec -i "${CONTAINER_NAME}" psql -v ON_ERROR_STOP=1 -U "${DB_USERNAME}" -d "${DB_NAME}" < "${BACKUP_FILE}"
elif command -v psql >/dev/null 2>&1; then
  PGPASSWORD="${DB_PASSWORD}" psql -v ON_ERROR_STOP=1 -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" < "${BACKUP_FILE}"
else
  echo "Error: Neither running Docker container '${CONTAINER_NAME}' nor local 'psql' was found." >&2
  exit 1
fi

echo "Database restored successfully from: ${BACKUP_FILE}"
