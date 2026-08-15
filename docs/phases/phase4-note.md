# Phase 4 — Trajectory Planning: Test Notes

## Overview

This document records the test results for Phase 4 of the Robot Digital Twin project,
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
| `TrapezoidalProfileTest` | `position_atStart_returnsStartAngle` | ✅ PASS |
| `TrapezoidalProfileTest` | `position_atEnd_returnsEndAngle` | ✅ PASS |
| `TrapezoidalProfileTest` | `position_noDisplacement_returnsStartAngle` | ✅ PASS |
| `TrapezoidalProfileTest` | `position_negativeDisplacement_movesNegative` | ✅ PASS |
| `TrapezoidalProfileTest` | `position_nonZeroStart_offsetsCorrectly` | ✅ PASS |
| `TrapezoidalProfileTest` | `position_midpoint_betweenStartAndEnd` | ✅ PASS |
| `TrapezoidalProfileTest` | `velocity_atStart_isZero` | ✅ PASS |
| `TrapezoidalProfileTest` | `velocity_atEnd_isZero` | ✅ PASS |
| `TrapezoidalProfileTest` | `velocity_duringCruise_equalsMaxVelocity` | ✅ PASS |
| `TrapezoidalProfileTest` | `velocity_noDisplacement_isZero` | ✅ PASS |
| `TrapezoidalProfileTest` | `acceleration_atStart_isPositive` | ✅ PASS |
| `TrapezoidalProfileTest` | `acceleration_atEnd_isNegative` | ✅ PASS |
| `TrapezoidalProfileTest` | `acceleration_noDisplacement_isZero` | ✅ PASS |
| `TrapezoidalProfileTest` | `getters_returnConfiguredValues` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_returnsNonNullTrajectory` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_trajectoryHasPoints` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_firstPointTimestampIsZero` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_lastPointTimestampEqualsDuration` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_firstPointAnglesMatchStart` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_lastPointAnglesMatchTarget` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_durationStoredCorrectly` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_pointCountStoredCorrectly` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_nullStartAngles_throws` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_nullTargetAngles_throws` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_zeroDuration_throws` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_wrongStartLength_throws` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_pointsAreMonotonicallyIncreasing` | ✅ PASS |
| `TrajectoryPlannerTest` | `plan_noMotion_stillHasPoints` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_normalTrajectory_isValid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_nullTrajectory_isInvalid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_emptyPoints_isInvalid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_angleOutsideJointLimit_isInvalid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_velocityExceedsLimit_isInvalid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_accelerationExceedsLimit_isInvalid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_violationsListIsEmpty_whenValid` | ✅ PASS |
| `TrajectoryValidatorTest` | `validate_customLimits_appliedCorrectly` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_atStart_returnsFirstPoint` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_atEnd_returnsLastPoint` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_beforeStart_returnsFirstPoint` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_afterEnd_returnsLastPoint` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_midpoint_anglesBetweenStartAndEnd` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_nullTrajectory_throws` | ✅ PASS |
| `TrajectoryInterpolatorTest` | `interpolate_emptyTrajectory_throws` | ✅ PASS |
| `MotionControllerTest` | `initialStatus_isIdle` | ✅ PASS |
| `MotionControllerTest` | `initialProgress_isZero` | ✅ PASS |
| `MotionControllerTest` | `load_validTrajectory_statusBecomesExecuting` | ✅ PASS |
| `MotionControllerTest` | `load_nullTrajectory_throws` | ✅ PASS |
| `MotionControllerTest` | `load_emptyTrajectory_throws` | ✅ PASS |
| `MotionControllerTest` | `tick_whenNotExecuting_throws` | ✅ PASS |
| `MotionControllerTest` | `tick_advancesCurrentIndex` | ✅ PASS |
| `MotionControllerTest` | `tick_updatesJointAngles` | ✅ PASS |
| `MotionControllerTest` | `tick_throughAllPoints_completesMotion` | ✅ PASS |
| `MotionControllerTest` | `abort_statusBecomesAborted` | ✅ PASS |
| `MotionControllerTest` | `getMotionState_returnsNonNull` | ✅ PASS |
| `MotionControllerTest` | `getMotionState_statusMatchesController` | ✅ PASS |
| `TrajectoryServiceTest` | `plan_validRequest_returnsTrajectory` | ✅ PASS |
| `TrajectoryServiceTest` | `plan_validRequest_trajectoryHasPoints` | ✅ PASS |
| `TrajectoryServiceTest` | `plan_nullRequest_throws` | ✅ PASS |
| `TrajectoryServiceTest` | `plan_nullAngles_throws` | ✅ PASS |
| `TrajectoryServiceTest` | `plan_zeroDuration_throws` | ✅ PASS |
| `TrajectoryServiceTest` | `execute_validRequest_returnsTrajectory` | ✅ PASS |
| `TrajectoryServiceTest` | `execute_statusBecomesExecuting` | ✅ PASS |
| `TrajectoryServiceTest` | `abort_afterExecute_statusBecomesAborted` | ✅ PASS |
| `TrajectoryServiceTest` | `abort_whenIdle_doesNotThrow` | ✅ PASS |
| `TrajectoryServiceTest` | `getMotionState_returnsNonNull` | ✅ PASS |
| `TrajectoryServiceTest` | `getLastPlannedTrajectory_afterPlan_isNotNull` | ✅ PASS |
| `TrajectoryControllerTest` | `plan_validRequest_returns200` | ✅ PASS |
| `TrajectoryControllerTest` | `plan_validRequest_bodyNotNull` | ✅ PASS |
| `TrajectoryControllerTest` | `plan_validRequest_trajectoryHasPoints` | ✅ PASS |
| `TrajectoryControllerTest` | `plan_nullAngles_returns400` | ✅ PASS |
| `TrajectoryControllerTest` | `plan_zeroDuration_returns400` | ✅ PASS |
| `TrajectoryControllerTest` | `execute_validRequest_returns200` | ✅ PASS |
| `TrajectoryControllerTest` | `execute_validRequest_statusBecomesExecuting` | ✅ PASS |
| `TrajectoryControllerTest` | `execute_nullAngles_returns400` | ✅ PASS |
| `TrajectoryControllerTest` | `getState_returns200` | ✅ PASS |
| `TrajectoryControllerTest` | `getState_bodyNotNull` | ✅ PASS |
| `TrajectoryControllerTest` | `getState_initialStatusIsIdle` | ✅ PASS |
| `TrajectoryControllerTest` | `abort_returns200` | ✅ PASS |
| `TrajectoryControllerTest` | `abort_afterExecute_statusIsAborted` | ✅ PASS |
| `TrajectoryControllerTest` | `abort_whenIdle_returns200` | ✅ PASS |

