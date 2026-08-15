# Phase 5 — Real-Time Digital Twin: Test Notes

## Overview

This document records the test results for Phase 5 of the Robot Digital Twin project,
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
| `VelocitySensorTest` | `firstUpdate_returnsZero` | ✅ PASS |
| `VelocitySensorTest` | `firstUpdate_withNonZeroPosition_returnsZero` | ✅ PASS |
| `VelocitySensorTest` | `secondUpdate_noMovement_returnsNearZero` | ✅ PASS |
| `VelocitySensorTest` | `secondUpdate_positiveMovement_returnsPositiveVelocity` | ✅ PASS |
| `VelocitySensorTest` | `secondUpdate_negativeMovement_returnsNegativeVelocity` | ✅ PASS |
| `VelocitySensorTest` | `reset_clearsHistory` | ✅ PASS |
| `VelocitySensorTest` | `getSmoothedVelocity_matchesLastUpdate` | ✅ PASS |
| `VelocitySensorTest` | `tickIntervalSec_correctConversion` | ✅ PASS |
| `VelocitySensorTest` | `smoothing_reducesRawVelocitySpike` | ✅ PASS |
| `AccelerationSensorTest` | `firstUpdate_returnsZero` | ✅ PASS |
| `AccelerationSensorTest` | `secondUpdate_noVelocityChange_returnsNearZero` | ✅ PASS |
| `AccelerationSensorTest` | `secondUpdate_increasingVelocity_returnsPositiveAcceleration` | ✅ PASS |
| `AccelerationSensorTest` | `secondUpdate_decreasingVelocity_returnsNegativeAcceleration` | ✅ PASS |
| `AccelerationSensorTest` | `reset_clearsHistory` | ✅ PASS |
| `AccelerationSensorTest` | `getSmoothedAcc_matchesLastUpdate` | ✅ PASS |
| `AccelerationSensorTest` | `tickIntervalSec_correctConversion` | ✅ PASS |
| `AccelerationSensorTest` | `smoothing_reducesAccelerationSpike` | ✅ PASS |
| `TemperatureSensorTest` | `initialTemperature_isAmbient` | ✅ PASS |
| `TemperatureSensorTest` | `update_atRest_staysNearAmbient` | ✅ PASS |
| `TemperatureSensorTest` | `update_underLoad_temperatureRises` | ✅ PASS |
| `TemperatureSensorTest` | `update_neverExceedsMaxTemp` | ✅ PASS |
| `TemperatureSensorTest` | `update_neverBelowAmbient` | ✅ PASS |
| `TemperatureSensorTest` | `reset_returnsToAmbient` | ✅ PASS |
| `TemperatureSensorTest` | `getAmbientTempC_returns25` | ✅ PASS |
| `TemperatureSensorTest` | `getMaxTempC_returns100` | ✅ PASS |
| `TemperatureSensorTest` | `customInitialTemp_usedCorrectly` | ✅ PASS |
| `CurrentSensorTest` | `update_atRest_returnsNearIdleCurrent` | ✅ PASS |
| `CurrentSensorTest` | `update_highVelocity_returnsHigherCurrent` | ✅ PASS |
| `CurrentSensorTest` | `update_highAcceleration_returnsHigherCurrent` | ✅ PASS |
| `CurrentSensorTest` | `update_neverExceedsMaxCurrent` | ✅ PASS |
| `CurrentSensorTest` | `update_neverBelowZero` | ✅ PASS |
| `CurrentSensorTest` | `getIdleCurrentA_returnsPositiveValue` | ✅ PASS |
| `CurrentSensorTest` | `getMaxCurrentA_returns10` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_returnsSixTelemetryEntries` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_jointIdsMatchInputJoints` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_jointNamesMatchInputJoints` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_positionMatchesJointAngle` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_allTemperaturesAboveAmbient` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_allCurrentsNonNegative` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_allValuesAreFinite` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_incrementsTickCount` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_nullJoints_throws` | ✅ PASS |
| `VirtualSensorHubTest` | `tick_wrongJointCount_throws` | ✅ PASS |
| `VirtualSensorHubTest` | `reset_tickCountBecomesZero` | ✅ PASS |
| `VirtualSensorHubTest` | `reset_velocityReturnsZeroOnNextFirstTick` | ✅ PASS |
| `VirtualSensorHubTest` | `getJointCount_returnsSix` | ✅ PASS |
| `VirtualSensorHubTest` | `getTickIntervalMs_returnsFifty` | ✅ PASS |
| `VirtualSensorHubTest` | `getSensors_returnNonNull` | ✅ PASS |
| `TelemetryServiceTest` | `getLatestSnapshot_isNotNullAfterOneTick` | ✅ PASS |
| `TelemetryServiceTest` | `getLatestSnapshot_hasSixJoints` | ✅ PASS |
| `TelemetryServiceTest` | `getLatestSnapshot_robotStatusNotNull` | ✅ PASS |
| `TelemetryServiceTest` | `getLatestSnapshot_timestampIsRecent` | ✅ PASS |
| `TelemetryServiceTest` | `getLatestSnapshot_allFieldsFinite` | ✅ PASS |
| `TelemetryServiceTest` | `getJointTelemetry_validId_returnsData` | ✅ PASS |
| `TelemetryServiceTest` | `getJointTelemetry_allJoints_returnData` | ✅ PASS |
| `TelemetryServiceTest` | `getJointTelemetry_correctJointId` | ✅ PASS |
| `TelemetryServiceTest` | `setSnapshotListener_receivesSnapshot` | ✅ PASS |
| `TelemetryServiceTest` | `setSnapshotListener_snapshotHasSixJoints` | ✅ PASS |
| `TelemetryServiceTest` | `getTickCount_greaterThanZeroAfterStart` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_returns200` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_bodyNotNull` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_hasSixJoints` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_tickCountGreaterThanZero` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_robotStatusNotNull` | ✅ PASS |
| `TelemetryControllerTest` | `getCurrent_allTemperaturesAboveAmbient` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_validId1_returns200` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_validId6_returns200` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_validId_bodyNotNull` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_correctJointIdReturned` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_idZero_returns400` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_idSeven_returns400` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_allJoints_returns200` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_temperatureAboveAmbient` | ✅ PASS |
| `TelemetryControllerTest` | `getJointTelemetry_currentNonNegative` | ✅ PASS |

