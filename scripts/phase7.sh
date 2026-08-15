#!/bin/bash

# Phase 7 — Data Logging + Analytics
# Creates empty source files for Phase 7 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 7 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$JAVA_SRC/logging"
mkdir -p "$JAVA_SRC/analytics"
mkdir -p "$JAVA_SRC/repository"
mkdir -p "$TEST_SRC/logging"
mkdir -p "$TEST_SRC/analytics"
mkdir -p "$TEST_SRC/repository"
mkdir -p "$TEST_SRC/controller"

# ─── Backend: model ───────────────────────────────────────────────────────────

# One persisted row of joint state per simulation tick
touch "$JAVA_SRC/model/JointMeasurement.java"

# One persisted simulation session record
touch "$JAVA_SRC/model/SimulationSession.java"

# One persisted motion command record
touch "$JAVA_SRC/model/MotionCommandRecord.java"

# Analytics result: aggregated statistics over a session or time range
touch "$JAVA_SRC/model/AnalyticsReport.java"

# Per-joint analytics: min/max/avg for position, velocity, temperature, current
touch "$JAVA_SRC/model/JointAnalytics.java"

# ─── Backend: logging ─────────────────────────────────────────────────────────

# Receives TelemetrySnapshot on every tick and writes to in-memory store
# (PostgreSQL wired in later — in-memory list sufficient for Phase 7 demo)
touch "$JAVA_SRC/logging/DataLogger.java"

# Maintains the current SimulationSession lifecycle (open/close/reset)
touch "$JAVA_SRC/logging/SessionManager.java"

# ─── Backend: analytics engine ────────────────────────────────────────────────

# Computes aggregated statistics from logged JointMeasurements
# Produces AnalyticsReport + per-joint JointAnalytics
touch "$JAVA_SRC/analytics/AnalyticsEngine.java"

# Utility: running min/max/avg/count accumulator for one metric
touch "$JAVA_SRC/analytics/MetricAccumulator.java"

# ─── Backend: repository (in-memory, PostgreSQL-ready interface) ──────────────

# In-memory store for JointMeasurements — swap for JPA repo in prod
touch "$JAVA_SRC/repository/MeasurementStore.java"

# In-memory store for SimulationSessions
touch "$JAVA_SRC/repository/SessionStore.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Orchestrates DataLogger + SessionManager + AnalyticsEngine
# Exposes logging controls and analytics queries to the REST controller
touch "$JAVA_SRC/service/AnalyticsService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints:
#   GET  /api/analytics/report         — full analytics report for current session
#   GET  /api/analytics/sessions       — list of all recorded sessions
#   GET  /api/analytics/sessions/{id}  — report for a specific session
#   POST /api/analytics/session/start  — start a new logging session
#   POST /api/analytics/session/stop   — stop and finalise current session
#   POST /api/analytics/session/reset  — clear current session data
#   GET  /api/analytics/measurements   — raw measurements for current session
touch "$JAVA_SRC/controller/AnalyticsController.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/logging/DataLoggerTest.java"
touch "$TEST_SRC/logging/SessionManagerTest.java"
touch "$TEST_SRC/analytics/AnalyticsEngineTest.java"
touch "$TEST_SRC/analytics/MetricAccumulatorTest.java"
touch "$TEST_SRC/repository/MeasurementStoreTest.java"
touch "$TEST_SRC/repository/SessionStoreTest.java"
touch "$TEST_SRC/service/AnalyticsServiceTest.java"
touch "$TEST_SRC/controller/AnalyticsControllerTest.java"

# ─── Frontend: html ───────────────────────────────────────────────────────────

# Dedicated analytics dashboard page
touch "$FRONTEND/analytics.html"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for analytics dashboard: session cards, stat grids, chart panels
touch "$FRONTEND/css/analytics.css"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# Analytics dashboard: fetches AnalyticsReport and renders stat cards + charts
touch "$FRONTEND/js/analytics.js"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────

touch "$FRONTEND/__tests__/analytics.test.js"

echo ""
echo "=========================================="
echo " Phase 7 empty files created successfully"
echo "=========================================="
echo ""

find \
  "$JAVA_SRC/model/JointMeasurement.java" \
  "$JAVA_SRC/model/SimulationSession.java" \
  "$JAVA_SRC/model/MotionCommandRecord.java" \
  "$JAVA_SRC/model/AnalyticsReport.java" \
  "$JAVA_SRC/model/JointAnalytics.java" \
  "$JAVA_SRC/logging" \
  "$JAVA_SRC/analytics" \
  "$JAVA_SRC/repository" \
  "$JAVA_SRC/service/AnalyticsService.java" \
  "$JAVA_SRC/controller/AnalyticsController.java" \
  "$TEST_SRC/logging" \
  "$TEST_SRC/analytics" \
  "$TEST_SRC/repository" \
  "$TEST_SRC/service/AnalyticsServiceTest.java" \
  "$TEST_SRC/controller/AnalyticsControllerTest.java" \
  "$FRONTEND/analytics.html" \
  "$FRONTEND/css/analytics.css" \
  "$FRONTEND/js/analytics.js" \
  "$FRONTEND/__tests__/analytics.test.js" \
  | sort

echo ""