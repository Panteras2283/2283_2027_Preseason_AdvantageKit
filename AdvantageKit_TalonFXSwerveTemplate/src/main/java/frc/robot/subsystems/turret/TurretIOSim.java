// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.turret;

import org.wpilib.math.util.MathUtil;
import org.wpilib.math.controller.ProfiledPIDController;
import org.wpilib.math.controller.SimpleMotorFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.trajectory.TrapezoidProfile;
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
          TurretConstants.kP / TurretConstants.kGearRatio,
          0,
          TurretConstants.kD,
          new TrapezoidProfile.Constraints(
              TurretConstants.kCruiseVelocityRotPerSec, TurretConstants.kMaxAccelRotPerSec2));
  private final SimpleMotorFeedforward ff =
      new SimpleMotorFeedforward(TurretConstants.kS, TurretConstants.kV);

  private double appliedVolts = 0.0;
  private boolean closedLoop = false;

  @Override
  public void updateInputs(TurretIOInputs inputs) {
    if (closedLoop) {
      var setpoint = controller.getSetpoint();
      appliedVolts =
          ff.calculate(setpoint.velocity) + controller.calculate((sim.getAngularPosition() / (2 * Math.PI)));
    }
    sim.setInputVoltage(Math.clamp(appliedVolts, -12.0, 12.0));
    sim.update(0.02);

    inputs.turretConnected = true;
    inputs.positionRotations = (sim.getAngularPosition() / (2 * Math.PI));
    inputs.velocityRotPerSec = (sim.getAngularVelocity() * 60 / (2 * Math.PI)) / 60.0;
    inputs.appliedVolts = appliedVolts;
    inputs.currentAmps = Math.abs(sim.getCurrentDrawAmps());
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
