package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

public abstract class TeleOperated extends LinearOpMode {

    protected abstract boolean isRedAlliance();
    private boolean autoAimRequested = true;
    private boolean previousBack = false;

    // Set false in Android Studio to restore the original Control Hub IMU.
    private static final boolean USE_PINPOINT_IMU = true;
    private TeleOpHeading headingSource;
    private boolean previousHeadingStart;
    double reset_angle = 0;
    Actuators actuator = new Actuators();
    Sensors sensor = new Sensors();
    boolean cd = true;
    private TurretTracker turretTracker;
    double rampPower = 0;

    @Override
    public void runOpMode() {

        actuator.init(hardwareMap);
        headingSource = new TeleOpHeading(hardwareMap, sensor, USE_PINPOINT_IMU);

        turretTracker = new TurretTracker(actuator, isRedAlliance());
        turretTracker.init();
        telemetry.addData("Alliance", isRedAlliance() ? "RED" : "BLUE");
        telemetry.addLine("Center turret before INIT. Gamepad 2 BACK toggles auto aim.");
        telemetry.update();

        try {
            waitForStart();
            previousBack = gamepad2.back;
            previousHeadingStart = gamepad1.start;
            while (opModeIsActive()) {
                //do things here
//                actuator.limelightActivation();
                headingSource.update();
                resetAngle();
                telemetry.addData("Heading Source", headingSource.source());
                telemetry.addData("Heading Bad Reads", headingSource.badReads());
                telemetry.addData("Heading Consecutive Good", headingSource.consecutiveGood());
                telemetry.addData("Heading Age (ms)", headingSource.ageMs());
                if (headingSource.canRecover()) telemetry.addLine("Pinpoint recovered: press START to re-zero field heading");
                telemetry.addData("Heading Status", headingSource.status());
                telemetry.addData("Drive Mode", headingSource.isValid() ? "FIELD CENTRIC" : "ROBOT CENTRIC (fallback)");
                drive();
                intake();
                activeShooter();
//                limelight();
                gateServo();
                turret();
                ramp();
                telemetry.update();
            }
        } finally {
            turretTracker.stop();
        }
    }

    private void gateServo() {
        //reversed at 0.22 is good for blocking the exit
            if (gamepad2.left_bumper) {
                actuator.gateServo(0.19);
            } else {
                actuator.gateServo(0);
            }
    }
    private void ramp() {
        telemetry.addData("RampPosition: ", rampPower);

        if (gamepad2.dpad_down) {
            rampPower = 1;
            actuator.rampServo(rampPower);
        } else if (gamepad2.dpad_up) {

            rampPower = -1;
            actuator.rampServo(rampPower);

        } else {
            rampPower = 0;
            actuator.rampServo(rampPower);

        }
    }
    public void drive() {
        // Keep translation independent of rotation until wheel normalization.
        double Protate = -gamepad1.right_stick_x;
        double stick_x = -gamepad1.left_stick_x;
        double stick_y = -gamepad1.left_stick_y;

        // Match 14825: full turning authority at rest, 80% at full translation.
        double translationMagnitude = Math.min(1.0, Math.hypot(stick_x, stick_y));
        double rotationScale = 1.0 - 0.20 * translationMagnitude;
        Protate *= rotationScale;
        double theta = 0;
        double Px = 0;
        double Py = 0;

        double gyroAngle = getHeading() * Math.PI / 180; //Converts gyroAxngle into radians
        if (gyroAngle <= 0) {
            gyroAngle = gyroAngle + (Math.PI / 2);
        } else if (0 < gyroAngle && gyroAngle < Math.PI / 2) {
            gyroAngle = gyroAngle + (Math.PI / 2);
        } else if (Math.PI / 2 <= gyroAngle) {
            gyroAngle = gyroAngle - (3 * Math.PI / 2);
        }
        gyroAngle = -1 * gyroAngle;

        //Linear directions in case you want to do straight lines.
//        if(gamepad1.dpad_right){
//            stick_x = 0.5;
//        }
//        else if(gamepad1.dpad_left){
//            stick_x = -0.5;
//        }
//        if(gamepad1.dpad_up){
//            stick_y = -0.5;
//        }
//        else if(gamepad1.dpad_down){
//            stick_y = 0.5;
//        }

        //MOVEMENT
        theta = Math.atan2(stick_y, stick_x) - gyroAngle - (Math.PI / 2);
        Px = Math.sqrt(Math.pow(stick_x, 2) + Math.pow(stick_y, 2)) * (Math.sin(theta + Math.PI / 4));
        Py = Math.sqrt(Math.pow(stick_x, 2) + Math.pow(stick_y, 2)) * (Math.sin(theta - Math.PI / 4));

        telemetry.addData("Stick_X", stick_x);
        telemetry.addData("Stick_Y", stick_y);
        telemetry.addData("Magnitude",  Math.sqrt(Math.pow(stick_x, 2) + Math.pow(stick_y, 2)));
        // Combine translation and rotation, then normalize all wheels together.
        double lf = Py - Protate;
        double lb = Px - Protate;
        double rb = Py + Protate;
        double rf = Px + Protate;
        double max = Math.max(1.0, Math.max(Math.abs(lf),
                Math.max(Math.abs(lb), Math.max(Math.abs(rb), Math.abs(rf)))));

        telemetry.addData("Motor Front Left", lf / max);
        telemetry.addData("Motor Front Right", rf / max);
        telemetry.addData("Motor Back Left", lb / max);
        telemetry.addData("Motor Back Right", rb / max);

        actuator.leftFront(lf / max);
        actuator.leftBack(lb / max);
        actuator.rightBack(rb / max);
        actuator.rightFront(rf / max);
    }

