// This template is a starting point on setting up your actuators
// If you are not using anything listed below, comment them out (like this line)
// Deleting them is fine too but commenting is recommended in case they are added later

package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import com.qualcomm.hardware.limelightvision.Limelight3A;

public class Actuators {

    // TODO: If using motors, add/edit them here (up to 8)
    public DcMotor leftFrontDrive;
    public DcMotor rightFrontDrive;
    public DcMotor leftBackDrive;
    public DcMotor rightBackDrive;
    public DcMotor intake;
    public DcMotorEx activeShooter;
    public DcMotorEx secondShooter;
    public DcMotorEx turret;

    // TODO: If using servos or continuous servos, add them here (up to 12)
    public Servo gateServo;
    public CRServo rampServo;
//    public CRServo servoContinuous;
    public Limelight3A limelight;


    public void init(HardwareMap hwMap) {
//        limelight = hwMap.get(Limelight3A.class, "limelight");
//        limelight.setPollRateHz(100); // This sets how often we ask Limelight for data (100 times per second)
//        limelight.start();// This tells Limelight to start looking!

        // TODO: Put motor hardware here, don't forget to rename deviceNames to match yours
        rightBackDrive = hwMap.get(DcMotor.class, "backRight"); // 1 Exp
        leftFrontDrive = hwMap.get(DcMotor.class, "frontLeft"); // 0 Con
        rightFrontDrive = hwMap.get(DcMotor.class, "frontRight"); // 0 Exp
        leftBackDrive = hwMap.get(DcMotor.class, "backLeft"); // 1 Con

        intake = hwMap.get(DcMotor.class, "intake"); // 2 Control

        // Configure the shooter once during initialization.
        activeShooter = hwMap.get(DcMotorEx.class, "activeShooter"); // 3 control
        secondShooter = hwMap.get(DcMotorEx.class, "secondShooter"); // 2 Exp
        turret = hwMap.get(DcMotorEx.class, "turret"); // 3 Exp
        activeShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        secondShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //TODO: Setup motor mode when power is Zero
        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or FLOAT
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or FLOAT
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or FLOAT
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or FLOAT
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or FLOAT
        activeShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); //or FLOAT
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //or BRAKE
        secondShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        //TODO: If need to change motor direction
        leftFrontDrive.setDirection(DcMotorSimple.Direction.REVERSE); //or FORWARD
        leftBackDrive.setDirection(DcMotorSimple.Direction.REVERSE); //or FORWARD
        intake.setDirection(DcMotorSimple.Direction.REVERSE); //or FORWARD
        secondShooter.setDirection(DcMotorSimple.Direction.REVERSE); //activeShooter.getDirection()


        //TODO: Put servo hardware here, don't forget to rename deviceNames to match yours
        gateServo = hwMap.get(Servo.class, "gate"); // 0 Control
        rampServo = hwMap.get(CRServo.class, "matchLoader"); // 1 Control

        //servoContinuous = hwMap.get(CRServo.class, "servoContinuous");
        //TODO: If need to change servo direction
        gateServo.setDirection(Servo.Direction.FORWARD); //or REVERSE
        //servoContinuous.setDirection(CRServo.Direction.FORWARD); //or REVERSE
        //TODO: If need to set the logical min and max of a servo.
        //gateServo.scaleRange(0.4, 0.6);  //Change the 0 and 1 if needed

    }

    //TODO: Sample classes for turning on motors using power only (Useful for TeleOp)
    public void leftFront(double power) {
        leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        leftFrontDrive.setPower(power);
    }
    public void rightFront(double power) {
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightFrontDrive.setPower(power);
    }
    public void leftBack(double power) {
        leftBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        leftBackDrive.setPower(power);
    }
    public void rightBack(double power) {
        rightBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightBackDrive.setPower(power);
    }
    public void rampServo(double power) {
        rampServo.setDirection(CRServo.Direction.REVERSE);
        rampServo.setPower(power);


        
    }
    public void intake(double power) {
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setPower(power);
    }
//    public void limelightActivation() {
//        limelight.setPollRateHz(100); // This sets how often we ask Limelight for data (100 times per second)
//        limelight.start();
//    }
    /**
     * Update the shooter's built-in velocity PIDF coefficients.
     *
     * FTC Dashboard changes these static values while the
     * robot runs, so we apply them during each update.
     */
    public void updateShooterPIDF() {
        activeShooter.setVelocityPIDFCoefficients(
                ShooterPIDFConfig.P,
                ShooterPIDFConfig.I,
                ShooterPIDFConfig.D,
                ShooterPIDFConfig.F
        );
        secondShooter.setVelocityPIDFCoefficients(
                ShooterPIDFConfig.P,
                ShooterPIDFConfig.I,
                ShooterPIDFConfig.D,
                ShooterPIDFConfig.F
        );
    }

    /**
     * Set the shooter's target velocity in ticks/second.
     *
     * Existing TeleOp and Auto calls still work.
     */
    public void activeShooter(double velocity) {
        activeShooter.setVelocity(velocity);
        secondShooter.setVelocity(velocity);
    }


    //TODO: Sample classes for powering a servo
    public void gateServo(double position) {
        gateServo.setDirection(Servo.Direction.REVERSE);
        gateServo.setPosition(position);
    }

    public void turret(double velocity, boolean direction) {
        if (direction) {
            turret.setDirection(DcMotorSimple.Direction.REVERSE);
            turret.setVelocity(velocity);
        }
        if (!direction) {
            turret.setDirection(DcMotorSimple.Direction.FORWARD);
            turret.setVelocity(velocity);
        }
    }
    public void turretVelo(double velocity) {
        turret.setVelocity(velocity);
    }


}
