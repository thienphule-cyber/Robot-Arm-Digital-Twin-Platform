# API Reference

Base URL: `http://localhost:8080/api`

---

## Robot

| Method | Endpoint | Description |
|---|---|---|
| GET | `/robot/state` | Current robot state (all 6 joints) |
| POST | `/robot/joints` | Set joint angles |
| POST | `/robot/reset` | Reset robot to home position |

**POST /robot/joints body:**
```json
{ "angles": { "1": 30.0, "2": -20.0, "3": 45.0 } }
```

---

## Kinematics

| Method | Endpoint | Description |
|---|---|---|
| GET | `/kinematics/forward` | FK from current joint state |
| POST | `/kinematics/forward` | FK from provided angles |

**POST /kinematics/forward body:**
```json
{ "angles": [30.0, -20.0, 45.0, 0.0, 0.0, 0.0] }
```

---

## Simulation

| Method | Endpoint | Description |
|---|---|---|
| GET | `/simulation/state` | Current simulation state |
| POST | `/simulation/start` | Start simulation |
| POST | `/simulation/pause` | Pause simulation |
| POST | `/simulation/resume` | Resume paused simulation |
| POST | `/simulation/stop` | Stop simulation |
| POST | `/simulation/reset` | Reset robot to home |

**POST /simulation/start body:**
```json
{ "targetAngles": [30.0, -20.0, 45.0, 0.0, 0.0, 0.0], "durationMs": 5000 }
```

---

## Trajectory

| Method | Endpoint | Description |
|---|---|---|
| POST | `/trajectory/plan` | Plan trajectory, return points |
| POST | `/trajectory/execute` | Plan and execute immediately |
| GET | `/trajectory/state` | Current motion state |
| POST | `/trajectory/abort` | Abort ongoing motion |

**POST /trajectory/plan and /trajectory/execute body:**
```json
{
  "targetAngles": [30.0, -20.0, 45.0, 0.0, 0.0, 0.0],
  "durationMs": 5000,
  "maxVelocity": 90.0,
  "maxAcceleration": 180.0
}
```

---

## Telemetry

| Method | Endpoint | Description |
|---|---|---|
| GET | `/telemetry/current` | Latest telemetry snapshot (all 6 joints) |
| GET | `/telemetry/joint/{id}` | Latest telemetry for one joint (1–6) |

---

## Safety

| Method | Endpoint | Description |
|---|---|---|
| GET | `/safety/status` | Emergency stop flag + active violations |
| GET | `/safety/alarms` | Active alarm list |
| GET | `/safety/alarms/history` | Full alarm history |
| POST | `/safety/acknowledge` | Acknowledge all active alarms |

---

## Fault

| Method | Endpoint | Description |
|---|---|---|
| POST | `/fault/inject` | Inject a fault |
| POST | `/fault/clear` | Clear all active faults |
| GET | `/fault/events` | Fault event history |
| GET | `/fault/active` | Currently active faults |

**POST /fault/inject body:**
```json
{ "type": "OVERCURRENT", "jointId": 3 }
```

Fault types: `OVERCURRENT`, `OVERTEMPERATURE`, `ENCODER_FAILURE`, `COLLISION`, `COMMUNICATION_FAILURE`

---

## Analytics

| Method | Endpoint | Description |
|---|---|---|
| GET | `/analytics/report` | Analytics report for current session |
| GET | `/analytics/sessions` | All recorded sessions |
| GET | `/analytics/sessions/{id}` | Report for a specific session |
| POST | `/analytics/session/start` | Start a new logging session |
| POST | `/analytics/session/stop` | Stop current session |
| POST | `/analytics/session/reset` | Reset current session |
| GET | `/analytics/measurements` | Raw measurements for current session |

---

## WebSocket Endpoints

| Endpoint | Description | Message format |
|---|---|---|
| `ws://localhost:8080/ws/simulation` | Simulation state per tick | `SimulationState` JSON |
| `ws://localhost:8080/ws/telemetry` | Telemetry snapshot per tick | `TelemetrySnapshot` JSON |