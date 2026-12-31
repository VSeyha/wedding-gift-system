#!/usr/bin/env bash
set -euo pipefail

# Local PostgreSQL backup script for Wedding Gift Management System
# Supports either local pg_dump or the Docker container (wedding-gift-postgres).

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

if [ -f "${PROJECT_ROOT}/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "${PROJECT_ROOT}/.env"
  set +a
fi

BACKUP_DIR="${BACKUP_DIR:-${PROJECT_ROOT}/backups}"

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-wedding_gifts}"
DB_USERNAME="${DB_USERNAME:-wedding_admin}"
DB_PASSWORD="${DB_PASSWORD:-wedding_secret}"
CONTAINER_NAME="${CONTAINER_NAME:-wedding-gift-postgres}"

mkdir -p "${BACKUP_DIR}"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
BACKUP_FILE="${BACKUP_DIR}/wedding-gifts-${TIMESTAMP}.sql"

if command -v docker >/dev/null 2>&1 && docker ps --format '{{.Names}}' | grep -qx "${CONTAINER_NAME}"; then
  echo "Creating PostgreSQL backup from Docker container '${CONTAINER_NAME}'..."
  docker exec "${CONTAINER_NAME}" pg_dump -U "${DB_USERNAME}" -d "${DB_NAME}" --clean --if-exists --no-owner > "${BACKUP_FILE}"
elif command -v pg_dump >/dev/null 2>&1; then
  echo "Creating PostgreSQL backup from ${DB_HOST}:${DB_PORT}/${DB_NAME}..."
  PGPASSWORD="${DB_PASSWORD}" pg_dump -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" --clean --if-exists --no-owner > "${BACKUP_FILE}"
else
  echo "Error: Neither running Docker container '${CONTAINER_NAME}' nor local 'pg_dump' was found." >&2
  exit 1
fi

echo "Backup saved successfully: ${BACKUP_FILE}"
echo "Reminder: Copy ${BACKUP_FILE} to an external USB drive or second machine."
