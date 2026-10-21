#!/usr/bin/env bash
#
# One-time setup on a new computer. Safe to run again: it skips what is already done.
#
#   ./scripts/setup.sh
#
# What it does:
#   1. Checks that Java 21, Node.js 20+ and PostgreSQL (or Docker) are installed
#   2. Creates backend/.env from backend/.env.example, with a fresh random login secret
#   3. Creates the PostgreSQL database "rythm" (user "rythm", password "rythm")
#   4. Installs the frontend packages (npm install)

set -e
source "$(dirname "$0")/helpers.sh"

# ---------------------------------------------------------------------------
info "Step 1/4: checking the tools you need"

if ! has_command java; then
    fail "Java is not installed. Install Java 21 from https://adoptium.net and run this script again."
fi
java_version=$(java -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+).*/\1/')
if [ "$java_version" -lt 21 ]; then
    fail "Java $java_version is installed, but the backend needs Java 21 or newer."
fi
success "Java $java_version"

if ! has_command node; then
    fail "Node.js is not installed. Install Node.js 20 or newer from https://nodejs.org and run this script again."
fi
node_version=$(node -v | sed -E 's/v([0-9]+).*/\1/')
if [ "$node_version" -lt 20 ]; then
    fail "Node.js $node_version is installed, but the frontend needs Node.js 20 or newer."
fi
success "Node.js $(node -v)"

if ! has_command psql && ! has_command docker; then
    fail "Install PostgreSQL (https://www.postgresql.org/download) or Docker Desktop, then run this script again."
fi

# ---------------------------------------------------------------------------
info "Step 2/4: backend settings (backend/.env)"

if [ -f "$BACKEND_DIR/.env" ]; then
    success "backend/.env already exists, leaving it as it is"
else
    cp "$BACKEND_DIR/.env.example" "$BACKEND_DIR/.env"
    # Replace the example login secret with a random one.
    if has_command openssl; then
        secret=$(openssl rand -hex 32)
        sed -i.bak "s/^JWT_SECRET=.*/JWT_SECRET=$secret/" "$BACKEND_DIR/.env"
        rm -f "$BACKEND_DIR/.env.bak"
    fi
    chmod 600 "$BACKEND_DIR/.env"
    success "Created backend/.env (payments use the built-in sandbox; see STARTUP.md to switch to Razorpay)"
fi

# ---------------------------------------------------------------------------
info "Step 3/4: PostgreSQL database"

db_port=$(database_port)

if has_command psql && PGPASSWORD=rythm psql -h localhost -p "$db_port" -U rythm -d rythm -c "select 1" > /dev/null 2>&1; then
    success "Database 'rythm' is ready on port $db_port"

elif has_command psql && port_is_open "$db_port"; then
    # PostgreSQL is running on this computer: create the user and database.
    # This uses your own computer account, which is a PostgreSQL superuser on a Homebrew/Postgres.app install.
    info "Creating user 'rythm' and database 'rythm'"
    psql -h localhost -p "$db_port" -d postgres -c "CREATE ROLE rythm WITH LOGIN PASSWORD 'rythm';" 2>/dev/null \
        || warn "User 'rythm' already exists (or could not be created)"
    psql -h localhost -p "$db_port" -d postgres -c "CREATE DATABASE rythm OWNER rythm;" 2>/dev/null \
        || warn "Database 'rythm' already exists (or could not be created)"

    if PGPASSWORD=rythm psql -h localhost -p "$db_port" -U rythm -d rythm -c "select 1" > /dev/null 2>&1; then
        success "Database 'rythm' is ready"
    else
        fail "Could not create the database. Create it by hand (see 'Database' in STARTUP.md) and run this script again."
    fi

elif docker_is_running; then
    info "Starting PostgreSQL in Docker"
    (cd "$PROJECT_DIR" && docker compose up -d --wait)
    success "PostgreSQL is running in Docker (container rythm-postgres)"

else
    fail "PostgreSQL is not running. Start it (macOS Homebrew: 'brew services start postgresql') or start Docker Desktop, then run this script again."
fi

# ---------------------------------------------------------------------------
info "Step 4/4: installing frontend packages (this can take a minute)"

(cd "$FRONTEND_DIR" && npm install --no-fund --no-audit)
success "Frontend packages installed"

echo
success "Setup finished. Start the app with:  ./scripts/start.sh"
