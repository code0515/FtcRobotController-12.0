
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

/**
 * Values that students can change live in FTC Dashboard.
 *
 * Shared gains for both mechanically coupled shooter motors.
 * Existing team settings are preserved; tune with both motors running.
 *
 * Units for TARGET_VELOCITY: encoder ticks per second.
 */
@Config
public class ShooterPIDFConfig {

    public static volatile double P = 90;
    public static volatile double I = 0;
    public static volatile double D = 0;
    public static volatile double F = 15;

    // Existing shooter target from TeleOp.
    public static volatile double TARGET_VELOCITY = 1250;
// Okay #1: TV = 1180, P = 40, F = 25
// #2: TV = 1230, P = 40, F = 26
    // #3 TV = 1300, P = 50, F = 24
    // Acceptable velocity error for testing.
    public static volatile double VELOCITY_TOLERANCE = 50;
}
