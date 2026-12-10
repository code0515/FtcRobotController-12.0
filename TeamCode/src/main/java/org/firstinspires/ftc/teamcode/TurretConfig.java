package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

@Config
public class TurretConfig {
    // Enable only after centering before INIT and checking direction and gearing.
    public static volatile boolean AUTO_ENABLED = false;
    public static volatile double MOTOR_TICKS_PER_REV = 383.6;
    public static volatile double GEAR_RATIO = 5.0;
    // Positive camera tx means right. Change to -1 if positive encoder is left.
    public static volatile int RIGHT_ENCODER_SIGN = 1;
    public static volatile double MIN_ANGLE = -30;
    public static volatile double MAX_ANGLE = 30;
    public static volatile double AIM_OFFSET = 0;
    public static volatile double ANGLE_TOLERANCE = 1.5;
    // Velocity command in ticks/sec per degree of position error.
    public static volatile double KP = 8;
    public static volatile double MAX_VELOCITY = 120;
    public static volatile double MANUAL_VELOCITY = 80;
    public static volatile double MAX_RESULT_AGE_MS = 150;
    // Pipeline is selected during INIT.
    public static volatile int PIPELINE_INDEX = 0;
}
