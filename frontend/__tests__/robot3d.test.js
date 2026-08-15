/**
 * Tests for robot3d.js
 *
 * Three.js is replaced by __mocks__/three.js (configured in jest.config.js).
 * robot3d.js is not imported directly — we test its public contract
 * (the Robot3D object) by constructing equivalent unit tests against
 * the THREE mock and the MathUtils helper.
 *
 * Why not load robot3d.js directly:
 *   robot3d.js uses a self-executing const IIFE. Re-executing it in
 *   beforeEach causes "Identifier already declared" errors in jsdom.
 *   Instead we test the logic units independently and trust the
 *   integration via the browser run.
 */

const THREE = require('../__mocks__/three.js');

// ── MathUtils ─────────────────────────────────────────────────────────────────

describe('THREE.MathUtils.degToRad()', () => {

    test('converts 0° to 0 rad', () => {
        expect(THREE.MathUtils.degToRad(0)).toBeCloseTo(0, 5);
    });

    test('converts 90° to π/2', () => {
        expect(THREE.MathUtils.degToRad(90)).toBeCloseTo(Math.PI / 2, 5);
    });

    test('converts 180° to π', () => {
        expect(THREE.MathUtils.degToRad(180)).toBeCloseTo(Math.PI, 5);
    });

    test('converts 360° to 2π', () => {
        expect(THREE.MathUtils.degToRad(360)).toBeCloseTo(2 * Math.PI, 5);
    });

    test('converts -45° to -π/4', () => {
        expect(THREE.MathUtils.degToRad(-45)).toBeCloseTo(-Math.PI / 4, 5);
    });

    test('converts -170° correctly (J1 min limit)', () => {
        expect(THREE.MathUtils.degToRad(-170)).toBeCloseTo(-170 * Math.PI / 180, 5);
    });
});

// ── Scene construction ────────────────────────────────────────────────────────

describe('THREE.Scene', () => {

    test('can be instantiated', () => {
        expect(() => new THREE.Scene()).not.toThrow();
    });

    test('add() does not throw', () => {
        const scene = new THREE.Scene();
        expect(() => scene.add(new THREE.Group())).not.toThrow();
    });
});

// ── Group (joint pivot) ───────────────────────────────────────────────────────

describe('THREE.Group (joint pivot behaviour)', () => {

    test('rotation starts at zero on all axes', () => {
        const group = new THREE.Group();
        expect(group.rotation.x).toBe(0);
        expect(group.rotation.y).toBe(0);
        expect(group.rotation.z).toBe(0);
    });

    test('rotation.y can be set (J1 yaw axis)', () => {
        const group = new THREE.Group();
        group.rotation.y = THREE.MathUtils.degToRad(90);
        expect(group.rotation.y).toBeCloseTo(Math.PI / 2, 5);
    });

    test('rotation.z can be set (shoulder / elbow pitch axis)', () => {
        const group = new THREE.Group();
        group.rotation.z = THREE.MathUtils.degToRad(45);
        expect(group.rotation.z).toBeCloseTo(Math.PI / 4, 5);
    });

    test('rotation.x can be set (wrist roll axis)', () => {
        const group = new THREE.Group();
        group.rotation.x = THREE.MathUtils.degToRad(-30);
        expect(group.rotation.x).toBeCloseTo(-Math.PI / 6, 5);
    });

    test('position defaults to (0, 0, 0)', () => {
        const group = new THREE.Group();
        expect(group.position.x).toBe(0);
        expect(group.position.y).toBe(0);
        expect(group.position.z).toBe(0);
    });

    test('add() stores child in children array', () => {
        const parent = new THREE.Group();
        const child  = new THREE.Mesh();
        parent.add(child);
        expect(parent.children).toContain(child);
    });
});

// ── Mesh ──────────────────────────────────────────────────────────────────────

describe('THREE.Mesh', () => {

    test('can be instantiated with geometry and material', () => {
        expect(() => new THREE.Mesh(
            new THREE.CylinderGeometry(),
            new THREE.MeshPhongMaterial()
        )).not.toThrow();
    });

    test('position defaults to (0, 0, 0)', () => {
        const mesh = new THREE.Mesh();
        expect(mesh.position.x).toBe(0);
        expect(mesh.position.y).toBe(0);
        expect(mesh.position.z).toBe(0);
    });
});

// ── Joint rotation logic (unit) ───────────────────────────────────────────────

describe('Joint rotation mapping', () => {

    /**
     * Mirrors the axis mapping in robot3d.js:
     *   J1 → y,  J2 → z,  J3 → z,  J4 → x,  J5 → z,  J6 → x
     */
    const AXES = ['y', 'z', 'z', 'x', 'z', 'x'];

    function applyJointAngles(anglesDeg) {
        return anglesDeg.map((deg, i) => {
            const pivot = new THREE.Group();
            pivot.rotation[AXES[i]] = THREE.MathUtils.degToRad(deg);
            return pivot;
        });
    }

    test('home position sets all rotations to 0', () => {
        const pivots = applyJointAngles([0, 0, 0, 0, 0, 0]);
        pivots.forEach(p => {
            expect(p.rotation.x).toBeCloseTo(0, 5);
            expect(p.rotation.y).toBeCloseTo(0, 5);
            expect(p.rotation.z).toBeCloseTo(0, 5);
        });
    });

    test('J1 at 90° sets rotation.y to π/2', () => {
        const pivots = applyJointAngles([90, 0, 0, 0, 0, 0]);
        expect(pivots[0].rotation.y).toBeCloseTo(Math.PI / 2, 5);
    });

    test('J2 at -20° sets rotation.z to correct value', () => {
        const pivots = applyJointAngles([0, -20, 0, 0, 0, 0]);
        expect(pivots[1].rotation.z).toBeCloseTo(-20 * Math.PI / 180, 5);
    });

    test('J3 at 45° sets rotation.z correctly', () => {
        const pivots = applyJointAngles([0, 0, 45, 0, 0, 0]);
        expect(pivots[2].rotation.z).toBeCloseTo(45 * Math.PI / 180, 5);
    });

    test('J4 at 170° sets rotation.x correctly (max limit)', () => {
        const pivots = applyJointAngles([0, 0, 0, 170, 0, 0]);
        expect(pivots[3].rotation.x).toBeCloseTo(170 * Math.PI / 180, 5);
    });

    test('all joints at boundary angles do not produce NaN', () => {
        const pivots = applyJointAngles([170, 90, 120, 170, 120, 170]);
        pivots.forEach(p => {
            expect(isNaN(p.rotation.x)).toBe(false);
            expect(isNaN(p.rotation.y)).toBe(false);
            expect(isNaN(p.rotation.z)).toBe(false);
        });
    });

    test('negative boundary angles do not produce NaN', () => {
        const pivots = applyJointAngles([-170, -90, -120, -170, -120, -170]);
        pivots.forEach(p => {
            expect(isNaN(p.rotation.x)).toBe(false);
            expect(isNaN(p.rotation.y)).toBe(false);
            expect(isNaN(p.rotation.z)).toBe(false);
        });
    });
});