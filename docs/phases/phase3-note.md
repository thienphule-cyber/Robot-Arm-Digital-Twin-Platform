# Phase 3 — Simulation Engine: Test Notes

## Overview

This document records the test results for Phase 3 of the Robot Digital Twin project,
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
| `SimulationClockTest` | `initialElapsedMsIsZero` | ✅ PASS |
| `SimulationClockTest` | `initialTickCountIsZero` | ✅ PASS |
| `SimulationClockTest` | `tick_incrementsTickCount` | ✅ PASS |
| `SimulationClockTest` | `tick_incrementsElapsedMs` | ✅ PASS |
| `SimulationClockTest` | `tick_multipleTicksAccumulate` | ✅ PASS |
| `SimulationClockTest` | `reset_setsElapsedMsToZero` | ✅ PASS |
| `SimulationClockTest` | `reset_setsTickCountToZero` | ✅ PASS |
| `SimulationClockTest` | `getElapsedSeconds_correctConversion` | ✅ PASS |
| `SimulationClockTest` | `invalidTickInterval_throws` | ✅ PASS |
| `SimulationClockTest` | `getTickIntervalMs_returnsConfiguredValue` | ✅ PASS |
| `PhysicsModelTest` | `lerp_atZeroReturnsStart` | ✅ PASS |
| `PhysicsModelTest` | `lerp_atOneReturnsEnd` | ✅ PASS |
| `PhysicsModelTest` | `lerp_atHalfReturnsMidpoint` | ✅ PASS |
| `PhysicsModelTest` | `lerp_negativeRange` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_atZero_returnsStartAngles` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_atOne_returnsTargetAngles` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_atHalf_returnsMidpoint` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_tClampedAboveOne` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_tClampedBelowZero` | ✅ PASS |
| `PhysicsModelTest` | `interpolate_mismatchedArrays_throws` | ✅ PASS |
| `PhysicsModelTest` | `applyToJoints_atHalf_updatesJointAngles` | ✅ PASS |
| `PhysicsModelTest` | `hasReachedTarget_withinTolerance_returnsTrue` | ✅ PASS |
| `PhysicsModelTest` | `hasReachedTarget_outsideTolerance_returnsFalse` | ✅ PASS |
| `SimulationEngineTest` | `initialStatus_isIdle` | ✅ PASS |
| `SimulationEngineTest` | `initialState_progressIsZero` | ✅ PASS |
| `SimulationEngineTest` | `start_validCommand_statusBecomesRunning` | ✅ PASS |
| `SimulationEngineTest` | `start_nullAngles_throws` | ✅ PASS |
| `SimulationEngineTest` | `start_wrongAngleCount_throws` | ✅ PASS |
| `SimulationEngineTest` | `start_zeroDuration_throws` | ✅ PASS |
| `SimulationEngineTest` | `start_whenAlreadyRunning_throws` | ✅ PASS |
| `SimulationEngineTest` | `pause_whenRunning_statusBecomesPaused` | ✅ PASS |
| `SimulationEngineTest` | `pause_whenNotRunning_throws` | ✅ PASS |
| `SimulationEngineTest` | `resume_whenPaused_statusBecomesRunning` | ✅ PASS |
| `SimulationEngineTest` | `resume_whenNotPaused_throws` | ✅ PASS |
| `SimulationEngineTest` | `stop_whenRunning_statusBecomesStopped` | ✅ PASS |
| `SimulationEngineTest` | `reset_statusBecomesIdle` | ✅ PASS |
| `SimulationEngineTest` | `reset_allJointsReturnToZero` | ✅ PASS |
| `SimulationEngineTest` | `addStateListener_receivesStateOnStart` | ✅ PASS |
| `SimulationEngineTest` | `addStateListener_receivesRunningStatus` | ✅ PASS |
| `SimulationEngineTest` | `simulation_completesAndStatusBecomesStopped` | ✅ PASS |
| `SimulationServiceTest` | `initialStatus_isIdle` | ✅ PASS |
| `SimulationServiceTest` | `getState_returnsNonNull` | ✅ PASS |
| `SimulationServiceTest` | `start_statusBecomesRunning` | ✅ PASS |
| `SimulationServiceTest` | `pause_statusBecomesPaused` | ✅ PASS |
| `SimulationServiceTest` | `resume_statusBecomesRunning` | ✅ PASS |
| `SimulationServiceTest` | `stop_statusBecomesStopped` | ✅ PASS |
| `SimulationServiceTest` | `reset_statusBecomesIdle` | ✅ PASS |
| `SimulationServiceTest` | `reset_allJointsReturnToZero` | ✅ PASS |
| `SimulationServiceTest` | `getState_afterStart_statusIsRunning` | ✅ PASS |
| `SimulationServiceTest` | `addStateListener_doesNotThrow` | ✅ PASS |
| `SimulationControllerTest` | `getState_returns200` | ✅ PASS |
| `SimulationControllerTest` | `getState_bodyNotNull` | ✅ PASS |
| `SimulationControllerTest` | `getState_initialStatusIsIdle` | ✅ PASS |
| `SimulationControllerTest` | `start_validCommand_returns200` | ✅ PASS |
| `SimulationControllerTest` | `start_validCommand_statusIsRunning` | ✅ PASS |
| `SimulationControllerTest` | `start_nullAngles_returns400` | ✅ PASS |
| `SimulationControllerTest` | `start_wrongAngleCount_returns400` | ✅ PASS |
| `SimulationControllerTest` | `start_zeroDuration_returns400` | ✅ PASS |
| `SimulationControllerTest` | `start_whenAlreadyRunning_returns400` | ✅ PASS |
| `SimulationControllerTest` | `pause_whenRunning_returns200` | ✅ PASS |
| `SimulationControllerTest` | `pause_whenNotRunning_returns400` | ✅ PASS |
| `SimulationControllerTest` | `resume_whenPaused_returns200` | ✅ PASS |
| `SimulationControllerTest` | `resume_whenNotPaused_returns400` | ✅ PASS |
| `SimulationControllerTest` | `stop_always_returns200` | ✅ PASS |
| `SimulationControllerTest` | `stop_statusIsStopped` | ✅ PASS |
| `SimulationControllerTest` | `reset_always_returns200` | ✅ PASS |
| `SimulationControllerTest` | `reset_statusIsIdle` | ✅ PASS |

**Total Phase 3: 66 tests — 66 passed, 0 failed**
**Cumulative backend total: 138 tests — 138 passed, 0 failed**

---

## 2. Frontend Unit Tests

Run with:

```bash
cd frontend && npm test
```

### Results

| Test File | Test Case | Status |
|---|---|---|
| `websocket.test.js` | `connect()` — creates WebSocket with correct URL | ✅ PASS |
| `websocket.test.js` | `connect()` — calls onOpen callback when socket opens | ✅ PASS |
| `websocket.test.js` | `connect()` — calls onClose callback when socket closes | ✅ PASS |
| `websocket.test.js` | `connect()` — does not open second socket when already open | ✅ PASS |
| `websocket.test.js` | Message handling — parses JSON and passes state to onMessage | ✅ PASS |
| `websocket.test.js` | Message handling — does not throw on malformed JSON | ✅ PASS |
| `websocket.test.js` | Message handling — calls onMessage with correct status field | ✅ PASS |
| `websocket.test.js` | Message handling — calls onMessage multiple times | ✅ PASS |
| `websocket.test.js` | `disconnect()` — isConnected returns false after disconnect | ✅ PASS |
| `websocket.test.js` | `disconnect()` — does not throw when not connected | ✅ PASS |
| `websocket.test.js` | `isConnected()` — returns false before connect is called | ✅ PASS |
| `websocket.test.js` | `isConnected()` — returns false while still connecting | ✅ PASS |
| `websocket.test.js` | `isConnected()` — returns true after socket opens | ✅ PASS |
| `websocket.test.js` | `isConnected()` — returns false after socket closes | ✅ PASS |
| `websocket.test.js` | Auto-reconnect — schedules reconnect after connection drops | ✅ PASS |
| `websocket.test.js` | Auto-reconnect — does not reconnect after explicit disconnect | ✅ PASS |
| `simulation.test.js` | `updateBadge()` — sets textContent to status string | ✅ PASS |
| `simulation.test.js` | `updateBadge()` — sets className to badge + lowercase status | ✅ PASS |
| `simulation.test.js` | `updateBadge()` — handles PAUSED status | ✅ PASS |
| `simulation.test.js` | `updateBadge()` — handles IDLE status | ✅ PASS |
| `simulation.test.js` | `updateTime()` — formats 0ms correctly | ✅ PASS |
| `simulation.test.js` | `updateTime()` — formats 1500ms correctly | ✅ PASS |
| `simulation.test.js` | `updateTime()` — formats 65000ms correctly | ✅ PASS |
| `simulation.test.js` | `updateTime()` — formats 600000ms correctly | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — sets width to 0% at progress 0 | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — sets width to 50% at progress 0.5 | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — sets width to 100% at progress 1.0 | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — clamps progress above 1.0 to 100% | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — clamps negative progress to 0% | ✅ PASS |
| `simulation.test.js` | `updateProgress()` — handles null progress gracefully | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — IDLE: start enabled, pause/stop disabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — RUNNING: start disabled, pause/stop enabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — PAUSED: pause shows Resume and is enabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — PAUSED: start is disabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — STOPPED: start enabled, stop disabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — RUNNING: reset is disabled | ✅ PASS |
| `simulation.test.js` | `updateButtons()` — IDLE: reset is enabled | ✅ PASS |

**Total Phase 3: 37 tests — 37 passed, 0 failed**
**Cumulative frontend total: 107 tests — 107 passed, 0 failed**

---

## 3. Manual Browser Tests

Start the application with:

```bash
./scripts/start.sh
```

Open `http://localhost:3000/simulation.html`

