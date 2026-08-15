/**
 * controls.js
 * Joint slider UI — fetches state from backend, drives the 3D model,
 * sends commands back on Apply / Reset, and triggers FK updates.
 */

function setbadge(status) {
    const badge = document.getElementById('status-badge');
    if (!badge) return;
    badge.textContent = status;
    badge.className   = 'badge ' + status.toLowerCase();
}

function fmt(deg) {
    return `${parseFloat(deg).toFixed(1)}°`;
}

const sliders    = {};
const valueSpans = {};

function syncRobot3D() {
    const angles = Object.keys(sliders)
        .sort((a, b) => a - b)
        .map(id => parseFloat(sliders[id].value));
    Robot3D.updateJoints(angles);

    // Live FK update while dragging (POST with current slider values)
    if (typeof Kinematics !== 'undefined') {
        Kinematics.computeFromAngles(angles);
    }
}

function buildSliders(joints) {
    const container = document.getElementById('joint-sliders');
    if (!container) return;
    container.innerHTML = '';

    Object.keys(sliders).forEach(k => delete sliders[k]);
    Object.keys(valueSpans).forEach(k => delete valueSpans[k]);

    joints.forEach(joint => {
        const row = document.createElement('div');
        row.className = 'joint-row';

        const label = document.createElement('div');
        label.className = 'joint-label';

        const nameSpan = document.createElement('span');
        nameSpan.className   = 'joint-name';
        nameSpan.textContent = joint.name;

        const valSpan = document.createElement('span');
        valSpan.className   = 'joint-value';
        valSpan.textContent = fmt(joint.angleDeg);

        label.appendChild(nameSpan);
        label.appendChild(valSpan);

        const slider   = document.createElement('input');
        slider.type    = 'range';
        slider.min     = joint.minLimitDeg;
        slider.max     = joint.maxLimitDeg;
        slider.step    = 0.5;
        slider.value   = joint.angleDeg;

        slider.addEventListener('input', () => {
            valSpan.textContent = fmt(parseFloat(slider.value));
            syncRobot3D();
        });

        const limits = document.createElement('div');
        limits.className = 'joint-limits';
        limits.innerHTML =
            `<span>${joint.minLimitDeg}°</span><span>${joint.maxLimitDeg}°</span>`;

        row.appendChild(label);
        row.appendChild(slider);
        row.appendChild(limits);
        container.appendChild(row);

        sliders[joint.id]    = slider;
        valueSpans[joint.id] = valSpan;
    });
}

function applyState(state) {
    state.joints.forEach(joint => {
        if (sliders[joint.id]) {
            sliders[joint.id].value          = joint.angleDeg;
            valueSpans[joint.id].textContent = fmt(joint.angleDeg);
        }
    });
    setbadge(state.status);
    syncRobot3D();

    // Refresh FK from confirmed backend state after Apply / Reset
    if (typeof Kinematics !== 'undefined') {
        Kinematics.refresh();
    }
}

function bindButtons() {
    const btnApply = document.getElementById('btn-apply');
    const btnReset = document.getElementById('btn-reset');
    const fkLive   = document.getElementById('fk-live');

    if (btnApply) {
        btnApply.addEventListener('click', async () => {
            const angles = {};
            Object.keys(sliders).forEach(id => {
                angles[parseInt(id)] = parseFloat(sliders[id].value);
            });
            try {
                applyState(await setJointAngles(angles));
            } catch (err) {
                console.error('Apply failed:', err);
            }
        });
    }

    if (btnReset) {
        btnReset.addEventListener('click', async () => {
            try {
                applyState(await resetRobot());
            } catch (err) {
                console.error('Reset failed:', err);
            }
        });
    }

    // Live FK toggle
    if (fkLive && typeof Kinematics !== 'undefined') {
        fkLive.addEventListener('change', () => {
            Kinematics.setLiveMode(fkLive.checked);
        });
    }
}

async function init() {
    try {
        const state = await getRobotState();
        buildSliders(state.joints);
        applyState(state);
        bindButtons();

        // Initial FK fetch
        if (typeof Kinematics !== 'undefined') {
            await Kinematics.refresh();
        }
    } catch (err) {
        console.error('Cannot reach backend:', err);
        setbadge('OFFLINE');
    }
}

if (typeof module === 'undefined') {
    init();
} else {
    module.exports = { setbadge, buildSliders, applyState, init };
}