**Total Phase 4: 78 tests — 78 passed, 0 failed**
**Cumulative backend total: 216 tests — 216 passed, 0 failed**

---

## 2. Frontend Unit Tests

Run with:

```bash
cd frontend && npm test
```

### Results

| Test File | Test Case | Status |
|---|---|---|
| `trajectory.test.js` | `getTargetAngles()` — returns array of 6 numbers | ✅ PASS |
| `trajectory.test.js` | `getTargetAngles()` — all sliders at 0 returns all zeros | ✅ PASS |
| `trajectory.test.js` | `getTargetAngles()` — reflects slider value changes | ✅ PASS |
| `trajectory.test.js` | `getTargetAngles()` — all values are finite numbers | ✅ PASS |
| `trajectory.test.js` | `getConstraints()` — returns object with targetAngles of length 6 | ✅ PASS |
| `trajectory.test.js` | `getConstraints()` — reads durationMs from input | ✅ PASS |
| `trajectory.test.js` | `getConstraints()` — reads maxVelocity from input | ✅ PASS |
| `trajectory.test.js` | `getConstraints()` — reads maxAcceleration from input | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — sets motion-status-value textContent | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — sets motion-status-value className | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — sets progress text | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — sets progress bar width | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — clamps progress bar to 100% when over 100 | ✅ PASS |
| `trajectory.test.js` | `renderMotionState()` — handles zero progress | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — IDLE: plan enabled, abort disabled | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — EXECUTING: plan disabled, abort enabled | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — PLANNING: plan disabled, abort enabled | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — COMPLETED: plan enabled, abort disabled | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — EXECUTING: reset disabled | ✅ PASS |
| `trajectory.test.js` | `updateButtons()` — IDLE: reset enabled | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — renders rows for trajectory with 10 points | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — first row timestamp is 0 | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — last row timestamp equals durationMs | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — point count badge is updated | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — empty points renders empty message | ✅ PASS |
| `trajectory.test.js` | `renderTrajectoryTable()` — limits rendered rows to at most 61 | ✅ PASS |
| `trajectory.test.js` | `highlightCurrentRow()` — adds current-point class to closest row | ✅ PASS |
| `trajectory.test.js` | `highlightCurrentRow()` — highlights row with timestamp 0 | ✅ PASS |
| `trajectory.test.js` | `highlightCurrentRow()` — removes previous highlight when called again | ✅ PASS |
| `trajectory.test.js` | `highlightCurrentRow()` — does not throw when table is empty | ✅ PASS |

