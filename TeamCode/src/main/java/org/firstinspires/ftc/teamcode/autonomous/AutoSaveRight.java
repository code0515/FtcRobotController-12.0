//Auto Template that you can use to program your auto
// NOTE: THIS CODE RUNS ON ODOMETRY, you must have your odometry tuned

package org.firstinspires.ftc.teamcode.autonomous;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Actuators;
import org.firstinspires.ftc.teamcode.ShooterPIDFConfig;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

@Autonomous
public class AutoSaveRight extends LinearOpMode {

    //Include all of your actuators
    Actuators actuator = new Actuators();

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

        //TODO: Your trajectory 2 starting pose must match where the end of your trajectory 1 should be
        Action goToShoot = drive.actionBuilder(new Pose2d(60, -87, Math.toRadians(0)))

                .strafeToLinearHeading(new Vector2d(60, -30), Math.toRadians(0))
                .strafeToLinearHeading(new Vector2d(-60, -30), Math.toRadians(0))//shooting position
                .build();

        //TODO: Your trajectory 3 starting pose must match where the end of your trajectory 2 should be
        Action goToPark = drive.actionBuilder(new Pose2d(-60, -87, Math.toRadians(0)))
//                .strafeToLinearHeading(new Vector2d(-47, -54), Math.toRadians(0))
                .strafeToLinearHeading(new Vector2d(-30, -80), Math.toRadians(0))
                .build();

        //Create more trajectories as needed

        while (!isStarted() && !isStopRequested()) {
            //include all of your hardware configurations
            actuator.init(hardwareMap);
        }

        waitForStart();

        if (opModeIsActive() && !isStopRequested()) {
            //Run your trajectory here when the code starts

            // Apply the tuned PIDF coefficients and spin up both shooter motors.
            actuator.updateShooterPIDF();
            actuator.intake(0);
            actuator.activeShooter(ShooterPIDFConfig.TARGET_VELOCITY);

            try {
                // Give the flywheels time to reach their target velocity.
                sleep(1500);

                // Feed the four preloaded balls individually.
                for (int ball = 0; ball < 4 && opModeIsActive(); ball++) {
                    actuator.rampServo(1);
                    actuator.intake(1);
                    sleep(200);
                    actuator.intake(0);

                    // Allow the flywheels to recover before the next ball.
                    sleep(600);

                }
                actuator.rampServo(0);
                actuator.intake(0);
                actuator.activeShooter(0);


                Actions.runBlocking(new SequentialAction(goToBalls));
                actuator.intake(1);

                Actions.runBlocking(new SequentialAction(intakeBalls));
                actuator.rampServo(-1);
                sleep(2000);
                actuator.intake(0);
                actuator.rampServo(0);

//                Actions.runBlocking(new SequentialAction(goToShoot));


//                actuator.intake();
//                actuator.rampServo(-1);
//                sleep(1500);

//
//                // Feed the four preloaded balls individually.
//                for (int ball = 0; ball < 4 && opModeIsActive(); ball++) {
//
//                    actuator.rampServo(-1);
//                    actuator.intake(1);
//                    sleep(200);
//                    actuator.intake(0);
//
//                    // Allow the flywheels to recover before the next ball.
//                    sleep(600);
//                }
//                actuator.rampServo(0);
//                actuator.intake(0);
//                actuator.activeShooter(0);
                Actions.runBlocking(new SequentialAction(goToPark));

            } finally {
                // Stop both shooter motors and the intake, even if Auto is stopped.
                actuator.rampServo(0);
                actuator.intake(0);
                actuator.activeShooter(0);
            }

        }
    }
}