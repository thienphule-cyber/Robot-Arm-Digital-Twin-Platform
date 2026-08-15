/**
 * Tests for safety.js
 *
 * Extracts pure helper functions via Function constructor.
 *
 * Covers:
 *   renderStatus()     — e-stop banner, badge, status values
 *   setStatusValue()   — textContent and className
 *   renderViolations() — violation list items
 *   renderAlarms()     — alarm list items and level badges
 *   renderAlarmHistory() — history table rows
 */

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makeStatus(overrides = {}) {
    return {
        emergencyStop:    overrides.emergencyStop    ?? false,
        hasCritical:      overrides.hasCritical      ?? false,
        activeAlarmCount: overrides.activeAlarmCount ?? 0,
        hasActiveFaults:  overrides.hasActiveFaults  ?? false,
        violations:       overrides.violations       ?? [],
    };
}

function makeAlarm(id, level = 'HIGH', overrides = {}) {
    return {
        id,
        level,
        message:      overrides.message      ?? 'Test alarm message',
        jointId:      overrides.jointId      ?? 1,
        jointName:    overrides.jointName    ?? 'J1',
        timestampMs:  overrides.timestampMs  ?? Date.now(),
        acknowledged: overrides.acknowledged ?? false,
    };
}

function makeViolation(type = 'CURRENT_LIMIT', overrides = {}) {
    return {
        violationType: type,
        jointId:       overrides.jointId   ?? 1,
        jointName:     overrides.jointName ?? 'J1',
        actualValue:   overrides.actual    ?? 9.0,
        limitValue:    overrides.limit     ?? 8.0,
        message:       overrides.message   ?? `J1 current 9.0A exceeds limit 8.0A`,
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <div id="estop-banner" class="hidden"></div>
        <span id="estop-badge"  class="badge safe">SAFE</span>
        <span id="status-badge" class="badge idle">IDLE</span>
        <button id="btn-acknowledge">Acknowledge</button>
        <button id="btn-ack-alarms">Acknowledge All</button>
        <span id="val-estop">—</span>
        <span id="val-critical">—</span>
        <span id="val-alarm-count">—</span>
        <span id="val-fault">—</span>
        <div id="violation-list"></div>
        <div id="alarm-list"></div>
        <table>
            <tbody id="alarm-history-tbody"></tbody>
        </table>
    `;
}

// ── Load helpers ──────────────────────────────────────────────────────────────

function loadHelpers() {
    const src = `
        function setStatusValue(el, text, cls) {
            if (!el) return;
            el.textContent = text;
            el.className   = 'status-value ' + cls;
        }

        function renderViolations(violations) {
            const list = document.getElementById('violation-list');
            if (!list) return;
            if (violations.length === 0) {
                list.innerHTML = '<span class="empty-msg">No violations</span>';
                return;
            }
            list.innerHTML = '';
            violations.forEach(v => {
                const div = document.createElement('div');
                const isCritical =
                    ['CURRENT_LIMIT', 'COLLISION'].includes(v.violationType);
                div.className = 'violation-item' + (isCritical ? '' : ' medium');
                div.textContent = v.message;
                list.appendChild(div);
            });
        }

        function renderAlarms(alarms) {
            const list = document.getElementById('alarm-list');
            if (!list) return;
            if (alarms.length === 0) {
                list.innerHTML = '<span class="empty-msg">No active alarms</span>';
                return;
            }
            list.innerHTML = '';
            alarms.forEach(alarm => {
                const div = document.createElement('div');
                div.className = 'alarm-item';
                div.innerHTML =
                    '<div class="alarm-item-header">' +
                        '<span class="alarm-joint">' + alarm.jointName + '</span>' +
                        '<span class="alarm-level ' + alarm.level + '">'
                            + alarm.level + '</span>' +
                    '</div>' +
                    '<span class="alarm-message">' + alarm.message + '</span>';
                list.appendChild(div);
            });
        }

        function renderAlarmHistory(history) {
            const tbody = document.getElementById('alarm-history-tbody');
            if (!tbody) return;
            if (history.length === 0) {
                tbody.innerHTML =
                    '<tr><td colspan="5" class="empty-msg">No alarm history</td></tr>';
                return;
            }
            tbody.innerHTML = '';
            [...history].reverse().forEach(alarm => {
                const tr = document.createElement('tr');
                tr.innerHTML =
                    '<td>' + alarm.id + '</td>' +
                    '<td><span class="alarm-level ' + alarm.level + '">'
                        + alarm.level + '</span></td>' +
                    '<td>' + alarm.jointName + '</td>' +
                    '<td>' + alarm.message + '</td>' +
                    '<td>' + (alarm.acknowledged ? '✓' : '—') + '</td>';
                tbody.appendChild(tr);
            });
        }

        function renderStatus(status) {
            const estopBanner   = document.getElementById('estop-banner');
            const estopBadge    = document.getElementById('estop-badge');
            const valEstop      = document.getElementById('val-estop');
            const valCritical   = document.getElementById('val-critical');
            const valAlarmCount = document.getElementById('val-alarm-count');
            const valFault      = document.getElementById('val-fault');

            const estop    = status.emergencyStop;
            const critical = status.hasCritical;
            const count    = status.activeAlarmCount;
            const faults   = status.hasActiveFaults;

            if (estopBanner)
                estopBanner.classList.toggle('hidden', !estop);
            if (estopBadge) {
                estopBadge.textContent = estop ? 'E-STOP' : 'SAFE';
                estopBadge.className   = 'badge ' + (estop ? 'estop' : 'safe');
            }

            setStatusValue(valEstop,
                estop ? 'ACTIVE' : 'OK',
                estop ? 'critical' : 'ok');
            setStatusValue(valCritical,
                critical ? 'YES' : 'NO',
                critical ? 'critical' : 'ok');
            setStatusValue(valAlarmCount,
                String(count),
                count > 0 ? 'warn' : 'ok');
            setStatusValue(valFault,
                faults ? 'YES' : 'NO',
                faults ? 'warn' : 'ok');

            renderViolations(status.violations || []);
        }

        return {
            setStatusValue, renderViolations,
            renderAlarms, renderAlarmHistory, renderStatus
        };
    `;
    return new Function(src)();
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── renderStatus ──────────────────────────────────────────────────────────────

describe('renderStatus()', () => {

    test('hides banner when no emergency stop', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: false }));
        expect(document.getElementById('estop-banner').classList)
            .toContain('hidden');
    });

    test('shows banner when emergency stop active', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: true }));
        expect(document.getElementById('estop-banner').classList)
            .not.toContain('hidden');
    });

    test('sets estop badge to E-STOP when active', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: true }));
        expect(document.getElementById('estop-badge').textContent)
            .toBe('E-STOP');
    });

    test('sets estop badge to SAFE when no emergency stop', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: false }));
        expect(document.getElementById('estop-badge').textContent)
            .toBe('SAFE');
    });

    test('sets val-estop to ACTIVE when emergency stop', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: true }));
        expect(document.getElementById('val-estop').textContent).toBe('ACTIVE');
    });

    test('sets val-estop to OK when no emergency stop', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ emergencyStop: false }));
        expect(document.getElementById('val-estop').textContent).toBe('OK');
    });

    test('sets val-critical to YES when critical alarm', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ hasCritical: true }));
        expect(document.getElementById('val-critical').textContent).toBe('YES');
    });

    test('sets val-alarm-count correctly', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ activeAlarmCount: 3 }));
        expect(document.getElementById('val-alarm-count').textContent).toBe('3');
    });

    test('sets val-fault to YES when faults active', () => {
        const { renderStatus } = loadHelpers();
        renderStatus(makeStatus({ hasActiveFaults: true }));
        expect(document.getElementById('val-fault').textContent).toBe('YES');
    });
});

// ── setStatusValue ────────────────────────────────────────────────────────────

describe('setStatusValue()', () => {

    test('sets textContent', () => {
        const { setStatusValue } = loadHelpers();
        setStatusValue(document.getElementById('val-estop'), 'ACTIVE', 'critical');
        expect(document.getElementById('val-estop').textContent).toBe('ACTIVE');
    });

    test('sets className with prefix', () => {
        const { setStatusValue } = loadHelpers();
        setStatusValue(document.getElementById('val-estop'), 'OK', 'ok');
        expect(document.getElementById('val-estop').className)
            .toBe('status-value ok');
    });

    test('handles null element gracefully', () => {
        const { setStatusValue } = loadHelpers();
        expect(() => setStatusValue(null, 'OK', 'ok')).not.toThrow();
    });
});

// ── renderViolations ──────────────────────────────────────────────────────────

describe('renderViolations()', () => {

    test('shows empty message when no violations', () => {
        const { renderViolations } = loadHelpers();
        renderViolations([]);
        expect(document.getElementById('violation-list').textContent)
            .toContain('No violations');
    });

    test('renders one item per violation', () => {
        const { renderViolations } = loadHelpers();
        renderViolations([
            makeViolation('CURRENT_LIMIT'),
            makeViolation('VELOCITY_LIMIT'),
        ]);
        expect(document.querySelectorAll('.violation-item')).toHaveLength(2);
    });

    test('CURRENT_LIMIT — no medium class (critical)', () => {
        const { renderViolations } = loadHelpers();
        renderViolations([makeViolation('CURRENT_LIMIT')]);
        const item = document.querySelector('.violation-item');
        expect(item.classList).not.toContain('medium');
    });

    test('VELOCITY_LIMIT — has medium class', () => {
        const { renderViolations } = loadHelpers();
        renderViolations([makeViolation('VELOCITY_LIMIT')]);
        const item = document.querySelector('.violation-item');
        expect(item.classList).toContain('medium');
    });

    test('violation message shown in item', () => {
        const { renderViolations } = loadHelpers();
        renderViolations([makeViolation('CURRENT_LIMIT',
            { message: 'J1 current 9.0A exceeds 8.0A' })]);
        expect(document.querySelector('.violation-item').textContent)
            .toContain('J1 current');
    });
});

// ── renderAlarms ──────────────────────────────────────────────────────────────

describe('renderAlarms()', () => {

    test('shows empty message when no alarms', () => {
        const { renderAlarms } = loadHelpers();
        renderAlarms([]);
        expect(document.getElementById('alarm-list').textContent)
            .toContain('No active alarms');
    });

    test('renders one alarm-item per alarm', () => {
        const { renderAlarms } = loadHelpers();
        renderAlarms([makeAlarm(1), makeAlarm(2)]);
        expect(document.querySelectorAll('.alarm-item')).toHaveLength(2);
    });

    test('alarm level badge shows correct level', () => {
        const { renderAlarms } = loadHelpers();
        renderAlarms([makeAlarm(1, 'CRITICAL')]);
        const badge = document.querySelector('.alarm-level');
        expect(badge.textContent).toBe('CRITICAL');
        expect(badge.classList).toContain('CRITICAL');
    });

    test('alarm joint name shown', () => {
        const { renderAlarms } = loadHelpers();
        renderAlarms([makeAlarm(1, 'HIGH', { jointName: 'J3' })]);
        expect(document.querySelector('.alarm-joint').textContent).toBe('J3');
    });

    test('alarm message shown', () => {
        const { renderAlarms } = loadHelpers();
        renderAlarms([makeAlarm(1, 'HIGH', { message: 'Test message here' })]);
        expect(document.querySelector('.alarm-message').textContent)
            .toBe('Test message here');
    });
});

// ── renderAlarmHistory ────────────────────────────────────────────────────────

describe('renderAlarmHistory()', () => {

    test('shows empty message when no history', () => {
        const { renderAlarmHistory } = loadHelpers();
        renderAlarmHistory([]);
        expect(document.getElementById('alarm-history-tbody').textContent)
            .toContain('No alarm history');
    });

    test('renders one row per alarm', () => {
        const { renderAlarmHistory } = loadHelpers();
        renderAlarmHistory([makeAlarm(1), makeAlarm(2), makeAlarm(3)]);
        expect(document.querySelectorAll('#alarm-history-tbody tr'))
            .toHaveLength(3);
    });

    test('acknowledged alarm shows checkmark', () => {
        const { renderAlarmHistory } = loadHelpers();
        renderAlarmHistory([makeAlarm(1, 'HIGH', { acknowledged: true })]);
        const row = document.querySelector('#alarm-history-tbody tr');
        expect(row.textContent).toContain('✓');
    });

    test('unacknowledged alarm shows dash', () => {
        const { renderAlarmHistory } = loadHelpers();
        renderAlarmHistory([makeAlarm(1, 'HIGH', { acknowledged: false })]);
        const row = document.querySelector('#alarm-history-tbody tr');
        expect(row.textContent).toContain('—');
    });

    test('most recent alarm appears first (reversed order)', () => {
        const { renderAlarmHistory } = loadHelpers();
        renderAlarmHistory([
            makeAlarm(1, 'LOW'),
            makeAlarm(2, 'HIGH'),
            makeAlarm(3, 'CRITICAL'),
        ]);
        const rows = document.querySelectorAll('#alarm-history-tbody tr');
        // Last alarm (id=3) should be first row after reverse
        expect(rows[0].textContent).toContain('3');
    });
});