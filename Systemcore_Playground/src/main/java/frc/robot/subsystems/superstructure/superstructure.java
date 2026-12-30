// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.superstructure;

import frc.robot.subsystems.kicker.Kicker;
import frc.robot.subsystems.shooter.Shooter;
import frc.robot.subsystems.spindexer.Spindexer;
import frc.robot.subsystems.turret.Turret;
import frc.robot.util.ShootingPhysics;
import frc.robot.util.ShootingPhysics.AimingSolution;
import frc.robot.util.ShootingTables;
import java.util.function.Supplier;
import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.command2.button.CommandGamepad;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.system.Timer;

public class superstructure extends SubsystemBase {
  public enum State {
    OFF,
    IDLE,
    SHOOTING,
    UNJAM
  }

  private static final Translation2d TURRET_OFFSET = new Translation2d(-0.15, 0.185);

  // WPILib 2027 field frame: origin at field center, +X toward the blue wall, +Y to the left when
  // looking along +X. These are the 2026 REBUILT targets moved to that frame:
  // x = 16.54 / 2 - x2026, y = 8.07 / 2 - y2026. Replace them when the 2027 field is published.
  private static final Translation2d BLUE_TARGET = new Translation2d(3.716, -0.033);
  private static final Translation2d RED_TARGET = new Translation2d(-3.63, 0.035);
  private static final Translation2d BLUE_NSR_TARGET = new Translation2d(5.49, 1.965);
  private static final Translation2d BLUE_NSL_TARGET = new Translation2d(5.49, -2.215);
  private static final Translation2d RED_NSR_TARGET = new Translation2d(-5.57, -2.275);
  private static final Translation2d RED_NSL_TARGET = new Translation2d(-5.57, 1.965);
  private static final double MIDDLE_Y = 0.035;

  private static final double kTurretLockToleranceDeg = 2.0;
  private static final double kAutoUnjamSeconds = 0.3;
  private static final double kShootPower = 0.85;
  // The stick maps to +-10 deg, so this is 5% of its travel.
  private static final double kOperatorDeadbandDeg = 0.5;

  private final Turret turret;
  private final Shooter shooter;
  private final Kicker kicker;
  private final Spindexer spindexer;
  private final Supplier<Pose2d> poseSupplier;
  private final Supplier<ChassisVelocities> speedSupplier;
  private final CommandGamepad operator;

  private final Timer unjamTimer = new Timer();

  private Translation2d currentTarget = BLUE_TARGET;
  private AimingSolution solution =
      new AimingSolution(Rotation2d.ZERO, 0, new Pose2d(BLUE_TARGET, Rotation2d.ZERO));

  private boolean wantsIdle = false;
  private boolean wantsShoot = false;
  private boolean wantsUnjam = false;
  private boolean autoUnjamming = false;
  private boolean shooting = false;
  private boolean hasSpunUp = false;
  private boolean turretLockedOn = false;
  private State state = State.OFF;

  /** Creates a new superstructure. */
  public superstructure(
      Turret turret,
      Shooter shooter,
      Kicker kicker,
      Spindexer spindexer,
      Supplier<Pose2d> poseSupplier,
      Supplier<ChassisVelocities> speedSupplier,
      CommandGamepad operator) {
    this.turret = turret;
    this.shooter = shooter;
    this.kicker = kicker;
    this.spindexer = spindexer;
    this.poseSupplier = poseSupplier;
    this.speedSupplier = speedSupplier;
    this.operator = operator;
  }

  public void toggleIdle() {
    wantsIdle = !wantsIdle;
  }

  public void toggleShooting() {
    wantsShoot = !wantsShoot;
  }

  public void toggleUnjam(boolean unjam) {
    wantsUnjam = unjam;
  }

  public boolean isShooting() {
    return shooting;
  }

  public boolean wantsShoot() {
    return wantsShoot;
  }

  public boolean canSHoot() {
    return turretLockedOn;
  }

  public AimingSolution getSolution() {
    return solution;
  }

  @AutoLogOutput(key = "Superstructure/ErrorDegrees")
  public double getErrorDegrees() {
    return turret.getAngle().minus(solution.turretAngle()).getDegrees();
  }

