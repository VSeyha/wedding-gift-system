#!/usr/bin/env bash
set -euo pipefail

# Stop production backend and frontend processes started by start-production.sh

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
LOG_DIR="${PROJECT_ROOT}/logs"

stop_service() {
  local name="$1"
  local pid_file="${LOG_DIR}/${name}.pid"

  if [ ! -f "${pid_file}" ]; then
    echo "${name}: not running (no PID file)"
    return
  fi

  local pid
  pid="$(cat "${pid_file}")"
  if [ -n "${pid}" ] && kill -0 "${pid}" 2>/dev/null; then
    echo "Stopping ${name} (PID ${pid})..."
    kill "${pid}" 2>/dev/null || true
    for _ in $(seq 1 10); do
      if ! kill -0 "${pid}" 2>/dev/null; then
        break
      fi
      sleep 0.5
    done
    if kill -0 "${pid}" 2>/dev/null; then
      kill -9 "${pid}" 2>/dev/null || true
    fi
    echo "${name}: stopped"
  else
    echo "${name}: already stopped"
  fi

  rm -f "${pid_file}"
}

stop_service frontend
stop_service backend
