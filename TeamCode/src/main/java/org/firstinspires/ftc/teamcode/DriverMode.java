package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

import java.util.List;

@TeleOp(name="DriverMode", group="Linear OpMode")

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

public class DriverMode extends LinearOpMode
{

    private final double TICKS_PER_DEG = 1200/90;
    // Initialize variable that gives elapsed time
    private ElapsedTime runtime = new ElapsedTime();

    private Hardware robot = new Hardware();
    private double[] motorVals;

    private final double MAX_OUT = 0.95 ;

    private double maxPower = 0.75;
    private final double MAX_IN = 0.95;
    private static final double INTAKE_DEADZONE = 0.05;
    private static final int TOLERANCE_TICKS = 10;
    private final int DOWN_TICKS = -115;

    //private final int SHOOTING_RANGE_IN = 58;

    private boolean blasting = false;

    private int blasterDir = 1;

    private int flipDrive = 1;

    private int deadStop = 1;
    //boolean inRange;

    //Camera webcam = null;



    @Override
    public void runOpMode()
    {
        robot.init(hardwareMap, true);
        //webcam = robot.getCamera();

        // Outputs that robot is initialized
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Wait for start and set runtime to 0
        waitForStart();
        runtime.reset();

        //robot.whack(-115);

        // Runs until opMode is disabled
        while (opModeIsActive())
        {
            //AprilTag Tracking Settings
            /*AprilTagClusterDetection closestCluster = null;
            List<AprilTagDetection> detections = webcam.getTags();
            for(AprilTagDetection detection : detections)
            {
                if(detection instanceof AprilTagClusterDetection)
                {

                }
            }*/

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

            if(gamepad1.aWasReleased())
            {
                flipDrive *= -1;
            }

            if(gamepad1.b)
            {
                deadStop = 0;
            }
            else {
                deadStop = 1;
            }

            /*if(gamepad1.dpadLeftWasReleased())
            {
                rotate(-90);
            }
            else if(gamepad1.dpadLeftWasReleased())
            {
                rotate(90);
            }*/

            /*if(gamepad1.yWasReleased())
            {
                robot.whack(-1);
            }
            else if(gamepad1.xWasReleased())
            {
                robot.whack(DOWN_TICKS);
            }*/

            // Test code that powers each motor individually based on gamepad input
            
            /*
            leftFrontPower  = gamepad1.x ? 1.0 : 0.0;  // X button
            leftBackPower   = gamepad1.a ? 1.0 : 0.0;  // A button
            rightFrontPower = gamepad1.y ? 1.0 : 0.0;  // Y button
            rightBackPower  = gamepad1.b ? 1.0 : 0.0;  // B button
            */

            // Power wheels
            robot.motors(vertical * flipDrive * deadStop,
                    horizontal * flipDrive * deadStop,
                    rotation * deadStop);



            //Gamepad 2 Settings

            if(gamepad2.dpad_up)
            {
                robot.getWhacker().setPower(-0.5);
            }
            else if(gamepad2.dpad_down)
            {
                robot.getWhacker().setPower(0.5);
            }else {
                robot.getWhacker().setPower(0);
            }

            if(gamepad2.leftBumperWasReleased())
            {
                maxPower = Math.max(0, maxPower - 0.05);
            }else if(gamepad2.rightBumperWasReleased())
            {
                maxPower = Math.min(MAX_OUT, maxPower + 0.05);
            }

            double blaster = 0;
            if(gamepad2.aWasReleased())
            {
                blasterDir *= -1;
            }
            if(gamepad2.yWasReleased())
            {
                blasting = !blasting;
            }
            if (blasting) {
                blaster = maxPower * blasterDir;
            }
            else {
                blaster = gamepad2.right_trigger * maxPower * blasterDir;
            }


            updateIntakes();
            robot.setBlaster(blaster);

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
            telemetry.addData("Whacker Position", "%d", robot.getWhacker().getCurrentPosition());
            telemetry.addData("Max Power", "%4.2f", maxPower);
            telemetry.update();
        }
        robot.whack(-1);
    }

    private void updateIntakes()
    {
        double rightStick = gamepad2.right_stick_y;
        double leftStick = gamepad2.left_stick_y;
        if (Math.abs(rightStick) <= INTAKE_DEADZONE) {
            rightStick = 0;
        }
        if (Math.abs(leftStick) <= INTAKE_DEADZONE) {
            leftStick = 0;
        }

        if (!gamepad2.left_trigger_pressed) {
            robot.setLoader(rightStick * (MAX_IN * 0.45 * 0.5));
            robot.setIntake(leftStick * (MAX_IN * 0.65 * 0.75));
        } else {
            robot.setLoader(0.95 * (rightStick/rightStick));
            robot.setIntake(0.95 * (leftStick/leftStick));
        }
    }

    private void rotate(int degrees)
    {
       DcMotor[] drive = robot.getDrivetrain();
       int ticks = distanceTicks("Rotation", degrees, TICKS_PER_DEG);

       for(int i = 0; i < drive.length; i++)
       {
           drive[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
           drive[i].setMode(DcMotor.RunMode.RUN_USING_ENCODER);
           if(i < 2)
           {
               drive[i].setTargetPosition(ticks);
           }
           else
           {
               drive[i].setTargetPosition(-ticks);
           }
           drive[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
           if(i < 2)
           {
               drive[i].setPower(0.5);
           }
           else
           {
               drive[i].setPower(-0.5);
           }
       }
    }

    private int distanceTicks(String step, double quantity, double scale)
    {
        long ticks = Math.round(quantity * scale);
        if (ticks <= TOLERANCE_TICKS || ticks > Integer.MAX_VALUE)
        {
            throw new IllegalArgumentException(step + " distance out of range: " + ticks + " ticks");
        }
        return (int) ticks;
    }
}
