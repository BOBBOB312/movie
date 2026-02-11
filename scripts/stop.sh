#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PID_DIR="$PROJECT_DIR/.pids"

echo "========================================="
echo "  MovieHub - Stopping all services"
echo "========================================="

# ---- Stop microservices and frontend ----
SERVICES=(gateway-service recommend-service review-service movie-service auth-service frontend)

echo ""
echo "[1/2] Stopping application processes..."

any_stopped=false
for svc in "${SERVICES[@]}"; do
  pid_file="$PID_DIR/$svc.pid"
  if [ -f "$pid_file" ]; then
    pid=$(cat "$pid_file")
    if kill -0 "$pid" 2>/dev/null; then
      kill "$pid" 2>/dev/null
      # Wait up to 10s for graceful shutdown
      for i in $(seq 1 10); do
        kill -0 "$pid" 2>/dev/null || break
        sleep 1
      done
      # Force kill if still running
      if kill -0 "$pid" 2>/dev/null; then
        kill -9 "$pid" 2>/dev/null || true
      fi
      echo "  [OK] $svc stopped (PID $pid)"
      any_stopped=true
    else
      echo "  [--] $svc not running (stale PID $pid)"
    fi
    rm -f "$pid_file"
  fi
done

if [ "$any_stopped" = false ]; then
  echo "  No running application processes found."
fi

# ---- Optionally stop databases ----
echo ""
echo "[2/2] Database services..."
echo "  Databases are managed by Homebrew and left running."
echo "  To stop them manually:"
  echo "    brew services stop postgresql@16"
  echo "    brew services stop redis"
  echo "    brew services stop mongodb-community@7.0"

echo ""
echo "========================================="
echo "  All application services stopped."
echo "========================================="
