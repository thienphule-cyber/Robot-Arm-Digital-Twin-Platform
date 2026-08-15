# Robot Arm Digital Twin Simulation Platform

A web-based digital twin of a 6-DOF industrial robot arm.
No physical robot required — the entire system runs in software.

---

## Features

| Phase | Feature |
|---|---|
| 1 | 3D robot viewer with joint sliders and live angle control |
| 2 | Forward kinematics (DH convention) with live end-effector pose |
| 3 | Simulation engine (20 Hz) with WebSocket real-time updates |
| 4 | Trajectory planning with trapezoidal velocity profile |
| 5 | Real-time digital twin dashboard with virtual sensors |
| 6 | Safety engine, alarm management, and fault injection |
| 7 | Data logging and analytics with session management |

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 3.3 |
| 3D Rendering | Three.js (r128) |
| Charts | Chart.js 4.4 |
| Frontend | HTML5, CSS3, JavaScript ES6+ |
| Testing (backend) | JUnit 5, Mockito |
| Testing (frontend) | Jest 29, jsdom |
| Build | Maven |

---

## Project Structure

robot-digital-twin/
├── backend/
│ ├── src/main/java/com/robotdigitaltwin/
│ │ ├── model/ # Data objects
│ │ ├── kinematics/ # FK engine, DH matrices
│ │ ├── simulation/ # SimulationEngine, clock, physics
│ │ ├── trajectory/ # Trapezoidal profile, planner
│ │ ├── motion/ # MotionController
│ │ ├── sensor/ # Virtual sensor hub
│ │ ├── safety/ # SafetyEngine, SafetyZone
│ │ ├── alarm/ # AlarmEngine
│ │ ├── fault/ # FaultInjector
│ │ ├── logging/ # DataLogger, SessionManager
│ │ ├── analytics/ # AnalyticsEngine, MetricAccumulator
│ │ ├── repository/ # In-memory stores
│ │ ├── service/ # Application-layer services
│ │ ├── controller/ # REST controllers
│ │ ├── websocket/ # WebSocket handlers
│ │ └── config/ # CORS, WebSocket registration
│ └── pom.xml
├── frontend/
│ ├── index.html # Control page
│ ├── simulation.html # Simulation page
│ ├── trajectory.html # Trajectory planning page
│ ├── dashboard.html # Live telemetry dashboard
│ ├── safety.html # Safety and fault injection
│ ├── analytics.html # Analytics and session history
│ ├── css/
│ ├── js/
│ └── tests/
├── docs/
│ ├── api.md
│ ├── architecture.md
│ ├── kinematics.md
│ ├── safety.md
│ └── simulation.md
├── scripts/
│ ├── create_structure.sh
│ ├── phase1.sh – phase7.sh
│ ├── start.sh
│ └── stop.sh
└── README.md


---

## Quick Start

### Prerequisites

- Java 21+
- Maven 3.8+
- Node.js 18+ (for frontend tests only)

### Run

```bash
# Clone the repository
git clone https://github.com/<your-username>/robot-digital-twin.git
cd robot-digital-twin

# Start backend and frontend (opens browser automatically)
chmod +x scripts/start.sh
./scripts/start.sh

# Stop
./scripts/stop.sh
```

Custom ports:

```bash
./scripts/start.sh 9090 4000
```

### Open pages

| Page | URL |
|---|---|
| Control | http://localhost:3000 |
| Simulation | http://localhost:3000/simulation.html |
| Trajectory | http://localhost:3000/trajectory.html |
| Dashboard | http://localhost:3000/dashboard.html |
| Safety | http://localhost:3000/safety.html |
| Analytics | http://localhost:3000/analytics.html |

---

## Tests

### Backend

```bash
cd backend
mvn test
```

### Frontend

```bash
cd frontend
npm install
npm test
npm run test:coverage
```

---

## Test Results

| Layer | Tests | Status |
|---|---|---|
| Backend (JUnit) | 484 | ✅ All pass |
| Frontend (Jest) | 261 | ✅ All pass |
| Manual (Browser) | 274 | ✅ All pass |
| **Total** | **1019** | ✅ |

---

## REST API

Base URL: `http://localhost:8080/api`

Full reference: [`docs/api.md`](docs/api.md)

| Domain | Key endpoints |
|---|---|
| Robot | `/robot/state`, `/robot/joints`, `/robot/reset` |
| Kinematics | `/kinematics/forward` |
| Simulation | `/simulation/start`, `/simulation/pause`, `/simulation/stop` |
| Trajectory | `/trajectory/plan`, `/trajectory/execute`, `/trajectory/abort` |
| Telemetry | `/telemetry/current`, `/telemetry/joint/{id}` |
| Safety | `/safety/status`, `/safety/alarms`, `/safety/acknowledge` |
| Fault | `/fault/inject`, `/fault/clear`, `/fault/events` |
| Analytics | `/analytics/report`, `/analytics/sessions`, `/analytics/session/start` |

## WebSocket

| Endpoint | Description |
|---|---|
| `ws://localhost:8080/ws/simulation` | SimulationState per tick |
| `ws://localhost:8080/ws/telemetry` | TelemetrySnapshot per tick |

---

## Documentation

| File | Description |
|---|---|
| [`docs/api.md`](docs/api.md) | Full REST and WebSocket reference |
| [`docs/architecture.md`](docs/architecture.md) | System architecture and data flow |
| [`docs/kinematics.md`](docs/kinematics.md) | DH parameters and FK math |
| [`docs/safety.md`](docs/safety.md) | Safety engine, alarm levels, fault types |
| [`docs/simulation.md`](docs/simulation.md) | Simulation engine and sensor models |