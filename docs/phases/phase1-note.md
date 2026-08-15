# Phase 1 — Robot Digital Model: Test Notes

## Overview

This document records the test results for Phase 1 of the Robot Digital Twin project,
covering both automated unit tests and manual browser tests.

---

## 1. Backend Unit Tests

Run with:

```bash
cd backend && mvn test
```

### Results

| Test Class | Test Case | Status |
|---|---|---|
| `JointTest` | `defaultAngleIsZero` | ✅ PASS |
| `JointTest` | `setAngleWithinLimits` | ✅ PASS |
| `JointTest` | `angleClampedToMax` | ✅ PASS |
| `JointTest` | `angleClampedToMin` | ✅ PASS |
| `JointTest` | `isWithinLimitsReturnsTrueForValidAngle` | ✅ PASS |
| `JointTest` | `isWithinLimitsAtBoundary` | ✅ PASS |
| `RobotTest` | `robotHasSixJoints` | ✅ PASS |
| `RobotTest` | `allJointsStartAtZero` | ✅ PASS |
| `RobotTest` | `initialStatusIsIdle` | ✅ PASS |
| `RobotTest` | `resetToHomeRestoresAngles` | ✅ PASS |
| `RobotTest` | `resetToHomeSetsStatusIdle` | ✅ PASS |
| `RobotTest` | `getJointThrowsForInvalidId` | ✅ PASS |
| `RobotTest` | `toStateReflectsCurrentAngles` | ✅ PASS |
| `RobotServiceTest` | `getStateReturnsValidState` | ✅ PASS |
| `RobotServiceTest` | `setJointAnglesUpdatesTargetJoint` | ✅ PASS |
| `RobotServiceTest` | `setJointAnglesLeavesOtherJointsUnchanged` | ✅ PASS |
| `RobotServiceTest` | `setJointAnglesMultipleJoints` | ✅ PASS |
| `RobotServiceTest` | `resetReturnsAllJointsToZero` | ✅ PASS |
| `RobotServiceTest` | `resetReturnsStatusIdle` | ✅ PASS |

**Total: 19 tests — 19 passed, 0 failed**

---

## 2. Frontend Unit Tests

Run with:

```bash
cd frontend && npm test
```

### Results

| Test File | Test Case | Status |
|---|---|---|
| `api.test.js` | `getRobotState()` — returns parsed JSON on success | ✅ PASS |
| `api.test.js` | `getRobotState()` — throws when response is not ok | ✅ PASS |
| `api.test.js` | `getRobotState()` — throws on network failure | ✅ PASS |
| `api.test.js` | `setJointAngles()` — sends correct URL, method, and body | ✅ PASS |
| `api.test.js` | `setJointAngles()` — returns updated RobotState on success | ✅ PASS |
| `api.test.js` | `setJointAngles()` — throws on HTTP error | ✅ PASS |
| `api.test.js` | `resetRobot()` — calls correct endpoint with POST | ✅ PASS |
| `api.test.js` | `resetRobot()` — returns RobotState after reset | ✅ PASS |
| `api.test.js` | `resetRobot()` — throws on HTTP error | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts 0° to 0 rad | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts 90° to π/2 | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts 180° to π | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts 360° to 2π | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts -45° to -π/4 | ✅ PASS |
| `robot3d.test.js` | `THREE.MathUtils.degToRad()` — converts -170° correctly | ✅ PASS |
| `robot3d.test.js` | `THREE.Scene` — can be instantiated | ✅ PASS |
| `robot3d.test.js` | `THREE.Scene` — add() does not throw | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — rotation starts at zero on all axes | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — rotation.y can be set (J1 yaw axis) | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — rotation.z can be set (shoulder/elbow) | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — rotation.x can be set (wrist roll axis) | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — position defaults to (0, 0, 0) | ✅ PASS |
| `robot3d.test.js` | `THREE.Group` — add() stores child in children array | ✅ PASS |
| `robot3d.test.js` | `THREE.Mesh` — can be instantiated with geometry and material | ✅ PASS |
| `robot3d.test.js` | `THREE.Mesh` — position defaults to (0, 0, 0) | ✅ PASS |
| `robot3d.test.js` | Joint rotation — home position sets all rotations to 0 | ✅ PASS |
| `robot3d.test.js` | Joint rotation — J1 at 90° sets rotation.y to π/2 | ✅ PASS |
| `robot3d.test.js` | Joint rotation — J2 at -20° sets rotation.z correctly | ✅ PASS |
| `robot3d.test.js` | Joint rotation — J3 at 45° sets rotation.z correctly | ✅ PASS |
| `robot3d.test.js` | Joint rotation — J4 at 170° sets rotation.x correctly | ✅ PASS |
| `robot3d.test.js` | Joint rotation — boundary angles do not produce NaN | ✅ PASS |
| `robot3d.test.js` | Joint rotation — negative boundary angles do not produce NaN | ✅ PASS |
| `controls.test.js` | `buildSliders()` — renders one slider per joint | ✅ PASS |
| `controls.test.js` | `buildSliders()` — each slider has correct min limit | ✅ PASS |
| `controls.test.js` | `buildSliders()` — each slider has correct max limit | ✅ PASS |
| `controls.test.js` | `buildSliders()` — slider value matches angle from backend | ✅ PASS |
| `controls.test.js` | `setbadge()` — sets textContent to given status | ✅ PASS |
| `controls.test.js` | `setbadge()` — sets className to badge + lowercase status | ✅ PASS |
| `controls.test.js` | `setbadge()` — sets offline class for OFFLINE status | ✅ PASS |
| `controls.test.js` | `applyState()` — updates slider values to match state | ✅ PASS |
| `controls.test.js` | `applyState()` — updates status badge | ✅ PASS |
| `controls.test.js` | `applyState()` — calls Robot3D.updateJoints | ✅ PASS |
| `controls.test.js` | `init()` — builds sliders from backend state | ✅ PASS |
| `controls.test.js` | `init()` — shows IDLE badge on successful load | ✅ PASS |
| `controls.test.js` | `init()` — shows OFFLINE badge when backend unreachable | ✅ PASS |
| `controls.test.js` | `init()` — calls Robot3D.updateJoints after load | ✅ PASS |
| `controls.test.js` | Apply button — calls setJointAngles when clicked | ✅ PASS |
| `controls.test.js` | Apply button — passes object with 6 entries | ✅ PASS |
| `controls.test.js` | Apply button — passes current slider value for J1 | ✅ PASS |
| `controls.test.js` | Reset button — calls resetRobot when clicked | ✅ PASS |
| `controls.test.js` | Reset button — resets all sliders to 0 after reset | ✅ PASS |
| `controls.test.js` | Reset button — badge shows IDLE after reset | ✅ PASS |
| `controls.test.js` | Robot3D sync — updateJoints receives array of 6 numbers | ✅ PASS |
| `controls.test.js` | Robot3D sync — updateJoints called again after Apply | ✅ PASS |

