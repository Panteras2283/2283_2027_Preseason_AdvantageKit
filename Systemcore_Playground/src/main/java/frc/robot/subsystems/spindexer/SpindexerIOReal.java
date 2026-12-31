// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.spindexer;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.ClosedLoopSlot;
import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkFlexConfig;
import frc.robot.CanBuses;
import org.wpilib.math.filter.Debouncer;

/** Add your docs here. */
public class SpindexerIOReal implements SpindexerIO {
  private final SparkFlex SpindexerMotor =
      new SparkFlex(
          CanBuses.kFeedingPort, SpindexerConstants.SpindexerMotorID, MotorType.kBrushless);
  private final SparkClosedLoopController closedLoopController =
      SpindexerMotor.getClosedLoopController();
  private final RelativeEncoder encoder = SpindexerMotor.getEncoder();

  private final Debouncer connectedDebounce = new Debouncer(0.5, Debouncer.DebounceType.FALLING);

  public SpindexerIOReal() {
    var config = new SparkFlexConfig();
    config.closedLoop.pid(SpindexerConstants.kP, SpindexerConstants.kI, SpindexerConstants.kD);
    config.closedLoop.feedForward.kV(SpindexerConstants.kFF);
    config.closedLoop.feedbackSensor(FeedbackSensor.kPrimaryEncoder);
    SpindexerMotor.configure(
        config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  @Override
  public void updateInputs(SpindexerIOInputs inputs) {
    var velocity = encoder.getVelocity();
    var appliedOutput = SpindexerMotor.getAppliedOutput();
    var outputCurrent = SpindexerMotor.getOutputCurrent();

    // get() returns the last known value when a signal is stale
    inputs.connected =
        connectedDebounce.calculate(
            velocity.isValid() && appliedOutput.isValid() && outputCurrent.isValid());
    inputs.velocityRPM = velocity.get();
    inputs.appliedOutput = appliedOutput.get();
    inputs.currentAmps = outputCurrent.get();
  }

  @Override
  public void setVelocityRPM(double rpm) {
    closedLoopController.setSetpoint(rpm, ControlType.kVelocity, ClosedLoopSlot.kSlot0);
  }

  @Override
  public void stop() {
    SpindexerMotor.setThrottle(0);
  }
}