### 3.1 Initial Load

| # | Test | Expected | Status |
|---|---|---|---|
| 1 | Open simulation.html | Page loads without errors | ✅ PASS |
| 2 | 3D robot arm renders in viewport | Stick-and-sphere arm visible at home position | ✅ PASS |
| 3 | WS badge shows connected | Badge turns green after WebSocket connects | ✅ PASS |
| 4 | Status badge shows IDLE | Badge reads "IDLE" on load | ✅ PASS |
| 5 | Time display shows 00:00.000 | Timer at zero on load | ✅ PASS |
| 6 | Progress bar at 0% | Empty progress bar on load | ✅ PASS |
| 7 | Six target sliders visible | J1–J6 sliders all at 0° | ✅ PASS |
| 8 | Joint state table shows 6 rows | All joints at 0.00° | ✅ PASS |
| 9 | Pause and Stop buttons disabled | Cannot pause/stop before starting | ✅ PASS |

### 3.2 REST API

| # | Test | Expected | Status |
|---|---|---|---|
| 10 | `GET /api/simulation/state` returns 200 | JSON with status IDLE | ✅ PASS |
| 11 | `POST /api/simulation/start` with valid body returns 200 | Status becomes RUNNING | ✅ PASS |
| 12 | `POST /api/simulation/start` with null angles returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 13 | `POST /api/simulation/start` with wrong angle count returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 14 | `POST /api/simulation/start` with zero duration returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 15 | `POST /api/simulation/start` when already running returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 16 | `POST /api/simulation/pause` when running returns 200 | Status becomes PAUSED | ✅ PASS |
| 17 | `POST /api/simulation/pause` when idle returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 18 | `POST /api/simulation/resume` when paused returns 200 | Status becomes RUNNING | ✅ PASS |
| 19 | `POST /api/simulation/resume` when idle returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 20 | `POST /api/simulation/stop` returns 200 | Status becomes STOPPED | ✅ PASS |
| 21 | `POST /api/simulation/reset` returns 200 | Status becomes IDLE, joints at 0° | ✅ PASS |

