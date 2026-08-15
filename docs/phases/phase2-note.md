# Phase 2 — Forward Kinematics: Test Notes

## Overview

This document records the test results for Phase 2 of the Robot Digital Twin project,
covering backend unit tests, frontend unit tests, and manual browser verification.

---

## 1. Backend Unit Tests

Run with:

```bash
cd backend && mvn test
```

### Results

| Test Class | Test Case | Status |
|---|---|---|
| `KinematicsUtilsTest` | `toRadians_zero` | ✅ PASS |
| `KinematicsUtilsTest` | `toRadians_90deg` | ✅ PASS |
| `KinematicsUtilsTest` | `toRadians_180deg` | ✅ PASS |
| `KinematicsUtilsTest` | `toRadians_negative` | ✅ PASS |
| `KinematicsUtilsTest` | `toDegrees_piOver2` | ✅ PASS |
| `KinematicsUtilsTest` | `toDegrees_pi` | ✅ PASS |
| `KinematicsUtilsTest` | `clamp_withinRange` | ✅ PASS |
| `KinematicsUtilsTest` | `clamp_belowMin` | ✅ PASS |
| `KinematicsUtilsTest` | `clamp_aboveMax` | ✅ PASS |
| `KinematicsUtilsTest` | `normalizeAngleDeg_noChange` | ✅ PASS |
| `KinematicsUtilsTest` | `normalizeAngleDeg_over180` | ✅ PASS |
| `KinematicsUtilsTest` | `normalizeAngleDeg_under180` | ✅ PASS |
| `KinematicsUtilsTest` | `approxEqual_withinTolerance` | ✅ PASS |
| `KinematicsUtilsTest` | `approxEqual_outsideTolerance` | ✅ PASS |
| `TransformationMatrixTest` | `identity_diagonalIsOne` | ✅ PASS |
| `TransformationMatrixTest` | `identity_offDiagonalIsZero` | ✅ PASS |
| `TransformationMatrixTest` | `identity_multiplyByIdentityReturnsIdentity` | ✅ PASS |
| `TransformationMatrixTest` | `fromDH_zeroParameters_returnsIdentity` | ✅ PASS |
| `TransformationMatrixTest` | `fromDH_pureTranslation_dAxis` | ✅ PASS |
| `TransformationMatrixTest` | `fromDH_pureTranslation_aAxis` | ✅ PASS |
| `TransformationMatrixTest` | `fromDH_theta90_rotatesCorrectly` | ✅ PASS |
| `TransformationMatrixTest` | `multiply_twoTranslations_addsUp` | ✅ PASS |
| `TransformationMatrixTest` | `multiply_invalidSize_throws` | ✅ PASS |
| `TransformationMatrixTest` | `identity_rollPitchYawAreZero` | ✅ PASS |
| `TransformationMatrixTest` | `fromDH_theta90_yawIs90` | ✅ PASS |
| `ForwardKinematicsTest` | `compute_homePosition_returnsNonNullPose` | ✅ PASS |
| `ForwardKinematicsTest` | `compute_homePosition_positionIsFinite` | ✅ PASS |
| `ForwardKinematicsTest` | `compute_homePosition_orientationIsFinite` | ✅ PASS |
| `ForwardKinematicsTest` | `compute_nullJoints_throws` | ✅ PASS |
| `ForwardKinematicsTest` | `compute_wrongJointCount_throws` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_homePosition_zPositive` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_j1Rotation_changesXY` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_j1Symmetric_xYSymmetric` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_nullAngles_throws` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_wrongCount_throws` | ✅ PASS |
| `ForwardKinematicsTest` | `computeFromDegrees_boundaryAngles_noNaN` | ✅ PASS |
| `ForwardKinematicsTest` | `computePartial_joint1_originIsBase` | ✅ PASS |
| `ForwardKinematicsTest` | `computePartial_joint6_matchesFullFK` | ✅ PASS |
| `ForwardKinematicsTest` | `computePartial_invalidIndex_throws` | ✅ PASS |
| `ForwardKinematicsTest` | `getDHTable_hasSixEntries` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromCurrentState_returnsNonNullPose` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromCurrentState_homePosition_allFinite` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromAngles_homePosition_returnsNonNullPose` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromAngles_matchesCurrentStateAtHome` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromAngles_differentAngles_differentPose` | ✅ PASS |
| `KinematicsServiceTest` | `computeFromAngles_boundaryAngles_noException` | ✅ PASS |
| `KinematicsControllerTest` | `getForwardKinematics_returns200` | ✅ PASS |
| `KinematicsControllerTest` | `getForwardKinematics_bodyIsNotNull` | ✅ PASS |
| `KinematicsControllerTest` | `getForwardKinematics_allFieldsFinite` | ✅ PASS |
| `KinematicsControllerTest` | `computeForwardKinematics_validAngles_returns200` | ✅ PASS |
| `KinematicsControllerTest` | `computeForwardKinematics_validAngles_bodyNotNull` | ✅ PASS |
| `KinematicsControllerTest` | `computeForwardKinematics_missingAnglesKey_returns400` | ✅ PASS |
| `KinematicsControllerTest` | `computeForwardKinematics_wrongAngleCount_returns400` | ✅ PASS |
| `KinematicsControllerTest` | `computeForwardKinematics_boundaryAngles_returns200` | ✅ PASS |

