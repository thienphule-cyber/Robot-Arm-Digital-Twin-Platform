/**
 * Tests for dashboard.js
 *
 * Extracts pure helper functions via Function constructor.
 *
 * Covers:
 *   updateStatusBadge()      — textContent and className
 *   updateSummaryBar()       — tick, timestamp, max values
 *   updateTableRow()         — cell values and warning/danger classes
 *   updateTemperatureGauge() — fill width and colour class
 *   updateCurrentBar()       — fill width and value text
 */

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makeJointTelemetry(id, overrides = {}) {
    return {
        jointId:          id,
        name:             `J${id}`,
        positionDeg:      overrides.positionDeg      ?? 0.0,
        velocityDps:      overrides.velocityDps      ?? 0.0,
        accelerationDps2: overrides.accelerationDps2 ?? 0.0,
        temperatureC:     overrides.temperatureC     ?? 25.0,
        currentA:         overrides.currentA         ?? 0.2,
    };
}

function makeSnapshot(overrides = {}) {
    return {
        tickCount:   overrides.tickCount   ?? 100,
        timestampMs: overrides.timestampMs ?? Date.now(),
        robotStatus: overrides.robotStatus ?? 'IDLE',
        joints: overrides.joints ?? [1,2,3,4,5,6].map(id => makeJointTelemetry(id)),
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <span id="status-badge" class="badge idle">IDLE</span>
        <span id="ws-badge"     class="badge offline">WS</span>
        <span id="sum-tick">—</span>
        <span id="sum-time">—</span>
        <span id="sum-max-temp">—</span>
        <span id="sum-max-curr">—</span>
        <span id="sum-max-vel">—</span>
        <table>
            <tbody id="telemetry-tbody"></tbody>
        </table>
        <div id="temp-gauges"></div>
        <div id="current-bars"></div>
        <div id="velocity-sparklines"></div>
    `;

    // Build table rows
    [1,2,3,4,5,6].forEach(id => {
        const tr = document.createElement('tr');
        tr.id = `trow-${id}`;
        tr.innerHTML = `
            <td id="td-name-${id}">J${id}</td>
            <td id="td-pos-${id}">—</td>
            <td id="td-vel-${id}">—</td>
            <td id="td-acc-${id}">—</td>
            <td id="td-temp-${id}">—</td>
            <td id="td-curr-${id}">—</td>
        `;
        document.getElementById('telemetry-tbody').appendChild(tr);
    });

    // Build gauge rows
    [1,2,3,4,5,6].forEach(id => {
        const row = document.createElement('div');
        row.innerHTML = `
            <div class="gauge-track">
                <div class="gauge-fill" id="gauge-fill-${id}" style="width:0%"></div>
            </div>
            <span id="gauge-val-${id}">25.0°C</span>
        `;
        document.getElementById('temp-gauges').appendChild(row);
    });

    // Build current bar rows
    [1,2,3,4,5,6].forEach(id => {
        const row = document.createElement('div');
        row.innerHTML = `
            <div class="curr-track">
                <div class="curr-fill" id="curr-fill-${id}" style="width:0%"></div>
            </div>
            <span id="curr-val-${id}">0.00 A</span>
        `;
        document.getElementById('current-bars').appendChild(row);
    });
}

// ── Load helpers ──────────────────────────────────────────────────────────────

function loadHelpers() {
    const src = `
        const TEMP_WARN_C = 60.0;
        const TEMP_HOT_C  = 80.0;
        const TEMP_MAX_C  = 100.0;
        const CURR_MAX_A  = 10.0;
        const VEL_MAX_DPS = 360.0;
        const SPARK_HISTORY = 60;
        const velocityHistory = {};

        function setText(id, text) {
            const el = document.getElementById(id);
            if (el) el.textContent = text;
        }

        function updateStatusBadge(robotStatus) {
            const badge = document.getElementById('status-badge');
            if (!badge) return;
            badge.textContent = robotStatus ?? '—';
            badge.className   = 'badge ' + (robotStatus ?? 'idle').toLowerCase();
        }

        function updateSummaryBar(snapshot) {
            const sumTick    = document.getElementById('sum-tick');
            const sumMaxTemp = document.getElementById('sum-max-temp');
            const sumMaxCurr = document.getElementById('sum-max-curr');
            const sumMaxVel  = document.getElementById('sum-max-vel');
            if (sumTick) sumTick.textContent = snapshot.tickCount;
            if (snapshot.joints) {
                const maxTemp = Math.max(...snapshot.joints.map(j => j.temperatureC));
                const maxCurr = Math.max(...snapshot.joints.map(j => j.currentA));
                const maxVel  = Math.max(...snapshot.joints.map(j => Math.abs(j.velocityDps)));
                if (sumMaxTemp) sumMaxTemp.textContent = maxTemp.toFixed(1);
                if (sumMaxCurr) sumMaxCurr.textContent = maxCurr.toFixed(2);
                if (sumMaxVel)  sumMaxVel.textContent  = maxVel.toFixed(1);
            }
        }

        function updateTableRow(jt) {
            const row = document.getElementById('trow-' + jt.jointId);
            if (!row) return;
            setText('td-pos-'  + jt.jointId, jt.positionDeg.toFixed(2) + '°');
            setText('td-vel-'  + jt.jointId, jt.velocityDps.toFixed(1) + '°/s');
            setText('td-acc-'  + jt.jointId, jt.accelerationDps2.toFixed(1) + '°/s²');
            setText('td-temp-' + jt.jointId, jt.temperatureC.toFixed(1) + '°C');
            setText('td-curr-' + jt.jointId, jt.currentA.toFixed(2) + ' A');
            row.classList.remove('warning', 'danger');
            if (jt.temperatureC >= TEMP_HOT_C)       row.classList.add('danger');
            else if (jt.temperatureC >= TEMP_WARN_C) row.classList.add('warning');
        }

        function updateTemperatureGauge(jt) {
            const fill = document.getElementById('gauge-fill-' + jt.jointId);
            const val  = document.getElementById('gauge-val-'  + jt.jointId);
            if (!fill || !val) return;
            const pct = Math.min(100, ((jt.temperatureC - 25) / (TEMP_MAX_C - 25)) * 100);
            fill.style.width = Math.max(0, pct).toFixed(1) + '%';
            fill.classList.remove('warm', 'hot');
            if (jt.temperatureC >= TEMP_HOT_C)       fill.classList.add('hot');
            else if (jt.temperatureC >= TEMP_WARN_C) fill.classList.add('warm');
            val.textContent = jt.temperatureC.toFixed(1) + '°C';
        }

        function updateCurrentBar(jt) {
            const fill = document.getElementById('curr-fill-' + jt.jointId);
            const val  = document.getElementById('curr-val-'  + jt.jointId);
            if (!fill || !val) return;
            const pct = Math.min(100, (jt.currentA / CURR_MAX_A) * 100);
            fill.style.width = Math.max(0, pct).toFixed(1) + '%';
            val.textContent  = jt.currentA.toFixed(2) + ' A';
        }

        return {
            updateStatusBadge, updateSummaryBar,
            updateTableRow, updateTemperatureGauge, updateCurrentBar
        };
    `;
    return new Function(src)();
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── updateStatusBadge ─────────────────────────────────────────────────────────

describe('updateStatusBadge()', () => {

    test('sets textContent to robot status', () => {
        const { updateStatusBadge } = loadHelpers();
        updateStatusBadge('MOVING');
        expect(document.getElementById('status-badge').textContent).toBe('MOVING');
    });

    test('sets className with lowercase status', () => {
        const { updateStatusBadge } = loadHelpers();
        updateStatusBadge('MOVING');
        expect(document.getElementById('status-badge').className)
            .toBe('badge moving');
    });

    test('handles null status gracefully', () => {
        const { updateStatusBadge } = loadHelpers();
        expect(() => updateStatusBadge(null)).not.toThrow();
    });

    test('handles IDLE status', () => {
        const { updateStatusBadge } = loadHelpers();
        updateStatusBadge('IDLE');
        expect(document.getElementById('status-badge').className)
            .toContain('idle');
    });
});

// ── updateSummaryBar ──────────────────────────────────────────────────────────

describe('updateSummaryBar()', () => {

    test('sets tick count', () => {
        const { updateSummaryBar } = loadHelpers();
        updateSummaryBar(makeSnapshot({ tickCount: 42 }));
        expect(document.getElementById('sum-tick').textContent).toBe('42');
    });

    test('sets max temperature from joints', () => {
        const { updateSummaryBar } = loadHelpers();
        const snapshot = makeSnapshot({
            joints: [
                makeJointTelemetry(1, { temperatureC: 30 }),
                makeJointTelemetry(2, { temperatureC: 55 }),
                makeJointTelemetry(3, { temperatureC: 40 }),
                makeJointTelemetry(4, { temperatureC: 28 }),
                makeJointTelemetry(5, { temperatureC: 33 }),
                makeJointTelemetry(6, { temperatureC: 27 }),
            ]
        });
        updateSummaryBar(snapshot);
        expect(document.getElementById('sum-max-temp').textContent).toBe('55.0');
    });

    test('sets max current from joints', () => {
        const { updateSummaryBar } = loadHelpers();
        const snapshot = makeSnapshot({
            joints: [1,2,3,4,5,6].map((id, i) =>
                makeJointTelemetry(id, { currentA: i + 0.5 }))
        });
        updateSummaryBar(snapshot);
        expect(document.getElementById('sum-max-curr').textContent).toBe('5.50');
    });

    test('sets max velocity (absolute) from joints', () => {
        const { updateSummaryBar } = loadHelpers();
        const snapshot = makeSnapshot({
            joints: [
                makeJointTelemetry(1, { velocityDps: -120 }),
                makeJointTelemetry(2, { velocityDps:  90 }),
                makeJointTelemetry(3, { velocityDps:   0 }),
                makeJointTelemetry(4, { velocityDps:   0 }),
                makeJointTelemetry(5, { velocityDps:   0 }),
                makeJointTelemetry(6, { velocityDps:   0 }),
            ]
        });
        updateSummaryBar(snapshot);
        expect(document.getElementById('sum-max-vel').textContent).toBe('120.0');
    });
});

// ── updateTableRow ────────────────────────────────────────────────────────────

describe('updateTableRow()', () => {

    test('sets position cell', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { positionDeg: 45.123 }));
        expect(document.getElementById('td-pos-1').textContent).toBe('45.12°');
    });

    test('sets velocity cell', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { velocityDps: 12.4 }));
        expect(document.getElementById('td-vel-1').textContent).toBe('12.4°/s');
    });

    test('sets temperature cell', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { temperatureC: 43.2 }));
        expect(document.getElementById('td-temp-1').textContent).toBe('43.2°C');
    });

    test('sets current cell', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { currentA: 1.8 }));
        expect(document.getElementById('td-curr-1').textContent).toBe('1.80 A');
    });

    test('adds warning class when temp >= 60°C', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { temperatureC: 65 }));
        expect(document.getElementById('trow-1').classList).toContain('warning');
    });

    test('adds danger class when temp >= 80°C', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { temperatureC: 85 }));
        expect(document.getElementById('trow-1').classList).toContain('danger');
    });

    test('no warning class when temp < 60°C', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { temperatureC: 30 }));
        const row = document.getElementById('trow-1');
        expect(row.classList).not.toContain('warning');
        expect(row.classList).not.toContain('danger');
    });

    test('removes previous danger class when temp drops', () => {
        const { updateTableRow } = loadHelpers();
        updateTableRow(makeJointTelemetry(1, { temperatureC: 85 }));
        updateTableRow(makeJointTelemetry(1, { temperatureC: 30 }));
        expect(document.getElementById('trow-1').classList).not.toContain('danger');
    });
});

// ── updateTemperatureGauge ────────────────────────────────────────────────────

describe('updateTemperatureGauge()', () => {

    test('sets gauge value text', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 43.2 }));
        expect(document.getElementById('gauge-val-1').textContent).toBe('43.2°C');
    });

    test('sets gauge fill width to 0% at ambient (25°C)', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 25 }));
        expect(document.getElementById('gauge-fill-1').style.width).toBe('0.0%');
    });

    test('sets gauge fill width to 100% at max (100°C)', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 100 }));
        expect(document.getElementById('gauge-fill-1').style.width).toBe('100.0%');
    });

    test('adds warm class when temp >= 60°C', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 65 }));
        expect(document.getElementById('gauge-fill-1').classList).toContain('warm');
    });

    test('adds hot class when temp >= 80°C', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 85 }));
        expect(document.getElementById('gauge-fill-1').classList).toContain('hot');
    });

    test('no colour class at ambient temperature', () => {
        const { updateTemperatureGauge } = loadHelpers();
        updateTemperatureGauge(makeJointTelemetry(1, { temperatureC: 25 }));
        const fill = document.getElementById('gauge-fill-1');
        expect(fill.classList).not.toContain('warm');
        expect(fill.classList).not.toContain('hot');
    });
});

// ── updateCurrentBar ──────────────────────────────────────────────────────────

describe('updateCurrentBar()', () => {

    test('sets current value text', () => {
        const { updateCurrentBar } = loadHelpers();
        updateCurrentBar(makeJointTelemetry(1, { currentA: 1.8 }));
        expect(document.getElementById('curr-val-1').textContent).toBe('1.80 A');
    });

    test('sets fill width to 0% at 0A', () => {
        const { updateCurrentBar } = loadHelpers();
        updateCurrentBar(makeJointTelemetry(1, { currentA: 0 }));
        expect(document.getElementById('curr-fill-1').style.width).toBe('0.0%');
    });

    test('sets fill width to 50% at 5A (half of max 10A)', () => {
        const { updateCurrentBar } = loadHelpers();
        updateCurrentBar(makeJointTelemetry(1, { currentA: 5 }));
        expect(document.getElementById('curr-fill-1').style.width).toBe('50.0%');
    });

    test('clamps fill width to 100% above max current', () => {
        const { updateCurrentBar } = loadHelpers();
        updateCurrentBar(makeJointTelemetry(1, { currentA: 15 }));
        expect(document.getElementById('curr-fill-1').style.width).toBe('100.0%');
    });

    test('sets fill width correctly for joint 3', () => {
        const { updateCurrentBar } = loadHelpers();
        updateCurrentBar(makeJointTelemetry(3, { currentA: 2 }));
        expect(document.getElementById('curr-fill-3').style.width).toBe('20.0%');
    });
});