/**
 * robot3d.js
 * Three.js renderer for the 6-DOF robot arm.
 *
 * Builds a stick-and-sphere model.
 * Each joint is a pivot Group — setting group.rotation.z moves that joint.
 *
 * Public API:
 *   Robot3D.updateJoints(anglesDeg)  — number[6], degrees
 */

const Robot3D = (() => {

    // ── Scene ─────────────────────────────────────────────────────────────────
    const scene = new THREE.Scene();
    scene.background = new THREE.Color(0x010409);

    // Subtle fog to give depth
    scene.fog = new THREE.Fog(0x010409, 15, 40);

    // ── Camera ────────────────────────────────────────────────────────────────
    const camera = new THREE.PerspectiveCamera(45, 1, 0.1, 1000);
    camera.position.set(4, 5, 8);
    camera.lookAt(0, 3, 0);

    // ── Renderer ──────────────────────────────────────────────────────────────
    const renderer = new THREE.WebGLRenderer({ antialias: true });
    renderer.setPixelRatio(window.devicePixelRatio);
    document.getElementById('viewport').appendChild(renderer.domElement);

    // ── Lights ────────────────────────────────────────────────────────────────
    scene.add(new THREE.AmbientLight(0xffffff, 0.5));

    const sun = new THREE.DirectionalLight(0xffffff, 0.9);
    sun.position.set(6, 12, 8);
    scene.add(sun);

    const fill = new THREE.DirectionalLight(0x8ab4f8, 0.3);
    fill.position.set(-6, 4, -4);
    scene.add(fill);

    // ── Grid ──────────────────────────────────────────────────────────────────
    scene.add(new THREE.GridHelper(12, 24, 0x30363d, 0x21262d));

    // ── Materials ─────────────────────────────────────────────────────────────
    const matLink  = new THREE.MeshPhongMaterial({ color: 0x1f6feb });
    const matJoint = new THREE.MeshPhongMaterial({ color: 0x58a6ff });
    const matBase  = new THREE.MeshPhongMaterial({ color: 0x21262d });
    const matEE    = new THREE.MeshPhongMaterial({ color: 0x3fb950 });

    // ── Link lengths (scene units) ────────────────────────────────────────────
    //   J1 base → J2 shoulder → J3 elbow → J4 wrist → J5 wrist → J6 tool
    const LINK_LENGTHS = [1.2, 1.4, 1.1, 0.9, 0.6, 0.35];

    // ── Base platform ─────────────────────────────────────────────────────────
    const base = new THREE.Mesh(
        new THREE.CylinderGeometry(0.5, 0.6, 0.25, 32),
        matBase
    );
    base.position.y = 0.125;
    scene.add(base);

    // ── Build joint chain ─────────────────────────────────────────────────────
    /**
     * Creates one arm segment: pivot group containing a joint sphere and a link cylinder.
     * Returns the pivot (to rotate) and a child mount Group at the top of the link.
     */
    function buildSegment(linkLen, jointR = 0.13) {
        const pivot = new THREE.Group();

        // Joint sphere
        pivot.add(new THREE.Mesh(
            new THREE.SphereGeometry(jointR, 20, 20),
            matJoint
        ));

        // Link cylinder
        const linkMesh = new THREE.Mesh(
            new THREE.CylinderGeometry(0.055, 0.055, linkLen, 14),
            matLink
        );
        linkMesh.position.y = linkLen / 2;
        pivot.add(linkMesh);

        // Child mount at the top
        const mount = new THREE.Group();
        mount.position.y = linkLen;
        pivot.add(mount);

        return { pivot, mount };
    }

    const pivots = [];
    let   parent = scene;

    // J1 attaches to the top of the base
    const baseMount = new THREE.Group();
    baseMount.position.y = 0.25;
    scene.add(baseMount);
    parent = baseMount;

    LINK_LENGTHS.forEach(len => {
        const { pivot, mount } = buildSegment(len);
        parent.add(pivot);
        pivots.push(pivot);
        parent = mount;
    });

    // End-effector marker
    const eeMesh = new THREE.Mesh(
        new THREE.SphereGeometry(0.09, 16, 16),
        matEE
    );
    parent.add(eeMesh);

    // ── Public: update joints ─────────────────────────────────────────────────
    /**
     * @param {number[]} anglesDeg  Array of 6 angles in degrees (index 0 = J1).
     *
     * Rotation axes per joint (simplified for Phase 1 visual):
     *   J1 — Y axis (base yaw / turntable)
     *   J2 — Z axis (shoulder pitch)
     *   J3 — Z axis (elbow pitch)
     *   J4 — X axis (forearm roll)
     *   J5 — Z axis (wrist pitch)
     *   J6 — X axis (wrist roll / tool spin)
     */
    function updateJoints(anglesDeg) {
        const axes = ['y', 'z', 'z', 'x', 'z', 'x'];
        anglesDeg.forEach((deg, i) => {
            if (!pivots[i]) return;
            pivots[i].rotation.set(0, 0, 0);
            pivots[i].rotation[axes[i]] = THREE.MathUtils.degToRad(deg);
        });
    }

    // ── Resize ────────────────────────────────────────────────────────────────
    function onResize() {
        const vp = document.getElementById('viewport');
        const w  = vp.clientWidth;
        const h  = vp.clientHeight;
        renderer.setSize(w, h, false);
        camera.aspect = w / h;
        camera.updateProjectionMatrix();
    }

    window.addEventListener('resize', onResize);
    onResize();

    // ── Animate ───────────────────────────────────────────────────────────────
    (function loop() {
        requestAnimationFrame(loop);
        renderer.render(scene, camera);
    })();

    return { updateJoints };

})();