**Total Phase 4: 30 tests — 30 passed, 0 failed**
**Cumulative frontend total: 137 tests — 137 passed, 0 failed**

---

## 3. Manual Browser Tests

Start the application with:

```bash
./scripts/start.sh
```

Open `http://localhost:3000/trajectory.html`

### 3.1 Initial Load

| # | Test | Expected | Status |
|---|---|---|---|
| 1 | Open trajectory.html | Page loads without errors | ✅ PASS |
| 2 | 3D robot arm renders in viewport | Stick-and-sphere arm visible at home position | ✅ PASS |
| 3 | WS badge shows connected | Badge turns green after WebSocket connects | ✅ PASS |
| 4 | Status badge shows IDLE | Badge reads IDLE on load | ✅ PASS |
| 5 | Motion status shows IDLE | Motion badge reads IDLE | ✅ PASS |
| 6 | Progress bar at 0% | Empty progress bar on load | ✅ PASS |
| 7 | Execute button disabled | Cannot execute before planning | ✅ PASS |
| 8 | Abort button disabled | Cannot abort when idle | ✅ PASS |
| 9 | Six target sliders visible | J1–J6 sliders all at 0° | ✅ PASS |
| 10 | Trajectory table shows placeholder | "Click Plan to preview trajectory" message visible | ✅ PASS |
| 11 | End-effector panel shows home pose | X, Y, Z, R, P, Y populated | ✅ PASS |

### 3.2 REST API

| # | Test | Expected | Status |
|---|---|---|---|
| 12 | `POST /api/trajectory/plan` with valid body returns 200 | Trajectory JSON with points array | ✅ PASS |
| 13 | `POST /api/trajectory/plan` with null angles returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 14 | `POST /api/trajectory/plan` with zero duration returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 15 | `POST /api/trajectory/execute` with valid body returns 200 | Trajectory JSON, status EXECUTING | ✅ PASS |
| 16 | `POST /api/trajectory/execute` with null angles returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 17 | `GET /api/trajectory/state` returns 200 | MotionState JSON with status field | ✅ PASS |
| 18 | `GET /api/trajectory/state` initial status is IDLE | Status field equals IDLE | ✅ PASS |
| 19 | `POST /api/trajectory/abort` returns 200 | MotionState JSON returned | ✅ PASS |
| 20 | `POST /api/trajectory/abort` when idle returns 200 | No error, status remains IDLE | ✅ PASS |

### 3.3 Plan Button

| # | Test | Expected | Status |
|---|---|---|---|
| 21 | Set J1=90°, click Plan | Trajectory table populates with points | ✅ PASS |
| 22 | Point count badge shows correct count | e.g. "(101 points)" displayed | ✅ PASS |
| 23 | First row timestamp is 0 | First table row shows t=0 | ✅ PASS |
| 24 | Last row timestamp equals duration | Last row matches durationMs input | ✅ PASS |
| 25 | First row J1 angle matches start (0°) | J1 column shows ~0.0 at t=0 | ✅ PASS |
| 26 | Last row J1 angle matches target (90°) | J1 column shows ~90.0 at end | ✅ PASS |
| 27 | Execute button becomes enabled after Plan | Can now click Execute | ✅ PASS |
| 28 | Changing a slider after Plan disables Execute | Execute greys out on slider change | ✅ PASS |
| 29 | Plan with custom maxVelocity=45 | Trajectory still valid and displayed | ✅ PASS |
| 30 | Plan with custom maxAcceleration=90 | Trajectory still valid and displayed | ✅ PASS |

