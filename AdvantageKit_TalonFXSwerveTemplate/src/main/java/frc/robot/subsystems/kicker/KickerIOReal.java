// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.kicker;

import com.ctre.phoenix6.hardware.TalonFX;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import frc.robot.CanBuses;
import frc.robot.subsystems.kicker.KickerIO.KickerIOInputs;
import org.wpilib.math.filter.Debouncer;

/** Add your docs here. */
public class KickerIOReal implements KickerIO {
  private final TalonFX kickerMotor =
      new TalonFX(KickerConstants.KickermotorID, CanBuses.kMechanisms);
  private final SparkMax rollerMotor =
      new SparkMax(CanBuses.kSparksPort, KickerConstants.RollerID, MotorType.kBrushless);

  private final Debouncer rollerConnectedDebounce =
      new Debouncer(0.5, Debouncer.DebounceType.FALLING);

  @Override
  public void updateInputs(KickerIOInputs inputs) {
    inputs.kickerConnected = kickerMotor.isConnected();
    inputs.kickerAppliedPercent = kickerMotor.getDutyCycle().getValueAsDouble();
    inputs.kickerCurrentAmps = kickerMotor.getStatorCurrent().getValueAsDouble();

    var rollerOutput = rollerMotor.getAppliedOutput();
    var rollerCurrent = rollerMotor.getOutputCurrent();
    inputs.rollerConnected =
        rollerConnectedDebounce.calculate(rollerOutput.isValid() && rollerCurrent.isValid());
    inputs.rollerAppliedPercent = rollerOutput.get();
    inputs.rollerCurrentAmps = rollerCurrent.get();
  }

  @Override
  public void setDutyCycle(double kickerPercent, double rollerPercent) {
    kickerMotor.setThrottle(-kickerPercent);
    rollerMotor.setThrottle(rollerPercent);
  }
}
