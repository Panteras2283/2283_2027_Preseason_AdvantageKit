// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.vision;

import org.littletonrobotics.junction.AutoLog;
import org.littletonrobotics.junction.GenerateBlank;
import org.wpilib.math.geometry.Pose2d;

/**
 * One camera. Poses and headings use the WPILib 2027 field frame (origin at field center, +X toward
 * the blue wall); timestamps use the {@code Timer.getMonotonicTimestamp()} time base.
 */
@GenerateBlank
public interface VisionIO {
  @AutoLog
  public static class VisionIOInputs {
    public boolean connected = false;
    public boolean hasEstimate = false;
    public Pose2d estimatedPose = Pose2d.ZERO;
    public double timestampSeconds = 0.0;
    public int tagCount = 0;
    public double avgTagDistanceMeters = 0.0;

    public double ambiguity = -1.0;

    /** False when the pose's rotation is just the heading we sent, not a measurement. */
    public boolean measuresHeading = true;
  }

  public void updateInputs(VisionIOInputs inputs);

  public default void setRobotHeading(double headingDegrees) {}
}
