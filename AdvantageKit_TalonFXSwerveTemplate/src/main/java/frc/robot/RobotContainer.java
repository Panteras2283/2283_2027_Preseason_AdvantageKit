// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot;

import frc.robot.commands.DriveCommands;
import frc.robot.commands.IntakeCommands;
import frc.robot.commands.ShooterCommands;
import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.Intake.*;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.GyroIOBlank;
import frc.robot.subsystems.drive.GyroIOPigeon2;
import frc.robot.subsystems.drive.ModuleIOBlank;
import frc.robot.subsystems.drive.ModuleIOSim;
import frc.robot.subsystems.drive.ModuleIOTalonFX;
import frc.robot.subsystems.kicker.*;
import frc.robot.subsystems.shooter.*;
import frc.robot.subsystems.spindexer.*;
import frc.robot.subsystems.superstructure.superstructure;
import frc.robot.subsystems.turret.*;
import frc.robot.subsystems.vision.*;
import frc.robot.util.OpModeChooser;
import java.util.Optional;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandGamepad;
import org.wpilib.command2.button.Trigger;
import org.wpilib.command2.sysid.SysIdRoutine;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.hardware.hal.RobotMode;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;
import org.wpilib.math.geometry.Translation3d;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and button mappings) should be declared here.
 */
public class RobotContainer {

  private static final double FEEDING_MAX_SPEED_MPS = 3.5;
  private static final double SHOOTING_MAX_SPEED_MPS = 1.0;

  private static final String TESTS_GROUP = "Pruebas: mueven el robot";

  private static final String LIMELIGHT_NAME = "limelight-three";
  private static final String PHOTON_CAMERA_NAME = "arducam_left";
  private static final Transform3d ROBOT_TO_PHOTON_CAMERA =
      new Transform3d(new Translation3d(-0.34, 0.35025, 0.52), new Rotation3d(0, 0, Math.PI));

  // Controller
  private final CommandGamepad joystick = new CommandGamepad(0);
  private final CommandGamepad operator = new CommandGamepad(1);

  // Subsystems
  private final Drive drive;
  private final Intake intake;
  private final Shooter shooter;
  private final Kicker kicker;
  private final Spindexer spindexer;
  private final Vision vision;
  private final superstructure superstructure;
  private final Turret turret;

  // Autonomous routines, published as OpModes that the Driver Station lists
  private final OpModeChooser<Command> autoChooser = new OpModeChooser<>(RobotMode.AUTONOMOUS);

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    switch (Constants.currentMode) {
      case REAL -> {
        // Real robot, instantiate hardware IO implementations
        // ModuleIOTalonFX is intended for modules with TalonFX drive, TalonFX turn, and
        // a CANcoder
        drive =
            new Drive(
                new GyroIOPigeon2(),
                new ModuleIOTalonFX(TunerConstants.FrontLeft),
                new ModuleIOTalonFX(TunerConstants.FrontRight),
                new ModuleIOTalonFX(TunerConstants.BackLeft),
                new ModuleIOTalonFX(TunerConstants.BackRight));
        intake = new Intake(new IntakeIOReal());
        turret = new Turret(new TurretIOReal());
        shooter = new Shooter(new ShooterIOReal());
        kicker = new Kicker(new KickerIOReal());
        spindexer = new Spindexer(new SpindexerIOReal());
      }
      case SIM -> {
        // Sim robot, instantiate physics sim IO implementations
        drive =
            new Drive(
                new GyroIOBlank(),
                new ModuleIOSim(TunerConstants.FrontLeft),
                new ModuleIOSim(TunerConstants.FrontRight),
                new ModuleIOSim(TunerConstants.BackLeft),
                new ModuleIOSim(TunerConstants.BackRight));
        intake = new Intake(new IntakeIOSim());
        turret = new Turret(new TurretIOSim());
        shooter = new Shooter(new ShooterIOSim());
        kicker = new Kicker(new KickerIOSim());
        spindexer = new Spindexer(new SpindexerIOSim());
      }
      default -> {
        // Replayed robot, disable IO implementations
        drive =
            new Drive(
                new GyroIOBlank(),
                new ModuleIOBlank(),
                new ModuleIOBlank(),
                new ModuleIOBlank(),
                new ModuleIOBlank());
        intake = new Intake(new IntakeIOBlank());
        turret = new Turret(new TurretIOBlank());
        shooter = new Shooter(new ShooterIOBlank());
        kicker = new Kicker(new KickerIOBlank());
        spindexer = new Spindexer(new SpindexerIOBlank());
      }
    }

    if (Constants.currentMode == Constants.Mode.REAL) {
      vision =
          new Vision(
              drive,
              new VisionIOLimelight(LIMELIGHT_NAME),
              new VisionIOPhotonVision(PHOTON_CAMERA_NAME, ROBOT_TO_PHOTON_CAMERA));
    } else {
      vision = new Vision(drive, new VisionIOBlank(), new VisionIOBlank());
    }

    superstructure =
        new superstructure(
            turret, shooter, kicker, spindexer, drive::getPose, drive::getChassisSpeeds, operator);

    // No auto routines yet: PathPlanner has no release for WPILib 2027.1, so the default does
    // nothing. See README, "Lo que está bloqueado".
    autoChooser.addDefault("None", Commands.none());

