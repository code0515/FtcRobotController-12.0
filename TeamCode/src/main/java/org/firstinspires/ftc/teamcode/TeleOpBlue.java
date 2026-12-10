package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Alliance-specific tag selection; all driver controls are shared. */
@TeleOp(name = "TeleOp Blue Alliance")
public class TeleOpBlue extends TeleOperated {
    @Override
    protected boolean isRedAlliance() {
        return false;
    }
}
