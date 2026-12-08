# FTC Programming Best Practices & Architecture

This document compiles essential programming principles, architectural patterns, and debugging strategies for FIRST Tech Challenge (FTC) robot code, synthesized from official technical instruction and engineering transcripts.

---

## 1. Modular Subsystem Architecture & Encapsulation

*   **Package Structure:** Organize code cleanly by separating your project into dedicated packages (e.g., `opmodes`, `mechanisms`, `util`).
*   **Hardware Encapsulation:** Always declare hardware members (`DcMotor`, `Servo`, `CRServo`, `DistanceSensor`, etc.) as `private` inside your subsystem classes to prevent unauthorized access from OpModes.
*   **Initialization Method:** Provide a standard initialization constructor or `init(HardwareMap hwMap)` method inside subsystem classes to map hardware devices safely.
*   **Safe Defaults:** Always set safe initial states for servos (e.g., scoring arm stowed) and motor zero-power behaviors during subsystem initialization.

---

## 2. OpMode Structure & Lifecycle

*   **Annotations:** Every OpMode must be annotated with `@TeleOp(name="..." , group="...")` or `@Autonomous(...)` so the driver station can load it.
*   **Inheritance:** TeleOp and Autonomous OpModes should extend `LinearOpMode` or `OpMode`, depending on whether you prefer linear procedural logic or state-machine/event-driven loops.
*   **Avoid Blocking Sleeps:** In `OpMode` (non-linear) structures, never use blocking calls like `sleep()`. Instead, rely on non-blocking timers, state machines, or iterative `loop()` execution running at roughly 50 Hz.
*   **Telemetry Updates:** Regularly call `telemetry.update()` at the end of loop cycles to push diagnostic data to the Driver Station without causing loop stalls.

---

## 3. Gamepad Handling & Input Conditioning

*   **Joystick Inversion:** Remember that FTC gamepads return **negative** values when pushed **forward** on the Y-axis (`-1.0` is full forward). Always invert stick inputs for standard driving logic: `double drive = -gamepad1.left_stick_y;`.
*   **Button Edge Detection:** To prevent actions from triggering repeatedly while a button is held down, implement edge detection (tracking previous state vs. current state) or use rising-edge triggers.
*   **Rumble Feedback:** Utilize `gamepad1.rumble(durationMs)` to give drivers non-visual haptic feedback for critical events (e.g., game piece acquired, arm zeroed).

---

## 4. Motor Control & Motion Profiling

*   **Run Modes:** Choose the correct `DcMotor.RunMode` for your mechanism:
    *   `RUN_WITHOUT_ENCODER`: For basic open-loop continuous rotation (e.g., intake rollers).
    *   `RUN_USING_ENCODER`: For velocity control and consistent speed regardless of battery voltage.
    *   `RUN_TO_POSITION`: For precise positional control combined with `setTargetPosition()`.
*   **Zero Power Behavior:** Explicitly configure `setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE)` on mechanisms like lifts, arms, and slides to prevent back-driving against gravity when power is zero.
*   **PIDF Tuning Order:** When tuning custom motor or arm PIDF controllers:
    1. Tune the Feedforward (`F`) term first to overcome static friction and gravity.
    2. Tune Proportional (`P`) next to correct steady-state error and speed up response.
    3. Add Derivative (`D`) to dampen overshoot.
    4. Integral (`I`) is rarely needed for FTC arms/lifts unless fighting constant external loads.

---

## 5. Drivetrain Math & Field-Centric Navigation

*   **Mecanum Kinematics:** Standard robot-centric mecanum calculations require combining forward, strafe, and turn inputs:
    *   Front Left = `forward + strafe + turn`
    *   Back Left = `forward - strafe + turn`
    *   Front Right = `forward - strafe - turn`
    *   Back Right = `forward + strafe - turn`
    *   Remember to normalize motor powers if any calculated value exceeds `1.0`.
*   **Field-Centric Corrections:** When implementing field-centric driving using an IMU:
    1. Read current heading `theta` from the IMU.
    2. Rotate joystick inputs by `-theta` using trigonometric transformations (`Math.atan2`, `Math.hypot`).
    3. Feed rotated inputs into your standard mecanum mixing equations.

---

## 6. Vision & Sensor Integration

*   **VisionPortal Setup:** Initialize `VisionPortal` during the `init()` phase rather than `init_loop()` to ensure cameras are fully streaming before the match starts.
*   **Limelight 3A / AprilTags:** When using Limelight or similar pipeline cameras, ensure pipeline configurations match target IDs and that MegaTag2 orientation updates are synchronized with your control hub IMU to minimize latency.
*   **Sensor Filtering:** Smooth raw distance sensor or color sensor data using a moving average filter or median filter to eliminate high-frequency noise before making autonomous branching decisions.

---

## 7. State Machines & Autonomous Reliability

*   **Enum-Based States:** For complex autonomous routines or multi-stage scoring mechanisms, implement `enum` states (e.g., `INTAKING`, `LIFTING`, `SCORE`, `RESET`) inside your OpModes.
*   **Non-Blocking Timeouts:** Always include fail-safe timers for autonomous state transitions so that if a sensor fails or a mechanism jams, the robot does not hang indefinitely and can proceed to the next routine.