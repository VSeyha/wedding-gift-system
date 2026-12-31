#!/usr/bin/env bash
set -euo pipefail

# Start the Wedding Gift Management System in production mode (offline-capable).
# Requires PostgreSQL running locally or via Docker (`docker compose up -d postgres`).

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
LOG_DIR="${PROJECT_ROOT}/logs"

mkdir -p "${LOG_DIR}"

# Load .env overrides if present
if [ -f "${PROJECT_ROOT}/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "${PROJECT_ROOT}/.env"
  set +a
fi

SERVER_PORT="${SERVER_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-3000}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-wedding_gifts}"
DB_USERNAME="${DB_USERNAME:-wedding_admin}"
export NUXT_PUBLIC_BACKEND_PORT="${NUXT_PUBLIC_BACKEND_PORT:-${SERVER_PORT}}"

# Detect Java binary (handles macOS Homebrew OpenJDK where /usr/bin/java is a stub)
resolve_java() {
  if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
    echo "${JAVA_HOME}/bin/java"
    return
  fi
  for candidate in \
    /opt/homebrew/opt/openjdk/bin/java \
    /opt/homebrew/opt/openjdk@21/bin/java \
    /usr/local/opt/openjdk/bin/java; do
    if [ -x "${candidate}" ]; then
      echo "${candidate}"
      return
    fi
  done
  command -v java
}

JAVA_BIN="$(resolve_java)"
if [ -z "${JAVA_BIN}" ] || ! "${JAVA_BIN}" -version >/dev/null 2>&1; then
  echo "Error: Java 21+ runtime not found. Set JAVA_HOME or install OpenJDK." >&2
  exit 1
fi

if ! command -v node >/dev/null 2>&1; then
  echo "Error: Node.js not found in PATH." >&2
  exit 1
fi

JAR_FILE="$(ls -1 "${PROJECT_ROOT}"/backend/target/wedding-gift-backend-*.jar 2>/dev/null | grep -v '\.original$' | head -n 1 || true)"
FRONTEND_ENTRY="${PROJECT_ROOT}/frontend/.output/server/index.mjs"

if [ -z "${JAR_FILE}" ] || [ ! -f "${JAR_FILE}" ]; then
  echo "Error: Backend JAR not found. Run ./scripts/build-production.sh first." >&2
  exit 1
fi

if [ ! -f "${FRONTEND_ENTRY}" ]; then
  echo "Error: Frontend production build not found. Run ./scripts/build-production.sh first." >&2
  exit 1
fi

# Warn if default JWT secret is still in use
DEFAULT_JWT="V2VkZGluZ0dpZnRNYW5hZ2VtZW50U3lzdGVtU2VjcmV0S2V5MjAyNkxvY2FsTmV0d29yaw=="
if [ "${JWT_SECRET:-${DEFAULT_JWT}}" = "${DEFAULT_JWT}" ]; then
  echo "Warning: Using default JWT_SECRET. For production, set a custom JWT_SECRET in .env."
fi

# Verify PostgreSQL is reachable
if command -v pg_isready >/dev/null 2>&1; then
  if ! pg_isready -h "${DB_HOST}" -p "${DB_PORT}" >/dev/null 2>&1; then
    echo "Error: PostgreSQL is not accepting connections on ${DB_HOST}:${DB_PORT}." >&2
    echo "Start PostgreSQL first (e.g., 'brew services start postgresql@14' or 'docker compose up -d postgres')." >&2
    exit 1
  fi
fi

# Stop any stale previous PIDs managed by this script
for svc in backend frontend; do
  PID_FILE="${LOG_DIR}/${svc}.pid"
  if [ -f "${PID_FILE}" ]; then
    OLD_PID="$(cat "${PID_FILE}")"
    if [ -n "${OLD_PID}" ] && kill -0 "${OLD_PID}" 2>/dev/null; then
      echo "Stopping existing ${svc} process (PID ${OLD_PID})..."
      kill "${OLD_PID}" 2>/dev/null || true
      sleep 1
    fi
    rm -f "${PID_FILE}"
  fi
done

echo "Starting Spring Boot backend on port ${SERVER_PORT}..."
nohup "${JAVA_BIN}" -jar "${JAR_FILE}" >"${LOG_DIR}/backend.log" 2>&1 &
BACKEND_PID=$!
echo "${BACKEND_PID}" > "${LOG_DIR}/backend.pid"

echo "Starting Nuxt 3 frontend on port ${FRONTEND_PORT}..."
(
  cd "${PROJECT_ROOT}/frontend"
  nohup env HOST=0.0.0.0 PORT="${FRONTEND_PORT}" NUXT_TELEMETRY_DISABLED=1 node "${FRONTEND_ENTRY}" >"${LOG_DIR}/frontend.log" 2>&1 &
  echo "$!" > "${LOG_DIR}/frontend.pid"
)
FRONTEND_PID="$(cat "${LOG_DIR}/frontend.pid")"

echo "Waiting for services to become healthy..."
BACKEND_READY=false
for _ in $(seq 1 30); do
  if curl -fsS "http://127.0.0.1:${SERVER_PORT}/api/health" >/dev/null 2>&1; then
    BACKEND_READY=true
    break
  fi
  if ! kill -0 "${BACKEND_PID}" 2>/dev/null; then
    echo "Error: Backend exited unexpectedly. Check ${LOG_DIR}/backend.log" >&2
    exit 1
  fi
  sleep 1
done

FRONTEND_READY=false
for _ in $(seq 1 15); do
  if curl -fsS "http://127.0.0.1:${FRONTEND_PORT}/" >/dev/null 2>&1; then
    FRONTEND_READY=true
    break
  fi
  if ! kill -0 "${FRONTEND_PID}" 2>/dev/null; then
    echo "Error: Frontend exited unexpectedly. Check ${LOG_DIR}/frontend.log" >&2
    exit 1
  fi
  sleep 1
done

if [ "${BACKEND_READY}" != true ] || [ "${FRONTEND_READY}" != true ]; then
  echo "Error: Services did not become ready in time. Check ${LOG_DIR}/backend.log and ${LOG_DIR}/frontend.log" >&2
  exit 1
fi

# Detect local LAN IP for second monitor / Wi-Fi devices
LAN_IP=""
if command -v ipconfig >/dev/null 2>&1; then
  LAN_IP="$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null || true)"
elif command -v hostname >/dev/null 2>&1; then
  LAN_IP="$(hostname -I 2>/dev/null | awk '{print $1}' || true)"
fi

echo ""
echo "=============================================================="
echo "  Wedding Gift Management System is LIVE"
echo "=============================================================="
echo "  Backend PID : ${BACKEND_PID}  (logs/backend.log)"
echo "  Frontend PID: ${FRONTEND_PID} (logs/frontend.log)"
echo ""
echo "  Local Machine:"
echo "    Admin / Operator Desk : http://localhost:${FRONTEND_PORT}/admin"
echo "    Second Monitor Display: http://localhost:${FRONTEND_PORT}/display"
if [ -n "${LAN_IP}" ]; then
  echo ""
  echo "  Local Wi-Fi Network (other laptop / monitor / tablet):"
  echo "    Admin / Operator Desk : http://${LAN_IP}:${FRONTEND_PORT}/admin"
  echo "    Second Monitor Display: http://${LAN_IP}:${FRONTEND_PORT}/display"
fi
echo ""
echo "  To stop:   ./scripts/stop-production.sh"
echo "  To backup: ./scripts/backup.sh"
echo "=============================================================="
