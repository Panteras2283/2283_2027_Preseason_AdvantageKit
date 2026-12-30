// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.turret;

import org.wpilib.math.controller.ProfiledPIDController;
import org.wpilib.math.controller.SimpleMotorFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.simulation.DCMotorSim;

/** Add your docs here. */
public class TurretIOSim implements TurretIO {
  private static final double MOMENT_OF_INERTIA_KG_M2 = 0.08;

  private final DCMotorSim sim =
      new DCMotorSim(
          Models.angularPositionFromPhysicalConstants(
              DCMotor.getKrakenX60(1), MOMENT_OF_INERTIA_KG_M2, TurretConstants.kGearRatio),
          DCMotor.getKrakenX60(1));

  private final ProfiledPIDController controller =
      new ProfiledPIDController(
          TurretConstants.kP, // volts per mechanism rotation, same as TurretIOReal
          0,
          TurretConstants.kD,
          new TrapezoidProfile.Constraints(
              TurretConstants.kCruiseVelocityRotPerSec, TurretConstants.kMaxAccelRotPerSec2));
  // No kS: DCMotorSim does not model friction
  private final SimpleMotorFeedforward ff = new SimpleMotorFeedforward(0, TurretConstants.kV);

  private double appliedVolts = 0.0;
  private boolean closedLoop = false;

  @Override
  public void updateInputs(TurretIOInputs inputs) {
    if (closedLoop) {
      // calculate() advances the profile, so it must run before reading the setpoint
      double feedbackVolts =
          controller.calculate(UnitConversions.radiansToRotations(sim.getAngularPosition()));
      appliedVolts = ff.calculate(controller.getSetpoint().velocity) + feedbackVolts;
    }
    sim.setInputVoltage(Math.clamp(appliedVolts, -12.0, 12.0));
    sim.update(0.02);

    inputs.turretConnected = true;
    inputs.positionRotations = UnitConversions.radiansToRotations(sim.getAngularPosition());
    inputs.velocityRotPerSec = UnitConversions.radiansToRotations(sim.getAngularVelocity());
    inputs.appliedVolts = appliedVolts;
    inputs.currentAmps = Math.abs(sim.getMotorCurrent());
  }

  @Override
  public void setPosition(double positionRotations) {
    closedLoop = true;
    controller.setGoal(
        Math.clamp(
            positionRotations,
            TurretConstants.kSoftLimitBackwardsRot,
            TurretConstants.kSoftLimitForwardRot));
  }

  @Override
  public void setOpenLoop(double volts) {
    closedLoop = false;
    appliedVolts = volts;
  }

  @Override
  public void resetPosition() {
    sim.setState(0, 0);
  }
}
