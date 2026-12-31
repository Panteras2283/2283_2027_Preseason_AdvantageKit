// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.ctre.phoenix6.CANBus;
import org.wpilib.hardware.bus.CANPort;

/**
 * The Systemcore CAN port each group of mechanisms hangs from.
 *
 * <p>Systemcore has five separate ports, S0 to S4, and 2027 vendor classes need the port as well as
 * the ID. They are split by job, so a broken wire only takes down the devices on its own port:
 *
 * <ul>
 *   <li>S0: power distribution, and the Pneumatic Hub if there is one. It is the same bus as the CAN
 *       pins on the PWR/BRIDGE connector. No code uses it yet.
 *   <li>S1: intake.
 *   <li>S2: free. It is the only port where CTRE offers CAN FD, still experimental.
 *   <li>S3: shooter and turret.
 *   <li>S4: kicker and spindexer, with both SPARKs.
 * </ul>
 *
 * <p>Change them here if the harness is plugged somewhere else. The swerve is not here: it stays on
 * the CANivore named in {@code TunerConstants}. The map of the whole robot is in the team wiki.
 *
 * <p>TalonFX and SPARK can share S4 because Systemcore buses start on classic CAN every boot. Do not
 * switch a port with SPARKs to CAN FD ({@code RobotController.setCANBusMode} or CTRE's {@code
 * CANBus.setSystemcoreCANSpeed}).
 */
public final class CanBuses {
  /** Intake pivots and rollers. */
  public static final CANPort kIntakePort = CANPort.CAN_S1;

  public static final CANBus kIntake = new CANBus(kIntakePort);

  /** Shooter flywheels and turret. */
  public static final CANPort kAimingPort = CANPort.CAN_S3;

  public static final CANBus kAiming = new CANBus(kAimingPort);

  /** Kicker and spindexer. SPARK MAX and SPARK Flex take the port, TalonFX takes the bus. */
  public static final CANPort kFeedingPort = CANPort.CAN_S4;

  public static final CANBus kFeeding = new CANBus(kFeedingPort);

  private CanBuses() {}
}
