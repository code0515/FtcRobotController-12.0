//Auto Template that you can use to program your auto
// NOTE: THIS CODE RUNS ON ODOMETRY, you must have your odometry tuned

package org.firstinspires.ftc.teamcode.autonomous;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Actuators;
import org.firstinspires.ftc.teamcode.ShooterPIDFConfig;
import org.firstinspires.ftc.teamcode.TurretConfig;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

@Autonomous


public class AutoBestRight extends LinearOpMode {

//    private  int minTagId;
//    private int maxTagId;
//
//    public AutoBestRight(Actuators actuator) {
//        this(actuator, true);
//    }
//    public AutoBestRight(Actuators actuator, boolean redAlliance) {
//        this.actuator = actuator;
//        minTagId = redAlliance ? 30 : 38;
//        maxTagId = redAlliance ? 37 : 45;
//        String alliance = redAlliance ? "RED" : "BLUE";
//    }
    //Include all of your actuators
    Actuators actuator = new Actuators();
    int times = 0;
    // Set false for blue alliance; right-side start does not determine alliance.
    private static final boolean RED_ALLIANCE = true;
    private static final double HIVE_CHECK_MS = 500;

//    public AutoBestRight() {
//    }

    //    private final String alliance;
//    private final int minTagId;
//    private final int maxTagId;
//    minTagId = redAlliance ? 30 : 38;
//    maxTagId = redAlliance ? 37 : 45;
//    alliance = redAlliance ? "RED" : "BLUE";
    @Override
    public void runOpMode() throws InterruptedException {
        //Include all of your motors hardware
        actuator.init(hardwareMap);

        //TODO: Set up Robot starting position here!!!
        MecanumDrive drive = new MecanumDrive(hardwareMap,
                new Pose2d(60, -11.5, Math.toRadians(180)));

        //TODO: Put your Odometry trajectory paths here!!!
        //Separate your paths by action (linearSlide movements, intake movements, servo movements, etc.)
        Action goToBalls = drive.actionBuilder(new Pose2d(60, -11.5, Math.toRadians(180)))
                .strafeToLinearHeading(new Vector2d(50, -11.5), Math.toRadians(180))//pos slightly off wall
                .strafeToLinearHeading(new Vector2d(50, -87), Math.toRadians(0))//pos at wall, slightly off angle to push balls into intake

                .build();

        Action intakeBalls = drive.actionBuilder(new Pose2d(50, -87, Math.toRadians(0)))
                .strafeToLinearHeading(new Vector2d(60, -87), Math.toRadians(0))

                .build();
        Action cameraCheck = drive.actionBuilder(new Pose2d(50, -87, Math.toRadians(0)))
                .strafeToLinearHeading(new Vector2d(50, -15), Math.toRadians(180))

                .build();

        Action goToShootNoTip = drive.actionBuilder(new Pose2d(50, -15, Math.toRadians(180)))

                .strafeToLinearHeading(new Vector2d(60, -30), Math.toRadians(0))
                .strafeToLinearHeading(new Vector2d(-60, -30), Math.toRadians(0))//shooting position
                .build();

        Action goToShootTip = drive.actionBuilder(new Pose2d(50, -15, Math.toRadians(180)))

                .strafeToLinearHeading(new Vector2d(60, -30), Math.toRadians(0))
                .strafeToLinearHeading(new Vector2d(-60, -30), Math.toRadians(0))//shooting position
                .build();

        //TODO: Your trajectory 3 starting pose must match where the end of your trajectory 2 should be
        Action goToPark = drive.actionBuilder(new Pose2d(-60, -30, Math.toRadians(0)))
                .strafeToLinearHeading(new Vector2d(-47, -54), Math.toRadians(0))
                .strafeToLinearHeading(new Vector2d(-25, -80), Math.toRadians(0))
                .build();

        //Create more trajectories as needed

        // Initialize once; repeated actuator.init() would reconfigure the camera.
        actuator.limelight.pipelineSwitch(TurretConfig.PIPELINE_INDEX);
        actuator.limelight.start();
        telemetry.addData("Hive detection alliance", RED_ALLIANCE ? "RED" : "BLUE");
        telemetry.update();

        try {
        waitForStart();

        if (opModeIsActive() && !isStopRequested()) {
            //Run your trajectory here when the code starts

            // Apply the tuned PIDF coefficients and spin up both shooter motors.
            actuator.updateShooterPIDF();
            actuator.intake(0);
            actuator.activeShooter(ShooterPIDFConfig.TARGET_VELOCITY);

            try {
                // Give the flywheels time to reach their target velocity.


                // Feed the four preloaded balls individually.
                while (times < 8 && opModeIsActive()) {
                    if (actuator.activeShooter.getVelocity() >= ShooterPIDFConfig.TARGET_VELOCITY) {
                        times++;
                        actuator.rampServo(1);
                        actuator.intake(1);
                        sleep(200);
                        actuator.intake(0);

                    }
                }
                times = 0;

                sleep(300);
                actuator.rampServo(0);
                actuator.intake(0);
                actuator.activeShooter(0);


                Actions.runBlocking(new SequentialAction(goToBalls));
                actuator.intake(1);

                Actions.runBlocking(new SequentialAction(intakeBalls));
                sleep(500);
                actuator.intake(0);
                Actions.runBlocking(new SequentialAction(cameraCheck));
                // Check the hive after ground pickup, before choosing the shooting path.
                boolean tipped = isHiveTipped();
                if (!opModeIsActive()) return;
                Actions.runBlocking(tipped ? goToShootTip : goToShootNoTip);


                actuator.intake(0);
                actuator.activeShooter(ShooterPIDFConfig.TARGET_VELOCITY);


                // Feed the four preloaded balls individually.

                while (times < 8 && opModeIsActive()) {
                    if (actuator.activeShooter.getVelocity() >= ShooterPIDFConfig.TARGET_VELOCITY) {
                        times++;
                        actuator.rampServo(-1);
                        actuator.intake(1);
                        sleep(200);
                        actuator.intake(0);

                    }
                }
                sleep(300);
                actuator.rampServo(0);
                actuator.intake(0);
                actuator.activeShooter(0);


            } finally {
                // Stop both shooter motors and the intake, even if Auto is stopped.
                actuator.rampServo(0);
                actuator.intake(0);
                actuator.activeShooter(0);
                if (opModeIsActive()) Actions.runBlocking(new SequentialAction(goToPark));
            }

        }
        } finally {
            actuator.limelight.stop();
        }
    }

    /** A fresh matching tag indicates a tipped hive; no detection defaults to no-tip. */
    private boolean isHiveTipped() {
        int minId = RED_ALLIANCE ? 34 : 42;
        int maxId = RED_ALLIANCE ? 37 : 45;
        ElapsedTime timer = new ElapsedTime();
        boolean sawValidFrame = false;
        while (opModeIsActive() && timer.milliseconds() < HIVE_CHECK_MS) {
            LLResult result = actuator.limelight.getLatestResult();
            if (result != null && result.isValid() && result.getStaleness() <= 150) {
                sawValidFrame = true;
                for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                    int id = tag.getFiducialId();
                    if (id >= minId && id <= maxId) {
                        telemetry.addData("Hive", "TIPPED");
                        telemetry.addData("Hive Tag", id);
                        telemetry.addData("Selected path", "goToShootTip");
                        telemetry.update();
                        return true;
                    }
                }
            }
            sleep(20);
        }
        telemetry.addData("Hive", sawValidFrame ? "NO TIP TAG DETECTED" : "NO VALID CAMERA RESULT");
        telemetry.addData("Selected path", "goToShootNoTip");
        telemetry.update();
        return false;
    }
}
