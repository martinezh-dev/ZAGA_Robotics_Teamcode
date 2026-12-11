package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@Autonomous(name="ATAuto", group="Linear OpMode")

public class ATAuto extends LinearOpMode
{
    private Hardware robot;
    private int targetID = 37;
    private double targetDistance = 24;
    private ElapsedTime runtime = new ElapsedTime();
    private double[] motorVals;

    private int allowedError = 2;

    @Override
    public void runOpMode() throws InterruptedException
    {

        robot = new Hardware();
        robot.init(hardwareMap, false);

        telemetry.addData("Type", " Shi");
        telemetry.update();

        waitForStart();
        runtime.reset();

        AprilTagClusterDetection detection = null;

        boolean found = false;
        boolean inRange = false;
        boolean inBearing = false;

        while(opModeIsActive())
        {
            if(!found)
            {
                detection = robot.getCluster("RED SCORING");
            }
            found = detection != null;

            if(found)
            {
                telemetry.addData("Found", "Name %s", detection.metadata.name);
                telemetry.addData("Range", "%5.1f inches", detection.ftcPose.range);
                telemetry.addData("Bearing", "%3.0f degrees", detection.ftcPose.bearing);
                telemetry.addData("Yaw", "%3.0f degrees", detection.ftcPose.yaw);
                telemetry.addData("\n>", "Drive using joysticks to find valid target\n");
                telemetry.update();
            }

            if(found && !inRange)
            {
                double range = detection.ftcPose.range;
                if (range > targetDistance) {
                    robot.motors(0.5, 0, 0);
                } else if (range < targetDistance) {
                    robot.motors(-0.5, 0, 0);
                } else {
                    inRange = true;
                }
            }else if(found && inRange)
            {
                robot.motors(0,0,0);
            }




        }

        while(opModeIsActive() && detection == null)
        {
            detection = robot.getCluster("RED SCORING");
        }
        if(opModeIsActive())
        {
            telemetry.addData("Tag Found", "");
        }

        while(opModeIsActive() && !detection.metadata.name.equals("RED SCORING")) {
            robot.motors(0, 0, 0.125);
            wait(250);
            robot.motors(0,0,0);
            wait(250);
        }
        robot.motors(0,0,0);
        if(opModeIsActive() && detection != null)
        {
            telemetry.addData("Found", "Name %s", detection.metadata.name);
            telemetry.addData("Range",  "%5.1f inches", detection.ftcPose.range);
            telemetry.addData("Bearing","%3.0f degrees", detection.ftcPose.bearing);
            telemetry.addData("Yaw","%3.0f degrees", detection.ftcPose.yaw);
            telemetry.addData("\n>","Drive using joysticks to find valid target\n");
        }
        telemetry.addData("Beginning", "Turn");
        telemetry.update();

        double bearing = (opModeIsActive()) ? detection.ftcPose.bearing : null;
        while(opModeIsActive() && (bearing <= -allowedError || bearing >= allowedError))
        {
            if(bearing > 0)
            {
                robot.motors(0,0,0.5);
            }else
            {
                robot.motors(0,0,-0.5);
            }
            telemetry.addData("Bearing, Target:", "(%.4f), (%.4f)", detection.ftcPose.bearing, 0);
        }
        telemetry.addData("Beginning", "Strafe");
        telemetry.update();
        robot.motors(0,0,0);

        double yaw = (opModeIsActive()) ? detection.ftcPose.yaw : null;

        while(opModeIsActive() && (yaw <= -allowedError || yaw >= allowedError))
        {
            if(yaw > 0)
            {
                robot.motors(0,0.5,0);
            }else
            {
                robot.motors(0,-0.5,0);
            }
        }
        robot.motors(0,0,0);

        telemetry.addData("Beginning", "Translation");
        telemetry.update();

        double distance = (opModeIsActive()) ? detection.ftcPose.range : null;
        while(opModeIsActive() && (distance < targetDistance - allowedError || distance > targetDistance - allowedError))
        {
            if(distance < targetDistance)
            {
                robot.motors(-0.5, 0, 0);
            }
            else
            {
                robot.motors(0.5,0,0);
            }
        }
    }
}