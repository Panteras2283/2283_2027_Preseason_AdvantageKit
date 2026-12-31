// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.spindexer;

import org.wpilib.math.controller.PIDController;
import org.wpilib.math.controller.SimpleMotorFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.simulation.DCMotorSim;

public class SpindexerIOSim implements SpindexerIO {
  private static final double MOMENT_OF_INERTIA_KG_M2 = 0.001;

  private final DCMotorSim sim =
      new DCMotorSim(
          Models.angularPositionFromPhysicalConstants(
              DCMotor.getNeoVortex(1), MOMENT_OF_INERTIA_KG_M2, 1.0),
          DCMotor.getNeoVortex(1));

  private final PIDController controller =
      new PIDController(SpindexerConstants.kP, SpindexerConstants.kI, SpindexerConstants.kD);
  private final SimpleMotorFeedforward ff = new SimpleMotorFeedforward(0, SpindexerConstants.kFF);

  private double appliedVolts = 0.0;
  private double targetRPM = 0.0;
  private boolean closedLoop = false;

  @Override
  public void updateInputs(SpindexerIOInputs inputs) {
    if (closedLoop) {
      double velocityRPM =
          UnitConversions.radiansPerSecondToRotationsPerMinute(sim.getAngularVelocity());
      appliedVolts =
          Math.clamp(
              ff.calculate(targetRPM) + controller.calculate(velocityRPM, targetRPM), -12.0, 12.0);
    }
    sim.setInputVoltage(appliedVolts);
    sim.update(0.02);

    inputs.connected = true;
    inputs.velocityRPM =
        UnitConversions.radiansPerSecondToRotationsPerMinute(sim.getAngularVelocity());
    inputs.appliedOutput = appliedVolts / 12.0;
    inputs.currentAmps = Math.abs(sim.getMotorCurrent());
  }

  @Override
  public void setVelocityRPM(double rpm) {
    closedLoop = true;
    targetRPM = rpm;
  }

  @Override
  public void stop() {
    closedLoop = false;
    appliedVolts = 0;
  }
}