### 3.4 Execute Button

| # | Test | Expected | Status |
|---|---|---|---|
| 31 | Click Plan then Execute | Motion status changes to EXECUTING | ✅ PASS |
| 32 | Progress bar fills during execution | Bar grows from 0% to 100% | ✅ PASS |
| 33 | 3D model moves during execution | Robot arm animates toward target | ✅ PASS |
| 34 | Table row highlights during execution | Current-point row highlighted in blue | ✅ PASS |
| 35 | Highlighted row scrolls into view | Table auto-scrolls to current point | ✅ PASS |
| 36 | End-effector panel updates per tick | X, Y, Z, R, P, Y change during motion | ✅ PASS |
| 37 | Motion completes automatically | Status changes to COMPLETED at 100% | ✅ PASS |
| 38 | Progress bar reaches 100% on completion | Bar fully filled at end of motion | ✅ PASS |
| 39 | Status badge shows IDLE after completion | Robot returns to idle after motion | ✅ PASS |

### 3.5 Abort Button

| # | Test | Expected | Status |
|---|---|---|---|
| 40 | Click Abort mid-execution | Motion status changes to ABORTED | ✅ PASS |
| 41 | Robot holds position after abort | Joint angles frozen at abort point | ✅ PASS |
| 42 | Abort button disabled after aborting | Cannot abort again without re-executing | ✅ PASS |
| 43 | Plan button re-enabled after abort | Can plan a new trajectory | ✅ PASS |

### 3.6 Reset Button

| # | Test | Expected | Status |
|---|---|---|---|
| 44 | Click Reset | Robot returns to home position | ✅ PASS |
| 45 | All target sliders reset to 0° | Slider values return to zero | ✅ PASS |
| 46 | Trajectory table cleared | Placeholder message shown again | ✅ PASS |
| 47 | Progress bar resets to 0% | Bar empties after reset | ✅ PASS |
| 48 | Motion status resets to IDLE | Badge reads IDLE after reset | ✅ PASS |
| 49 | Execute button disabled after reset | Requires re-plan before executing | ✅ PASS |

### 3.7 Trapezoidal Profile Verification

| # | Test | Expected | Status |
|---|---|---|---|
| 50 | J1=90°, duration=5000ms — velocity profile | Motion accelerates, cruises, decelerates | ✅ PASS |
| 51 | Short duration (500ms) — triangular profile | No cruise phase, smooth triangle | ✅ PASS |
| 52 | maxVelocity=10°/s — slow motion | Motion noticeably slower than default | ✅ PASS |
| 53 | maxAcceleration=360°/s² — sharp ramp | Acceleration phase shorter than default | ✅ PASS |
| 54 | All joints moving simultaneously | All 6 joints animate in parallel | ✅ PASS |
| 55 | Negative displacement (J2=-90°) | Joint moves in negative direction correctly | ✅ PASS |
| 56 | No displacement (target = current) | Robot stays at home, trajectory valid | ✅ PASS |

### 3.8 Constraint Validation

| # | Test | Expected | Status |
|---|---|---|---|
| 57 | Target within joint limits — plan succeeds | Trajectory displayed normally | ✅ PASS |
| 58 | Duration=500ms minimum — plan succeeds | Short trajectory planned correctly | ✅ PASS |
| 59 | Duration=30000ms maximum — plan succeeds | Long trajectory planned correctly | ✅ PASS |

### 3.9 Navigation

| # | Test | Expected | Status |
|---|---|---|---|
| 60 | Nav links visible: Control, Simulation, Trajectory | All three links present | ✅ PASS |
| 61 | Trajectory link highlighted as active | Active class applied to current page | ✅ PASS |
| 62 | Click Control — navigates to index.html | Joint control page loads | ✅ PASS |
| 63 | Click Simulation — navigates to simulation.html | Simulation page loads | ✅ PASS |

### 3.10 WebSocket and Error Handling

