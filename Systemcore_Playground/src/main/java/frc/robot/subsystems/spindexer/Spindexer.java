// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.spindexer;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

public class Spindexer extends SubsystemBase {
  private final SpindexerIO io;
  private final SpindexerIOInputsAutoLogged inputs = new SpindexerIOInputsAutoLogged();

  private final Alert disconnectedAlert =
      new Alert(
          "Disconnected spindexer (ID " + SpindexerConstants.SpindexerMotorID + ").", Level.HIGH);

  /** Creates a new Spindexer. */
  public Spindexer(SpindexerIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Spindexer", inputs);
    disconnectedAlert.set(!inputs.connected);
  }

  public void spin(double rpm) {
    io.setVelocityRPM(rpm);
  }

  public void spinClockwise() {
    spin(SpindexerConstants.kSpinClockwiseRPM);
  }

  public void spinCounterClockwise() {
    spin(SpindexerConstants.kSpinCounterclockwiseRPM);
  }

  public void unjam() {
    spin(SpindexerConstants.kUnjamRPM);
  }

  public void stop() {
    io.stop();
  }

  @AutoLogOutput(key = "Spindexer/Jammed")
  public boolean isJammed() {
    return Math.abs(inputs.currentAmps) > SpindexerConstants.kJamCurrentAmps
        && Math.abs(inputs.velocityRPM) < SpindexerConstants.kJamMaxRPM;
  }
}
