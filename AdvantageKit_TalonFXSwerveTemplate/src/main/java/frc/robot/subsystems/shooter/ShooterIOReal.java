// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import frc.robot.CanBuses;

/** Add your docs here. */
public class ShooterIOReal implements ShooterIO {
  private final TalonFX flywheelLeft =
      new TalonFX(ShooterConstants.FlywheelLeftID, CanBuses.kMechanisms);
  private final TalonFX flywheelRight =
      new TalonFX(ShooterConstants.FlywheelRightID, CanBuses.kMechanisms);

  private final VelocityVoltage velocityRequest = new VelocityVoltage(0);
  private final VoltageOut voltageRequest = new VoltageOut(0);

  public ShooterIOReal() {
    var flywheelRightConfig = new TalonFXConfiguration();
    flywheelRightConfig.CurrentLimits.StatorCurrentLimit = ShooterConstants.kStatorCurrentLimit;
    flywheelRightConfig.CurrentLimits.StatorCurrentLimitEnable = true;
    flywheelRightConfig.Slot0.kP = ShooterConstants.kP;
    flywheelRightConfig.Slot0.kI = ShooterConstants.kI;
    flywheelRightConfig.Slot0.kV = ShooterConstants.kV;
    flywheelRightConfig.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
    flywheelRight.getConfigurator().apply(flywheelRightConfig);
    flywheelRight.configNeutralMode(NeutralModeValue.Coast);

    var flywheelLeftConfig = new TalonFXConfiguration();
    flywheelLeftConfig.CurrentLimits.StatorCurrentLimit = ShooterConstants.kStatorCurrentLimit;
    flywheelLeftConfig.CurrentLimits.StatorCurrentLimitEnable = true;
    flywheelLeftConfig.Slot0.kP = ShooterConstants.kP;
    flywheelLeftConfig.Slot0.kI = ShooterConstants.kI;
    flywheelLeftConfig.Slot0.kV = ShooterConstants.kV;
    flywheelLeft.getConfigurator().apply(flywheelLeftConfig);
    flywheelLeft.configNeutralMode(NeutralModeValue.Coast);
    flywheelLeft.setControl(
        new Follower(ShooterConstants.FlywheelRightID, MotorAlignmentValue.Opposed));
  }

  @Override
  public void updateInputs(ShooterIOInputs inputs) {
    inputs.flywheelLeftConnected = flywheelLeft.isConnected();
    inputs.flywheelRightConnected = flywheelRight.isConnected();
    inputs.FlywheelLeftRPM = flywheelLeft.getVelocity().getValueAsDouble() * 60;
    inputs.FlywheelRightRPM = flywheelRight.getVelocity().getValueAsDouble() * 60;
    inputs.appliedVolts = flywheelRight.getMotorVoltage().getValueAsDouble();
    inputs.currentAmps = flywheelRight.getStatorCurrent().getValueAsDouble();
  }

  @Override
  public void setVelocityRPM(double rpm) {
    flywheelRight.setControl(velocityRequest.withVelocity(rpm / 60));
  }

  @Override
  public void setVoltage(double volts) {
    flywheelRight.setControl(voltageRequest.withOutput(volts));
  }

  @Override
  public void stop() {
    flywheelRight.setControl(voltageRequest.withOutput(0));
  }
}
