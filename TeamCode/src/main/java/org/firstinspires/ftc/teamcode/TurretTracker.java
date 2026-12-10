package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Fixed chassis camera: target bearing is an absolute turret angle, not a motor error. */
public class TurretTracker {
    private final Actuators actuator;
    private int lockedId = -1;
    private final int minTagId;
    private final int maxTagId;
    private final String alliance;

    public TurretTracker(Actuators actuator) {
        this(actuator, true);
    }

    public TurretTracker(Actuators actuator, boolean redAlliance) {
        this.actuator = actuator;
        minTagId = redAlliance ? 30 : 38;
        maxTagId = redAlliance ? 37 : 45;
        alliance = redAlliance ? "RED" : "BLUE";
    }

    public void init() {
        // Physically center the turret before INIT. Never change motor direction afterward.
        actuator.turret.setPower(0);
        actuator.turret.setDirection(DcMotorSimple.Direction.FORWARD);
        actuator.turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        actuator.turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        actuator.turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        actuator.limelight.pipelineSwitch(TurretConfig.PIPELINE_INDEX);
        actuator.limelight.start();
    }

    public void update(boolean left, boolean right, Telemetry telemetry) {
        update(left, right, true, telemetry);
    }

    public void update(boolean left, boolean right, boolean autoAimRequested, Telemetry telemetry) {
        // The driver toggle never overrides the master configuration disable.
        boolean autoEnabled = autoAimRequested && TurretConfig.AUTO_ENABLED;
        double ticksPerDegree = TurretConfig.MOTOR_TICKS_PER_REV * TurretConfig.GEAR_RATIO / 360.0;
        int sign = TurretConfig.RIGHT_ENCODER_SIGN;
        double min = Math.max(-179, TurretConfig.MIN_ANGLE);
        double max = Math.min(179, TurretConfig.MAX_ANGLE);
        int ticks = actuator.turret.getCurrentPosition();
        double angle = ticks / ticksPerDegree * sign;
        double target = angle;
        double velocity = 0;
        String state = "No target";
        LLResultTypes.FiducialResult selected = null;
        LLResult result = actuator.limelight.getLatestResult();
        if (autoEnabled && result != null && result.isValid()
                && result.getStaleness() <= Math.min(250, TurretConfig.MAX_RESULT_AGE_MS)) {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                int id = tag.getFiducialId();
                if (id < minTagId || id > maxTagId || !Double.isFinite(tag.getTargetXDegrees())) continue;
                // Retain the previous target while visible; otherwise choose nearest center.
                if (id == lockedId) {
                    selected = tag;
                    break;
                }
                if (selected == null || Math.abs(tag.getTargetXDegrees())
                        < Math.abs(selected.getTargetXDegrees())) selected = tag;
            }
        }
        lockedId = selected == null ? -1 : selected.getFiducialId();
        double tx = selected == null ? Double.NaN : selected.getTargetXDegrees();
        boolean validConfig = Double.isFinite(ticksPerDegree) && ticksPerDegree > 0
                && (sign == 1 || sign == -1) && min < 0 && max > 0
                && Double.isFinite(TurretConfig.KP) && TurretConfig.KP >= 0
                && Double.isFinite(TurretConfig.MAX_VELOCITY) && TurretConfig.MAX_VELOCITY > 0
                && Double.isFinite(TurretConfig.MANUAL_VELOCITY)
                && Double.isFinite(TurretConfig.AIM_OFFSET)
                && Double.isFinite(TurretConfig.ANGLE_TOLERANCE) && TurretConfig.ANGLE_TOLERANCE >= 0;
        if (!validConfig) {
            state = "Invalid config";
        } else {
            double limit = Math.min(900, TurretConfig.MAX_VELOCITY);
            if (selected != null) target = tx + TurretConfig.AIM_OFFSET;
            if (left || right) {
                state = "Manual";
                velocity = left == right ? 0 : (right ? 1 : -1)
                        * Math.min(limit, Math.abs(TurretConfig.MANUAL_VELOCITY));
            } else if (!autoEnabled) {
                state = "Auto disabled";
            } else if (selected != null) {
                if (target < min || target > max) {
                    state = "Target outside limits";
                } else {
                    double error = target - angle;
                    state = Math.abs(error) <= TurretConfig.ANGLE_TOLERANCE ? "Aligned" : "Tracking";
                    if (Math.abs(error) > TurretConfig.ANGLE_TOLERANCE)
                        velocity = Range.clip(TurretConfig.KP * error, -limit, limit);
                }
            }
            // Slow near travel boundaries and prohibit outward movement at the limit.
            if (velocity > 0) velocity = Math.min(velocity, Math.max(0, (max-angle)*ticksPerDegree*4));
            if (velocity < 0) velocity = Math.max(velocity, -Math.max(0, (angle-min)*ticksPerDegree*4));
        }
        actuator.turret.setVelocity(validConfig ? velocity * sign : 0);
        telemetry.addData("Alliance", alliance);
        telemetry.addData("Auto Aim Enabled", autoEnabled);
        telemetry.addData("Auto Aim Toggle (BACK)", autoAimRequested ? "ON" : "OFF");
        telemetry.addData("Turret Gear Ratio", TurretConfig.GEAR_RATIO);
        telemetry.addData("Turret Direction Sign", sign);
        telemetry.addData("Limelight Result", result == null ? "NULL" : result.isValid() ? "VALID" : "INVALID");
        telemetry.addData("Limelight Age (ms)", result == null ? -1 : result.getStaleness());
        if (result != null) {
            StringBuilder ids = new StringBuilder();
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                ids.append(tag.getFiducialId()).append(" ");
            }
            telemetry.addData("Visible Tag IDs", ids.toString());
        }
        telemetry.addData("Turret Tag TX", tx);
        telemetry.addData("Turret Motor Command", validConfig ? velocity * sign : 0);
        telemetry.addData("Turret Motor Velocity", actuator.turret.getVelocity());
        telemetry.addData("Turret State", state);
        telemetry.addData("Turret Tag", lockedId);
        telemetry.addData("Turret Encoder", ticks);
        telemetry.addData("Turret Angle", angle);
        telemetry.addData("Turret Target", target);
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Alliance", alliance);
        packet.put("Auto Aim Enabled", autoEnabled);
        packet.put("Turret State", state);
        packet.put("Turret Tag", lockedId);
        packet.put("Turret Encoder", ticks);
        if (Double.isFinite(angle)) packet.put("Turret Angle", angle);
        if (Double.isFinite(target)) packet.put("Turret Target", target);
        if (Double.isFinite(tx)) packet.put("Turret Tag TX", tx);
        packet.put("Turret Command", velocity);
        FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }

    public void stop() {
        actuator.turret.setVelocity(0);
        actuator.limelight.stop();
    }
}
