package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

/** TeleOp-only heading source. Does not reset or configure autonomous odometry. */
final class TeleOpHeading {
    private final Sensors sensor;
    private final boolean usePinpoint;
    private GoBildaPinpointDriver pinpoint;
    private boolean valid;
    private boolean faultLatched;
    private double degrees;
    private String status = "Waiting for heading";

    TeleOpHeading(HardwareMap hardwareMap, Sensors sensor, boolean usePinpoint) {
        this.sensor = sensor;
        this.usePinpoint = usePinpoint;
        try {
            if (usePinpoint) {
                // Pinpoint calibrates at power-on; preserve its existing pose and calibration.
                pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
            } else {
                sensor.init(hardwareMap);
            }
        } catch (RuntimeException e) {
            faultLatched = true;
            status = "INIT failed: " + e.getClass().getSimpleName();
        }
    }

    void update() {
        // Do not switch coordinate frames unexpectedly after a detected fault.
        // Restart TeleOp to retry the selected sensor.
        if (faultLatched) return;
        try {
            double raw;
            if (usePinpoint) {
                pinpoint.update();
                GoBildaPinpointDriver.DeviceStatus deviceStatus = pinpoint.getDeviceStatus();
                status = String.valueOf(deviceStatus);
                if (deviceStatus != GoBildaPinpointDriver.DeviceStatus.READY) {
                    fail(status);
                    return;
                }
                raw = pinpoint.getHeading(UnnormalizedAngleUnit.DEGREES);
            } else {
                raw = sensor.getHeading(AngleUnit.DEGREES);
                status = "OK";
            }
            if (!Double.isFinite(raw)) {
                fail("Non-finite heading");
                return;
            }
            // Normalize continuous Pinpoint yaw to the existing TeleOp convention.
            degrees = AngleUnit.DEGREES.normalize(raw);
            valid = true;
        } catch (RuntimeException e) {
            fail("Read failed: " + e.getClass().getSimpleName());
        }
    }

    private void fail(String reason) {
        valid = false;
        faultLatched = true;
        status = reason + " (restart TeleOp to retry)";
    }

    boolean isValid() { return valid; }
    double degrees() { return degrees; }
    String source() { return usePinpoint ? "PINPOINT" : "CONTROL HUB"; }
    String status() { return status; }
}
