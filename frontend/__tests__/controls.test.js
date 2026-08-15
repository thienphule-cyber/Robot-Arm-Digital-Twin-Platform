function makeState(status = 'IDLE', overrides = []) {
    const joints = [
        { id: 1, name: 'J1', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
        { id: 2, name: 'J2', angleDeg:  0, minLimitDeg:  -90, maxLimitDeg:  90 },
        { id: 3, name: 'J3', angleDeg:  0, minLimitDeg: -120, maxLimitDeg: 120 },
        { id: 4, name: 'J4', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
        { id: 5, name: 'J5', angleDeg:  0, minLimitDeg: -120, maxLimitDeg: 120 },
        { id: 6, name: 'J6', angleDeg:  0, minLimitDeg: -170, maxLimitDeg: 170 },
    ];
    overrides.forEach(({ id, angleDeg }) => {
        const j = joints.find(j => j.id === id);
        if (j) j.angleDeg = angleDeg;
    });
    return { status, joints };
}

function setupDOM() {
    document.body.innerHTML = `
        <span id="status-badge" class="badge idle">IDLE</span>
        <div id="joint-sliders"></div>
        <button id="btn-apply">Apply</button>
        <button id="btn-reset">Reset</button>
        <section id="viewport"></section>
    `;
}

function loadControls({
    getRobotStateMock  = jest.fn().mockResolvedValue(makeState()),
    setJointAnglesMock = jest.fn().mockResolvedValue(makeState()),
    resetRobotMock     = jest.fn().mockResolvedValue(makeState()),
    updateJointsMock   = jest.fn(),
} = {}) {
    global.getRobotState  = getRobotStateMock;
    global.setJointAngles = setJointAnglesMock;
    global.resetRobot     = resetRobotMock;
    global.Robot3D        = { updateJoints: updateJointsMock };

    jest.resetModules();
    return require('../js/controls.js');
}

beforeEach(() => { setupDOM(); jest.resetModules(); });
afterEach(()  => { document.body.innerHTML = ''; jest.resetModules(); });

// ── buildSliders ──────────────────────────────────────────────────────────────

describe('buildSliders()', () => {

    test('renders one slider per joint', () => {
        const c = loadControls();
        c.buildSliders(makeState().joints);
        expect(document.querySelectorAll('input[type="range"]')).toHaveLength(6);
    });

    test('each slider has correct min limit', () => {
        const c = loadControls();
        c.buildSliders(makeState().joints);
        const expected = ['-170', '-90', '-120', '-170', '-120', '-170'];
        document.querySelectorAll('input[type="range"]').forEach((s, i) => {
            expect(s.min).toBe(expected[i]);
        });
    });

    test('each slider has correct max limit', () => {
        const c = loadControls();
        c.buildSliders(makeState().joints);
        const expected = ['170', '90', '120', '170', '120', '170'];
        document.querySelectorAll('input[type="range"]').forEach((s, i) => {
            expect(s.max).toBe(expected[i]);
        });
    });

    test('slider value matches angle from backend', () => {
        const c     = loadControls();
        const state = makeState('IDLE', [{ id: 1, angleDeg: 30 }, { id: 3, angleDeg: -45 }]);
        c.buildSliders(state.joints);
        const sliders = document.querySelectorAll('input[type="range"]');
        expect(parseFloat(sliders[0].value)).toBe(30);
        expect(parseFloat(sliders[2].value)).toBe(-45);
    });
});

// ── setbadge ──────────────────────────────────────────────────────────────────

describe('setbadge()', () => {

    test('sets textContent to given status', () => {
        const c = loadControls();
        c.setbadge('MOVING');
        expect(document.getElementById('status-badge').textContent).toBe('MOVING');
    });

    test('sets className to badge + lowercase status', () => {
        const c = loadControls();
        c.setbadge('IDLE');
        expect(document.getElementById('status-badge').className).toBe('badge idle');
    });

    test('sets offline class for OFFLINE status', () => {
        const c = loadControls();
        c.setbadge('OFFLINE');
        expect(document.getElementById('status-badge').className).toContain('offline');
    });
});

// ── applyState ────────────────────────────────────────────────────────────────

describe('applyState()', () => {

    test('updates slider values to match state', () => {
        const c     = loadControls();
        const state = makeState('IDLE', [{ id: 1, angleDeg: 45 }]);
        c.buildSliders(state.joints);
        c.applyState(state);
        expect(parseFloat(document.querySelectorAll('input[type="range"]')[0].value)).toBe(45);
    });

    test('updates status badge', () => {
        const c = loadControls();
        c.buildSliders(makeState().joints);
        c.applyState(makeState('MOVING'));
        expect(document.getElementById('status-badge').textContent).toBe('MOVING');
    });

    test('calls Robot3D.updateJoints', () => {
        const mockUpdate = jest.fn();
        const c          = loadControls({ updateJointsMock: mockUpdate });
        c.buildSliders(makeState().joints);
        c.applyState(makeState());
        expect(mockUpdate).toHaveBeenCalled();
    });
});

// ── init ──────────────────────────────────────────────────────────────────────

describe('init()', () => {

    test('builds sliders from backend state', async () => {
        const c = loadControls();
        await c.init();
        expect(document.querySelectorAll('input[type="range"]')).toHaveLength(6);
    });

    test('shows IDLE badge on successful load', async () => {
        const c = loadControls();
        await c.init();
        expect(document.getElementById('status-badge').textContent).toBe('IDLE');
    });

    test('shows OFFLINE badge when backend is unreachable', async () => {
        const c = loadControls({
            getRobotStateMock: jest.fn().mockRejectedValue(new Error('Network error')),
        });
        await c.init();
        expect(document.getElementById('status-badge').textContent).toBe('OFFLINE');
    });

    test('calls Robot3D.updateJoints after load', async () => {
        const mockUpdate = jest.fn();
        const c          = loadControls({ updateJointsMock: mockUpdate });
        await c.init();
        expect(mockUpdate).toHaveBeenCalled();
    });
});

// ── Apply button ──────────────────────────────────────────────────────────────

describe('Apply button', () => {

    test('calls setJointAngles when clicked', async () => {
        const mockSet = jest.fn().mockResolvedValue(makeState());
        const c       = loadControls({ setJointAnglesMock: mockSet });
        await c.init();
        document.getElementById('btn-apply').click();
        await new Promise(r => setTimeout(r, 20));
        expect(mockSet).toHaveBeenCalledTimes(1);
    });

    test('passes object with 6 entries to setJointAngles', async () => {
        const mockSet = jest.fn().mockResolvedValue(makeState());
        const c       = loadControls({ setJointAnglesMock: mockSet });
        await c.init();
        document.getElementById('btn-apply').click();
        await new Promise(r => setTimeout(r, 20));
        expect(Object.keys(mockSet.mock.calls[0][0])).toHaveLength(6);
    });

    test('passes current slider value for J1', async () => {
        const mockSet = jest.fn().mockResolvedValue(makeState());
        const c       = loadControls({ setJointAnglesMock: mockSet });
        await c.init();
        document.querySelectorAll('input[type="range"]')[0].value = '60';
        document.getElementById('btn-apply').click();
        await new Promise(r => setTimeout(r, 20));
        expect(mockSet.mock.calls[0][0][1]).toBe(60);
    });
});

// ── Reset button ──────────────────────────────────────────────────────────────

describe('Reset button', () => {

    test('calls resetRobot when clicked', async () => {
        const mockReset = jest.fn().mockResolvedValue(makeState());
        const c         = loadControls({ resetRobotMock: mockReset });
        await c.init();
        document.getElementById('btn-reset').click();
        await new Promise(r => setTimeout(r, 20));
        expect(mockReset).toHaveBeenCalledTimes(1);
    });

    test('resets all sliders to 0 after reset', async () => {
        const mockReset = jest.fn().mockResolvedValue(makeState());
        const c         = loadControls({ resetRobotMock: mockReset });
        await c.init();
        document.querySelectorAll('input[type="range"]').forEach(s => { s.value = '90'; });
        document.getElementById('btn-reset').click();
        await new Promise(r => setTimeout(r, 20));
        document.querySelectorAll('input[type="range"]').forEach(s => {
            expect(parseFloat(s.value)).toBe(0);
        });
    });

    test('badge shows IDLE after reset', async () => {
        const mockReset = jest.fn().mockResolvedValue(makeState('IDLE'));
        const c         = loadControls({ resetRobotMock: mockReset });
        await c.init();
        document.getElementById('btn-reset').click();
        await new Promise(r => setTimeout(r, 20));
        expect(document.getElementById('status-badge').textContent).toBe('IDLE');
    });
});

// ── Robot3D sync ──────────────────────────────────────────────────────────────

describe('Robot3D sync', () => {

    test('updateJoints receives array of 6 numbers', async () => {
        const mockUpdate = jest.fn();
        const c          = loadControls({ updateJointsMock: mockUpdate });
        await c.init();
        const arg = mockUpdate.mock.calls[0][0];
        expect(arg).toHaveLength(6);
        arg.forEach(v => expect(typeof v).toBe('number'));
    });

    test('updateJoints called again after Apply', async () => {
        const mockUpdate = jest.fn();
        const mockSet    = jest.fn().mockResolvedValue(makeState());
        const c          = loadControls({ updateJointsMock: mockUpdate, setJointAnglesMock: mockSet });
        await c.init();
        const before = mockUpdate.mock.calls.length;
        document.getElementById('btn-apply').click();
        await new Promise(r => setTimeout(r, 20));
        expect(mockUpdate.mock.calls.length).toBeGreaterThan(before);
    });
});
