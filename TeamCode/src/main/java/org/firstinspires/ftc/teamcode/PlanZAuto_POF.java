package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "4in forward and 24in left(front is intake)-POF")
public class PlanZAuto_POF extends LinearOpMode
{
    private static final double FORWARD_INCHES = 4.0;
    private static final double LEFT_INCHES = 24.0;
    private static final double DRIVE_POWER = 0.25;
    private static final double MOVE_TIMEOUT_SECONDS = 5.0;
    private static final int TOLERANCE_TICKS = 10;
    // Set each scale from the drivetrain calculation, then tune it on practice tiles.
    private static final double FORWARD_TICKS_PER_INCH = 57.14;
    private static final double STRAFE_TICKS_PER_INCH = 62.85;

    // FL, FR, BL, BR. Match Hardware.initDrive's existing configuration.
    private static final String[] MOTOR_NAMES = {"front_left", "front_right", "back_left", "back_right"};
    private static final DcMotor.Direction[] MOTOR_DIRECTIONS = {
            DcMotor.Direction.REVERSE, DcMotor.Direction.FORWARD,
            DcMotor.Direction.REVERSE, DcMotor.Direction.FORWARD
    };

    private final DcMotor[] drive = new DcMotor[MOTOR_NAMES.length];

    @Override
    public void runOpMode()
    {
        try
        {
            for (int i = 0; i < drive.length; i++)
            {
                try
                {
                    drive[i] = hardwareMap.get(DcMotor.class, MOTOR_NAMES[i]);
                    drive[i].setPower(0);
                }
                catch (RuntimeException error)
                {
                    throw new IllegalStateException("Cannot initialize " + MOTOR_NAMES[i], error);
                }
                for (int previous = 0; previous < i; previous++)
                {
                    if (drive[i] == drive[previous])
                    {
                        throw new IllegalStateException(MOTOR_NAMES[i] + " and "
                                + MOTOR_NAMES[previous] + " map to the same motor");
                    }
                }
            }

            for (int i = 0; i < drive.length; i++)
            {
                drive[i].setDirection(MOTOR_DIRECTIONS[i]);
                drive[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                drive[i].setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            }

            boolean forwardCalibrated = reportScale("FORWARD_TICKS_PER_INCH", FORWARD_TICKS_PER_INCH);
            boolean strafeCalibrated = reportScale("STRAFE_TICKS_PER_INCH", STRAFE_TICKS_PER_INCH);
            if (!forwardCalibrated || !strafeCalibrated)
            {
                reportStatus("Calibration required");
                return;
            }

            telemetry.addData("Route", "%.1f in forward, %.1f in left", FORWARD_INCHES, LEFT_INCHES);
            reportStatus("Ready");
            waitForStart();
            if (!opModeIsActive())
            {
                reportStatus("Stopped before movement");
                return;
            }

            int forward = distanceTicks("Forward", FORWARD_INCHES, FORWARD_TICKS_PER_INCH);
            int left = distanceTicks("Strafe left", LEFT_INCHES, STRAFE_TICKS_PER_INCH);
            if (move("Forward", forward, forward, forward, forward)
                    && move("Strafe left", -left, left, left, -left))
            {
                reportStatus("Complete");
            }
        }
        catch (RuntimeException error)
        {
            reportStatus("Aborted: " + error);
        }
    }

    private boolean reportScale(String setting, double scale)
    {
        boolean valid = Double.isFinite(scale) && scale > 0;
        telemetry.addData(setting, valid ? Double.toString(scale) : "Set a finite value greater than zero");
        return valid;
    }

    private int distanceTicks(String step, double inches, double scale)
    {
        long ticks = Math.round(inches * scale);
        if (ticks <= TOLERANCE_TICKS || ticks > Integer.MAX_VALUE)
        {
            throw new IllegalArgumentException(step + " distance out of range: " + ticks + " ticks");
        }
        return (int) ticks;
    }

    private boolean move(String step, int... deltas)
    {
        try
        {
            if (!opModeIsActive())
            {
                reportStatus(step + " stopped before movement");
                return false;
            }

            int[] targets = new int[drive.length];
            for (int i = 0; i < drive.length; i++)
            {
                targets[i] = Math.addExact(drive[i].getCurrentPosition(), deltas[i]);
            }
            for (int i = 0; i < drive.length; i++)
            {
                drive[i].setTargetPosition(targets[i]);
            }
            for (DcMotor motor : drive)
            {
                motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            }

            ElapsedTime timer = new ElapsedTime();
            if (!opModeIsActive())
            {
                reportStatus(step + " stopped before movement");
                return false;
            }
            for (DcMotor motor : drive)
            {
                motor.setPower(DRIVE_POWER);
            }

            while (opModeIsActive() && timer.seconds() < MOVE_TIMEOUT_SECONDS)
            {
                boolean allReached = true;
                for (int i = 0; i < drive.length; i++)
                {
                    int current = drive[i].getCurrentPosition();
                    if (Math.abs((long) targets[i] - current) > TOLERANCE_TICKS)
                    {
                        allReached = false;
                    }
                    telemetry.addData(MOTOR_NAMES[i], "target %d / current %d", targets[i], current);
                }
                telemetry.addData("Step", step);
                telemetry.addData("Elapsed seconds", "%.2f", timer.seconds());
                telemetry.update();
                if (allReached && opModeIsActive() && timer.seconds() < MOVE_TIMEOUT_SECONDS)
                {
                    return true;
                }
                idle();
            }
            reportStatus(step + (opModeIsActive() ? " timed out" : " stopped"));
            return false;
        }
        finally
        {
            stopDrive();
        }
    }

    private void stopDrive()
    {
        // Attempt every wheel even if communication with one motor fails.
        RuntimeException failure = null;
        for (DcMotor motor : drive)
        {
            try
            {
                motor.setPower(0);
            }
            catch (RuntimeException error)
            {
                failure = error;
            }
        }
        for (DcMotor motor : drive)
        {
            try
            {
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            }
            catch (RuntimeException error)
            {
                failure = error;
            }
        }
        if (failure != null)
        {
            throw new IllegalStateException("Drive cleanup failed", failure);
        }
    }

    private void reportStatus(String status)
    {
        telemetry.addData("Status", status);
        telemetry.update();
    }
}
