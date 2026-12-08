//POF - 12/8/26

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "Drive-Only Auto Right-POF", group = "Linear OpMode")
public class DriveOnlyAutoRight_POF extends LinearOpMode
{
    private static final double FORWARD_INCHES = 4.0;
    // shortcut: nominal wheel size and strafe distance, tune both on the robot and field.
    private static final double WHEEL_DIAMETER_INCHES = 2.95276;
    private static final double STRAFE_INCHES = 12.0;
    private static final double DRIVE_POWER = 0.3;
    private static final double MOVE_TIMEOUT_SECONDS = 3.0;

    @Override
    public void runOpMode()
    {
        DcMotor[] drive = new Hardware().initDrive(hardwareMap);
        for (DcMotor motor : drive)
        {
            motor.setPower(0);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            double ticksPerRev = motor.getMotorType().getTicksPerRev();
            if (!Double.isFinite(ticksPerRev) || ticksPerRev <= 0)
            {
                telemetry.addLine("Select the configured motor type for all four drive motors.");
                telemetry.update();
                waitForStart();
                return;
            }
        }

        telemetry.addData("Route", "%.1f in forward, %.1f in %s",
                FORWARD_INCHES, STRAFE_INCHES, strafeDirection() > 0 ? "right" : "left");
        telemetry.update();

        waitForStart();
        if (move(drive, FORWARD_INCHES, 0))
        {
            move(drive, 0, strafeDirection() * STRAFE_INCHES);
        }
    }

    protected int strafeDirection()
    {
        return 1;
    }

    private boolean move(DcMotor[] drive, double forwardInches, double rightInches)
    {
        if (!opModeIsActive())
        {
            return false;
        }

        // Match Hardware.motors() in front-left, front-right, back-left, back-right order.
        double[] wheelInches = {forwardInches + rightInches, forwardInches - rightInches,
                forwardInches - rightInches, forwardInches + rightInches};
        ElapsedTime timer = new ElapsedTime();

        try
        {
            for (int i = 0; i < drive.length; i++)
            {
                DcMotor motor = drive[i];
                double ticksPerInch = motor.getMotorType().getTicksPerRev()
                        / (Math.PI * WHEEL_DIAMETER_INCHES);
                int delta = (int) Math.round(wheelInches[i] * ticksPerInch);
                motor.setTargetPosition(motor.getCurrentPosition() + delta);
                motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            }
            for (DcMotor motor : drive)
            {
                motor.setPower(DRIVE_POWER);
            }

            while (opModeIsActive())
            {
                if (!drive[0].isBusy() && !drive[1].isBusy()
                        && !drive[2].isBusy() && !drive[3].isBusy())
                {
                    return true;
                }
                if (timer.seconds() >= MOVE_TIMEOUT_SECONDS)
                {
                    telemetry.addLine("Drive move timed out. Auto stopped.");
                    telemetry.update();
                    break;
                }
                idle();
            }
            return false;
        }
        finally
        {
            for (DcMotor motor : drive)
            {
                motor.setPower(0);
            }
            for (DcMotor motor : drive)
            {
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            }
        }
    }
} // -POF
