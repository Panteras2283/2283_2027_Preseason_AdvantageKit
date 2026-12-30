// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.kicker;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

public class Kicker extends SubsystemBase {
  private final KickerIO io;
  private final KickerIOInputsAutoLogged inputs = new KickerIOInputsAutoLogged();

  private final Alert kickerAlert =
      new Alert(
          "Disconnected kicker motor (ID " + KickerConstants.KickermotorID + ").", Level.HIGH);
  private final Alert rollerAlert =
      new Alert("Disconnected kicker roller (ID " + KickerConstants.RollerID + ").", Level.HIGH);

  public boolean shooting = false;

  /** Creates a new Kicker. */
  public Kicker(KickerIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Kicker", inputs);
    kickerAlert.set(!inputs.kickerConnected);
    rollerAlert.set(!inputs.rollerConnected);
    // This method will be called once per scheduler run
  }

  public void kick(double speed) {
    io.setDutyCycle(speed, speed);
    shooting = true;
  }

  public void stop() {
    io.setDutyCycle(0, 0);
    shooting = false;
  }

  public boolean isShooting() {
    return shooting;
  }
}