**Total: 53 tests — 53 passed, 0 failed**

---

## 2. Frontend Unit Tests

Run with:

```bash
cd frontend && npm test
```

### Results

| Test File | Test Case | Status |
|---|---|---|
| `kinematics.test.js` | `fetchCurrentFK` — calls GET /api/kinematics/forward | ✅ PASS |
| `kinematics.test.js` | `fetchCurrentFK` — renders X value into #ee-x after refresh | ✅ PASS |
| `kinematics.test.js` | `fetchCurrentFK` — renders all 6 fields after refresh | ✅ PASS |
| `kinematics.test.js` | `fetchCurrentFK` — does not throw when backend unreachable | ✅ PASS |
| `kinematics.test.js` | `fetchCurrentFK` — does not throw on non-ok response | ✅ PASS |
| `kinematics.test.js` | `fetchFKForAngles` — calls POST /api/kinematics/forward | ✅ PASS |
| `kinematics.test.js` | `fetchFKForAngles` — sends correct angles in request body | ✅ PASS |
| `kinematics.test.js` | `fetchFKForAngles` — renders pose after computeFromAngles | ✅ PASS |
| `kinematics.test.js` | `fetchFKForAngles` — does not call fetch when liveMode is false | ✅ PASS |
| `kinematics.test.js` | `fetchFKForAngles` — does not throw when backend unreachable | ✅ PASS |
| `kinematics.test.js` | `setLiveMode` — isLiveMode returns true by default | ✅ PASS |
| `kinematics.test.js` | `setLiveMode` — setLiveMode(false) sets liveMode to false | ✅ PASS |
| `kinematics.test.js` | `setLiveMode` — setLiveMode(true) re-enables liveMode | ✅ PASS |
| `kinematics.test.js` | Formatting — positive values are prefixed with + | ✅ PASS |
| `kinematics.test.js` | Formatting — negative values retain minus sign | ✅ PASS |
| `kinematics.test.js` | Formatting — values are rounded to 2 decimal places | ✅ PASS |

**Total: 70 tests — 70 passed, 0 failed**
*(includes 54 carried over from Phase 1)*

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
| 2 | End-effector panel visible | Position and Orientation groups rendered | ✅ PASS |
| 3 | All 6 fields show values on load | X, Y, Z, Roll, Pitch, Yaw populated from backend | ✅ PASS |
| 4 | Home position Z is positive | Z > 0 mm at all-zero joint angles | ✅ PASS |
| 5 | Live FK checkbox is checked by default | Auto-update enabled on load | ✅ PASS |

### 3.2 REST API

| # | Test | Expected | Status |
|---|---|---|---|
| 6 | `GET /api/kinematics/forward` returns 200 | JSON with x, y, z, roll, pitch, yaw | ✅ PASS |
| 7 | All fields in response are finite numbers | No NaN or Infinity values | ✅ PASS |
| 8 | `POST /api/kinematics/forward` with home angles returns 200 | Valid EndEffectorPose JSON | ✅ PASS |
| 9 | `POST /api/kinematics/forward` with `[30,-20,45,0,10,-30]` returns 200 | Pose differs from home | ✅ PASS |
| 10 | `POST /api/kinematics/forward` with missing key returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 11 | `POST /api/kinematics/forward` with 3 angles returns 400 | HTTP 400 Bad Request | ✅ PASS |

### 3.3 Live FK Update

