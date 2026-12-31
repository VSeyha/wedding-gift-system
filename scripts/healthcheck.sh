#!/usr/bin/env bash
set -euo pipefail

# Pre-wedding / live health check for Wedding Gift Management System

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
SERVER_PORT="${SERVER_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-3000}"

FAILED=0

check() {
  local label="$1"
  shift
  if "$@" >/dev/null 2>&1; then
    echo "[OK]   ${label}"
  else
    echo "[FAIL] ${label}"
    FAILED=1
  fi
}

if command -v pg_isready >/dev/null 2>&1; then
  check "PostgreSQL (${DB_HOST}:${DB_PORT})" pg_isready -h "${DB_HOST}" -p "${DB_PORT}"
fi

check "Backend health (http://127.0.0.1:${SERVER_PORT}/api/health)" \
  curl -fsS "http://127.0.0.1:${SERVER_PORT}/api/health"

check "Public latest gift API (http://127.0.0.1:${SERVER_PORT}/api/wedding-gifts/latest)" \
  curl -fsS -o /dev/null "http://127.0.0.1:${SERVER_PORT}/api/wedding-gifts/latest"

check "Public display mode API (http://127.0.0.1:${SERVER_PORT}/api/wedding-gifts/display-mode)" \
  curl -fsS "http://127.0.0.1:${SERVER_PORT}/api/wedding-gifts/display-mode"

check "Frontend server (http://127.0.0.1:${FRONTEND_PORT}/)" \
  curl -fsS "http://127.0.0.1:${FRONTEND_PORT}/"

check "Display background asset (http://127.0.0.1:${FRONTEND_PORT}/images/bg-background.jpg)" \
  curl -fsS -I "http://127.0.0.1:${FRONTEND_PORT}/images/bg-background.jpg"

exit "${FAILED}"