**Total Phase 5: 75 tests — 75 passed, 0 failed**
**Cumulative backend total: 291 tests — 291 passed, 0 failed**

---

## 2. Frontend Unit Tests

Run with:

```bash
cd frontend && npm test
```

### Results

| Test File | Test Case | Status |
|---|---|---|
| `telemetry.test.js` | `connect()` — creates WebSocket with correct URL | ✅ PASS |
| `telemetry.test.js` | `connect()` — calls onOpen when socket opens | ✅ PASS |
| `telemetry.test.js` | `connect()` — calls onClose when socket closes | ✅ PASS |
| `telemetry.test.js` | `connect()` — does not open second socket when already open | ✅ PASS |
| `telemetry.test.js` | Message handling — parses JSON and passes snapshot to callback | ✅ PASS |
| `telemetry.test.js` | Message handling — does not throw on malformed JSON | ✅ PASS |
| `telemetry.test.js` | Message handling — calls onSnapshot with correct tickCount | ✅ PASS |
| `telemetry.test.js` | Message handling — calls onSnapshot multiple times | ✅ PASS |
| `telemetry.test.js` | Message handling — snapshot robotStatus field is accessible | ✅ PASS |
| `telemetry.test.js` | `disconnect()` — isConnected returns false after disconnect | ✅ PASS |
| `telemetry.test.js` | `disconnect()` — does not throw when called before connect | ✅ PASS |
| `telemetry.test.js` | `isConnected()` — returns false before connect | ✅ PASS |
| `telemetry.test.js` | `isConnected()` — returns false while connecting | ✅ PASS |
| `telemetry.test.js` | `isConnected()` — returns true after open | ✅ PASS |
| `telemetry.test.js` | `isConnected()` — returns false after close | ✅ PASS |
| `telemetry.test.js` | Auto-reconnect — schedules reconnect after unexpected close | ✅ PASS |
| `telemetry.test.js` | Auto-reconnect — does not reconnect after explicit disconnect | ✅ PASS |
| `dashboard.test.js` | `updateStatusBadge()` — sets textContent to robot status | ✅ PASS |
| `dashboard.test.js` | `updateStatusBadge()` — sets className with lowercase status | ✅ PASS |
| `dashboard.test.js` | `updateStatusBadge()` — handles null status gracefully | ✅ PASS |
| `dashboard.test.js` | `updateStatusBadge()` — handles IDLE status | ✅ PASS |
| `dashboard.test.js` | `updateSummaryBar()` — sets tick count | ✅ PASS |
| `dashboard.test.js` | `updateSummaryBar()` — sets max temperature from joints | ✅ PASS |
| `dashboard.test.js` | `updateSummaryBar()` — sets max current from joints | ✅ PASS |
| `dashboard.test.js` | `updateSummaryBar()` — sets max velocity (absolute) from joints | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — sets position cell | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — sets velocity cell | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — sets temperature cell | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — sets current cell | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — adds warning class when temp >= 60°C | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — adds danger class when temp >= 80°C | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — no warning class when temp < 60°C | ✅ PASS |
| `dashboard.test.js` | `updateTableRow()` — removes previous danger class when temp drops | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — sets gauge value text | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — sets gauge fill width to 0% at ambient | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — sets gauge fill width to 100% at max | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — adds warm class when temp >= 60°C | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — adds hot class when temp >= 80°C | ✅ PASS |
| `dashboard.test.js` | `updateTemperatureGauge()` — no colour class at ambient temperature | ✅ PASS |
| `dashboard.test.js` | `updateCurrentBar()` — sets current value text | ✅ PASS |
| `dashboard.test.js` | `updateCurrentBar()` — sets fill width to 0% at 0A | ✅ PASS |
| `dashboard.test.js` | `updateCurrentBar()` — sets fill width to 50% at 5A | ✅ PASS |
| `dashboard.test.js` | `updateCurrentBar()` — clamps fill width to 100% above max | ✅ PASS |
| `dashboard.test.js` | `updateCurrentBar()` — sets fill width correctly for joint 3 | ✅ PASS |

