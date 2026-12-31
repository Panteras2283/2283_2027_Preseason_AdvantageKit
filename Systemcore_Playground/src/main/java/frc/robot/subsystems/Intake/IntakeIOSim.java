// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.Intake;

import org.wpilib.math.controller.PIDController;
import org.wpilib.math.controller.ProfiledPIDController;
import org.wpilib.math.controller.SimpleMotorFeedforward;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.simulation.DCMotorSim;
import org.wpilib.simulation.FlywheelSim;

/**
 * Intake simulation. As in IntakeIOReal, everything is in motor rotations (and rotations per
 * second), and each pivot side is independent because their goals have opposite signs. Gravity and
 * hard stops are not modeled.
 */
public class IntakeIOSim implements IntakeIO {
  // ESTIMATED values, for simulation only: they do not come from CAD or measurements.
  private static final double PIVOT_INERTIA_KG_M2 = 0.0005; // per side, reflected to the motor
  private static final double FEEDER_INERTIA_KG_M2 = 0.002; // reflected to the motor
  // The real kP (20) oscillates in this 50 Hz loop; on the robot it runs inside the TalonFX.
  private static final double PIVOT_KP = 5.0; // volts per rotation

  private static final DCMotor PIVOT_GEARBOX = DCMotor.getFalcon500(1);
  private static final DCMotor FEEDER_GEARBOX = DCMotor.getFalcon500(2);

  private final DCMotorSim leftPivotSim = createPivotSim();
  private final DCMotorSim rightPivotSim = createPivotSim();
  private final FlywheelSim feederSim =
      new FlywheelSim(
          Models.angularVelocityFromPhysicalConstants(FEEDER_GEARBOX, FEEDER_INERTIA_KG_M2, 1.0),
          FEEDER_GEARBOX);

  private final ProfiledPIDController leftPivotController = createPivotController();
  private final ProfiledPIDController rightPivotController = createPivotController();
  private final SimpleMotorFeedforward pivotFF =
      new SimpleMotorFeedforward(0, IntakeConstants.kPivotV);

  private final PIDController feederController = new PIDController(IntakeConstants.kFeederP, 0, 0);
  private final SimpleMotorFeedforward feederFF =
      new SimpleMotorFeedforward(0, IntakeConstants.kFeederV);

  private double feederTargetRps = 0.0;
  private boolean useDutyCycle = true;
  private double dutyCyclePercent = 0.0;

  private static DCMotorSim createPivotSim() {
    return new DCMotorSim(
        Models.angularPositionFromPhysicalConstants(PIVOT_GEARBOX, PIVOT_INERTIA_KG_M2, 1.0),
        PIVOT_GEARBOX);
  }

  private static ProfiledPIDController createPivotController() {
    return new ProfiledPIDController(
        PIVOT_KP,
        0,
        0,
        new TrapezoidProfile.Constraints(
            IntakeConstants.kPivotCruiseVelocityRotPerSec,
            IntakeConstants.kPivotMaxAccelRotPerSec2));
  }

  private void updatePivot(DCMotorSim sim, ProfiledPIDController controller) {
    // calculate() advances the profile, so it must run before reading the setpoint
    double feedbackVolts =
        controller.calculate(UnitConversions.radiansToRotations(sim.getAngularPosition()));
    double volts = pivotFF.calculate(controller.getSetpoint().velocity) + feedbackVolts;
    sim.setInputVoltage(Math.clamp(volts, -12.0, 12.0));
    sim.update(0.02);
  }

  @Override
  public void updateInputs(IntakeIOInputs inputs) {
    updatePivot(leftPivotSim, leftPivotController);
    updatePivot(rightPivotSim, rightPivotController);

    double feederVolts =
        useDutyCycle
            ? dutyCyclePercent * 12.0
            : feederFF.calculate(feederTargetRps)
                + feederController.calculate(
                    UnitConversions.radiansToRotations(feederSim.getAngularVelocity()),
                    feederTargetRps);
    feederVolts = Math.clamp(feederVolts, -12.0, 12.0);
    feederSim.setInputVoltage(feederVolts);
    feederSim.update(0.02);

    inputs.leftPivotConnected = true;
    inputs.rightPivotConnected = true;
    inputs.leftPivotPositionRots =
        UnitConversions.radiansToRotations(leftPivotSim.getAngularPosition());
    inputs.rightPivotPositionRots =
        UnitConversions.radiansToRotations(rightPivotSim.getAngularPosition());

    inputs.leftFeederConnected = true;
    inputs.rightFeederConnected = true;
    inputs.feederRightVelocityRps =
        UnitConversions.radiansToRotations(feederSim.getAngularVelocity());
    inputs.feederLeftVelocityRps = inputs.feederRightVelocityRps;
    inputs.feederAppliedVolts = feederVolts;
    inputs.feederCurrentAmps = Math.abs(feederSim.getMotorCurrent());
  }

  @Override
  public void setPivotPositions(double leftPos, double rightPos) {
    leftPivotController.setGoal(leftPos);
    rightPivotController.setGoal(rightPos);
  }

  @Override
  public void setFeederVelocity(double velocity) {
    useDutyCycle = false;
    feederTargetRps = velocity;
  }

  @Override
  public void setFeederDutyCycle(double percent) {
    useDutyCycle = true;
    dutyCyclePercent = percent;
  }
}
