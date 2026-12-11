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
public class AutoBestRight extends LinearOpMode {

    //Include all of your actuators
    Actuators actuator = new Actuators();

    @Override
    public void runOpMode() throws InterruptedException {
        //Include all of your motors hardware
        actuator.init(hardwareMap);

        //TODO: Set up Robot starting position here!!!
        MecanumDrive drive = new MecanumDrive(hardwareMap,
                new Pose2d(60, -11.5, Math.toRadians(180) ) );

        //TODO: Put your Odometry trajectory paths here!!!
        //Separate your paths by action (linearSlide movements, intake movements, servo movements, etc.)
        Action goPark = drive.actionBuilder(new Pose2d(60, -11.5, Math.toRadians(180) ))
                .strafeToLinearHeading(new Vector2d(50, -20), Math.toRadians(180))
                .strafeToLinearHeading(new Vector2d(45, 28), Math.toRadians(90))
                //split to new action
                .strafeToLinearHeading(new Vector2d(45, 52), Math.toRadians(90))
                .strafeToLinearHeading(new Vector2d(50, -20), Math.toRadians(180))
                .strafeToLinearHeading(new Vector2d(60, -11.5), Math.toRadians(180))
                //split
                .build();

	    //TODO: Your trajectory 2 starting pose must match where the end of your trajectory 1 should be
        Action trajectory2 = drive.actionBuilder(new Pose2d(0, 0, Math.toRadians(90) ))
                //...
                .build();

	    //TODO: Your trajectory 3 starting pose must match where the end of your trajectory 2 should be
        Action trajectory3 = drive.actionBuilder(new Pose2d(0, 0, Math.toRadians(90) ))
                //...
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
                sleep(2000);

                // Feed the four preloaded balls individually.
                for (int ball = 0; ball < 4 && opModeIsActive(); ball++) {
                    actuator.intake(1);
                    sleep(125);
                    actuator.intake(0);

                    // Allow the flywheels to recover before the next ball.
                    sleep(600);
                }
            } finally {
                // Stop both shooter motors and the intake, even if Auto is stopped.
                actuator.intake(0);
                actuator.activeShooter(0);
            }

            // Follow the original parking trajectory only if Auto is still active.
            if (opModeIsActive() && !isStopRequested()) {
                Actions.runBlocking(new SequentialAction(goPark));
            }
            //...
            //...

            //stop the code
        }
    }

}