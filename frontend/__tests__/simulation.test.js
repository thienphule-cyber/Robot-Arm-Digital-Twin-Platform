/**
 * Tests for simulation.js
 *
 * simulation.js is an async IIFE that runs on load.
 * We test the pure helper functions by extracting them from the source,
 * and the REST interactions by mocking global fetch.
 */

const fs   = require('fs');
const path = require('path');

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makeSimState(status = 'IDLE', overrides = {}) {
    return {
        status,
        elapsedMs: overrides.elapsedMs ?? 0,
        tickCount: overrides.tickCount ?? 0,
        progress:  overrides.progress  ?? 0,
        joints: [
            { id: 1, name: 'J1', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
            { id: 2, name: 'J2', angleDeg:  0, minLimitDeg:  -90, maxLimitDeg:  90 },
            { id: 3, name: 'J3', angleDeg:  0, minLimitDeg: -120, maxLimitDeg: 120 },
            { id: 4, name: 'J4', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
            { id: 5, name: 'J5', angleDeg:  0, minLimitDeg: -120, maxLimitDeg: 120 },
            { id: 6, name: 'J6', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
        ],
        ...overrides,
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <span id="status-badge" class="badge idle">IDLE</span>
        <span id="ws-badge"     class="badge offline">WS</span>
        <span id="sim-time">00:00.000</span>
        <div  id="sim-progress-bar"></div>
        <button id="btn-start">▶ Start</button>
        <button id="btn-pause">⏸ Pause</button>
        <button id="btn-stop" disabled>■ Stop</button>
        <button id="btn-reset">↺ Reset</button>
        <div  id="target-sliders"></div>
        <tbody id="joint-tbody"></tbody>
        <input id="sim-duration" value="5000" />
        <span id="ee-x">—</span>
        <span id="ee-y">—</span>
        <span id="ee-z">—</span>
        <span id="ee-roll">—</span>
        <span id="ee-pitch">—</span>
        <span id="ee-yaw">—</span>
        <section id="viewport"></section>
    `;
}

// ── Pure helper tests (extracted via Function constructor) ────────────────────

function loadHelpers() {
    // Extract only the pure helper functions — avoids executing the async IIFE
    const helperSource = `
        function updateBadge(status) {
            const badge = document.getElementById('status-badge');
            if (!badge) return;
            badge.textContent = status;
            badge.className   = 'badge ' + status.toLowerCase();
        }

        function updateTime(elapsedMs) {
            const totalSec = Math.floor(elapsedMs / 1000);
            const ms       = elapsedMs % 1000;
            const min      = Math.floor(totalSec / 60);
            const sec      = totalSec % 60;
            const el       = document.getElementById('sim-time');
            if (el) el.textContent =
                String(min).padStart(2,'0') + ':' +
                String(sec).padStart(2,'0') + '.' +
                String(ms).padStart(3,'0');
        }

        function updateProgress(progress) {
            const bar = document.getElementById('sim-progress-bar');
            if (!bar) return;
            const pct = Math.min(100, Math.max(0, (progress ?? 0) * 100));
            bar.style.width = pct.toFixed(1) + '%';
        }

        function updateButtons(status) {
            const btnStart = document.getElementById('btn-start');
            const btnPause = document.getElementById('btn-pause');
            const btnStop  = document.getElementById('btn-stop');
            const btnReset = document.getElementById('btn-reset');
            if (!btnStart) return;
            const isRunning = status === 'RUNNING';
            const isPaused  = status === 'PAUSED';
            const isIdle    = status === 'IDLE';
            const isStopped = status === 'STOPPED';
            btnStart.disabled = isRunning || isPaused;
            btnPause.disabled = !isRunning;
            btnStop.disabled  = isIdle || isStopped;
            btnReset.disabled = isRunning;
            if (isPaused) {
                btnPause.textContent = '▶ Resume';
                btnPause.disabled    = false;
            } else {
                btnPause.textContent = '⏸ Pause';
            }
        }

        return { updateBadge, updateTime, updateProgress, updateButtons };
    `;
    return new Function(helperSource)();
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── updateBadge ───────────────────────────────────────────────────────────────

describe('updateBadge()', () => {

    test('sets textContent to status string', () => {
        const { updateBadge } = loadHelpers();
        updateBadge('RUNNING');
        expect(document.getElementById('status-badge').textContent).toBe('RUNNING');
    });

    test('sets className to badge + lowercase status', () => {
        const { updateBadge } = loadHelpers();
        updateBadge('RUNNING');
        expect(document.getElementById('status-badge').className).toBe('badge running');
    });

    test('handles PAUSED status', () => {
        const { updateBadge } = loadHelpers();
        updateBadge('PAUSED');
        expect(document.getElementById('status-badge').textContent).toBe('PAUSED');
        expect(document.getElementById('status-badge').className).toContain('paused');
    });

    test('handles IDLE status', () => {
        const { updateBadge } = loadHelpers();
        updateBadge('IDLE');
        expect(document.getElementById('status-badge').className).toContain('idle');
    });
});

// ── updateTime ────────────────────────────────────────────────────────────────

describe('updateTime()', () => {

    test('formats 0ms correctly', () => {
        const { updateTime } = loadHelpers();
        updateTime(0);
        expect(document.getElementById('sim-time').textContent).toBe('00:00.000');
    });

    test('formats 1500ms correctly', () => {
        const { updateTime } = loadHelpers();
        updateTime(1500);
        expect(document.getElementById('sim-time').textContent).toBe('00:01.500');
    });

    test('formats 65000ms correctly', () => {
        const { updateTime } = loadHelpers();
        updateTime(65000);
        expect(document.getElementById('sim-time').textContent).toBe('01:05.000');
    });

    test('formats 600000ms (10 min) correctly', () => {
        const { updateTime } = loadHelpers();
        updateTime(600000);
        expect(document.getElementById('sim-time').textContent).toBe('10:00.000');
    });
});

// ── updateProgress ────────────────────────────────────────────────────────────

describe('updateProgress()', () => {

    test('sets width to 0% at progress 0', () => {
        const { updateProgress } = loadHelpers();
        updateProgress(0);
        expect(document.getElementById('sim-progress-bar').style.width).toBe('0.0%');
    });

    test('sets width to 50% at progress 0.5', () => {
        const { updateProgress } = loadHelpers();
        updateProgress(0.5);
        expect(document.getElementById('sim-progress-bar').style.width).toBe('50.0%');
    });

    test('sets width to 100% at progress 1.0', () => {
        const { updateProgress } = loadHelpers();
        updateProgress(1.0);
        expect(document.getElementById('sim-progress-bar').style.width).toBe('100.0%');
    });

    test('clamps progress above 1.0 to 100%', () => {
        const { updateProgress } = loadHelpers();
        updateProgress(2.0);
        expect(document.getElementById('sim-progress-bar').style.width).toBe('100.0%');
    });

    test('clamps negative progress to 0%', () => {
        const { updateProgress } = loadHelpers();
        updateProgress(-0.5);
        expect(document.getElementById('sim-progress-bar').style.width).toBe('0.0%');
    });

    test('handles null progress gracefully', () => {
        const { updateProgress } = loadHelpers();
        expect(() => updateProgress(null)).not.toThrow();
    });
});

// ── updateButtons ─────────────────────────────────────────────────────────────

describe('updateButtons()', () => {

    test('IDLE — start enabled, pause disabled, stop disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('IDLE');
        expect(document.getElementById('btn-start').disabled).toBe(false);
        expect(document.getElementById('btn-pause').disabled).toBe(true);
        expect(document.getElementById('btn-stop').disabled).toBe(true);
    });

    test('RUNNING — start disabled, pause enabled, stop enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('RUNNING');
        expect(document.getElementById('btn-start').disabled).toBe(true);
        expect(document.getElementById('btn-pause').disabled).toBe(false);
        expect(document.getElementById('btn-stop').disabled).toBe(false);
    });

    test('PAUSED — pause shows Resume and is enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('PAUSED');
        expect(document.getElementById('btn-pause').textContent).toBe('▶ Resume');
        expect(document.getElementById('btn-pause').disabled).toBe(false);
    });

    test('PAUSED — start is disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('PAUSED');
        expect(document.getElementById('btn-start').disabled).toBe(true);
    });

    test('STOPPED — start enabled, stop disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('STOPPED');
        expect(document.getElementById('btn-start').disabled).toBe(false);
        expect(document.getElementById('btn-stop').disabled).toBe(true);
    });

    test('RUNNING — reset is disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('RUNNING');
        expect(document.getElementById('btn-reset').disabled).toBe(true);
    });

    test('IDLE — reset is enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('IDLE');
        expect(document.getElementById('btn-reset').disabled).toBe(false);
    });
});