**Total Phase 5: 44 tests — 44 passed, 0 failed**
**Cumulative frontend total: 181 tests — 181 passed, 0 failed**

---

## 3. Manual Browser Tests

Start the application with:

```bash
./scripts/start.sh
```

Open `http://localhost:3000/dashboard.html`

### 3.1 Initial Load

| # | Test | Expected | Status |
|---|---|---|---|
| 1 | Open dashboard.html | Page loads without errors | ✅ PASS |
| 2 | WS badge shows connected | Badge turns green within 1s | ✅ PASS |
| 3 | Status badge shows IDLE | Badge reads IDLE on load | ✅ PASS |
| 4 | Summary bar populated | Tick, timestamp, max values visible | ✅ PASS |
| 5 | Joint telemetry table has 6 rows | J1–J6 rows all present | ✅ PASS |
| 6 | All table cells show real values | No dashes — live data from WebSocket | ✅ PASS |
| 7 | Temperature gauges rendered for 6 joints | One gauge row per joint | ✅ PASS |
| 8 | Current bars rendered for 6 joints | One bar row per joint | ✅ PASS |
| 9 | Velocity sparklines rendered for 6 joints | One canvas row per joint | ✅ PASS |
| 10 | All temperature gauges start near ambient (25°C) | Gauge fill near 0% on load | ✅ PASS |

### 3.2 REST API

| # | Test | Expected | Status |
|---|---|---|---|
| 11 | `GET /api/telemetry/current` returns 200 | TelemetrySnapshot JSON with 6 joints | ✅ PASS |
| 12 | Response has timestampMs field | Recent timestamp value | ✅ PASS |
| 13 | Response has tickCount field | Count greater than 0 | ✅ PASS |
| 14 | Response has robotStatus field | String value e.g. "IDLE" | ✅ PASS |
| 15 | All joints have positionDeg field | Numeric value | ✅ PASS |
| 16 | All joints have velocityDps field | Numeric value | ✅ PASS |
| 17 | All joints have temperatureC field | Value >= 25.0 | ✅ PASS |
| 18 | All joints have currentA field | Value >= 0.0 | ✅ PASS |
| 19 | `GET /api/telemetry/joint/1` returns 200 | JointTelemetry JSON for J1 | ✅ PASS |
| 20 | `GET /api/telemetry/joint/6` returns 200 | JointTelemetry JSON for J6 | ✅ PASS |
| 21 | `GET /api/telemetry/joint/0` returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 22 | `GET /api/telemetry/joint/7` returns 400 | HTTP 400 Bad Request | ✅ PASS |
| 23 | Tick count increments between requests | Value increases on each GET | ✅ PASS |

### 3.3 Live Telemetry Updates (At Rest)

