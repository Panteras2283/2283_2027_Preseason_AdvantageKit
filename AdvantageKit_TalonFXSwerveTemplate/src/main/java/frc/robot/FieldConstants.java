// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

/**
 * Field size, from the AprilTag layout {@code 2026-rebuilt-welded.json} that ships with WPILib.
 *
 * <p>This is still the 2026 field: the 2027 one is not published yet. Update it together with the
 * targets in {@code superstructure} once it is.
 */
public final class FieldConstants {
  public static final double kLengthMeters = 16.541;
  public static final double kWidthMeters = 8.069;

  private FieldConstants() {}
}
