# Architecture

## Overview

The Robot Digital Twin platform is a full-stack web application with a
Spring Boot backend and a plain HTML/CSS/JavaScript frontend. There is
no physical robot — the entire system is simulated in software.

---

## Layer Diagram

Browser (HTML / CSS / JavaScript)
│
├── Three.js (3D robot renderer)
├── Chart.js (analytics charts)
├── REST (fetch) (commands and queries)
└── WebSocket (live simulation and telemetry)
│
Spring Boot Backend
│
┌───────┼────────────────────┐
│ │ │
Robot Simulation Safety
Model Engine Engine
│ │ │
Kinematics Trajectory Alarm
Engine Planner Engine
│ │ │
FK / IK Motion Fault
Controller Injector
│ │ │
└───────┴────────────────────┘
│
Virtual Sensors
(Velocity / Acceleration /
Temperature / Current)
│
Data Logger + Analytics Engine
│
In-Memory Store
(MeasurementStore / SessionStore)


---

## Backend Packages

| Package | Responsibility |
|---|---|
| `model` | Plain data objects (Joint, RobotState, TelemetrySnapshot, etc.) |
| `kinematics` | Forward kinematics via DH matrices, IK stub |
| `simulation` | SimulationEngine tick loop, SimulationClock, PhysicsModel |
| `trajectory` | TrapezoidalProfile, TrajectoryPlanner, MotionController |
| `sensor` | VirtualSensorHub, per-joint sensor models |
| `safety` | SafetyEngine, SafetyZone, CollisionChecker |
| `alarm` | AlarmEngine, alarm level mapping |
| `fault` | FaultInjector, fault type overrides |
| `logging` | DataLogger, SessionManager |
| `analytics` | AnalyticsEngine, MetricAccumulator |
| `repository` | MeasurementStore, SessionStore (in-memory) |
| `service` | Application-layer orchestration for each domain |
| `controller` | REST controllers for each domain |
| `websocket` | WebSocket handlers and session managers |
| `config` | CORS, WebSocket registration |

---

## Frontend Pages

| Page | Description |
|---|---|
| `index.html` | 3D robot viewer and joint sliders (Phase 1–2) |
| `simulation.html` | Simulation controls and real-time WebSocket updates (Phase 3) |
| `trajectory.html` | Trajectory planning, preview table, and execution (Phase 4) |
| `dashboard.html` | Live telemetry dashboard with gauges and sparklines (Phase 5) |
| `safety.html` | Safety status, alarm list, and fault injection (Phase 6) |
| `analytics.html` | Session management and analytics charts (Phase 7) |

---

## Communication

- **REST** — used for all commands and one-shot queries (start, stop, set angles, get report).
- **WebSocket /ws/simulation** — broadcasts `SimulationState` JSON on every 50ms tick.
- **WebSocket /ws/telemetry** — broadcasts `TelemetrySnapshot` JSON on every 50ms tick.

---

## Tick Rate

The simulation engine and telemetry hub both run at **20 Hz (50ms per tick)**
on dedicated daemon threads via `ScheduledExecutorService`.

---

## Data Flow per Tick

SimulationEngine.tick()
│
▼
Robot (joint angles updated)
│
▼
VirtualSensorHub.tick() → JointTelemetry[6]
│
▼
TelemetrySnapshot
│
├── WebSocket /ws/telemetry → Browser dashboard
├── SafetyService.processTick()
│ ├── FaultInjector.applyFaults()
│ ├── SafetyEngine.check()
│ └── AlarmEngine.process()
└── DataLogger.log() → MeasurementStore