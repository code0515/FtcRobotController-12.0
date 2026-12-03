
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

/**
 * Values that students can change live in FTC Dashboard.
 *
 * These are starting values ONLY, not tuned coefficients.
 *
 * Units for TARGET_VELOCITY: encoder ticks per second.
 */
@Config
public class ShooterPIDFConfig {

    public static double P = 90;
    public static double I = 0;
    public static double D = 0;
    public static double F = 15;

    // Existing shooter target from TeleOp.
    public static double TARGET_VELOCITY = 1250;
// Okay #1: TV = 1180, P = 40, F = 25
// #2: TV = 1230, P = 40, F = 26
    // #3 TV = 1300, P = 50, F = 24
    // Acceptable velocity error for testing.
    public static double VELOCITY_TOLERANCE = 50;
}