    // Characterization routines. They move the robot, so they get their own group in the list.
    autoChooser.add(
        "Drive Wheel Radius Characterization",
        TESTS_GROUP,
        DriveCommands.wheelRadiusCharacterization(drive));
    autoChooser.add(
        "Drive Simple FF Characterization",
        TESTS_GROUP,
        DriveCommands.feedforwardCharacterization(drive));
    autoChooser.add(
        "Drive SysId (Quasistatic Forward)",
        TESTS_GROUP,
        drive.sysIdQuasistatic(SysIdRoutine.Direction.FORWARD));
    autoChooser.add(
        "Drive SysId (Quasistatic Reverse)",
        TESTS_GROUP,
        drive.sysIdQuasistatic(SysIdRoutine.Direction.REVERSE));
    autoChooser.add(
        "Drive SysId (Dynamic Forward)",
        TESTS_GROUP,
        drive.sysIdDynamic(SysIdRoutine.Direction.FORWARD));
    autoChooser.add(
        "Drive SysId (Dynamic Reverse)",
        TESTS_GROUP,
        drive.sysIdDynamic(SysIdRoutine.Direction.REVERSE));

    // Configure the button bindings
    configureBindings();
  }

  private double getDynamicMaxSpeed() {
    if (superstructure.isShooting() || superstructure.wantsShoot()) {
      return SHOOTING_MAX_SPEED_MPS;
    }
    if (intake.isFeeding()) {
      return FEEDING_MAX_SPEED_MPS;
    }
    return drive.getMaxLinearSpeedMetersPerSec();
  }

  /**
   * Heading that points straight away from our driver station. In the 2027 field frame +X goes
   * from red to blue, so it is 180° for blue and 0° for red. With no alliance yet it assumes red,
   * the same as {@link DriveCommands#joystickDrive}.
   */
  private static Rotation2d awayFromDriver() {
    boolean isBlue = MatchState.getAlliance().equals(Optional.of(Alliance.BLUE));
    return isBlue ? Rotation2d.PI : Rotation2d.ZERO;
  }

  /**
   * Button -> command mappings. {@link CommandGamepad} names the buttons by position; on an Xbox
   * controller faceDown = A, faceRight = B, faceLeft = X and faceUp = Y.
   */
  private void configureBindings() {
    // WPILib 2027 applies a 10% deadband of its own. DriveCommands and the superstructure already
    // have theirs, so turn it off to keep the sticks feeling the same.
    joystick.getGamepad().setLeftXDeadband(0.0);
    joystick.getGamepad().setLeftYDeadband(0.0);
    joystick.getGamepad().setRightXDeadband(0.0);
    operator.getGamepad().setLeftXDeadband(0.0);

    // Default command, normal field-relative drive
    drive.setDefaultCommand(
        DriveCommands.joystickDrive(
            drive,
            () -> -joystick.getLeftY(),
            () -> -joystick.getLeftX(),
            () -> -joystick.getRightX(),
            this::getDynamicMaxSpeed));

    superstructure.setDefaultCommand(superstructure.stateMachineCommand());

    intake.setDefaultCommand(IntakeCommands.defaultCommand(intake));

    // Hold the wheels in an X while A is held
    joystick.faceDown().whileTrue(Commands.run(drive::stopWithX, drive));

    // Start: the robot is facing away from us, make that "forward"
    joystick
        .start()
        .onTrue(
            Commands.runOnce(
                    () ->
                        drive.setPose(
                            new Pose2d(drive.getPose().getTranslation(), awayFromDriver())))
                .ignoringDisable(true));

    operator.leftBumper().onTrue(Commands.runOnce(superstructure::toggleIdle));
    operator.rightBumper().onTrue(Commands.runOnce(superstructure::toggleShooting));

    // In 2027 each direction is its own button, so a diagonal presses two. Ignore diagonals, as
    // pov() did: otherwise brushing left while feeding would raise the intake.
    Trigger vertical = operator.dpadUp().or(operator.dpadDown());
    Trigger horizontal = operator.dpadLeft().or(operator.dpadRight());
    Trigger down = operator.dpadDown().and(horizontal.negate());
    Trigger up = operator.dpadUp().and(horizontal.negate());
    Trigger left = operator.dpadLeft().and(vertical.negate());

    down.whileTrue(Commands.run(intake::down, intake));
    down.onFalse(Commands.runOnce(intake::stop, intake));
    up.whileTrue(Commands.run(intake::outtake, intake));
    up.onFalse(Commands.runOnce(intake::stop, intake));
    left.onTrue(Commands.run(intake::up, intake));

    operator.faceDown().whileTrue(IntakeCommands.shakeFeeder(intake).repeatedly());
    operator.faceDown().onFalse(IntakeCommands.defaultCommand(intake));

    operator.faceLeft().onTrue(Commands.runOnce(() -> superstructure.toggleUnjam(true)));
    operator.faceLeft().onFalse(Commands.runOnce(() -> superstructure.toggleUnjam(false)));

    operator
        .faceUp()
        .whileTrue(ShooterCommands.shootOverride(shooter, spindexer, superstructure, kicker));
    operator
        .start()
        .whileTrue(
            IntakeCommands.robotUnjam(intake, spindexer, kicker, shooter, superstructure));
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    return autoChooser.get();
  }
}