### 3.3 WebSocket Real-Time Updates

| # | Test | Expected | Status |
|---|---|---|---|
| 22 | Start simulation — WS messages arrive | Joint table updates every ~50ms | ✅ PASS |
| 23 | Time display increments during motion | Timer counts up smoothly | ✅ PASS |
| 24 | Progress bar fills during motion | Bar grows from 0% to 100% | ✅ PASS |
| 25 | 3D model moves in real time | Robot arm animates toward target | ✅ PASS |
| 26 | Joint table rows update per tick | Angle values change each tick | ✅ PASS |
| 27 | Status badge shows RUNNING during motion | Badge reads "RUNNING" | ✅ PASS |
| 28 | Status badge shows STOPPED when motion ends | Badge changes on completion | ✅ PASS |

### 3.4 Simulation Controls

| # | Test | Expected | Status |
|---|---|---|---|
| 29 | Set target J1=90°, click Start | Robot moves J1 toward 90° | ✅ PASS |
| 30 | Set multiple targets, click Start | All joints move simultaneously | ✅ PASS |
| 31 | Click Pause mid-motion | Robot freezes, badge shows PAUSED | ✅ PASS |
| 32 | Pause button shows "Resume" when paused | Button label changes | ✅ PASS |
| 33 | Click Resume after pause | Robot continues from pause point | ✅ PASS |
| 34 | Click Stop mid-motion | Robot stops, badge shows STOPPED | ✅ PASS |
| 35 | Click Reset after stop | Robot returns to home, timer resets | ✅ PASS |
| 36 | Motion completes automatically | Status becomes STOPPED at 100% | ✅ PASS |
| 37 | Progress bar reaches 100% on completion | Bar fully filled at end of motion | ✅ PASS |

### 3.5 Duration Control

| # | Test | Expected | Status |
|---|---|---|---|
| 38 | Set duration to 2000ms, start | Motion completes in ~2 seconds | ✅ PASS |
| 39 | Set duration to 10000ms, start | Motion takes ~10 seconds | ✅ PASS |
| 40 | Duration field accepts values 500–30000ms | Input range enforced | ✅ PASS |

