#!/usr/bin/env bash
#
# Deletes ALL data and starts with a fresh database. The next backend start
# recreates the tables and loads the demo data again.
#
#   ./scripts/reset-database.sh
#
# Useful when the demo data looks old or you want to start over.

set -e
source "$(dirname "$0")/helpers.sh"

warn "This deletes every booking, account and flight in the 'rythm' database."
read -r -p "Type yes to continue: " answer
if [ "$answer" != "yes" ]; then
    info "Cancelled, nothing was changed."
    exit 0
fi

# The backend must not be connected while the database is deleted.
"$PROJECT_DIR/scripts/stop.sh" --quiet

db_port=$(database_port)

if docker_is_running && docker ps --format '{{.Names}}' | grep -q '^rythm-postgres$'; then
    info "Resetting the database in Docker"
    (cd "$PROJECT_DIR" && docker compose down -v && docker compose up -d --wait)
elif has_command psql; then
    info "Resetting the local database"
    psql -h localhost -p "$db_port" -d postgres -c "DROP DATABASE IF EXISTS rythm WITH (FORCE);"
    psql -h localhost -p "$db_port" -d postgres -c "CREATE DATABASE rythm OWNER rythm;"
else
    fail "Could not find PostgreSQL or the Docker database."
fi

success "Database reset. Start the app with ./scripts/start.sh to load fresh demo data."