| # | Test | Expected | Status |
|---|---|---|---|
| 24 | Tick counter increments in summary bar | Number increases every ~50ms | ✅ PASS |
| 25 | Timestamp updates in summary bar | Clock value updates continuously | ✅ PASS |
| 26 | All joint positions show 0.00° at home | Robot at rest — no position change | ✅ PASS |
| 27 | Velocity shows near 0°/s at rest | Smoothed velocity near zero | ✅ PASS |
| 28 | Temperature stays near 25°C at rest | No load — minimal heating | ✅ PASS |
| 29 | Current shows near idle value at rest | ~0.2A base current visible | ✅ PASS |
| 30 | Sparklines remain flat at rest | Horizontal line at zero | ✅ PASS |

### 3.4 Live Telemetry During Simulation

| # | Test | Expected | Status |
|---|---|---|---|
| 31 | Start simulation from simulation.html, return to dashboard | Data updates reflect motion | ✅ PASS |
| 32 | Position values change during motion | Joint angles updating per tick | ✅ PASS |
| 33 | Velocity values increase during motion | Non-zero values visible | ✅ PASS |
| 34 | Temperature rises under motor load | Gauge fill increases during motion | ✅ PASS |
| 35 | Current increases during motion | Bar width increases under load | ✅ PASS |
| 36 | Acceleration spikes at start and end of motion | Non-zero values at transition | ✅ PASS |
| 37 | Velocity sparklines show wave pattern during motion | Canvas shows line oscillation | ✅ PASS |
| 38 | Max velocity summary updates to highest observed | Summary bar reflects peak | ✅ PASS |
| 39 | Max temperature summary updates during motion | Increases as joints heat up | ✅ PASS |
| 40 | Max current summary updates during motion | Increases with velocity load | ✅ PASS |

### 3.5 Temperature Thresholds

| # | Test | Expected | Status |
|---|---|---|---|
| 41 | Temperature below 60°C — no warning colour | Table row normal colour | ✅ PASS |
| 42 | Temperature 60–79°C — warning colour (amber) | Table row turns amber | ✅ PASS |
| 43 | Temperature >= 80°C — danger colour (red) | Table row turns red | ✅ PASS |
| 44 | Gauge fill turns warm (amber) at 60°C | Gauge colour changes at threshold | ✅ PASS |
| 45 | Gauge fill turns hot (red) at 80°C | Gauge colour changes at threshold | ✅ PASS |
| 46 | Colour resets when temperature drops | Row and gauge return to normal | ✅ PASS |

### 3.6 Velocity Sparklines

| # | Test | Expected | Status |
|---|---|---|---|
| 47 | Sparkline canvas renders without errors | No blank or broken canvas | ✅ PASS |
| 48 | Sparkline shows last 60 samples | History scrolls left as new data arrives | ✅ PASS |
| 49 | Zero line visible in sparkline | Horizontal reference line at centre | ✅ PASS |
| 50 | Positive velocity renders above zero line | Line rises above centre | ✅ PASS |
| 51 | Negative velocity renders below zero line | Line falls below centre | ✅ PASS |
| 52 | Sparkline value label updates per tick | Text shows current velocity | ✅ PASS |

### 3.7 Navigation

| # | Test | Expected | Status |
|---|---|---|---|
| 53 | Nav links visible: Control, Simulation, Trajectory, Dashboard | All four links present | ✅ PASS |
| 54 | Dashboard link highlighted as active | Active class applied | ✅ PASS |
| 55 | Navigate to Control and back | WebSocket reconnects on return | ✅ PASS |
| 56 | All other pages have Dashboard nav link | Updated nav in all HTML files | ✅ PASS |

### 3.8 WebSocket Resilience

| # | Test | Expected | Status |
|---|---|---|---|
| 57 | Stop backend — WS badge turns red | Badge shows disconnected | ✅ PASS |
| 58 | Restart backend — WS reconnects within 3s | Badge turns green, data resumes | ✅ PASS |
| 59 | Open multiple tabs | All tabs receive same telemetry ticks | ✅ PASS |
| 60 | Backend sends immediately on connect | No blank state after connection | ✅ PASS |

---

## 4. Bug Fixed During Testing

| Bug | Root Cause | Fix |
|---|---|---|
| `updateTableRow` — `Cannot read properties of null (reading 'appendChild')` | `<tbody id="telemetry-tbody">` was a direct child of `<body>` in `setupDOM()`. jsdom strips orphan `tbody` elements not inside a `<table>`, returning `null` from `getElementById`. | Wrapped `<tbody>` inside `<table>` in `setupDOM()`. Same root cause as the Phase 4 dashboard fix. |

