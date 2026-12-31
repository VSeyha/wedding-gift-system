#!/usr/bin/env bash
set -euo pipefail

# Build production artifacts for offline / local-network wedding deployment.
# Run this once before wedding day while internet is available (or offline with cached Maven/npm).

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

SKIP_TESTS=false
OFFLINE=false

for arg in "$@"; do
  case "${arg}" in
    --skip-tests) SKIP_TESTS=true ;;
    --offline) OFFLINE=true ;;
    *)
      echo "Unknown option: ${arg}" >&2
      echo "Usage: $0 [--skip-tests] [--offline]" >&2
      exit 1
      ;;
  esac
done

echo "==> [1/2] Packaging Spring Boot backend JAR..."
MVN_ARGS=(package)
if [ "${SKIP_TESTS}" = true ]; then
  MVN_ARGS+=(-DskipTests)
fi
if [ "${OFFLINE}" = true ]; then
  MVN_ARGS=(-o "${MVN_ARGS[@]}")
fi

rm -rf "${PROJECT_ROOT}/backend/target"
(
  cd "${PROJECT_ROOT}/backend"
  mvn "${MVN_ARGS[@]}"
)

JAR_FILE="$(ls -1 "${PROJECT_ROOT}"/backend/target/wedding-gift-backend-*.jar | grep -v '\.original$' | head -n 1)"
if [ ! -f "${JAR_FILE}" ]; then
  echo "Error: Backend JAR was not produced." >&2
  exit 1
fi
echo "    Built backend JAR: ${JAR_FILE}"

echo "==> [2/2] Building Nuxt 3 frontend production bundle..."
(
  cd "${PROJECT_ROOT}/frontend"
  export NUXT_TELEMETRY_DISABLED=1
  if [ ! -d node_modules ]; then
    npm ci
  fi
  npm run typecheck
  npm run build
)

if [ ! -f "${PROJECT_ROOT}/frontend/.output/server/index.mjs" ]; then
  echo "Error: Frontend production bundle was not produced." >&2
  exit 1
fi

echo ""
echo "Production build complete!"
echo "Start the system anytime (even offline) with: ./scripts/start-production.sh"
