// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.Intake;

import org.littletonrobotics.junction.AutoLog;
import org.littletonrobotics.junction.GenerateBlank;

/** Add your docs here. */
@GenerateBlank
public interface IntakeIO {
  @AutoLog
  public static class IntakeIOInputs {
    public boolean leftPivotConnected = false;
    public boolean rightPivotConnected = false;

    public double leftPivotPositionRots = 0.0;
    public double rightPivotPositionRots = 0.0;

    public boolean leftFeederConnected = false;
    public boolean rightFeederConnected = false;
    public double feederRightVelocityRps = 0.0;
    public double feederLeftVelocityRps = 0.0;
    public double feederAppliedVolts = 0.0;
    public double feederCurrentAmps = 0.0;
  }

  public default void updateInputs(IntakeIOInputs inputs) {}

  public default void setPivotPositions(double leftPos, double rightPos) {}

  public default void setFeederVelocity(double velocity) {}

  public default void setFeederDutyCycle(double percent) {}

  public default void setBrakeMode(boolean enable) {}
}
