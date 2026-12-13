package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.Actuators;

@Autonomous
public class AutoBlueRight extends AutoBestRight{


    protected boolean isRedAlliance() {
        return false;
    }
}
