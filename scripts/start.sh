#!/bin/bash

# Start script for Robot Digital Twin
# Usage: ./scripts/start.sh [backend-port] [frontend-port]
# Defaults: backend=8080, frontend=3000

set -e

BACKEND_PORT=${1:-8080}
FRONTEND_PORT=${2:-3000}

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

PID_DIR="$PROJECT_ROOT/.pids"
mkdir -p "$PID_DIR"

BACKEND_PID_FILE="$PID_DIR/backend.pid"
FRONTEND_PID_FILE="$PID_DIR/frontend.pid"
BACKEND_LOG="$PID_DIR/backend.log"
FRONTEND_LOG="$PID_DIR/frontend.log"

# ── Colours ───────────────────────────────────────────────────────────────────
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BOLD='\033[1m'
RESET='\033[0m'

# ── Helpers ───────────────────────────────────────────────────────────────────

is_port_in_use() {
    lsof -i TCP:"$1" -sTCP:LISTEN -t > /dev/null 2>&1
}

wait_for_port() {
    local port=$1
    local label=$2
    local retries=30
    local i=0
    while ! lsof -i TCP:"$port" -sTCP:LISTEN -t > /dev/null 2>&1; do
        sleep 1
        i=$((i + 1))
        if [ "$i" -ge "$retries" ]; then
            echo -e "${RED}[ERROR]${RESET} $label did not start on port $port within ${retries}s."
            echo -e "        Check logs: ${YELLOW}$PID_DIR/${label,,}.log${RESET}"
            exit 1
        fi
        echo -ne "\r        Waiting for $label... ${i}s"
    done
    echo ""
}

open_browser() {
    local url=$1
    if command -v open > /dev/null 2>&1; then
        open "$url"                         # macOS
    elif command -v xdg-open > /dev/null 2>&1; then
        xdg-open "$url"                     # Linux
    elif command -v start > /dev/null 2>&1; then
        start "$url"                        # Windows (Git Bash)
    fi
}

# ── Pre-flight checks ─────────────────────────────────────────────────────────

echo ""
echo -e "${BOLD}╔══════════════════════════════════════╗${RESET}"
echo -e "${BOLD}║     Robot Digital Twin — Start       ║${RESET}"
echo -e "${BOLD}╚══════════════════════════════════════╝${RESET}"
echo ""

# Check Java
if ! command -v java > /dev/null 2>&1; then
    echo -e "${RED}[ERROR]${RESET} Java not found. Please install Java 21+."
    exit 1
fi

# Check Maven (mvn or mvnw)
if command -v mvn > /dev/null 2>&1; then
    MVN_CMD="mvn"
elif [ -f "$BACKEND_DIR/mvnw" ]; then
    MVN_CMD="$BACKEND_DIR/mvnw"
else
    echo -e "${RED}[ERROR]${RESET} Maven not found. Install Maven or add mvnw to backend/."
    exit 1
fi

# Check Node / npx for frontend server
if ! command -v npx > /dev/null 2>&1; then
    echo -e "${RED}[ERROR]${RESET} npx not found. Please install Node.js."
    exit 1
fi

# Check ports are free
if is_port_in_use "$BACKEND_PORT"; then
    echo -e "${RED}[ERROR]${RESET} Port $BACKEND_PORT is already in use."
    echo -e "        Run ${YELLOW}./scripts/stop.sh${RESET} or choose another port:"
    echo -e "        ${YELLOW}./scripts/start.sh $((BACKEND_PORT + 1)) $FRONTEND_PORT${RESET}"
    exit 1
fi

if is_port_in_use "$FRONTEND_PORT"; then
    echo -e "${RED}[ERROR]${RESET} Port $FRONTEND_PORT is already in use."
    echo -e "        Run ${YELLOW}./scripts/stop.sh${RESET} or choose another port:"
    echo -e "        ${YELLOW}./scripts/start.sh $BACKEND_PORT $((FRONTEND_PORT + 1))${RESET}"
    exit 1
fi

# ── Update backend port in application.properties ────────────────────────────

PROPS_FILE="$BACKEND_DIR/src/main/resources/application.properties"
if [ -f "$PROPS_FILE" ]; then
    # Replace server.port with the chosen port
    if grep -q "^server.port=" "$PROPS_FILE"; then
        sed -i.bak "s/^server.port=.*/server.port=$BACKEND_PORT/" "$PROPS_FILE"
    else
        echo "server.port=$BACKEND_PORT" >> "$PROPS_FILE"
    fi
fi

# ── Update API_BASE in api.js to match chosen backend port ───────────────────

API_JS="$FRONTEND_DIR/js/api.js"
if [ -f "$API_JS" ]; then
    sed -i.bak "s|const API_BASE = '.*'|const API_BASE = 'http://localhost:$BACKEND_PORT/api'|" "$API_JS"
fi

# ── Start backend ─────────────────────────────────────────────────────────────

echo -e "${CYAN}[1/2]${RESET} Starting backend on port ${BOLD}$BACKEND_PORT${RESET}..."

cd "$BACKEND_DIR"
$MVN_CMD spring-boot:run \
    -Dspring-boot.run.jvmArguments="-Dserver.port=$BACKEND_PORT" \
    > "$BACKEND_LOG" 2>&1 &
BACKEND_PID=$!
echo "$BACKEND_PID" > "$BACKEND_PID_FILE"

wait_for_port "$BACKEND_PORT" "Backend"
echo -e "${GREEN}[OK]${RESET}  Backend running  → http://localhost:${BACKEND_PORT}/api/robot/state"

# ── Start frontend ────────────────────────────────────────────────────────────

echo -e "${CYAN}[2/2]${RESET} Starting frontend on port ${BOLD}$FRONTEND_PORT${RESET}..."

cd "$FRONTEND_DIR"
npx serve . --listen "$FRONTEND_PORT" --no-clipboard \
    > "$FRONTEND_LOG" 2>&1 &
FRONTEND_PID=$!
echo "$FRONTEND_PID" > "$FRONTEND_PID_FILE"

wait_for_port "$FRONTEND_PORT" "Frontend"
echo -e "${GREEN}[OK]${RESET}  Frontend running → http://localhost:${FRONTEND_PORT}"

# ── Done ──────────────────────────────────────────────────────────────────────

APP_URL="http://localhost:${FRONTEND_PORT}"

echo ""
echo -e "${BOLD}╔══════════════════════════════════════╗${RESET}"
echo -e "${BOLD}║           All systems go             ║${RESET}"
echo -e "${BOLD}╠══════════════════════════════════════╣${RESET}"
echo -e "${BOLD}║${RESET}  App      → ${CYAN}${APP_URL}${RESET}"
echo -e "${BOLD}║${RESET}  API      → ${CYAN}http://localhost:${BACKEND_PORT}/api${RESET}"
echo -e "${BOLD}║${RESET}  Logs     → ${YELLOW}${PID_DIR}/${RESET}"
echo -e "${BOLD}║${RESET}  Stop     → ${YELLOW}./scripts/stop.sh${RESET}"
echo -e "${BOLD}╚══════════════════════════════════════╝${RESET}"
echo ""

# Open browser automatically
open_browser "$APP_URL"