#!/bin/bash

# Phase 5 — Real-Time Digital Twin
# Creates empty source files for Phase 5 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 5 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$JAVA_SRC/sensor"
mkdir -p "$TEST_SRC/sensor"
mkdir -p "$TEST_SRC/service"

# ─── Backend: model ───────────────────────────────────────────────────────────

# Full telemetry snapshot broadcast per tick:
# joint positions, velocities, accelerations, temperatures, currents
touch "$JAVA_SRC/model/TelemetrySnapshot.java"

# Per-joint sensor reading: position, velocity, acceleration, temperature, current
touch "$JAVA_SRC/model/JointTelemetry.java"

# ─── Backend: virtual sensors ─────────────────────────────────────────────────

# Generates simulated temperature readings per joint
# Models thermal rise under load and cooldown at rest
touch "$JAVA_SRC/sensor/TemperatureSensor.java"

# Generates simulated motor current readings per joint
# Current proportional to velocity and load
touch "$JAVA_SRC/sensor/CurrentSensor.java"

# Generates velocity readings from position deltas per tick
touch "$JAVA_SRC/sensor/VelocitySensor.java"

# Generates acceleration readings from velocity deltas per tick
touch "$JAVA_SRC/sensor/AccelerationSensor.java"

# Orchestrates all virtual sensors and produces JointTelemetry per joint
touch "$JAVA_SRC/sensor/VirtualSensorHub.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Collects TelemetrySnapshots from VirtualSensorHub on every tick
# Broadcasts via WebSocket and exposes REST endpoint
touch "$JAVA_SRC/service/TelemetryService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints:
#   GET /api/telemetry/current   — latest TelemetrySnapshot
#   GET /api/telemetry/joint/{id} — latest JointTelemetry for one joint
touch "$JAVA_SRC/controller/TelemetryController.java"

# ─── Backend: websocket ───────────────────────────────────────────────────────

# Broadcasts TelemetrySnapshot to all connected clients on every tick
# Extends existing WebSocket infrastructure from Phase 3
touch "$JAVA_SRC/websocket/TelemetryWebSocketHandler.java"

# Spring WebSocket config — registers /ws/telemetry endpoint
touch "$JAVA_SRC/config/TelemetryWebSocketConfig.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/sensor/TemperatureSensorTest.java"
touch "$TEST_SRC/sensor/CurrentSensorTest.java"
touch "$TEST_SRC/sensor/VelocitySensorTest.java"
touch "$TEST_SRC/sensor/AccelerationSensorTest.java"
touch "$TEST_SRC/sensor/VirtualSensorHubTest.java"
touch "$TEST_SRC/service/TelemetryServiceTest.java"
touch "$TEST_SRC/controller/TelemetryControllerTest.java"

# ─── Frontend: html ───────────────────────────────────────────────────────────

# Dedicated live telemetry dashboard page
touch "$FRONTEND/dashboard.html"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for live telemetry dashboard and sensor readout panels
touch "$FRONTEND/css/dashboard.css"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# WebSocket client for /ws/telemetry — receives TelemetrySnapshot per tick
touch "$FRONTEND/js/telemetry.js"

# Live telemetry dashboard: joint table, sparklines, temperature gauges
touch "$FRONTEND/js/dashboard.js"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────

touch "$FRONTEND/__tests__/telemetry.test.js"
touch "$FRONTEND/__tests__/dashboard.test.js"

echo ""
echo "=========================================="
echo " Phase 5 empty files created successfully"
echo "=========================================="
echo ""

find \
  "$JAVA_SRC/model/TelemetrySnapshot.java" \
  "$JAVA_SRC/model/JointTelemetry.java" \
  "$JAVA_SRC/sensor" \
  "$JAVA_SRC/service/TelemetryService.java" \
  "$JAVA_SRC/controller/TelemetryController.java" \
  "$JAVA_SRC/websocket/TelemetryWebSocketHandler.java" \
  "$JAVA_SRC/config/TelemetryWebSocketConfig.java" \
  "$TEST_SRC/sensor" \
  "$TEST_SRC/service/TelemetryServiceTest.java" \
  "$TEST_SRC/controller/TelemetryControllerTest.java" \
  "$FRONTEND/dashboard.html" \
  "$FRONTEND/css/dashboard.css" \
  "$FRONTEND/js/telemetry.js" \
  "$FRONTEND/js/dashboard.js" \
  "$FRONTEND/__tests__/telemetry.test.js" \
  "$FRONTEND/__tests__/dashboard.test.js" \
  | sort

echo ""