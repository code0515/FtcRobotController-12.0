package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

@Config
public class TurretConfig {
    // Always track valid tags after START. Center turret before INIT.
    public static volatile boolean AUTO_ENABLED = true;
    public static volatile double MOTOR_TICKS_PER_REV = 383.6;
    public static volatile double GEAR_RATIO = 3.0;
    // Positive camera tx means right. Change to -1 if positive encoder is left.
    public static volatile int RIGHT_ENCODER_SIGN = -1;
    public static volatile double MIN_ANGLE = -50;
    public static volatile double MAX_ANGLE = 50;
    public static volatile double AIM_OFFSET = 5.0; //adjust this as needed
    public static volatile double ANGLE_TOLERANCE = 1.5;
    // Velocity command in ticks/sec per degree of position error.
    public static volatile double KP = 60;
    public static volatile double MAX_VELOCITY = 900;
    public static volatile double MANUAL_VELOCITY = 600;
    public static volatile double MAX_RESULT_AGE_MS = 250;
    // Pipeline is selected during INIT.
    public static volatile int PIPELINE_INDEX = 0;
}
