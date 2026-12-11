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
    private boolean initFailed;
    private boolean fallback;
    private long lastPollNs = Long.MIN_VALUE;
    private long lastGoodNs = Long.MIN_VALUE;
    private int badReads;
    private int consecutiveGood;
    private static final long POLL_NS = 20_000_000L;
    private static final long TIMEOUT_NS = 250_000_000L;
    private static final int RECOVERY_READS = 5;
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
            initFailed = true;
            fallback = true;
            status = "INIT failed: " + e.getClass().getSimpleName();
        }
    }

    void update() {
        if (initFailed) return;
        long now = System.nanoTime();
        // Check expiry even if a poll is not due. Never silently restore field mode.
        if (lastGoodNs != Long.MIN_VALUE && now - lastGoodNs >= TIMEOUT_NS) {
            fallback = true;
            consecutiveGood = 0;
        }
        if (usePinpoint && lastPollNs != Long.MIN_VALUE && now - lastPollNs < POLL_NS) return;
        lastPollNs = now;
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
            long received = System.nanoTime();
            if (lastGoodNs != Long.MIN_VALUE && received - lastGoodNs >= TIMEOUT_NS) {
                fallback = true;
                consecutiveGood = 0;
            }
            degrees = AngleUnit.DEGREES.normalize(raw);
            lastGoodNs = received;
            consecutiveGood = Math.min(RECOVERY_READS, consecutiveGood + 1);
            valid = true;
        } catch (RuntimeException e) {
            fail("Read failed: " + e.getClass().getSimpleName());
        }
    }

    private void fail(String reason) {
        badReads++;
        consecutiveGood = 0;
        status = reason;
        // A brief error uses the last good heading, not a new coordinate frame.
        if (!valid || ageMs() >= 250.0) fallback = true;
    }

    boolean isValid() { return valid && !fallback && ageMs() < 250.0; }
    boolean canRecover() {
        return fallback && !initFailed && consecutiveGood >= RECOVERY_READS && ageMs() < 250.0;
    }
    boolean recover() {
        if (!canRecover()) return false;
        fallback = false;
        return true;
    }
    int badReads() { return badReads; }
    int consecutiveGood() { return consecutiveGood; }
    double ageMs() {
        return lastGoodNs == Long.MIN_VALUE ? Double.POSITIVE_INFINITY
                : (System.nanoTime() - lastGoodNs) / 1_000_000.0;
    }
    double degrees() { return degrees; }
    String source() { return usePinpoint ? "PINPOINT" : "CONTROL HUB"; }
    String status() { return status; }
}
