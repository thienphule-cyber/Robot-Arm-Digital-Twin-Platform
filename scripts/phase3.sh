#!/bin/bash

# Phase 3 — Simulation Engine
# Creates empty source files for Phase 3 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 3 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$JAVA_SRC/simulation"
mkdir -p "$TEST_SRC/simulation"
mkdir -p "$TEST_SRC/controller"

# ─── Backend: simulation engine ───────────────────────────────────────────────

# Core simulation loop — steps joint positions forward in time
touch "$JAVA_SRC/simulation/SimulationEngine.java"

# Monotonic simulation clock — tracks elapsed time and tick count
touch "$JAVA_SRC/simulation/SimulationClock.java"

# Snapshot of the simulation at a given instant
touch "$JAVA_SRC/simulation/SimulationState.java"

# Enum: IDLE | RUNNING | PAUSED | STOPPED
touch "$JAVA_SRC/simulation/SimulationStatus.java"

# Simple linear interpolation between current and target joint angles
touch "$JAVA_SRC/simulation/PhysicsModel.java"

# ─── Backend: model ───────────────────────────────────────────────────────────

# Command sent to simulation: target angles + duration
touch "$JAVA_SRC/model/SimulationCommand.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Orchestrates SimulationEngine lifecycle (start/pause/stop/reset)
touch "$JAVA_SRC/service/SimulationService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints:
#   GET  /api/simulation/state    — current simulation state
#   POST /api/simulation/start    — start simulation
#   POST /api/simulation/pause    — pause simulation
#   POST /api/simulation/stop     — stop simulation
#   POST /api/simulation/reset    — reset to home position
touch "$JAVA_SRC/controller/SimulationController.java"

# ─── Backend: websocket ───────────────────────────────────────────────────────

# Broadcasts SimulationState to connected browser clients every tick
touch "$JAVA_SRC/websocket/RobotWebSocketHandler.java"

# Manages active WebSocket sessions
touch "$JAVA_SRC/websocket/WebSocketSessionManager.java"

# Spring WebSocket configuration
touch "$JAVA_SRC/config/WebSocketConfig.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/simulation/SimulationClockTest.java"
touch "$TEST_SRC/simulation/SimulationEngineTest.java"
touch "$TEST_SRC/simulation/PhysicsModelTest.java"
touch "$TEST_SRC/service/SimulationServiceTest.java"
touch "$TEST_SRC/controller/SimulationControllerTest.java"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# WebSocket client — receives SimulationState broadcasts from backend
touch "$FRONTEND/js/websocket.js"

# Simulation control panel — START / PAUSE / STOP / RESET buttons
touch "$FRONTEND/js/simulation.js"

# ─── Frontend: html ───────────────────────────────────────────────────────────

# Dedicated simulation page with control panel and status readout
touch "$FRONTEND/simulation.html"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for simulation control panel and status display
touch "$FRONTEND/css/simulation.css"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────

touch "$FRONTEND/__tests__/websocket.test.js"
touch "$FRONTEND/__tests__/simulation.test.js"

echo ""
echo "=========================================="
echo " Phase 3 empty files created successfully"
echo "=========================================="
echo ""

find \
  "$JAVA_SRC/simulation" \
  "$JAVA_SRC/model/SimulationCommand.java" \
  "$JAVA_SRC/service/SimulationService.java" \
  "$JAVA_SRC/controller/SimulationController.java" \
  "$JAVA_SRC/websocket" \
  "$JAVA_SRC/config/WebSocketConfig.java" \
  "$TEST_SRC/simulation" \
  "$TEST_SRC/service/SimulationServiceTest.java" \
  "$TEST_SRC/controller/SimulationControllerTest.java" \
  "$FRONTEND/js/websocket.js" \
  "$FRONTEND/js/simulation.js" \
  "$FRONTEND/simulation.html" \
  "$FRONTEND/css/simulation.css" \
  "$FRONTEND/__tests__/websocket.test.js" \
  "$FRONTEND/__tests__/simulation.test.js" \
  | sort

echo ""