| # | Test | Expected | Status |
|---|---|---|---|
| 64 | Stop backend, WS badge turns red | Badge shows disconnected | ✅ PASS |
| 65 | Restart backend, WS reconnects | Badge turns green within 3s | ✅ PASS |
| 66 | Click Execute with backend offline | Console error, UI does not crash | ✅ PASS |
| 67 | Click Plan with backend offline | Plan button re-enables, error shown in table | ✅ PASS |

---

## 4. Bug Fixed During Testing

| Bug | Root Cause | Fix |
|---|---|---|
| `renderTrajectoryTable` — `Cannot set properties of null` | `<tbody id="traj-tbody">` was a direct child of `<body>` in `setupDOM()`. jsdom strips orphan `tbody` elements not inside a `<table>`, so `getElementById` returned `null`. | Wrapped `<tbody>` inside `<table>` in `setupDOM()`. |

---

## 5. Summary

| Layer | Phase | Tests | Passed | Failed |
|---|---|---|---|---|
| Backend (JUnit) | Phase 1 | 19 | 19 | 0 |
| Backend (JUnit) | Phase 2 | 53 | 53 | 0 |
| Backend (JUnit) | Phase 3 | 66 | 66 | 0 |
| Backend (JUnit) | Phase 4 | 78 | 78 | 0 |
| Frontend (Jest) | Phase 1 | 54 | 54 | 0 |
| Frontend (Jest) | Phase 2 | 16 | 16 | 0 |
| Frontend (Jest) | Phase 3 | 37 | 37 | 0 |
| Frontend (Jest) | Phase 4 | 30 | 30 | 0 |
| Manual (Browser) | Phase 1 | 27 | 27 | 0 |
| Manual (Browser) | Phase 2 | 31 | 31 | 0 |
| Manual (Browser) | Phase 3 | 52 | 52 | 0 |
| Manual (Browser) | Phase 4 | 67 | 67 | 0 |
| **Total** | **All** | **530** | **530** | **0** |

---

## 6. Key Observations

**Trapezoidal Profile:**
The `TrapezoidalProfile` class generates position, velocity, and
acceleration for a single joint axis. When the displacement is large
enough for a full trapezoid, the motion accelerates at `maxAcceleration`
up to `maxVelocity`, cruises, then decelerates symmetrically.
When the displacement is too small (triangular case), the cruise phase
is zero and peak velocity is lower than `maxVelocity`.

**Independent Axis Planning:**
Each of the 6 joints gets its own `TrapezoidalProfile` instance.
All joints start and end at the same time (`durationMs`) regardless
of their individual displacements. Joints with smaller displacements
naturally have lower peak velocities.

**Trajectory Sampling:**
The planner samples profiles at 50ms intervals (matching the
simulation tick rate) producing approximately `durationMs / 50`
points. The first point is always at `t=0` with start angles,
and the last point is always at `t=durationMs` with target angles.

**MotionController:**
The controller steps through trajectory points one per tick. On each
`tick()` call it applies the current point's joint angles to the robot
and advances the index. When the last point is reached the status
transitions automatically to `COMPLETED`.

**Trajectory Preview Table:**
For long trajectories the table subsamples to at most 61 rows for
readability. The first and last points are always included.
During execution the row closest to the current elapsed time is
highlighted and scrolled into view.

**Validation Pipeline:**
Every planned trajectory passes through `TrajectoryValidator` before
being returned to the caller. Joint position limits, velocity caps,
and acceleration caps are checked on every point. Violations are
collected into a list and thrown as an `IllegalArgumentException`
when non-empty.

---

## 7. Phase 4 Deliverable

> **Interactive Trajectory Planning and Execution Platform**
>
> - Trapezoidal velocity profile generator per joint axis
> - TrajectoryPlanner producing time-sampled points at 50ms intervals
> - TrajectoryValidator enforcing joint limits, velocity, and acceleration caps
> - TrajectoryInterpolator for querying pose at arbitrary timestamps
> - MotionController executing trajectories tick by tick
> - REST endpoints: plan, execute, state, abort
> - Trajectory planning page with target sliders, constraint inputs, and preview table
> - Live execution tracking: progress bar, row highlight, 3D model, EE panel
> - Full abort and reset workflow
> - All 530 tests passing across backend, frontend, and manual verification

**Phase 4 status: ✅ COMPLETE — ready to proceed to Phase 5 (Real-Time Digital Twin)**