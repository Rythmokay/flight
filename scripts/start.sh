#!/usr/bin/env bash
#
# Starts the whole app: database (if needed), backend and frontend.
#
#   ./scripts/start.sh
#
# Press Ctrl+C to stop the backend and frontend.
# Their output is written to logs/backend.log and logs/frontend.log.

set -e
source "$(dirname "$0")/helpers.sh"

if [ ! -f "$BACKEND_DIR/.env" ] || [ ! -d "$FRONTEND_DIR/node_modules" ]; then
    fail "The project is not set up yet. Run ./scripts/setup.sh first."
fi

# Something is already using our ports? Then the app is probably already running.
for port in $BACKEND_PORT $FRONTEND_PORT; do
    if port_is_open "$port"; then
        fail "Port $port is already in use. Is the app already running? Stop it with ./scripts/stop.sh"
    fi
done

# ---------------------------------------------------------------------------
# 1. Database
db_port=$(database_port)
if port_is_open "$db_port"; then
    success "PostgreSQL is running on port $db_port"
elif docker_is_running; then
    info "Starting PostgreSQL in Docker"
    (cd "$PROJECT_DIR" && docker compose up -d --wait)
else
    fail "PostgreSQL is not running on port $db_port. Start it (macOS Homebrew: 'brew services start postgresql') or start Docker Desktop."
fi

mkdir -p "$LOG_DIR"

# When this script stops (Ctrl+C or an error), stop the backend and frontend too.
stop_app() {
    echo
    info "Stopping the app"
    "$PROJECT_DIR/scripts/stop.sh" --quiet
}
trap stop_app EXIT
trap 'exit 0' INT TERM

# ---------------------------------------------------------------------------
# 2. Backend
info "Starting the backend (the first start can take a few minutes)"
(cd "$BACKEND_DIR" && ./gradlew bootRun --quiet > "$LOG_DIR/backend.log" 2>&1) &

# Wait until the backend answers, for at most 5 minutes.
seconds_waited=0
until curl -s "http://localhost:$BACKEND_PORT/api/payments/config" > /dev/null 2>&1; do
    if grep -q "APPLICATION FAILED TO START\|Application run failed" "$LOG_DIR/backend.log" 2>/dev/null; then
        tail -30 "$LOG_DIR/backend.log"
        fail "The backend could not start. The full log is in logs/backend.log"
    fi
    if [ "$seconds_waited" -ge 300 ]; then
        fail "The backend did not start within 5 minutes. Check logs/backend.log"
    fi
    sleep 2
    seconds_waited=$((seconds_waited + 2))
done
success "Backend is running on http://localhost:$BACKEND_PORT"

# ---------------------------------------------------------------------------
# 3. Frontend
info "Starting the frontend"
(cd "$FRONTEND_DIR" && npm run dev > "$LOG_DIR/frontend.log" 2>&1) &

seconds_waited=0
until port_is_open "$FRONTEND_PORT"; do
    if [ "$seconds_waited" -ge 60 ]; then
        fail "The frontend did not start. Check logs/frontend.log"
    fi
    sleep 1
    seconds_waited=$((seconds_waited + 1))
done
success "Frontend is running"

cat <<EOF

  Open the app:   http://localhost:$FRONTEND_PORT

  Customer login: demo@rythmairways.com  /  Demo@1234
  Admin login:    admin@rythmairways.com /  Admin@1234

  Logs:           logs/backend.log and logs/frontend.log
  Stop:           press Ctrl+C

EOF

# Keep running until Ctrl+C, checking every few seconds that both are still up.
while port_is_open "$BACKEND_PORT" && port_is_open "$FRONTEND_PORT"; do
    sleep 3
done
warn "The backend or frontend stopped unexpectedly. Check logs/backend.log and logs/frontend.log"
