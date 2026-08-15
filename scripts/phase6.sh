#!/bin/bash

# Phase 6 — Safety + Fault Simulation
# Creates empty source files for Phase 6 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 6 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$JAVA_SRC/safety"
mkdir -p "$JAVA_SRC/alarm"
mkdir -p "$JAVA_SRC/fault"
mkdir -p "$TEST_SRC/safety"
mkdir -p "$TEST_SRC/alarm"
mkdir -p "$TEST_SRC/fault"
mkdir -p "$TEST_SRC/controller"

# ─── Backend: model ───────────────────────────────────────────────────────────

# Represents one safety rule violation detected by SafetyEngine
touch "$JAVA_SRC/model/SafetyViolation.java"

# Represents one triggered alarm (level, message, timestamp, joint)
touch "$JAVA_SRC/model/Alarm.java"

# Represents one injected fault event (type, joint, timestamp, active flag)
touch "$JAVA_SRC/model/FaultEvent.java"

# ─── Backend: safety engine ───────────────────────────────────────────────────

# Enum: LOW | MEDIUM | HIGH | CRITICAL
touch "$JAVA_SRC/safety/AlarmLevel.java"

# Enum: JOINT_LIMIT | VELOCITY_LIMIT | ACCELERATION_LIMIT
#       WORKSPACE_LIMIT | TEMPERATURE_LIMIT | CURRENT_LIMIT | COLLISION
touch "$JAVA_SRC/safety/ViolationType.java"

# Checks joint positions, velocities, accelerations, temperatures, currents
# against configured limits — produces SafetyViolation list per tick
touch "$JAVA_SRC/safety/SafetyEngine.java"

# Defines safety zones (cylindrical workspace boundary)
touch "$JAVA_SRC/safety/SafetyZone.java"

# Checks whether the end-effector position is within the safety zone
touch "$JAVA_SRC/safety/CollisionChecker.java"

# ─── Backend: alarm engine ────────────────────────────────────────────────────

# Converts SafetyViolations into Alarms with appropriate AlarmLevel
# Maintains active alarm list and alarm history
touch "$JAVA_SRC/alarm/AlarmEngine.java"

# ─── Backend: fault injection ─────────────────────────────────────────────────

# Enum: OVERCURRENT | OVERTEMPERATURE | ENCODER_FAILURE
#       COLLISION | COMMUNICATION_FAILURE
touch "$JAVA_SRC/fault/FaultType.java"

# Injects faults into the simulation:
# - overrides sensor readings
# - triggers alarms
# - forces emergency stop when critical
touch "$JAVA_SRC/fault/FaultInjector.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Orchestrates SafetyEngine + AlarmEngine + FaultInjector
# Runs safety checks on every simulation tick
# Triggers emergency stop when CRITICAL violation detected
touch "$JAVA_SRC/service/SafetyService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints:
#   GET  /api/safety/status          — current safety status + active violations
#   GET  /api/safety/alarms          — active alarm list
#   POST /api/safety/acknowledge     — acknowledge all active alarms
#   POST /api/fault/inject           — inject a fault { type, jointId }
#   POST /api/fault/clear            — clear all active faults
#   GET  /api/fault/events           — fault event history
touch "$JAVA_SRC/controller/SafetyController.java"
touch "$JAVA_SRC/controller/FaultController.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/safety/SafetyEngineTest.java"
touch "$TEST_SRC/safety/SafetyZoneTest.java"
touch "$TEST_SRC/safety/CollisionCheckerTest.java"
touch "$TEST_SRC/alarm/AlarmEngineTest.java"
touch "$TEST_SRC/fault/FaultInjectorTest.java"
touch "$TEST_SRC/service/SafetyServiceTest.java"
touch "$TEST_SRC/controller/SafetyControllerTest.java"
touch "$TEST_SRC/controller/FaultControllerTest.java"

# ─── Frontend: html ───────────────────────────────────────────────────────────

# Dedicated safety and fault simulation page
touch "$FRONTEND/safety.html"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for safety status panel, alarm list, fault injection buttons
touch "$FRONTEND/css/safety.css"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# Safety status panel: active violations, alarm list, emergency stop indicator
touch "$FRONTEND/js/safety.js"

# Fault injection UI: fault type buttons, active fault display, clear button
touch "$FRONTEND/js/fault.js"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────

touch "$FRONTEND/__tests__/safety.test.js"
touch "$FRONTEND/__tests__/fault.test.js"

echo ""
echo "=========================================="
echo " Phase 6 empty files created successfully"
echo "=========================================="
echo ""

find \
  "$JAVA_SRC/model/SafetyViolation.java" \
  "$JAVA_SRC/model/Alarm.java" \
  "$JAVA_SRC/model/FaultEvent.java" \
  "$JAVA_SRC/safety" \
  "$JAVA_SRC/alarm" \
  "$JAVA_SRC/fault" \
  "$JAVA_SRC/service/SafetyService.java" \
  "$JAVA_SRC/controller/SafetyController.java" \
  "$JAVA_SRC/controller/FaultController.java" \
  "$TEST_SRC/safety" \
  "$TEST_SRC/alarm" \
  "$TEST_SRC/fault" \
  "$TEST_SRC/service/SafetyServiceTest.java" \
  "$TEST_SRC/controller/SafetyControllerTest.java" \
  "$TEST_SRC/controller/FaultControllerTest.java" \
  "$FRONTEND/safety.html" \
  "$FRONTEND/css/safety.css" \
  "$FRONTEND/js/safety.js" \
  "$FRONTEND/js/fault.js" \
  "$FRONTEND/__tests__/safety.test.js" \
  "$FRONTEND/__tests__/fault.test.js" \
  | sort

echo ""