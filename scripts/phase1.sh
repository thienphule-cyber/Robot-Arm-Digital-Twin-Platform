#!/bin/bash

# Phase 1 — Robot Digital Model
# Creates empty source files and directories for Phase 1.
# Run from the robot-digital-twin/ root directory.

set -e

JAVA_SRC="backend/src/main/java/com/robotdigitaltwin"
TEST_SRC="backend/src/test/java/com/robotdigitaltwin"
FRONTEND="frontend"

echo "=========================================="
echo " Phase 1 — Creating empty source files"
echo "=========================================="

# ─── Backend: test directories (not created by create_structure.sh) ──────────
mkdir -p "$TEST_SRC/model"
mkdir -p "$TEST_SRC/service"

# ─── Backend: source files ────────────────────────────────────────────────────
touch "$JAVA_SRC/RobotDigitalTwinApplication.java"

touch "$JAVA_SRC/config/AppConfig.java"

touch "$JAVA_SRC/model/Joint.java"
touch "$JAVA_SRC/model/RobotState.java"
touch "$JAVA_SRC/model/Robot.java"

touch "$JAVA_SRC/service/RobotService.java"

touch "$JAVA_SRC/controller/RobotController.java"

# ─── Backend: test files ──────────────────────────────────────────────────────
touch "$TEST_SRC/model/JointTest.java"
touch "$TEST_SRC/model/RobotTest.java"
touch "$TEST_SRC/service/RobotServiceTest.java"

# ─── Backend: config ──────────────────────────────────────────────────────────
touch "backend/pom.xml"
touch "backend/src/main/resources/application.properties"

# ─── Frontend: source files ───────────────────────────────────────────────────
touch "$FRONTEND/index.html"
touch "$FRONTEND/css/main.css"
touch "$FRONTEND/js/api.js"
touch "$FRONTEND/js/robot3d.js"
touch "$FRONTEND/js/controls.js"

echo ""
echo "=========================================="
echo " Phase 1 empty files created successfully"
echo "=========================================="
echo ""
find backend/src frontend/index.html frontend/css/main.css \
     frontend/js/api.js frontend/js/robot3d.js frontend/js/controls.js \
     backend/pom.xml \
     | sort
echo ""