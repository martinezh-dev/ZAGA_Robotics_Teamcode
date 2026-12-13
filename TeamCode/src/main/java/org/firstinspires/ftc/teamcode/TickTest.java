package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name="Ticktest", group="Linear OpMode")

/*
Gamepad Key:
        Gamepad1:
              Left Trigger: Slow
              Left Stick: Forward-Back, Left-Right
              Right Stick: Rotational

        Gamepad2:
                Left Trigger: Hold to boost one joystick-controlled intake
                Right Stick Y: Intake 1 which is the triangle intake
                Left Stick Y: Intake 2 which is the front most intake
*/

public class TickTest extends LinearOpMode
{

    // Initialize variable that gives elapsed time
    private ElapsedTime runtime = new ElapsedTime();

    private Hardware robot = new Hardware();
    private double[] motorVals;

    private DcMotor[] drive;

    private final double TICKS_PER_DEG = 1200/90;
    private static final int TOLERANCE_TICKS = 10;

    @Override
    public void runOpMode()
    {
        robot.init(hardwareMap, true);
        drive = robot.getDrivetrain();

        // Outputs that robot is initialized
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Wait for start and set runtime to 0
        waitForStart();
        runtime.reset();

        DcMotor[] drive = robot.getDrivetrain();
        int turn = distanceTicks("Rotation", 90, TICKS_PER_DEG);
        for(int i = 0; i < drive.length; i++)
        {
            drive[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            drive[i].setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            if(i % 2 == 0)
            {
                drive[i].setTargetPosition(turn);
            }else {
                drive[i].setTargetPosition(-turn);
            }
            drive[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
            if(i % 2 == 0)
            {
                drive[i].setPower(0.5);
            }else {
                drive[i].setPower(-0.5);
            }
        }
        sleep(5000);

        // Runs until opMode is disabled
        while (opModeIsActive())
        {

            double max;

            //Gamepad 1 Settings
            // Left vertical moves forward and back
            double vertical = -gamepad1.left_stick_y;  // Upward on y-stick gives negative value

            // Left horizontal goes right and left
            double horizontal = gamepad1.left_stick_x;

            // Right hoirzontal rotates
            double rotation = gamepad1.right_stick_x;

            // Allows for more precise movements if left trigger is held
            if(gamepad1.left_trigger > 0)
            {
                vertical /= 3;
                horizontal /= 3;
                rotation /= 3;
            }

            // Test code that powers each motor individually based on gamepad input

            /*
            leftFrontPower  = gamepad1.x ? 1.0 : 0.0;  // X button
            leftBackPower   = gamepad1.a ? 1.0 : 0.0;  // A button
            rightFrontPower = gamepad1.y ? 1.0 : 0.0;  // Y button
            rightBackPower  = gamepad1.b ? 1.0 : 0.0;  // B button
            */

            // Power wheels
            robot.motors(vertical, horizontal, rotation);

            //Get the current values of the robot's motors for telemetry;
            //[0]: front left [1]: front right [2]: back left [3]: back right
            //[4]: intake [5]: blaster
            motorVals = robot.getValsPercise();

            // Update telemetry with appropriate data
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front Left/Right", "%4.2f, %4.2f", motorVals[0], motorVals[1]);
            telemetry.addData("Back  Left/Right", "%4.2f, %4.2f", motorVals[2], motorVals[3]);
            telemetry.addData("Blaster Power", "%4.2f", motorVals[5]);
            telemetry.addData("Intake", "%4.2f", motorVals[4]);
            telemetry.addData("Whacker Position", "%4.2f", motorVals[6]);
            telemetry.addData("Front Wheels Ticks\n", "L: %d, R: %d", drive[0].getCurrentPosition(), drive[2].getCurrentPosition());
            telemetry.addData("Back Wheels Ticks\n", "L: %d, R: %d", drive[1].getCurrentPosition(), drive[3].getCurrentPosition());
            telemetry.update();
        }
    }

    int distanceTicks(String step, double quantity, double scale)
    {
        long ticks = Math.round(quantity * scale);
        if (ticks <= TOLERANCE_TICKS || ticks > Integer.MAX_VALUE)
        {
            throw new IllegalArgumentException(step + " distance out of range: " + ticks + " ticks");
        }
        return (int) ticks;
    }
}