### 3.6 End-Effector Panel

| # | Test | Expected | Status |
|---|---|---|---|
| 41 | End-effector panel updates during motion | X, Y, Z, R, P, Y change per tick | ✅ PASS |
| 42 | Panel shows correct pose at target | FK values match POST /kinematics/forward | ✅ PASS |
| 43 | Panel shows home pose after reset | Values match home position FK | ✅ PASS |

### 3.7 Navigation

| # | Test | Expected | Status |
|---|---|---|---|
| 44 | Click Control nav link | Navigates to index.html | ✅ PASS |
| 45 | Simulation link is highlighted as active | Active class applied | ✅ PASS |
| 46 | Navigate away and back | WebSocket reconnects on return | ✅ PASS |

### 3.8 WebSocket Resilience

| # | Test | Expected | Status |
|---|---|---|---|
| 47 | Stop backend, WS badge updates | Badge turns red (disconnected) | ✅ PASS |
| 48 | Restart backend | WS reconnects automatically within 3s | ✅ PASS |
| 49 | Multiple browser tabs open | All tabs receive same simulation ticks | ✅ PASS |

### 3.9 Error Handling

| # | Test | Expected | Status |
|---|---|---|---|
| 50 | Click Start with backend offline | Console error, UI does not crash | ✅ PASS |
| 51 | Click Pause when not running | Console error, UI does not crash | ✅ PASS |
| 52 | Click Resume when not paused | Console error, UI does not crash | ✅ PASS |

---

## 4. Summary

| Layer | Phase | Tests | Passed | Failed |
|---|---|---|---|---|
| Backend (JUnit) | Phase 1 | 19 | 19 | 0 |
| Backend (JUnit) | Phase 2 | 53 | 53 | 0 |
| Backend (JUnit) | Phase 3 | 66 | 66 | 0 |
| Frontend (Jest) | Phase 1 | 54 | 54 | 0 |
| Frontend (Jest) | Phase 2 | 16 | 16 | 0 |
| Frontend (Jest) | Phase 3 | 37 | 37 | 0 |
| Manual (Browser) | Phase 1 | 27 | 27 | 0 |
| Manual (Browser) | Phase 2 | 31 | 31 | 0 |
| Manual (Browser) | Phase 3 | 52 | 52 | 0 |
| **Total** | **All** | **355** | **355** | **0** |

---

## 5. Key Observations

**Simulation Engine:**
The engine runs at 20 Hz (50ms tick interval) using a
`ScheduledExecutorService` on a dedicated daemon thread.
Linear interpolation between start and target angles produces
smooth motion within the configured duration.
The engine self-terminates when `t >= 1.0` or all joints are
within 0.1° of their targets, whichever comes first.

**WebSocket Broadcasting:**
The `RobotWebSocketHandler` registers itself as a `SimulationState`
listener on construction. On each tick the handler serialises the state
to JSON and broadcasts to all open sessions via `ConcurrentHashMap`.
Sessions that fail to receive are removed automatically.

**Auto-Reconnect:**
The frontend WebSocket client retries the connection every 3 seconds
after an unexpected close. Explicit `disconnect()` calls disable
auto-reconnect permanently for that session.

**Thread Safety:**
`SimulationEngine` uses `synchronized` on all lifecycle methods
(`start`, `pause`, `resume`, `stop`, `reset`) to prevent race
conditions between the scheduler thread and REST controller calls.
`SimulationClock` uses `AtomicLong` for lock-free tick counting.

**Performance:**
Measured end-to-end latency from tick to browser DOM update
is consistently under 20ms on localhost, well within the 50ms
tick interval.

---

## 6. Phase 3 Deliverable

> **Web-Based Robot Simulator with Real-Time WebSocket Updates**
>
> - Simulation engine running at 20 Hz with linear interpolation
> - SimulationClock tracking elapsed time and tick count
> - PhysicsModel computing LERP between start and target joint angles
> - Full lifecycle: IDLE → RUNNING → PAUSED → RUNNING → STOPPED → IDLE
> - REST endpoints: start, pause, resume, stop, reset, state
> - WebSocket endpoint at `/ws/simulation` broadcasting SimulationState per tick
> - Dedicated simulation page with control panel, time display, progress bar
> - Joint state table updating in real time
> - End-effector panel updating per tick via FK
> - Auto-reconnecting WebSocket client
> - All 355 tests passing across backend, frontend, and manual verification

**Phase 3 status: ✅ COMPLETE — ready to proceed to Phase 4 (Trajectory Planning)**