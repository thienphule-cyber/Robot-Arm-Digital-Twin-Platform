#!/bin/bash

# Stop script for Robot Digital Twin
# Kills backend and frontend processes started by start.sh

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PID_DIR="$PROJECT_ROOT/.pids"

# ── Colours ───────────────────────────────────────────────────────────────────
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BOLD='\033[1m'
RESET='\033[0m'

echo ""
echo -e "${BOLD}╔══════════════════════════════════════╗${RESET}"
echo -e "${BOLD}║     Robot Digital Twin — Stop        ║${RESET}"
echo -e "${BOLD}╚══════════════════════════════════════╝${RESET}"
echo ""

# ── Helper ────────────────────────────────────────────────────────────────────

kill_pid_file() {
    local label=$1
    local pid_file=$2

    if [ ! -f "$pid_file" ]; then
        echo -e "${YELLOW}[SKIP]${RESET} $label — no PID file found"
        return
    fi

    local pid
    pid=$(cat "$pid_file")

    if kill -0 "$pid" 2>/dev/null; then
        # Send SIGTERM first, then SIGKILL if still alive after 5s
        kill -TERM "$pid" 2>/dev/null

        local i=0
        while kill -0 "$pid" 2>/dev/null && [ "$i" -lt 5 ]; do
            sleep 1
            i=$((i + 1))
        done

        if kill -0 "$pid" 2>/dev/null; then
            kill -KILL "$pid" 2>/dev/null
            echo -e "${GREEN}[OK]${RESET}  $label (PID $pid) force-killed"
        else
            echo -e "${GREEN}[OK]${RESET}  $label (PID $pid) stopped"
        fi
    else
        echo -e "${YELLOW}[SKIP]${RESET} $label (PID $pid) was not running"
    fi

    rm -f "$pid_file"
}

kill_by_port() {
    local label=$1
    local port=$2

    local pids
    pids=$(lsof -i TCP:"$port" -sTCP:LISTEN -t 2>/dev/null)

    if [ -n "$pids" ]; then
        echo "$pids" | xargs kill -TERM 2>/dev/null
        echo -e "${GREEN}[OK]${RESET}  $label — killed process(es) on port $port"
    fi
}

# ── Stop processes via PID files ──────────────────────────────────────────────

kill_pid_file "Backend"  "$PID_DIR/backend.pid"
kill_pid_file "Frontend" "$PID_DIR/frontend.pid"

# ── Fallback: kill by port if PID files were missing ─────────────────────────

BACKEND_PORT=${1:-8080}
FRONTEND_PORT=${2:-3000}

kill_by_port "Backend  (port $BACKEND_PORT)"  "$BACKEND_PORT"
kill_by_port "Frontend (port $FRONTEND_PORT)" "$FRONTEND_PORT"

# ── Clean up log files (optional, comment out to keep logs) ──────────────────

if [ -d "$PID_DIR" ]; then
    rm -f "$PID_DIR"/*.log
    rmdir "$PID_DIR" 2>/dev/null || true
fi

echo ""
echo -e "${BOLD}All processes stopped.${RESET}"
echo ""