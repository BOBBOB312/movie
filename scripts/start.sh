#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PID_DIR="$PROJECT_DIR/.pids"
LOG_DIR="$PROJECT_DIR/.logs"

mkdir -p "$PID_DIR" "$LOG_DIR"

echo "========================================="
echo "  MovieHub - Starting (local mode)"
echo "========================================="

# ---- Check prerequisites ----
echo ""
echo "[1/4] Checking prerequisites..."

missing=()
command -v java  &>/dev/null || missing+=("java (JDK 17)")
command -v mvn   &>/dev/null || missing+=("mvn (Maven)")
command -v brew  &>/dev/null || missing+=("brew (Homebrew)")

if [ ${#missing[@]} -gt 0 ]; then
  echo "[ERROR] Missing required tools: ${missing[*]}"
  exit 1
fi
echo "  [OK] java, mvn, brew found"

# ---- Start databases ----
echo ""
echo "[2/4] Starting databases via Homebrew..."

start_brew_service() {
  local svc="$1"
  if brew services list | grep -q "$svc.*started"; then
    echo "  [OK] $svc already running"
  else
    brew services start "$svc" >/dev/null 2>&1
    echo "  [OK] $svc started"
  fi
}

start_brew_service postgresql@16
start_brew_service redis
start_brew_service mongodb-community@7.0

# Wait a moment for databases to initialize
sleep 3

# Ensure PostgreSQL database and user exist
echo ""
echo "  Ensuring PostgreSQL database 'movie' exists..."
if psql -lqt 2>/dev/null | cut -d \| -f 1 | grep -qw movie; then
  echo "  [OK] Database 'movie' exists"
else
  createdb movie 2>/dev/null && echo "  [OK] Database 'movie' created" || true
fi

# ---- Build and start microservices ----
echo ""
echo "[3/4] Building and starting microservices..."

SERVICES=(auth-service movie-service review-service recommend-service gateway-service)

start_service() {
  local svc="$1"
  local svc_dir="$PROJECT_DIR/services/$svc"
  local pid_file="$PID_DIR/$svc.pid"
  local log_file="$LOG_DIR/$svc.log"

  # Check if already running
  if [ -f "$pid_file" ] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    echo "  [SKIP] $svc already running (PID $(cat "$pid_file"))"
    return
  fi

  echo "  [BUILD] $svc ..."
  mvn -f "$svc_dir/pom.xml" clean package -DskipTests -q 2>&1 | tail -1 || true

  local jar
  jar=$(ls "$svc_dir"/target/*.jar 2>/dev/null | head -1)
  if [ -z "$jar" ]; then
    echo "  [ERROR] $svc build failed, no jar found"
    return 1
  fi

  echo "  [START] $svc ..."
  nohup java -jar "$jar" > "$log_file" 2>&1 &
  local pid=$!
  echo "$pid" > "$pid_file"
  echo "  [OK] $svc started (PID $pid, log: .logs/$svc.log)"
}

for svc in "${SERVICES[@]}"; do
  start_service "$svc"
done

# ---- Start frontend ----
echo ""
echo "[4/4] Starting frontend..."

FRONTEND_PID_FILE="$PID_DIR/frontend.pid"
FRONTEND_LOG_FILE="$LOG_DIR/frontend.log"

if [ -f "$FRONTEND_PID_FILE" ] && kill -0 "$(cat "$FRONTEND_PID_FILE")" 2>/dev/null; then
  echo "  [SKIP] frontend already running (PID $(cat "$FRONTEND_PID_FILE"))"
else
  if command -v python3 &>/dev/null; then
    nohup python3 -m http.server 8080 -d "$PROJECT_DIR/frontend" > "$FRONTEND_LOG_FILE" 2>&1 &
    echo "$!" > "$FRONTEND_PID_FILE"
    echo "  [OK] frontend started on port 8080 (PID $!)"
  else
    echo "  [WARN] python3 not found, please manually serve frontend/ on port 8080"
  fi
fi

# ---- Summary ----
echo ""
echo "========================================="
echo "  All services started!"
echo ""
  echo "  Frontend:      http://localhost:8080"
  echo "  API Gateway:   http://localhost:8081"
echo ""
echo "  Logs:  $LOG_DIR/"
echo "  PIDs:  $PID_DIR/"
echo "========================================="