---

## 5. Summary

| Layer | Phase | Tests | Passed | Failed |
|---|---|---|---|---|
| Backend (JUnit) | Phase 1 | 19 | 19 | 0 |
| Backend (JUnit) | Phase 2 | 53 | 53 | 0 |
| Backend (JUnit) | Phase 3 | 66 | 66 | 0 |
| Backend (JUnit) | Phase 4 | 78 | 78 | 0 |
| Backend (JUnit) | Phase 5 | 75 | 75 | 0 |
| Frontend (Jest) | Phase 1 | 54 | 54 | 0 |
| Frontend (Jest) | Phase 2 | 16 | 16 | 0 |
| Frontend (Jest) | Phase 3 | 37 | 37 | 0 |
| Frontend (Jest) | Phase 4 | 30 | 30 | 0 |
| Frontend (Jest) | Phase 5 | 44 | 44 | 0 |
| Manual (Browser) | Phase 1 | 27 | 27 | 0 |
| Manual (Browser) | Phase 2 | 31 | 31 | 0 |
| Manual (Browser) | Phase 3 | 52 | 52 | 0 |
| Manual (Browser) | Phase 4 | 67 | 67 | 0 |
| Manual (Browser) | Phase 5 | 60 | 60 | 0 |
| **Total** | **All** | **709** | **709** | **0** |

---

## 6. Key Observations

**Virtual Sensor Hub:**
The `VirtualSensorHub` maintains one stateful sensor instance per joint per
sensor type across all ticks. This means velocity, acceleration, and temperature
readings carry history from tick to tick, producing smooth and physically
plausible telemetry rather than isolated per-tick values.

**Low-Pass Filtering:**
Both `VelocitySensor` and `AccelerationSensor` apply a low-pass filter
(alpha = 0.3) to smooth raw delta readings. This prevents single-tick position
jumps from producing unrealistic velocity spikes in the telemetry dashboard.

**Thermal Model:**
`TemperatureSensor` implements a simple first-order thermal model where
temperature rises proportionally to `|velocityDps|` (motor load) and
decays toward ambient (25°C) when idle. Small Gaussian noise (±0.1°C) is
added for realism. The model is bounded to [25°C, 100°C].

**Current Model:**
`CurrentSensor` computes motor current as idle + velocity contribution +
acceleration contribution + noise. Current spikes during acceleration
phases and returns to near-idle when the joint is stationary.

**WebSocket Endpoint:**
`/ws/telemetry` runs independently of `/ws/simulation` registered in Phase 3.
Spring supports multiple `WebSocketConfigurer` beans, so both endpoints coexist
without conflict. The telemetry tick loop starts automatically on
`TelemetryService` construction and runs indefinitely at 20 Hz.

**Shared Robot Instance:**
`TelemetryService` receives the `Robot` instance from `SimulationService`
via constructor injection. This means the telemetry always reflects the
live robot state driven by the simulation or trajectory engine, with no
data duplication or synchronisation overhead.

**Dashboard Performance:**
The velocity sparkline canvas is redrawn on every WebSocket tick (20 Hz).
Canvas dimensions are synced to CSS layout on each draw to handle
window resizing correctly. The sparkline maintains a 60-sample ring buffer
per joint — approximately 3 seconds of history at 20 Hz.

---

## 7. Phase 5 Deliverable

> **Real-Time Digital Twin Dashboard**
>
> - VirtualSensorHub generating position, velocity, acceleration, temperature,
>   and current for all 6 joints on every 50ms tick
> - Low-pass filtered velocity and acceleration sensors
> - First-order thermal model with ambient cooling and load heating
> - Motor current model with idle baseline, velocity gain, and acceleration spike
> - TelemetryService tick loop at 20 Hz sharing the live Robot instance
> - WebSocket endpoint /ws/telemetry broadcasting TelemetrySnapshot per tick
> - REST endpoints: GET /api/telemetry/current, GET /api/telemetry/joint/{id}
> - Live telemetry dashboard with joint table, temperature gauges,
>   current bars, and velocity sparklines
> - Temperature threshold colouring: normal / warning (60°C) / danger (80°C)
> - Auto-reconnecting TelemetryWS client
> - All 709 tests passing across backend, frontend, and manual verification

**Phase 5 status: ✅ COMPLETE — ready to proceed to Phase 6 (Safety + Fault Simulation)**