    public void resetAngle(){
        // A new START press restores recovered field mode and re-zeros heading.
        boolean pressed = gamepad1.start;
        if (pressed && !previousHeadingStart) {
            if (headingSource.isValid() || headingSource.recover()) {
                reset_angle = headingSource.degrees();
            }
        }
        previousHeadingStart = pressed;
    }

    public double getHeading(){

        double heading;
        //Get heading from the IMU or the navX
        if (!headingSource.isValid()) return 0.0; // Robot-centric fallback ignores field offset.
        heading = headingSource.degrees();

        if(heading < -180) {
            heading = heading + 360;
        }

        else if(heading > 180) {
            heading = heading - 360;
        }

        heading = heading - reset_angle;
        telemetry.addData("Heading (Degrees)", heading);
        telemetry.addData("Heading (Radians)", heading * 3.1415926535 / 90);
        return heading;
    }

    public void intake() {
        if (gamepad2.a) {
            actuator.intake(1);
        }
        else if (gamepad2.b) {
            actuator.intake(-0.5);
        }
        else {
            actuator.intake(0);
        }
    }


    public void activeShooter() {
        // Both motors drive the same flywheel system. Use shared gains and target.
        actuator.updateShooterPIDF();
        double targetVelocity = (gamepad2.y) ? ShooterPIDFConfig.TARGET_VELOCITY : 0;
        actuator.activeShooter(targetVelocity);

        // Read each encoder and motor current separately. Similar speeds alone
        // do not prove that the mechanically coupled motors share the load.
        double actualVelocity = actuator.activeShooter.getVelocity();
        double secondVelocity = actuator.secondShooter.getVelocity();
        double velocityError = targetVelocity - actualVelocity;
        double secondError = targetVelocity - secondVelocity;
        double current1 = actuator.activeShooter.getCurrent(CurrentUnit.AMPS);
        double current2 = actuator.secondShooter.getCurrent(CurrentUnit.AMPS);
        boolean shooterReady = targetVelocity > 0
                && Math.abs(velocityError) <= ShooterPIDFConfig.VELOCITY_TOLERANCE
                && Math.abs(secondError) <= ShooterPIDFConfig.VELOCITY_TOLERANCE;

        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Target Velocity", targetVelocity);
        packet.put("Actual Velocity", actualVelocity);
        packet.put("Velocity Error", velocityError);
        packet.put("Motor 2 Velocity", secondVelocity);
        packet.put("Motor 2 Error", secondError);
        packet.put("Motor 1 Current (A)", current1);
        packet.put("Motor 2 Current (A)", current2);
        packet.put("Velocity Difference", actualVelocity - secondVelocity);
        packet.put("LIVE DASHBOARD TARGET", ShooterPIDFConfig.TARGET_VELOCITY);
        packet.put("Applied P", ShooterPIDFConfig.P);
        packet.put("Applied I", ShooterPIDFConfig.I);
        packet.put("Applied D", ShooterPIDFConfig.D);
        packet.put("Applied F", ShooterPIDFConfig.F);
        packet.put("Shooter Ready", shooterReady);
        FtcDashboard.getInstance().sendTelemetryPacket(packet);

        telemetry.addData("Shooter Target", targetVelocity);
        telemetry.addData("Shooter Actual", actualVelocity);
        telemetry.addData("Shooter Error", velocityError);
        telemetry.addData("Motor 2 Velocity", secondVelocity);
        telemetry.addData("Motor 2 Error", secondError);
        telemetry.addData("Motor 1 Current (A)", current1);
        telemetry.addData("Motor 2 Current (A)", current2);
        telemetry.addData("LIVE DASHBOARD TARGET", ShooterPIDFConfig.TARGET_VELOCITY);
        telemetry.addData("Shooter Ready", shooterReady);


    }


//    public void limelight() {
//        actuator.limelightActivation();
//        LLResult result = actuator.limelight.getLatestResult();
//        if (result != null && result.isValid()) {
//            double tx = result.getTx(); // How far left or right the target is (degrees)
//            double ty = result.getTy(); // How far up or down the target is (degrees)
//            double ta = result.getTa(); // How big the target looks (0%-100% of the image)
//
//            telemetry.addData("Target X", tx);
//            telemetry.addData("Target Y", ty);
//            telemetry.addData("Target Area", ta);
//
//        } else {
//            telemetry.addData("Limelight", "No Targets");
//        }
//// need to decide which method of getting offset gives better/more accurate data to correct the turret
//        List<LLResultTypes.DetectorResult> detections = result.getDetectorResults();
//        for (LLResultTypes.DetectorResult detection : detections) {
//            String className = detection.getClassName(); // What was detected
//            double x = detection.getTargetXDegrees(); // Where it is (left-right)
//            double y = detection.getTargetYDegrees(); // Where it is (up-down)
//            telemetry.addData(className, "at (" + x + ", " + y + ") degrees");
//
//        }
//    }
    public void turret() {
        // Toggle only on a new press, not every loop while BACK is held.
        boolean back = gamepad2.back;
        if (back && !previousBack) autoAimRequested = !autoAimRequested;
        previousBack = back;
        turretTracker.update(gamepad2.dpad_left, gamepad2.dpad_right, autoAimRequested, telemetry);
    }
}
