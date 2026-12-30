// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.shooter;

import org.littletonrobotics.junction.AutoLog;
import org.littletonrobotics.junction.GenerateBlank;

/** Add your docs here. */
@GenerateBlank
public interface ShooterIO {
  @AutoLog
  public static class ShooterIOInputs {
    public boolean flywheelLeftConnected = false;
    public boolean flywheelRightConnected = false;
    public double FlywheelLeftRPM = 0.0;
    public double FlywheelRightRPM = 0.0;
    public double appliedVolts = 0.0;
    public double currentAmps = 0.0;
  }

  public default void updateInputs(ShooterIOInputs inputs) {}

  public default void setVelocityRPM(double rpm) {}

  public default void setVoltage(double volts) {}

  public default void stop() {}
}
