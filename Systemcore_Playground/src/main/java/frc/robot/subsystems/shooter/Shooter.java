// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.shooter;

import frc.robot.util.ShootingTables;
import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

public class Shooter extends SubsystemBase {
  private final ShooterIO io;
  private final ShooterIOInputsAutoLogged inputs = new ShooterIOInputsAutoLogged();

  private final Alert flywheelLeftAlert =
      new Alert(
          "Disconnected left flywheel (ID " + ShooterConstants.FlywheelLeftID + ").", Level.HIGH);
  private final Alert flywheelRightAlert =
      new Alert(
          "Disconnected right flywheel (ID " + ShooterConstants.FlywheelRightID + ").", Level.HIGH);

  private double targetRPM = 0.0;

  public Shooter(ShooterIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Shooter", inputs);
    flywheelLeftAlert.set(!inputs.flywheelLeftConnected);
    flywheelRightAlert.set(!inputs.flywheelRightConnected);
  }

  public void setRPM(boolean forcePrecise, double rpm) {
    targetRPM = rpm;

    if (rpm == 0) {
      io.setVoltage(0);
      return;
    }

    if (!forcePrecise && inputs.FlywheelRightRPM > rpm + ShooterConstants.kOvershootCutoffRPM) {
      io.setVoltage(0);
    } else {
      io.setVelocityRPM(rpm);
    }
  }

  public void setTargetRPM(boolean forcePrecise, double distanceMeters) {
    setRPM(forcePrecise, ShootingTables.FlywheelMap.get(distanceMeters));
  }

  public void stop() {
    setRPM(false, 0);
  }

  @AutoLogOutput(key = "Shooter/ReadyToFire")
  public boolean isReadyToFire() {
    double error = Math.abs(targetRPM - inputs.FlywheelRightRPM);
    boolean withinTolerance = error < (targetRPM * ShooterConstants.kReadyToFireTolerancePercent);
    return withinTolerance && targetRPM > ShooterConstants.kMinRPMToBeReady;
  }
}
