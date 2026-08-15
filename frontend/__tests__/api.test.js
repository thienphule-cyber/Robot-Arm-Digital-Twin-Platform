/**
 * Tests for api.js
 * Strategy: mock global fetch, then import functions by reading
 * the source and wrapping it in a Function constructor so const
 * declarations do not leak across tests.
 */

const fs   = require('fs');
const path = require('path');

// Read source once
const apiSource = fs.readFileSync(
    path.resolve(__dirname, '../js/api.js'), 'utf8'
);

// Helper: execute api.js in a fresh scope and return its globals
function loadApi() {
    const scope = { fetch: global.fetch };
    const wrapped = new Function(
        'fetch',
        `${apiSource}; return { getRobotState, setJointAngles, resetRobot };`
    );
    return wrapped(scope.fetch);
}

// ── getRobotState ─────────────────────────────────────────────────────────────

describe('getRobotState()', () => {

    test('returns parsed JSON on success', async () => {
        const mockState = { joints: [], status: 'IDLE' };
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(mockState),
        });

        const { getRobotState } = loadApi();
        const result = await getRobotState();

        expect(fetch).toHaveBeenCalledWith('http://localhost:8080/api/robot/state');
        expect(result).toEqual(mockState);
    });

    test('throws when response is not ok', async () => {
        global.fetch = jest.fn().mockResolvedValue({ ok: false, status: 500 });

        const { getRobotState } = loadApi();
        await expect(getRobotState()).rejects.toThrow('500');
    });

    test('throws on network failure', async () => {
        global.fetch = jest.fn().mockRejectedValue(new Error('Network error'));

        const { getRobotState } = loadApi();
        await expect(getRobotState()).rejects.toThrow('Network error');
    });
});

// ── setJointAngles ────────────────────────────────────────────────────────────

describe('setJointAngles()', () => {

    test('sends correct URL, method, and body', async () => {
        const mockState = { joints: [], status: 'IDLE' };
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(mockState),
        });

        const { setJointAngles } = loadApi();
        await setJointAngles({ 1: 45.0, 2: -20.0 });

        expect(fetch).toHaveBeenCalledWith(
            'http://localhost:8080/api/robot/joints',
            expect.objectContaining({
                method:  'POST',
                headers: { 'Content-Type': 'application/json' },
                body:    JSON.stringify({ angles: { 1: 45.0, 2: -20.0 } }),
            })
        );
    });

    test('returns updated RobotState on success', async () => {
        const mockState = { joints: [{ id: 1, angleDeg: 45.0 }], status: 'IDLE' };
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(mockState),
        });

        const { setJointAngles } = loadApi();
        const result = await setJointAngles({ 1: 45.0 });
        expect(result.joints[0].angleDeg).toBe(45.0);
    });

    test('throws on HTTP error', async () => {
        global.fetch = jest.fn().mockResolvedValue({ ok: false, status: 400 });

        const { setJointAngles } = loadApi();
        await expect(setJointAngles({ 1: 999 })).rejects.toThrow('400');
    });
});

// ── resetRobot ────────────────────────────────────────────────────────────────

describe('resetRobot()', () => {

    test('calls correct endpoint with POST', async () => {
        const mockState = { joints: [], status: 'IDLE' };
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(mockState),
        });

        const { resetRobot } = loadApi();
        await resetRobot();

        expect(fetch).toHaveBeenCalledWith(
            'http://localhost:8080/api/robot/reset',
            expect.objectContaining({ method: 'POST' })
        );
    });

    test('returns RobotState after reset', async () => {
        const mockState = { joints: [], status: 'IDLE' };
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(mockState),
        });

        const { resetRobot } = loadApi();
        const result = await resetRobot();
        expect(result.status).toBe('IDLE');
    });

    test('throws on HTTP error', async () => {
        global.fetch = jest.fn().mockResolvedValue({ ok: false, status: 503 });

        const { resetRobot } = loadApi();
        await expect(resetRobot()).rejects.toThrow('503');
    });
});