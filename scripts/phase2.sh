#!/bin/bash

# Phase 2 — Forward Kinematics
# Creates empty source files for Phase 2 backend and frontend.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 2 — Creating empty source files"
echo "=========================================="

# ─── Backend: new directories ─────────────────────────────────────────────────
mkdir -p "$TEST_SRC/kinematics"
mkdir -p "$TEST_SRC/controller"

# ─── Backend: model ───────────────────────────────────────────────────────────

# DH parameters for each joint (a, d, alpha, theta offset)
touch "$JAVA_SRC/model/DHParameters.java"

# End-effector pose: X, Y, Z, Roll, Pitch, Yaw
touch "$JAVA_SRC/model/EndEffectorPose.java"

# ─── Backend: kinematics engine ───────────────────────────────────────────────

# 4x4 homogeneous transformation matrix operations
touch "$JAVA_SRC/kinematics/TransformationMatrix.java"

# Forward kinematics: joint angles → end-effector pose via DH convention
touch "$JAVA_SRC/kinematics/ForwardKinematics.java"

# Inverse kinematics: end-effector pose → joint angles (Phase 4, stub for now)
touch "$JAVA_SRC/kinematics/InverseKinematics.java"

# Shared math utilities (deg/rad, matrix print, clamp)
touch "$JAVA_SRC/kinematics/KinematicsUtils.java"

# ─── Backend: service ─────────────────────────────────────────────────────────

# Kinematics service: wraps FK/IK and exposes to controller
touch "$JAVA_SRC/service/KinematicsService.java"

# ─── Backend: controller ──────────────────────────────────────────────────────

# REST endpoints for kinematics:
#   GET  /api/kinematics/forward   — compute FK from current joint state
#   POST /api/kinematics/forward   — compute FK from provided joint angles
touch "$JAVA_SRC/controller/KinematicsController.java"

# ─── Backend: unit tests ──────────────────────────────────────────────────────

touch "$TEST_SRC/kinematics/TransformationMatrixTest.java"
touch "$TEST_SRC/kinematics/ForwardKinematicsTest.java"
touch "$TEST_SRC/kinematics/KinematicsUtilsTest.java"
touch "$TEST_SRC/service/KinematicsServiceTest.java"
touch "$TEST_SRC/controller/KinematicsControllerTest.java"

# ─── Frontend: js ─────────────────────────────────────────────────────────────

# Fetches FK result from backend and renders end-effector pose panel
touch "$FRONTEND/js/kinematics.js"

# ─── Frontend: css ────────────────────────────────────────────────────────────

# Styles for the end-effector pose readout panel
touch "$FRONTEND/css/kinematics.css"

# ─── Frontend: unit tests ─────────────────────────────────────────────────────
touch "$FRONTEND/__tests__/kinematics.test.js"

echo ""
echo "=========================================="
echo " Phase 2 empty files created successfully"
echo "=========================================="
echo ""

# Print created files
find \
  "$JAVA_SRC/model/DHParameters.java" \
  "$JAVA_SRC/model/EndEffectorPose.java" \
  "$JAVA_SRC/kinematics" \
  "$JAVA_SRC/service/KinematicsService.java" \
  "$JAVA_SRC/controller/KinematicsController.java" \
  "$TEST_SRC/kinematics" \
  "$TEST_SRC/service/KinematicsServiceTest.java" \
  "$TEST_SRC/controller/KinematicsControllerTest.java" \
  "$FRONTEND/js/kinematics.js" \
  "$FRONTEND/css/kinematics.css" \
  "$FRONTEND/__tests__/kinematics.test.js" \
  | sort

echo ""