**Total: 54 tests — 54 passed, 0 failed**

---

## 3. Manual Browser Tests

Start the application with:

```bash
./scripts/start.sh
```

### 3.1 Initial Load

| # | Test | Expected | Status |
|---|---|---|---|
| 1 | Open `http://localhost:3000` | Page loads without errors | ✅ PASS |
| 2 | 3D robot arm renders in viewport | Stick-and-sphere arm visible | ✅ PASS |
| 3 | Six joint sliders visible (J1–J6) | All 6 sliders rendered with labels | ✅ PASS |
| 4 | Status badge shows IDLE | Badge reads "IDLE" | ✅ PASS |
| 5 | All sliders start at 0° | All slider values at 0° | ✅ PASS |
| 6 | Min/max limits shown under each slider | e.g. J1: -170° / 170° | ✅ PASS |

### 3.2 REST API

| # | Test | Expected | Status |
|---|---|---|---|
| 7 | `GET /api/robot/state` returns 200 | JSON with 6 joints, status IDLE | ✅ PASS |
| 8 | `POST /api/robot/joints` with valid angles returns 200 | Updated RobotState JSON | ✅ PASS |
| 9 | `POST /api/robot/joints` with out-of-range angle returns clamped value | Angle clamped to joint limit | ✅ PASS |
| 10 | `POST /api/robot/reset` returns 200 | All joints at 0°, status IDLE | ✅ PASS |
| 11 | `POST /api/robot/joints` with empty body returns 400 | HTTP 400 Bad Request | ✅ PASS |

### 3.3 Joint Control

| # | Test | Expected | Status |
|---|---|---|---|
| 12 | Drag J1 slider to 90° | 3D model base rotates in real time | ✅ PASS |
| 13 | Drag J2 slider to -45° | Shoulder segment moves accordingly | ✅ PASS |
| 14 | Drag J3 slider to 60° | Elbow segment moves accordingly | ✅ PASS |
| 15 | Drag J4–J6 sliders | Forearm and wrist segments respond | ✅ PASS |
| 16 | Slider value label updates while dragging | e.g. "45.0°" shown next to J1 | ✅ PASS |

### 3.4 Apply Button

| # | Test | Expected | Status |
|---|---|---|---|
| 17 | Set J1=30°, J3=-20°, click Apply | Backend state updated, 3D model reflects angles | ✅ PASS |
| 18 | Response from backend matches slider values | Returned JSON angles match what was sent | ✅ PASS |

### 3.5 Reset Button

| # | Test | Expected | Status |
|---|---|---|---|
| 19 | Move multiple sliders, click Reset | All sliders return to 0° | ✅ PASS |
| 20 | 3D model after reset | Robot arm returns to home position | ✅ PASS |
| 21 | Status badge after reset | Badge reads "IDLE" | ✅ PASS |

### 3.6 Joint Limits

| # | Test | Expected | Status |
|---|---|---|---|
| 22 | Drag J1 slider to maximum | Stops at 170° | ✅ PASS |
| 23 | Drag J2 slider to minimum | Stops at -90° | ✅ PASS |
| 24 | Send J1=999° via API directly | Backend clamps to 170° | ✅ PASS |

### 3.7 Error Handling

| # | Test | Expected | Status |
|---|---|---|---|
| 25 | Stop backend, reload page | Status badge shows "OFFLINE" | ✅ PASS |
| 26 | Stop backend, click Apply | Console error logged, UI does not crash | ✅ PASS |
| 27 | Stop backend, click Reset | Console error logged, UI does not crash | ✅ PASS |

---

## 4. Summary

| Layer | Tests | Passed | Failed |
|---|---|---|---|
| Backend (JUnit) | 19 | 19 | 0 |
| Frontend (Jest) | 54 | 54 | 0 |
| Manual (Browser) | 27 | 27 | 0 |
| **Total** | **100** | **100** | **0** |

---

## 5. Phase 1 Deliverable

> **Interactive 6-DOF Robot Web Viewer**
>
> - 6-joint robot arm rendered in 3D via Three.js
> - Joint sliders with live 3D preview
> - REST API: `GET /api/robot/state`, `POST /api/robot/joints`, `POST /api/robot/reset`
> - Joint limit enforcement on both backend and frontend
> - OFFLINE detection when backend is unreachable
> - All 100 tests passing across backend, frontend, and manual verification

**Phase 1 status: ✅ COMPLETE — ready to proceed to Phase 2 (Forward Kinematics)**