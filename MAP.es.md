# 🗺️ Mapa del repo

[English](MAP.md) · **Español**

> Generado por `python3 tools/repo_map.py`. No lo edites a mano: cambia el código y vuelve a correrlo.

## Carpetas

`🤖/` es `AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/` y `📦/` es `AdvantageKit_TalonFXSwerveTemplate/`.

| Carpeta | Archivos |
|---|---|
| raíz | .gitattributes, CLAUDE.es.md, CLAUDE.md, MAP.es.md, MAP.md, README.es.md, README.md |
| `.github/` | pull_request_template.md |
| `.github/workflows/` | check.yml |
| `📦/` | .gitignore, AdvantageKit-License.md, AdvantageScope Swerve Calibration.json, WPILib-License.md, build.gradle, gradlew, gradlew.bat, settings.gradle, simgui-ds.json |
| `📦/.vscode/` | extensions.json, launch.json, settings.json |
| `📦/.wpilib/` | wpilib_preferences.json |
| `📦/gradle/wrapper/` | gradle-wrapper.jar, gradle-wrapper.properties |
| `📦/src/main/deploy/pathplanner/` | settings.json |
| `🤖/` | CanBuses.java, Constants.java, FieldConstants.java, Main.java, Robot.java, RobotContainer.java |
| `🤖/commands/` | DriveCommands.java, IntakeCommands.java, ShooterCommands.java |
| `🤖/generated/` | TunerConstants.java |
| `🤖/subsystems/Intake/` | Intake.java, IntakeConstants.java, IntakeIO.java, IntakeIOReal.java, IntakeIOSim.java |
| `🤖/subsystems/drive/` | Drive.java, GyroIO.java, GyroIOPigeon2.java, Module.java, ModuleIO.java, ModuleIOSim.java, ModuleIOTalonFX.java, PhoenixOdometryThread.java |
| `🤖/subsystems/kicker/` | Kicker.java, KickerConstants.java, KickerIO.java, KickerIOReal.java, KickerIOSim.java |
| `🤖/subsystems/shooter/` | Shooter.java, ShooterConstants.java, ShooterIO.java, ShooterIOReal.java, ShooterIOSim.java |
| `🤖/subsystems/spindexer/` | Spindexer.java, SpindexerConstants.java, SpindexerIO.java, SpindexerIOReal.java, SpindexerIOSim.java |
| `🤖/subsystems/superstructure/` | superstructure.java |
| `🤖/subsystems/turret/` | Turret.java, TurretConstants.java, TurretIO.java, TurretIOReal.java, TurretIOSim.java |
| `🤖/subsystems/vision/` | Vision.java, VisionIO.java, VisionIOLimelight.java, VisionIOPhotonVision.java |
| `🤖/util/` | OpModeChooser.java, PhoenixUtil.java, ShootingPhysics.java, ShootingTables.java |
| `📦/vendordeps/` | AdvantageKit.json, AprilTag.json, CameraServer.json, CommandsV2.json, Phoenix6.json, REVLib.json, photonlib.json |
| `docs/` | banner.svg |
| `tools/` | repo_map.py |

## Qué clase habla con el hardware en cada modo

Sale del `switch` de `RobotContainer.java`. Las `…Blank` no hacen nada; las genera AdvantageKit al compilar.

| Subsistema | REAL | SIM | REPLAY |
|---|---|---|---|
| Drive | ModuleIOTalonFX | ModuleIOSim | ModuleIOBlank |
| Intake | IntakeIOReal | IntakeIOSim | IntakeIOBlank |
| Kicker | KickerIOReal | KickerIOSim | KickerIOBlank |
| Shooter | ShooterIOReal | ShooterIOSim | ShooterIOBlank |
| Spindexer | SpindexerIOReal | SpindexerIOSim | SpindexerIOBlank |
| Turret | TurretIOReal | TurretIOSim | TurretIOBlank |

## IDs CAN

**18 motores** y 5 sensores.

El nombre de la CANivore se cambia en `TunerConstants.java` y los puertos de los mecanismos en `CanBuses.java`.

### CANivore · Drivetrain

IDs en `TunerConstants.java`.

| ID | Equipo | Función |
|--:|---|---|
| 10 | TalonFX | Swerve FrontLeft DriveMotor |
| 11 | TalonFX | Swerve FrontLeft SteerMotor |
| 12 | TalonFX | Swerve FrontRight SteerMotor |
| 13 | TalonFX | Swerve FrontRight DriveMotor |
| 14 | TalonFX | Swerve BackLeft SteerMotor |
| 15 | TalonFX | Swerve BackLeft DriveMotor |
| 16 | TalonFX | Swerve BackRight DriveMotor |
| 17 | TalonFX | Swerve BackRight SteerMotor |
| 18 | CANcoder | Swerve BackLeft Encoder |
| 19 | CANcoder | Swerve BackRight Encoder |
| 20 | CANcoder | Swerve FrontLeft Encoder |
| 21 | CANcoder | Swerve FrontRight Encoder |
| 22 | Pigeon2 | Giroscopio |

### Mecanismos · Systemcore S1

IDs en `IntakeConstants.java`, `TurretConstants.java`, `KickerConstants.java`, `ShooterConstants.java`, `SpindexerConstants.java`.

| ID | Equipo | Función |
|--:|---|---|
| 23 | TalonFX | Intake PivotLeft |
| 25 | TalonFX | Turret |
| 26 | TalonFX | Kicker |
| 27 | TalonFX | Shooter FlywheelRight |
| 28 | SparkFlex | Spindexer |
| 29 | TalonFX | Shooter FlywheelLeft |
| 30 | TalonFX | Intake PivotRight |
| 31 | TalonFX | Intake FeederRight |
| 32 | SparkMax | Kicker Roller |
| 33 | TalonFX | Intake FeederLeft |

## Librerías

| Librería | Versión |
|---|---|
| WPILib (GradleRIO) | 2027.1-1.0-beta |
| AdvantageKit | 27.0.0-beta-1 |
| AprilTag | incluida en WPILib |
| CameraServer | incluida en WPILib |
| Commands V2 | incluida en WPILib |
| CTRE-Phoenix (v6) | 27.0.0-beta-1 |
| REVLib | 2027.0.0-beta-1 |
| photonlib | v2027.0.0-beta-1 |
