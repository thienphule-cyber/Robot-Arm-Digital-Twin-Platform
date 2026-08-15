/**
 * Manual mock for Three.js.
 * Replaces all classes with minimal stubs so robot3d.js
 * can be imported in jsdom without a WebGL context.
 */

const MathUtils = {
    degToRad: (deg) => (deg * Math.PI) / 180,
};

class Vector3 {
    constructor(x = 0, y = 0, z = 0) { this.x = x; this.y = y; this.z = z; }
    set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; }
}

class Color {
    constructor() {}
}

class Fog {
    constructor() {}
}

class Scene {
    constructor() { this.background = null; this.fog = null; }
    add() {}
}

class PerspectiveCamera {
    constructor() { this.position = new Vector3(); this.aspect = 1; }
    lookAt() {}
    updateProjectionMatrix() {}
}

class WebGLRenderer {
    constructor() {
        this.domElement = document.createElement('canvas');
    }
    setSize() {}
    setPixelRatio() {}
    render() {}
}

class Group {
    constructor() {
        this.position = new Vector3();
        this.rotation = { x: 0, y: 0, z: 0, set: jest.fn() };
        this.children = [];
    }
    add(child) { this.children.push(child); }
}

class Mesh {
    constructor() {
        this.position = new Vector3();
        this.rotation = { x: 0, y: 0, z: 0 };
    }
}

class SphereGeometry   { constructor() {} }
class CylinderGeometry { constructor() {} }
class MeshPhongMaterial { constructor() {} }
class AmbientLight      { constructor() { this.position = new Vector3(); } }
class DirectionalLight  { constructor() { this.position = new Vector3(); } }
class GridHelper        { constructor() {} }

module.exports = {
    MathUtils,
    Vector3,
    Color,
    Fog,
    Scene,
    PerspectiveCamera,
    WebGLRenderer,
    Group,
    Mesh,
    SphereGeometry,
    CylinderGeometry,
    MeshPhongMaterial,
    AmbientLight,
    DirectionalLight,
    GridHelper,
};