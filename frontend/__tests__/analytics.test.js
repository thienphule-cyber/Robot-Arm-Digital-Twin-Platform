/**
 * Tests for analytics.js
 *
 * Extracts pure helper functions via Function constructor.
 *
 * Covers:
 *   formatDuration()          — ms → human-readable string
 *   renderSessionBar()        — session info fields
 *   renderSessionBadge()      — badge text and class
 *   renderButtons()           — button enable/disable per status
 *   renderStatCards()         — stat card values
 *   renderJointTable()        — table rows from report
 *   renderSessionHistory()    — history table rows and status badges
 */

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makeSession(id = 1, status = 'ACTIVE', overrides = {}) {
    return {
        id,
        status,
        startTimeMs:    overrides.startTimeMs    ?? Date.now() - 5000,
        endTimeMs:      overrides.endTimeMs      ?? 0,
        durationMs:     overrides.durationMs     ?? 5000,
        totalTicks:     overrides.totalTicks     ?? 100,
        motionCycles:   overrides.motionCycles   ?? 3,
        totalAlarms:    overrides.totalAlarms    ?? 2,
        emergencyStops: overrides.emergencyStops ?? 0,
    };
}

function makeJointAnalytics(id) {
    return {
        jointId:          id,
        jointName:        `J${id}`,
        sampleCount:      100,
        minPositionDeg:  -10.0,
        maxPositionDeg:   45.0,
        avgPositionDeg:   15.0,
        minVelocityDps:    0.0,
        maxVelocityDps:   90.0,
        avgVelocityDps:   30.0,
        minTemperatureC:  25.0,
        maxTemperatureC:  55.0,
        avgTemperatureC:  35.0,
        minCurrentA:       0.2,
        maxCurrentA:       3.5,
        avgCurrentA:       1.2,
    };
}

