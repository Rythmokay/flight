#!/usr/bin/env bash
#
# Stops the backend (port 8080) and frontend (port 5173). The database keeps running.
#
#   ./scripts/stop.sh

source "$(dirname "$0")/helpers.sh"

quiet=false
if [ "$1" = "--quiet" ]; then
    quiet=true
fi

stop_port() {
    local port=$1
    local name=$2
    # Only the program LISTENING on the port (not browsers that are connected to it).
    local process_ids
    process_ids=$(lsof -ti "tcp:$port" -sTCP:LISTEN 2>/dev/null)
    if [ -n "$process_ids" ]; then
        kill $process_ids 2>/dev/null
        success "Stopped the $name (port $port)"
    elif [ "$quiet" = false ]; then
        info "The $name was not running"
    fi
}

stop_port "$BACKEND_PORT" "backend"
stop_port "$FRONTEND_PORT" "frontend"

# Also stop the Gradle process that launched the backend, if it is still around.
pkill -f "$BACKEND_DIR.*bootRun" 2>/dev/null || true
