# Small helpers shared by the other scripts in this folder.
# This file is not run on its own: the scripts load it with "source".

# The project folder (the folder that contains "scripts", "backend" and "frontend").
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKEND_DIR="$PROJECT_DIR/backend"
FRONTEND_DIR="$PROJECT_DIR/frontend"
LOG_DIR="$PROJECT_DIR/logs"

BACKEND_PORT=8080
FRONTEND_PORT=5173

# Coloured messages, so the important lines stand out.
info()    { printf "\033[34m==>\033[0m %s\n" "$1"; }
success() { printf "\033[32m✔\033[0m  %s\n" "$1"; }
warn()    { printf "\033[33m!\033[0m  %s\n" "$1"; }
fail()    { printf "\033[31m✘  %s\033[0m\n" "$1"; exit 1; }

# Returns success if a program is installed, e.g. "has_command java".
has_command() {
    command -v "$1" > /dev/null 2>&1
}

# Returns success if something is listening on the port, e.g. "port_is_open 5432".
port_is_open() {
    (echo > "/dev/tcp/localhost/$1") > /dev/null 2>&1
}

# The database port written in backend/.env (DB_URL=jdbc:postgresql://localhost:5432/rythm...).
# Falls back to the standard PostgreSQL port 5432.
database_port() {
    local port=""
    if [ -f "$BACKEND_DIR/.env" ]; then
        port=$(grep "^DB_URL=" "$BACKEND_DIR/.env" | sed -E 's#.*://[^:/]+:([0-9]+)/.*#\1#')
    fi
    case "$port" in
        ''|*[!0-9]*) echo 5432 ;;
        *) echo "$port" ;;
    esac
}

# Returns success if Docker is installed and running.
docker_is_running() {
    has_command docker && docker info > /dev/null 2>&1
}
