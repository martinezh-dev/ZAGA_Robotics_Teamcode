package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Drive-Only Auto Left-POF", group = "Linear OpMode")
public class DriveOnlyAutoLeft_POF extends DriveOnlyAutoRight_POF
{
    @Override
    protected int strafeDirection()
    {
        return -1;
    }
} // -POF
