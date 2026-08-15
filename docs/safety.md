# Safety and Fault Simulation

## Safety Engine

`SafetyEngine` runs on every simulation tick and checks all 6 joints
against the following limits:

| Check | Default Limit |
|---|---|
| Joint position | Per-joint min/max (see kinematics.md) |
| Joint velocity | 180 °/s |
| Joint acceleration | 360 °/s² |
| Motor temperature | 85 °C |
| Motor current | 8 A |

Each check that fails produces a `SafetyViolation` with:
- violation type
- affected joint id and name
- actual value vs limit value
- human-readable message

---

## Alarm Level Mapping

| Violation Type | Alarm Level |
|---|---|
| CURRENT_LIMIT | CRITICAL |
| COLLISION | CRITICAL |
| JOINT_LIMIT | HIGH |
| VELOCITY_LIMIT | HIGH |
| TEMPERATURE_LIMIT | HIGH |
| ACCELERATION_LIMIT | MEDIUM |
| WORKSPACE_LIMIT | MEDIUM |

**CRITICAL alarms trigger an automatic emergency stop.**
The simulation engine is halted and the E-STOP flag is set.
The flag is only cleared by clicking Acknowledge or Clear Faults.

---

## Safety Zone

The default workspace is a cylinder around the robot base:

| Parameter | Value |
|---|---|
| Min reach (inner/collision zone) | 100 mm |
| Max reach (outer boundary) | 900 mm |
| Min Z height | −50 mm |
| Max Z height | 1200 mm |

End-effector positions inside the inner zone produce a `COLLISION` violation.
Positions outside the outer cylinder or outside the Z range produce a
`WORKSPACE_LIMIT` violation.

---

## Alarm Engine

`AlarmEngine` converts violations to `Alarm` objects and maintains:
- **Active alarms** — unacknowledged alarms currently affecting the system
- **Alarm history** — all alarms ever generated (last 100 retained)

Calling `acknowledgeAll()` clears the active list and marks all entries acknowledged.

---

## Fault Injection

Faults are injected via `POST /api/fault/inject` and override telemetry
values on every tick until cleared.

| Fault Type | Effect |
|---|---|
| OVERCURRENT | Sets currentA to 12.0 A (above 8 A limit → CRITICAL alarm) |
| OVERTEMPERATURE | Sets temperatureC to 95 °C (above 85 °C limit → HIGH alarm) |
| ENCODER_FAILURE | Adds ±50° noise to joint position |
| COLLISION | Sets velocityDps to 999 °/s (→ VELOCITY_LIMIT violation) |
| COMMUNICATION_FAILURE | Freezes velocity and acceleration to 0 |

Clearing faults via `POST /api/fault/clear` removes all active overrides,
clears active alarms, and resets the emergency stop flag.

---

## Emergency Stop Flow

```
SafetyEngine detects CURRENT_LIMIT or COLLISION violation
        │
        ▼
AlarmEngine creates CRITICAL alarm
        │
        ▼
SafetyService.processTick() detects hasCriticalAlarm() == true
        │
        ▼
SimulationService.stop() called
emergencyStopActive = true
        │
        ▼
E-STOP banner appears on safety.html
E-STOP badge blinks red
        │
        ▼
Operator clicks Acknowledge & Reset
        │
        ▼
AlarmEngine.acknowledgeAll()
emergencyStopActive = false
E-STOP banner hidden
```