package org.firstinspires.ftc.teamcode.autonomous;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Actuators;
import org.firstinspires.ftc.teamcode.Sensors;
import org.firstinspires.ftc.teamcode.ShooterPIDFConfig;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

@Autonomous(name = "Right Red")
public class AutoRightRed extends LinearOpMode {

    Actuators actuator = new Actuators();
    Sensors sensor = new Sensors();

    //double turretPosition;

    @Override
    public void runOpMode() {
        actuator.init(hardwareMap);
        sensor.init(hardwareMap);

        //actuator.turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //actuator.turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        waitForStart();

        if (opModeIsActive()) {
            while (opModeIsActive()) {
                //do things here
//starting pos: x = 60, y =-36, heading = 180
// second pos: x = 34.5, y = -63, heading = 180
                //final pos: x = -34, y = -81, heading = 180
                Pose2d startingPose = new Pose2d(
                        60, -36, Math.toRadians(180)
                );
                MecanumDrive drive = new MecanumDrive(hardwareMap, startingPose);
                Action launchPositionRight = drive.actionBuilder(
                                new Pose2d(60, 11.5, Math.toRadians(180)))
                        .strafeToLinearHeading(
                                new Vector2d(47, 11.5), Math.toRadians(180))
                        .strafeToLinearHeading(
                                new Vector2d(46, 32), Math.toRadians(200))
                        .build();



                break; //stop the code
            }
        }
    }

    public void driveForward(double speed) {
        actuator.leftFront(speed);
        actuator.rightFront(speed);
        actuator.leftBack(speed);
        actuator.rightBack(speed);
    }
    public void turnleft(double speed) {
        actuator.leftFront(-speed);
        actuator.rightFront(speed);
        actuator.leftBack(-speed);
        actuator.rightBack(speed);
    }
    public void driveBackward(double speed) {
        actuator.leftFront(-speed);
        actuator.rightFront(-speed);
        actuator.leftBack(-speed);
        actuator.rightBack(-speed);
    }

    public void turnLeft(double speed) {
        actuator.leftFront(-speed);
        actuator.rightFront(speed);
        actuator.leftBack(-speed);
        actuator.rightBack(speed);
    }

    public void strafeRight(double speed) {
        actuator.leftFront(speed);
        actuator.rightFront(-speed);
        actuator.leftBack(-speed);
        actuator.rightBack(speed);
    }

    public void strafeLeft(double speed) {
        actuator.leftFront(-speed);
        actuator.rightFront(speed);
        actuator.leftBack(speed);
        actuator.rightBack(-speed);
    }

    public void turnRight(double speed) {
        actuator.leftFront(speed);
        actuator.rightFront(-speed);
        actuator.leftBack(speed);
        actuator.rightBack(-speed);
    }

    public void stopMoving() {
        actuator.leftFront(0);
        actuator.rightFront(0);
        actuator.leftBack(0);
        actuator.rightBack(0);
    }

    public void intake(double speed) {
            actuator.intake(speed);
    }
    public void shooter(boolean active) {
        // Read the PIDF settings from FTC Dashboard.
        actuator.updateShooterPIDF();
        if (active) {
            actuator.activeShooter.setVelocity(ShooterPIDFConfig.TARGET_VELOCITY + 50);
        } else if (!active) {
            actuator.activeShooter(0);
        }
    }
    public void rapidFire(int sleepBefore, int sleepDuring) {
        shooter(true);
        sleep(sleepBefore);
        intake(1);

        intake(0);
        sleep(50);
        intake(1);
        sleep(sleepDuring);
        intake(0);
        shooter(false);
    }
    public void incrementShootFour(int sleepBefore, int sleepDuring, int sleepAfter) {
        shooter(true);
        sleep(sleepBefore);
        intake(1);
        sleep(sleepDuring);
        intake(0);
        sleep(sleepAfter);

        intake(1);
        sleep(sleepDuring);
        intake(0);
        sleep(sleepAfter);

        intake(1);
        sleep(sleepDuring);
        intake(0);
        sleep(sleepAfter);

        intake(1);
        sleep(sleepDuring);
        sleep(sleepAfter);
        intake(0);
        shooter(false);

    }
}