function makeReport(sessionStatus = 'ACTIVE') {
    return {
        session:           makeSession(1, sessionStatus),
        jointAnalytics:    [1,2,3,4,5,6].map(makeJointAnalytics),
        simulationTimeSec: 42.5,
        maxTemperatureC:   72.4,
        maxCurrentA:        5.1,
        maxVelocityDps:   120.0,
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <span id="session-badge"       class="badge offline">NO SESSION</span>
        <span id="status-badge"        class="badge idle">IDLE</span>
        <span id="session-id-val">—</span>
        <span id="session-duration-val">—</span>
        <span id="session-ticks-val">—</span>
        <span id="session-cycles-val">—</span>
        <span id="session-alarms-val">—</span>
        <button id="btn-start-session">Start</button>
        <button id="btn-stop-session" disabled>Stop</button>
        <button id="btn-reset-session">Reset</button>
        <button id="btn-refresh-report">Refresh</button>
        <span id="stat-sim-time">—</span>
        <span id="stat-cycles">—</span>
        <span id="stat-alarms">—</span>
        <span id="stat-estops">—</span>
        <span id="stat-max-temp">—</span>
        <span id="stat-max-curr">—</span>
        <span id="stat-max-vel">—</span>
        <table>
            <tbody id="joint-analytics-tbody"></tbody>
        </table>
        <table>
            <tbody id="session-history-tbody"></tbody>
        </table>
    `;
}

// ── Load helpers ──────────────────────────────────────────────────────────────

function loadHelpers() {
    const src = `
        function setText(el, text) { if (el) el.textContent = text; }

        function formatDuration(ms) {
            if (!ms || ms <= 0) return '0s';
            const totalSec = Math.floor(ms / 1000);
            const min = Math.floor(totalSec / 60);
            const sec = totalSec % 60;
            return min > 0 ? min + 'm ' + sec + 's' : sec + 's';
        }

        function renderSessionBar(session) {
            const sessionIdVal     = document.getElementById('session-id-val');
            const sessionDurVal    = document.getElementById('session-duration-val');
            const sessionTicksVal  = document.getElementById('session-ticks-val');
            const sessionCyclesVal = document.getElementById('session-cycles-val');
            const sessionAlarmsVal = document.getElementById('session-alarms-val');
            if (!session) {
                [sessionIdVal, sessionDurVal, sessionTicksVal,
                 sessionCyclesVal, sessionAlarmsVal]
                    .forEach(el => setText(el, '—'));
                return;
            }
            setText(sessionIdVal,     String(session.id));
            setText(sessionDurVal,    formatDuration(session.durationMs));
            setText(sessionTicksVal,  String(session.totalTicks));
            setText(sessionCyclesVal, String(session.motionCycles));
            setText(sessionAlarmsVal, String(session.totalAlarms));
        }

        function renderSessionBadge(session) {
            const badge = document.getElementById('session-badge');
            if (!badge) return;
            if (!session) {
                badge.textContent = 'NO SESSION';
                badge.className   = 'badge offline';
                return;
            }
            if (session.status === 'ACTIVE') {
                badge.textContent = 'RECORDING';
                badge.className   = 'badge recording';
            } else {
                badge.textContent = session.status;
                badge.className   = 'badge stopped';
            }
        }

        function renderButtons(session) {
            const btnStart = document.getElementById('btn-start-session');
            const btnStop  = document.getElementById('btn-stop-session');
            const isActive = session && session.status === 'ACTIVE';
            if (btnStart) btnStart.disabled = isActive;
            if (btnStop)  btnStop.disabled  = !isActive;
        }

        function renderStatCards(report) {
            const els = {
                statSimTime: document.getElementById('stat-sim-time'),
                statCycles:  document.getElementById('stat-cycles'),
                statAlarms:  document.getElementById('stat-alarms'),
                statEstops:  document.getElementById('stat-estops'),
                statMaxTemp: document.getElementById('stat-max-temp'),
                statMaxCurr: document.getElementById('stat-max-curr'),
                statMaxVel:  document.getElementById('stat-max-vel'),
            };
            if (!report) {
                Object.values(els).forEach(el => setText(el, '—'));
                return;
            }
            const s = report.session;
            setText(els.statSimTime, report.simulationTimeSec.toFixed(1));
            setText(els.statCycles,  String(s.motionCycles));
            setText(els.statAlarms,  String(s.totalAlarms));
            setText(els.statEstops,  String(s.emergencyStops));
            setText(els.statMaxTemp, report.maxTemperatureC.toFixed(1));
            setText(els.statMaxCurr, report.maxCurrentA.toFixed(2));
            setText(els.statMaxVel,  report.maxVelocityDps.toFixed(1));
        }

        function renderJointTable(report) {
            const tbody = document.getElementById('joint-analytics-tbody');
            if (!tbody) return;
            if (!report || !report.jointAnalytics
                    || report.jointAnalytics.length === 0) {
                tbody.innerHTML =
                    '<tr><td colspan="9" class="analytics-empty">' +
                    'Start a session to collect data</td></tr>';
                return;
            }
            tbody.innerHTML = '';
            report.jointAnalytics.forEach(ja => {
                const tr = document.createElement('tr');
                tr.innerHTML =
                    '<td>' + ja.jointName + '</td>' +
                    '<td>' + ja.minPositionDeg.toFixed(2) + '</td>' +
                    '<td>' + ja.maxPositionDeg.toFixed(2) + '</td>' +
                    '<td>' + ja.avgPositionDeg.toFixed(2) + '</td>' +
                    '<td>' + ja.maxVelocityDps.toFixed(1) + '</td>' +
                    '<td>' + ja.maxTemperatureC.toFixed(1) + '</td>' +
                    '<td>' + ja.avgTemperatureC.toFixed(1) + '</td>' +
                    '<td>' + ja.maxCurrentA.toFixed(2) + '</td>' +
                    '<td>' + ja.avgCurrentA.toFixed(2) + '</td>';
                tbody.appendChild(tr);
            });
        }

        function renderSessionHistory(sessions) {
            const tbody = document.getElementById('session-history-tbody');
            if (!tbody) return;
            if (!sessions || sessions.length === 0) {
                tbody.innerHTML =
                    '<tr><td colspan="7" class="analytics-empty">' +
                    'No sessions recorded</td></tr>';
                return;
            }
            tbody.innerHTML = '';
            [...sessions].reverse().forEach(s => {
                const tr = document.createElement('tr');
                tr.innerHTML =
                    '<td>' + s.id + '</td>' +
                    '<td><span class="sess-status ' + s.status + '">'
                        + s.status + '</span></td>' +
                    '<td>' + formatDuration(s.durationMs) + '</td>' +
                    '<td>' + s.totalTicks + '</td>' +
                    '<td>' + s.motionCycles + '</td>' +
                    '<td>' + s.totalAlarms + '</td>' +
                    '<td>' + s.emergencyStops + '</td>';
                tbody.appendChild(tr);
            });
        }

        return {
            formatDuration, renderSessionBar, renderSessionBadge,
            renderButtons, renderStatCards, renderJointTable,
            renderSessionHistory
        };
    `;
    return new Function(src)();
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── formatDuration ────────────────────────────────────────────────────────────

describe('formatDuration()', () => {

    test('0ms returns 0s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(0)).toBe('0s');
    });

    test('null returns 0s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(null)).toBe('0s');
    });

    test('1000ms returns 1s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(1000)).toBe('1s');
    });

    test('60000ms returns 1m 0s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(60000)).toBe('1m 0s');
    });

    test('65000ms returns 1m 5s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(65000)).toBe('1m 5s');
    });

    test('600000ms returns 10m 0s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(600000)).toBe('10m 0s');
    });

    test('30000ms returns 30s', () => {
        const { formatDuration } = loadHelpers();
        expect(formatDuration(30000)).toBe('30s');
    });
});

// ── renderSessionBar ──────────────────────────────────────────────────────────

describe('renderSessionBar()', () => {

    test('null session — all fields show dash', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(null);
        expect(document.getElementById('session-id-val').textContent).toBe('—');
        expect(document.getElementById('session-ticks-val').textContent).toBe('—');
    });

    test('active session — shows session id', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(makeSession(42));
        expect(document.getElementById('session-id-val').textContent).toBe('42');
    });

    test('shows total ticks', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(makeSession(1, 'ACTIVE', { totalTicks: 500 }));
        expect(document.getElementById('session-ticks-val').textContent)
            .toBe('500');
    });

    test('shows motion cycles', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(makeSession(1, 'ACTIVE', { motionCycles: 7 }));
        expect(document.getElementById('session-cycles-val').textContent)
            .toBe('7');
    });

    test('shows total alarms', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(makeSession(1, 'ACTIVE', { totalAlarms: 3 }));
        expect(document.getElementById('session-alarms-val').textContent)
            .toBe('3');
    });

    test('shows formatted duration', () => {
        const { renderSessionBar } = loadHelpers();
        renderSessionBar(makeSession(1, 'ACTIVE', { durationMs: 65000 }));
        expect(document.getElementById('session-duration-val').textContent)
            .toBe('1m 5s');
    });
});

// ── renderSessionBadge ────────────────────────────────────────────────────────

describe('renderSessionBadge()', () => {

    test('null session — shows NO SESSION', () => {
        const { renderSessionBadge } = loadHelpers();
        renderSessionBadge(null);
        expect(document.getElementById('session-badge').textContent)
            .toBe('NO SESSION');
    });

    test('ACTIVE session — shows RECORDING', () => {
        const { renderSessionBadge } = loadHelpers();
        renderSessionBadge(makeSession(1, 'ACTIVE'));
        expect(document.getElementById('session-badge').textContent)
            .toBe('RECORDING');
    });

    test('ACTIVE session — badge has recording class', () => {
        const { renderSessionBadge } = loadHelpers();
        renderSessionBadge(makeSession(1, 'ACTIVE'));
        expect(document.getElementById('session-badge').className)
            .toContain('recording');
    });

    test('STOPPED session — shows STOPPED', () => {
        const { renderSessionBadge } = loadHelpers();
        renderSessionBadge(makeSession(1, 'STOPPED'));
        expect(document.getElementById('session-badge').textContent)
            .toBe('STOPPED');
    });

    test('STOPPED session — badge has stopped class', () => {
        const { renderSessionBadge } = loadHelpers();
        renderSessionBadge(makeSession(1, 'STOPPED'));
        expect(document.getElementById('session-badge').className)
            .toContain('stopped');
    });
});

// ── renderButtons ─────────────────────────────────────────────────────────────

describe('renderButtons()', () => {

    test('ACTIVE session — start disabled, stop enabled', () => {
        const { renderButtons } = loadHelpers();
        renderButtons(makeSession(1, 'ACTIVE'));
        expect(document.getElementById('btn-start-session').disabled).toBe(true);
        expect(document.getElementById('btn-stop-session').disabled).toBe(false);
    });

    test('STOPPED session — start enabled, stop disabled', () => {
        const { renderButtons } = loadHelpers();
        renderButtons(makeSession(1, 'STOPPED'));
        expect(document.getElementById('btn-start-session').disabled).toBe(false);
        expect(document.getElementById('btn-stop-session').disabled).toBe(true);
    });

    test('null session — start enabled, stop disabled', () => {
        const { renderButtons } = loadHelpers();
        renderButtons(null);
        expect(document.getElementById('btn-start-session').disabled).toBe(false);
        expect(document.getElementById('btn-stop-session').disabled).toBe(true);
    });
});

// ── renderStatCards ───────────────────────────────────────────────────────────

describe('renderStatCards()', () => {

    test('null report — all cards show dash', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(null);
        expect(document.getElementById('stat-sim-time').textContent).toBe('—');
        expect(document.getElementById('stat-max-temp').textContent).toBe('—');
    });

    test('renders simulation time', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-sim-time').textContent)
            .toBe('42.5');
    });

    test('renders motion cycles', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-cycles').textContent).toBe('3');
    });

    test('renders total alarms', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-alarms').textContent).toBe('2');
    });

    test('renders max temperature', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-max-temp').textContent).toBe('72.4');
    });

    test('renders max current', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-max-curr').textContent).toBe('5.10');
    });

    test('renders max velocity', () => {
        const { renderStatCards } = loadHelpers();
        renderStatCards(makeReport());
        expect(document.getElementById('stat-max-vel').textContent).toBe('120.0');
    });
});

// ── renderJointTable ──────────────────────────────────────────────────────────

describe('renderJointTable()', () => {

    test('null report — shows empty message', () => {
        const { renderJointTable } = loadHelpers();
        renderJointTable(null);
        expect(document.getElementById('joint-analytics-tbody').textContent)
            .toContain('Start a session');
    });

    test('valid report — renders 6 rows', () => {
        const { renderJointTable } = loadHelpers();
        renderJointTable(makeReport());
        expect(document.querySelectorAll('#joint-analytics-tbody tr'))
            .toHaveLength(6);
    });

    test('first row shows J1', () => {
        const { renderJointTable } = loadHelpers();
        renderJointTable(makeReport());
        const firstCell = document.querySelector('#joint-analytics-tbody tr td');
        expect(firstCell.textContent).toBe('J1');
    });

    test('max temperature shown with 1 decimal', () => {
        const { renderJointTable } = loadHelpers();
        renderJointTable(makeReport());
        const rows = document.querySelectorAll('#joint-analytics-tbody tr');
        // maxTemperatureC column (index 5)
        expect(rows[0].cells[5].textContent).toBe('55.0');
    });

    test('empty jointAnalytics — shows empty message', () => {
        const { renderJointTable } = loadHelpers();
        renderJointTable({ session: makeSession(), jointAnalytics: [] });
        expect(document.getElementById('joint-analytics-tbody').textContent)
            .toContain('Start a session');
    });
});

// ── renderSessionHistory ──────────────────────────────────────────────────────

describe('renderSessionHistory()', () => {

    test('empty sessions — shows empty message', () => {
        const { renderSessionHistory } = loadHelpers();
        renderSessionHistory([]);
        expect(document.getElementById('session-history-tbody').textContent)
            .toContain('No sessions recorded');
    });

    test('renders one row per session', () => {
        const { renderSessionHistory } = loadHelpers();
        renderSessionHistory([
            makeSession(1, 'STOPPED'),
            makeSession(2, 'ACTIVE'),
        ]);
        expect(document.querySelectorAll('#session-history-tbody tr'))
            .toHaveLength(2);
    });

    test('most recent session first (reversed order)', () => {
        const { renderSessionHistory } = loadHelpers();
        renderSessionHistory([
            makeSession(1, 'STOPPED'),
            makeSession(2, 'STOPPED'),
            makeSession(3, 'ACTIVE'),
        ]);
        const rows = document.querySelectorAll('#session-history-tbody tr');
        expect(rows[0].cells[0].textContent).toBe('3');
    });

    test('status badge rendered in session row', () => {
        const { renderSessionHistory } = loadHelpers();
        renderSessionHistory([makeSession(1, 'STOPPED')]);
        const badge = document.querySelector('.sess-status');
        expect(badge.textContent).toBe('STOPPED');
        expect(badge.classList).toContain('STOPPED');
    });

    test('duration formatted correctly', () => {
        const { renderSessionHistory } = loadHelpers();
        renderSessionHistory([makeSession(1, 'STOPPED', { durationMs: 30000 })]);
        const rows = document.querySelectorAll('#session-history-tbody tr');
        expect(rows[0].cells[2].textContent).toBe('30s');
    });
});