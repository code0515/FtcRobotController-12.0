package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Actuators;
import org.firstinspires.ftc.teamcode.Sensors;
import org.firstinspires.ftc.teamcode.ShooterPIDFConfig;
import org.firstinspires.ftc.teamcode.TeleOperated;

@Autonomous(name = "Left Launch Park")
public class AutoLeftLaunchPark extends LinearOpMode {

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
                sleep(10000);
                incrementShootFour(2000, 100, 500);
//                rapidFire(2500,2500);
                sleep(2000);



                shooter(false);
                intake(0);

                driveForward(0.3);
                sleep(500);


                strafeRight(0.6);
                sleep(1500);

                stopMoving();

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
            actuator.activeShooter.setVelocity(ShooterPIDFConfig.TARGET_VELOCITY + 100);
        } else if (!active) {
            actuator.activeShooter(0);
        }
    }
    public void rapidFire(int sleepBefore, int sleepDuring) {
        shooter(true);
        sleep(sleepBefore);
        intake(1);

//        intake(0);
//        sleep(50);
//        intake(1);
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
        sleep(1000);
        intake(0);
        shooter(false);
    }
}
