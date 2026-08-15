#!/bin/bash

# Phase 4 — Trajectory Planning
# Creates empty source files for Phase 4 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 4 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$JAVA_SRC/trajectory"
mkdir -p "$JAVA_SRC/motion"
mkdir -p "$TEST_SRC/trajectory"
mkdir -p "$TEST_SRC/motion"
mkdir -p "$TEST_SRC/controller"

# ─── Backend: model ───────────────────────────────────────────────────────────

# A single point on a trajectory: timestamp + joint angles
touch "$JAVA_SRC/model/TrajectoryPoint.java"

# Full planned trajectory: ordered list of TrajectoryPoints
touch "$JAVA_SRC/model/Trajectory.java"

# Request body for trajectory planning: target pose + duration + constraints
touch "$JAVA_SRC/model/TrajectoryRequest.java"

# ─── Backend: trajectory engine ───────────────────────────────────────────────

# Trapezoidal velocity profile generator
# Produces position/velocity/acceleration over time for one joint
touch "$JAVA_SRC/trajectory/TrapezoidalProfile.java"

# Trajectory planner: takes current pose + target pose + duration
# Returns a Trajectory (list of TrajectoryPoints)
touch "$JAVA_SRC/trajectory/TrajectoryPlanner.java"

# Validates trajectory against joint limits and velocity/acceleration caps
touch "$JAVA_SRC/trajectory/TrajectoryValidator.java"

# Utility: interpolates between TrajectoryPoints at a given timestamp
touch "$JAVA_SRC/trajectory/TrajectoryInterpolator.java"

# ─── Backend: motion controller ───────────────────────────────────────────────

# Executes a planned Trajectory through the SimulationEngine tick by tick
touch "$JAVA_SRC/motion/MotionController.java"

# Enum: IDLE | PLANNING | EXECUTING | COMPLETED | ABORTED
touch "$JAVA_SRC/motion/MotionStatus.java"

# Snapshot of the motion controller at a given instant
touch "$JAVA_SRC/motion/MotionState.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Orchestrates TrajectoryPlanner + MotionController
# Exposes plan() and execute() to the REST controller
touch "$JAVA_SRC/service/TrajectoryService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints:
#   POST /api/trajectory/plan     — plan trajectory, return TrajectoryPoints
#   POST /api/trajectory/execute  — plan + execute immediately
#   GET  /api/trajectory/state    — current motion state
#   POST /api/trajectory/abort    — abort ongoing motion
touch "$JAVA_SRC/controller/TrajectoryController.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/trajectory/TrapezoidalProfileTest.java"
touch "$TEST_SRC/trajectory/TrajectoryPlannerTest.java"
touch "$TEST_SRC/trajectory/TrajectoryValidatorTest.java"
touch "$TEST_SRC/trajectory/TrajectoryInterpolatorTest.java"
touch "$TEST_SRC/motion/MotionControllerTest.java"
touch "$TEST_SRC/service/TrajectoryServiceTest.java"
touch "$TEST_SRC/controller/TrajectoryControllerTest.java"

# ─── Frontend: html ───────────────────────────────────────────────────────────

# Dedicated trajectory planning page
touch "$FRONTEND/trajectory.html"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for trajectory planning panel and motion readout
touch "$FRONTEND/css/trajectory.css"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# Trajectory planning UI: target pose inputs + duration + constraints
touch "$FRONTEND/js/trajectory.js"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────

touch "$FRONTEND/__tests__/trajectory.test.js"

echo ""
echo "=========================================="
echo " Phase 4 empty files created successfully"
echo "=========================================="
echo ""

find \
  "$JAVA_SRC/model/TrajectoryPoint.java" \
  "$JAVA_SRC/model/Trajectory.java" \
  "$JAVA_SRC/model/TrajectoryRequest.java" \
  "$JAVA_SRC/trajectory" \
  "$JAVA_SRC/motion" \
  "$JAVA_SRC/service/TrajectoryService.java" \
  "$JAVA_SRC/controller/TrajectoryController.java" \
  "$TEST_SRC/trajectory" \
  "$TEST_SRC/motion" \
  "$TEST_SRC/service/TrajectoryServiceTest.java" \
  "$TEST_SRC/controller/TrajectoryControllerTest.java" \
  "$FRONTEND/trajectory.html" \
  "$FRONTEND/css/trajectory.css" \
  "$FRONTEND/js/trajectory.js" \
  "$FRONTEND/__tests__/trajectory.test.js" \
  | sort

echo ""