/**
 * Tests for kinematics.js
 *
 * Covers:
 *   fetchCurrentFK()     — GET /api/kinematics/forward
 *   fetchFKForAngles()   — POST /api/kinematics/forward
 *   renderPose()         — DOM updates for all 6 fields
 *   refresh()            — full fetch + render cycle
 *   computeFromAngles()  — live preview fetch + render
 *   setLiveMode()        — suppresses fetch when false
 *   isLiveMode()         — returns current mode
 */

const fs   = require('fs');
const path = require('path');

const kinematicsSource = fs.readFileSync(
    path.resolve(__dirname, '../js/kinematics.js'), 'utf8'
);

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makePose(overrides = {}) {
    return {
        x:     overrides.x     ?? 100.0,
        y:     overrides.y     ?? 200.0,
        z:     overrides.z     ?? 300.0,
        roll:  overrides.roll  ??  10.0,
        pitch: overrides.pitch ??  20.0,
        yaw:   overrides.yaw   ??  30.0,
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <span id="ee-x">—</span>
        <span id="ee-y">—</span>
        <span id="ee-z">—</span>
        <span id="ee-roll">—</span>
        <span id="ee-pitch">—</span>
        <span id="ee-yaw">—</span>
        <div class="ee-group"></div>
        <div class="ee-group"></div>
        <input type="checkbox" id="fk-live" checked />
    `;
}

// ── Load module ───────────────────────────────────────────────────────────────

function loadKinematics(fetchImpl = jest.fn()) {
    global.fetch = fetchImpl;
    jest.resetModules();

    // kinematics.js assigns Kinematics to global via const IIFE —
    // use Function constructor to avoid const re-declaration across tests
    const runner = new Function(`${kinematicsSource}; return Kinematics;`);
    return runner();
}

beforeEach(() => {
    setupDOM();
});

afterEach(() => {
    document.body.innerHTML = '';
    jest.resetModules();
});

// ── GET /api/kinematics/forward ───────────────────────────────────────────────

describe('fetchCurrentFK via refresh()', () => {

    test('calls GET /api/kinematics/forward', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose()),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();

        expect(mockFetch).toHaveBeenCalledWith(
            expect.stringContaining('/kinematics/forward')
        );
    });

    test('renders X value into #ee-x after refresh', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose({ x: 421.3 })),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();

        expect(document.getElementById('ee-x').textContent).toContain('421.30');
    });

    test('renders all 6 fields after refresh', async () => {
        const pose = makePose({ x: 1, y: 2, z: 3, roll: 4, pitch: 5, yaw: 6 });
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(pose),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();

        expect(document.getElementById('ee-x').textContent).toContain('1.00');
        expect(document.getElementById('ee-y').textContent).toContain('2.00');
        expect(document.getElementById('ee-z').textContent).toContain('3.00');
        expect(document.getElementById('ee-roll').textContent).toContain('4.00');
        expect(document.getElementById('ee-pitch').textContent).toContain('5.00');
        expect(document.getElementById('ee-yaw').textContent).toContain('6.00');
    });

    test('does not throw when backend is unreachable', async () => {
        const mockFetch = jest.fn().mockRejectedValue(new Error('Network error'));
        const k = loadKinematics(mockFetch);
        await expect(k.refresh()).resolves.not.toThrow();
    });

    test('does not throw on non-ok response', async () => {
        const mockFetch = jest.fn().mockResolvedValue({ ok: false, status: 500 });
        const k = loadKinematics(mockFetch);
        await expect(k.refresh()).resolves.not.toThrow();
    });
});

// ── POST /api/kinematics/forward ──────────────────────────────────────────────

describe('fetchFKForAngles via computeFromAngles()', () => {

    test('calls POST /api/kinematics/forward', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose()),
        });
        const k = loadKinematics(mockFetch);
        await k.computeFromAngles([0, 0, 0, 0, 0, 0]);

        expect(mockFetch).toHaveBeenCalledWith(
            expect.stringContaining('/kinematics/forward'),
            expect.objectContaining({ method: 'POST' })
        );
    });

    test('sends correct angles in request body', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose()),
        });
        const k      = loadKinematics(mockFetch);
        const angles = [30, -20, 45, 0, 10, -30];
        await k.computeFromAngles(angles);

        const body = JSON.parse(mockFetch.mock.calls[0][1].body);
        expect(body.angles).toEqual(angles);
    });

    test('renders pose after computeFromAngles', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose({ z: 512.7 })),
        });
        const k = loadKinematics(mockFetch);
        await k.computeFromAngles([0, 0, 0, 0, 0, 0]);

        expect(document.getElementById('ee-z').textContent).toContain('512.70');
    });

    test('does not call fetch when liveMode is false', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose()),
        });
        const k = loadKinematics(mockFetch);
        k.setLiveMode(false);
        await k.computeFromAngles([0, 0, 0, 0, 0, 0]);

        expect(mockFetch).not.toHaveBeenCalled();
    });

    test('does not throw when backend is unreachable', async () => {
        const mockFetch = jest.fn().mockRejectedValue(new Error('Network error'));
        const k = loadKinematics(mockFetch);
        await expect(k.computeFromAngles([0, 0, 0, 0, 0, 0])).resolves.not.toThrow();
    });
});

// ── setLiveMode / isLiveMode ──────────────────────────────────────────────────

describe('setLiveMode() / isLiveMode()', () => {

    test('isLiveMode returns true by default', () => {
        const k = loadKinematics();
        expect(k.isLiveMode()).toBe(true);
    });

    test('setLiveMode(false) sets liveMode to false', () => {
        const k = loadKinematics();
        k.setLiveMode(false);
        expect(k.isLiveMode()).toBe(false);
    });

    test('setLiveMode(true) re-enables liveMode', () => {
        const k = loadKinematics();
        k.setLiveMode(false);
        k.setLiveMode(true);
        expect(k.isLiveMode()).toBe(true);
    });
});

// ── fmt helper (via rendered values) ─────────────────────────────────────────

describe('Value formatting', () => {

    test('positive values are prefixed with +', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose({ x: 123.456 })),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();
        expect(document.getElementById('ee-x').textContent).toMatch(/^\+/);
    });

    test('negative values retain minus sign', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose({ y: -55.5 })),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();
        expect(document.getElementById('ee-y').textContent).toMatch(/^-/);
    });

    test('values are rounded to 2 decimal places', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makePose({ z: 100.999 })),
        });
        const k = loadKinematics(mockFetch);
        await k.refresh();
        expect(document.getElementById('ee-z').textContent).toContain('101.00');
    });
});