# Simulation Engine

## Overview

The simulation engine drives the robot arm through time by interpolating
joint angles from a start pose to a target pose over a configured duration.
It runs at 20 Hz (50ms per tick) on a dedicated daemon thread.

---

## Lifecycle

IDLE → start() → RUNNING → pause() → PAUSED
│ │
│ resume()
│ │
▼ ▼
tick() ←──────────── RUNNING
│
target reached
│
▼
STOPPED
│
reset()
│
▼
IDLE


---

## Physics Model (Phase 3)

Phase 3 uses **linear interpolation (LERP)** between the start and target angles:

angle(t) = start + t * (target - start) where t ∈ [0.0, 1.0]
t = elapsedMs / durationMs


A simple low-pass filter (α = 0.3) is applied to velocity and acceleration
readings from the virtual sensors to smooth noisy delta values.

---

## Trapezoidal Velocity Profile (Phase 4)

Phase 4 replaces LERP with a **trapezoidal profile** per joint axis.

Three phases:

Velocity
^
| ___________
| /
| /
|/__________> Time
t_acc t_cruise t_dec


- **Acceleration phase** (0 → t_acc): velocity rises at maxAcceleration
- **Cruise phase** (t_acc → t_cruise): constant velocity at maxVelocity (or lower)
- **Deceleration phase** (t_cruise → end): velocity falls at maxAcceleration

If the displacement is too small for a full trapezoid, a **triangular profile**
is used (cruise phase duration = 0).

Default limits:

| Parameter | Default |
|---|---|
| Max velocity | 90 °/s |
| Max acceleration | 180 °/s² |
| Sample interval | 50 ms |

---

## Virtual Sensors

Each joint has four virtual sensors updated on every tick:

| Sensor | Model |
|---|---|
| VelocitySensor | (currentPos − prevPos) / tickInterval, low-pass filtered |
| AccelerationSensor | (currentVel − prevVel) / tickInterval, low-pass filtered |
| TemperatureSensor | Rises with \|velocity\| (heating rate 0.05 °C per °/s per tick), decays to 25 °C ambient |
| CurrentSensor | idleCurrent + velocityGain × \|vel\| + accelerationGain × \|acc\| + noise |

Low-pass filter formula:

smoothed = α × raw + (1 − α) × previous α = 0.3


---

## WebSocket Broadcast

On every tick the `SimulationEngine` notifies all registered listeners.
`RobotWebSocketHandler` receives the `SimulationState` and broadcasts it
as JSON to all connected browser clients on `/ws/simulation`.

`TelemetryService` receives the `TelemetrySnapshot` and broadcasts it
on `/ws/telemetry`.

Both endpoints auto-reconnect on the frontend with a 3-second retry delay.

---

## Tick Rate Summary

| Component | Rate | Thread |
|---|---|---|
| SimulationEngine | 20 Hz (50ms) | simulation-engine (daemon) |
| TelemetryService | 20 Hz (50ms) | telemetry-tick (daemon) |
| TrajectoryService | 20 Hz (50ms) | trajectory-tick (daemon) |
| Safety polling (frontend) | 2 Hz (500ms) | Browser setInterval |
| Analytics auto-refresh | 0.5 Hz (2000ms) | Browser setInterval |