  @Override
  public void periodic() {
    updateTarget();
    solution = calculateAiming();
    turretLockedOn = Math.abs(getErrorDegrees()) < kTurretLockToleranceDeg;

    Logger.recordOutput("Superstructure/VirtualTarget", solution.virtualTarget());
    Logger.recordOutput("Superstructure/State", state);
    Logger.recordOutput("Superstructure/TurretLockedOn", turretLockedOn);
  }

  public Command stateMachineCommand() {
    // Coming back from another command, the flywheel speed is unknown: ask for spin-up again.
    return Commands.startRun(
        () -> hasSpunUp = false,
        () -> runStateMachine(-operator.getLeftX() * 10.0),
        this,
        turret,
        shooter,
        kicker,
        spindexer);
  }

  private void updateTarget() {
    Pose2d robotPose = poseSupplier.get();
    var alliance = MatchState.getAlliance();

    if (alliance.isPresent() && alliance.get() == Alliance.BLUE) {
      if (robotPose.getX() <= BLUE_TARGET.getX() && robotPose.getY() <= MIDDLE_Y) {
        currentTarget = BLUE_NSL_TARGET;
      } else if (robotPose.getX() <= BLUE_TARGET.getX()) {
        currentTarget = BLUE_NSR_TARGET;
      } else {
        currentTarget = BLUE_TARGET;
      }
    } else {
      if (robotPose.getX() >= RED_TARGET.getX() && robotPose.getY() <= MIDDLE_Y) {
        currentTarget = RED_NSR_TARGET;
      } else if (robotPose.getX() >= RED_TARGET.getX()) {
        currentTarget = RED_NSL_TARGET;
      } else {
        currentTarget = RED_TARGET;
      }
    }
  }

  private AimingSolution calculateAiming() {
    Pose2d robotPose = poseSupplier.get();
    ChassisVelocities robotSpeeds = speedSupplier.get();
    double rawDistance = robotPose.getTranslation().getDistance(currentTarget);
    double estimatedExitVel = ShootingTables.ExitVelocityMap.get(rawDistance);
    return ShootingPhysics.calculateAimingSolution(
        robotPose, robotSpeeds, TURRET_OFFSET, currentTarget, estimatedExitVel);
  }

  private void runStateMachine(double operatorOffsetDeg) {
    if (wantsShoot && spindexer.isJammed() && !autoUnjamming) {
      autoUnjamming = true;
      unjamTimer.restart();
    }
    if (autoUnjamming && unjamTimer.hasElapsed(kAutoUnjamSeconds)) {
      autoUnjamming = false;
      unjamTimer.stop();
    }
    if (wantsUnjam || autoUnjamming) {
      state = State.UNJAM;
    } else if (wantsShoot) {
      state = State.SHOOTING;
    } else if (wantsIdle) {
      state = State.IDLE;
    } else {
      state = State.OFF;
    }

    switch (state) {
      case OFF -> handleOff();
      case IDLE -> handleIdle();
      case SHOOTING -> handleShooting(operatorOffsetDeg);
      case UNJAM -> handleUnjam();
    }
  }

  private void handleOff() {
    shooting = false;
    hasSpunUp = false;
    turret.setGoal(Rotation2d.ZERO);
    shooter.stop();
    kicker.stop();
    spindexer.stop();
  }

  private void handleIdle() {
    shooting = false;
    hasSpunUp = false;
    turret.setGoal(solution.turretAngle());
    shooter.stop();
    kicker.stop();
    spindexer.stop();
  }

  private void handleShooting(double operatorOffsetDeg) {
    shooting = true;

    Rotation2d targetAngle = solution.turretAngle();
    if (Math.abs(operatorOffsetDeg) > kOperatorDeadbandDeg) {
      targetAngle = targetAngle.plus(Rotation2d.fromDegrees(operatorOffsetDeg));
    }
    turret.setGoal(targetAngle);
    shooter.setTargetRPM(true, solution.effectiveDistance());
    if (shooter.isReadyToFire()) {
      hasSpunUp = true;
    }
    boolean locked = turretLockedOn && hasSpunUp;

    if (locked) {
      kicker.kick(kShootPower);
      spindexer.spinClockwise();
    } else {
      kicker.stop();
      spindexer.stop();
    }
  }

  private void handleUnjam() {
    shooting = false;
    hasSpunUp = false;
    shooter.stop();
    kicker.stop();
    spindexer.spinCounterClockwise();
  }
}
