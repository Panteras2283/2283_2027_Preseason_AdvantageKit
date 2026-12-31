// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.vision;

import frc.robot.FieldConstants;
import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.drivers.vision.limelight.PoseEstimate;
import org.wpilib.drivers.vision.limelight.PoseEstimateType;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

/**
 * MegaTag2 estimates from a Limelight, through WPILib's built-in driver (camera firmware 2027.0+).
 *
 * <p>Limelight 2027.0 still reports {@code wpiblue} poses and expects headings in the 2026 frame
 * (blue-corner origin, 0 deg facing the red wall). Both conversions to the 2027 frame (field-center
 * origin, 0 deg facing the blue wall) live in this class; nothing outside it sees the old frame.
 *
 * <p>That is what Limelight documents as of December 2026, but it has not been checked on a camera
 * and Limelight plans to move to the new frame. Recheck it after any firmware or field map update.
 */
public class VisionIOLimelight implements VisionIO {
  private final Limelight camera;

  public VisionIOLimelight(String name) {
    camera = new Limelight(name);
  }

  @Override
  public void setRobotHeading(double headingDegrees) {
    camera.setRobotOrientation(headingDegrees + 180.0);
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    // Reading the queue consumes it, so each camera frame is reported exactly once.
    PoseEstimate[] estimates = camera.readAcceptedPoseEstimates(PoseEstimateType.MT2_WPIBLUE);

    inputs.connected = camera.isConnected();
    inputs.hasEstimate = estimates.length > 0;
    inputs.ambiguity = -1.0; // not applicable to MegaTag2
    inputs.measuresHeading = false; // MegaTag2 echoes back the heading it was sent

    if (inputs.hasEstimate) {
      PoseEstimate newest = estimates[estimates.length - 1];
      inputs.estimatedPose = blueCornerToFieldCenter(newest.pose);
      inputs.timestampSeconds = newest.timestampSeconds;
      inputs.tagCount = newest.fieldedTagCount;
      inputs.avgTagDistanceMeters = newest.avgTagDistanceMeters;
    }
  }

  /** Converts a pose from the 2026 blue-corner frame to the 2027 field-center frame. */
  static Pose2d blueCornerToFieldCenter(Pose2d pose) {
    return new Pose2d(
        FieldConstants.kLengthMeters / 2.0 - pose.getX(),
        FieldConstants.kWidthMeters / 2.0 - pose.getY(),
        pose.getRotation().plus(Rotation2d.PI));
  }
}