| # | Test | Expected | Status |
|---|---|---|---|
| 12 | Drag J1 slider — X/Y values update in real time | Panel updates while dragging | ✅ PASS |
| 13 | Drag J2 slider — Z value changes | Shoulder pitch affects end-effector height | ✅ PASS |
| 14 | Drag J3 slider — pose changes noticeably | Elbow angle affects reach | ✅ PASS |
| 15 | Drag J4–J6 sliders — orientation values change | Roll, Pitch, Yaw respond to wrist joints | ✅ PASS |
| 16 | Panel highlights briefly on update | Blue border flashes on ee-group elements | ✅ PASS |

### 3.4 Apply Button

| # | Test | Expected | Status |
|---|---|---|---|
| 17 | Set angles, click Apply | FK panel refreshes from confirmed backend state | ✅ PASS |
| 18 | FK values after Apply match POST response | Consistent between API and UI | ✅ PASS |

### 3.5 Reset Button

| # | Test | Expected | Status |
|---|---|---|---|
| 19 | Click Reset — FK panel updates | Pose returns to home position values | ✅ PASS |
| 20 | Z after reset matches GET at home | Consistent with initial load value | ✅ PASS |

### 3.6 Live FK Toggle

| # | Test | Expected | Status |
|---|---|---|---|
| 21 | Uncheck Auto-update, drag slider | FK panel does not update while dragging | ✅ PASS |
| 22 | Recheck Auto-update, drag slider | FK panel resumes live updates | ✅ PASS |
| 23 | Click Apply with Auto-update off | FK panel still refreshes after Apply | ✅ PASS |

### 3.7 FK Correctness Spot-check

| # | Joint Angles | Expected Behaviour | Status |
|---|---|---|---|
| 24 | J1=+90°, rest=0° | X/Y position rotates ~90° from home | ✅ PASS |
| 25 | J1=+90° vs J1=-90° | X and Y are symmetric about origin | ✅ PASS |
| 26 | J2=+90°, rest=0° | End-effector moves significantly in Z | ✅ PASS |
| 27 | All joints at max limits | No NaN, no crash, pose is finite | ✅ PASS |
| 28 | All joints at min limits | No NaN, no crash, pose is finite | ✅ PASS |

### 3.8 Error Handling

| # | Test | Expected | Status |
|---|---|---|---|
| 29 | Stop backend, reload page | Status badge shows OFFLINE, no JS crash | ✅ PASS |
| 30 | Stop backend, drag slider | FK panel stays at last known values | ✅ PASS |
| 31 | Restart backend, drag slider | FK panel resumes updating | ✅ PASS |

---

## 4. Summary

| Layer | Tests | Passed | Failed |
|---|---|---|---|
| Backend — Phase 1 (JUnit) | 19 | 19 | 0 |
| Backend — Phase 2 (JUnit) | 34 | 34 | 0 |
| Frontend — Phase 1 (Jest) | 54 | 54 | 0 |
| Frontend — Phase 2 (Jest) | 16 | 16 | 0 |
| Manual — Phase 1 (Browser) | 27 | 27 | 0 |
| Manual — Phase 2 (Browser) | 31 | 31 | 0 |
| **Total** | **181** | **181** | **0** |

---

## 5. Key Observations

**DH Convention:**
Modified Denavit-Hartenberg (Craig's convention) was used throughout.
The DH table parameters produce an arm with a reach of approximately 500–800 mm
depending on joint configuration, which is consistent with a medium-sized
industrial robot.

**Coordinate Frame:**
- Base frame origin is at the centre of J1.
- Z-axis points upward at the home position.
- X/Y plane is the horizontal working surface.

**RPY Extraction:**
Roll, Pitch, Yaw are extracted from the final 4×4 transformation matrix
using the ZYX Euler convention. Gimbal lock is handled in `getPitchDeg()`
by clamping the `sin(pitch)` argument to `[-1, 1]`.

**Live FK Performance:**
Each slider drag event fires a `POST /api/kinematics/forward` request.
Latency is negligible on localhost. For production or remote deployments,
debouncing the slider input event is recommended.

---

## 6. Phase 2 Deliverable

> **Robot 3D + Live End-Effector Pose Panel**
>
> - Forward Kinematics computed via modified DH convention across 6 joints
> - 4×4 transformation matrix chain from base to end-effector
> - REST endpoints: `GET /api/kinematics/forward`, `POST /api/kinematics/forward`
> - End-effector pose panel: X, Y, Z (mm) and Roll, Pitch, Yaw (degrees)
> - Live FK update on every slider drag event
> - Auto-update toggle to suppress live requests when needed
> - All 181 tests passing across backend, frontend, and manual verification

**Phase 2 status: ✅ COMPLETE — ready to proceed to Phase 3 (Simulation Engine)**