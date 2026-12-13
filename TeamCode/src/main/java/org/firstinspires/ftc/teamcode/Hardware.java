package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import org.firstinspires.ftc.vision.VisionPortal;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import java.util.ArrayList;
import java.util.List;

public class Hardware
{
    // Declare motors
    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor backRight;

    // Declare ballBlaster
    private DcMotor ballBlaster;
    private DcMotor loader;
    private DcMotor intake;

    private DcMotor whacker;

    private Camera webcam;

    public void init(HardwareMap hardwareMap, boolean useEncoder)
    {
        if(useEncoder)
        {
            initDriveWithEncoder(hardwareMap);
        }else
        {
            initDrive(hardwareMap);
        }

        // Activity motors
        ballBlaster = hardwareMap.get(DcMotor.class, "ballShooter");
        loader = hardwareMap.get(DcMotor.class, "intake1");
        intake = hardwareMap.get(DcMotor.class, "intake2");

        whacker = hardwareMap.get(DcMotor.class, "whacker");
        whacker.setDirection(DcMotorSimple.Direction.FORWARD);
        // 1. Reset the encoder to 0 during initialization (optional, otherwise it holds its last value)
        whacker.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER );

// 2. Set the motor to a running mode (encoders still track position in RUN_WITHOUT_ENCODER)
        whacker.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ballBlaster.setDirection(DcMotor.Direction.FORWARD);
        loader.setDirection(DcMotor.Direction.REVERSE);
        intake.setDirection(DcMotor.Direction.REVERSE);

        webcam = new Camera();
        webcam.init(hardwareMap);
    }

    /*public void initCamera(HardwareMap hardwareMap, AprilTagProcessor aprilTag)
    {
        webcam = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(aprilTag)
                .build();
    }*/

    DcMotor[] initDrive(HardwareMap hardwareMap)
    {
        frontLeft = hardwareMap.get(DcMotor.class, "front_left");
        backLeft = hardwareMap.get(DcMotor.class, "back_left");
        frontRight = hardwareMap.get(DcMotor.class, "front_right");
        backRight = hardwareMap.get(DcMotor.class, "back_right");
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);
        return new DcMotor[] {frontLeft, frontRight, backLeft, backRight};
    }

    DcMotor[] initDriveWithEncoder(HardwareMap hardwareMap)
    {
        DcMotor[] drive = initDrive(hardwareMap);

        for (int i = 0; i < drive.length; i++)
        {
            drive[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            drive[i].setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        return drive;
    }

    DcMotor[] getDrivetrain()
    {
        DcMotor[] ret = {frontLeft, frontRight, backLeft, backRight};
        return ret;
    }

    public DcMotor getWhacker()
    {
        return whacker;
    }

    public void whack(int ticks)
    {
        whacker.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        whacker.setTargetPosition(ticks);
        whacker.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        whacker.setPower(0.25 * ticks/Math.abs(ticks));
    }

    public void motors(double vertical, double horizontal, double rotation)
    {
        double max;

        // Calculate power per wheel based on input
        double leftFrontPower  = vertical + horizontal + rotation;
        double rightFrontPower = vertical - horizontal - rotation;
        double leftBackPower   = vertical - horizontal + rotation;
        double rightBackPower  = vertical + horizontal - rotation;

        // Normalize so maximum power a wheel can have is 1
        max = Math.max(Math.abs(leftFrontPower), Math.abs(rightFrontPower));
        max = Math.max(max, Math.abs(leftBackPower));
        max = Math.max(max, Math.abs(rightBackPower));

        // Apply normalization to wheels if needed
        if (max > 1.0)
        {
            leftFrontPower /= max;
            rightFrontPower /= max;
            leftBackPower /= max;
            rightBackPower /= max;
        }

        // Power wheels
        frontLeft.setPower(leftFrontPower);
        frontRight.setPower(rightFrontPower);
        backLeft.setPower(leftBackPower);
        backRight.setPower(rightBackPower);
    }

    public void setLoader(double power)
    {
        loader.setPower(power);
    }
    public void setIntake(double power)
    {
        intake.setPower(power);
    }

    public void setBlaster(double power)
    {
        ballBlaster.setPower(power);
    }

    public AprilTagSingleDetection getDetection(int id)
    {
        List<AprilTagDetection> list = webcam.getTags();
        for(AprilTagDetection detection : list)
        {
            if(detection instanceof AprilTagSingleDetection &&
                    ((AprilTagSingleDetection) detection).metadata != null &&
                    ((AprilTagSingleDetection)detection).metadata.id == id)
            {
                return ((AprilTagSingleDetection)detection);
            }
        }
        return null;
    }

    public AprilTagClusterDetection getCluster(String name)
    {
        List<AprilTagDetection> list = webcam.getTags();
        for(AprilTagDetection detection : list)
        {
            if(detection instanceof AprilTagClusterDetection &&
                    ((AprilTagClusterDetection)detection).metadata.name.equals(name))
            {
                AprilTagClusterDetection ret = (AprilTagClusterDetection) detection;
                return ret;
            }
        }
        return null;
    }

    public Camera getCamera()
    {
        return webcam;
    }

    int[] getVals()
    {
        int[] ret = {(int)(100*frontLeft.getPower()), (int)(100*frontRight.getPower()),
                (int)(100*backLeft.getPower()), (int)(100*backRight.getPower()),
                (int)(100*loader.getPower()), (int)(100*ballBlaster.getPower())};
        return ret;
    }
    double[] getValsPercise()
    {
        double[] ret = {frontLeft.getPower(), frontRight.getPower(),
                backLeft.getPower(), backRight.getPower(),
                loader.getPower(), ballBlaster.getPower(), whacker.getPower()};
        return ret;
    }

    /*VisionPortal getWebcam()
    {
        return webcam;
    }*/
}
