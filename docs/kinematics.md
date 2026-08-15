# Kinematics

## Convention

Modified Denavit-Hartenberg (Craig's convention) is used throughout.
Each joint is described by four parameters:

| Parameter | Symbol | Unit | Description |
|---|---|---|---|
| Link length | a | mm | Distance along X from previous Z axis |
| Link offset | d | mm | Distance along Z to the next X axis |
| Link twist | α | rad | Angle between Z axes |
| Joint angle | θ | rad | Live joint angle + offset |

---

## DH Table

The following parameters approximate a medium-sized 6-DOF industrial arm
with a total reach of approximately 500–800 mm.

| Joint | a (mm) | d (mm) | α (rad) | θ offset (rad) |
|---|---|---|---|---|
| J1 | 0 | 400 | 0 | 0 |
| J2 | 250 | 0 | −π/2 | −π/2 |
| J3 | 300 | 0 | 0 | 0 |
| J4 | 0 | 300 | −π/2 | 0 |
| J5 | 0 | 0 | π/2 | 0 |
| J6 | 0 | 100 | −π/2 | 0 |

---

## Forward Kinematics

Each joint produces a 4×4 homogeneous transformation matrix using the DH formula:

T_i = Rx(alpha) * Tx(a) * Rz(theta) * Tz(d)


Expanded:
 [ cos θ   -sin θ    0      a   ]

T = [ sin θ cos α cos θ cos α -sin α -sin α · d ]
[ sin θ sin α cos θ sin α cos α cos α · d ]
[ 0 0 0 1 ]


The end-effector pose is obtained by chaining all six matrices:

T_0_6 = T_1 · T_2 · T_3 · T_4 · T_5 · T_6


Position (X, Y, Z) is read from column 3 of T_0_6.

---

## Euler Angle Extraction (ZYX convention)

Roll, Pitch, and Yaw are extracted from the rotation sub-matrix of T_0_6:

Yaw = atan2(r21, r11)
Pitch = asin(-r31) (clamped to [-1, 1] to avoid NaN at gimbal lock)
Roll = atan2(r32, r33)


---

## Joint Limits

| Joint | Min (°) | Max (°) | Axis (3D renderer) |
|---|---|---|---|
| J1 | −170 | 170 | Y (base yaw) |
| J2 | −90 | 90 | Z (shoulder pitch) |
| J3 | −120 | 120 | Z (elbow pitch) |
| J4 | −170 | 170 | X (forearm roll) |
| J5 | −120 | 120 | Z (wrist pitch) |
| J6 | −170 | 170 | X (wrist roll) |

---

## Inverse Kinematics

IK is stubbed in Phase 2 and returns `[0, 0, 0, 0, 0, 0]` for all inputs.
Full analytical or numerical IK was planned for Phase 4 but the trajectory
planner uses joint-space interpolation directly, making IK unnecessary for
the current scope.