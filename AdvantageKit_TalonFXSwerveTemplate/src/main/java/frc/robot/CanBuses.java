// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.ctre.phoenix6.CANBus;
import org.wpilib.hardware.bus.CANPort;

/**
 * The CAN buses the mechanisms (intake, kicker, shooter, spindexer, turret) hang from.
 *
 * <p>Systemcore has five ports, S0 to S4, and 2027 vendor classes need the port as well as the ID.
 * Change them here if the harness is plugged somewhere else. S0 is avoided because it is the same
 * bus as the CAN pins on the PWR/BRIDGE connector. The swerve is not here: it stays on the CANivore
 * named in {@code TunerConstants}.
 *
 * <p>TalonFX and SPARK can share a port because Systemcore buses start on classic CAN every boot.
 * Do not switch a port with SPARKs to CAN FD ({@code RobotController.setCANBusMode} or CTRE's
 * {@code CANBus.setSystemcoreCANSpeed}): give the SPARKs their own port first.
 */
public final class CanBuses {
  /** TalonFX motors of the mechanisms. */
  public static final CANPort kMechanismsPort = CANPort.CAN_S1;

  public static final CANBus kMechanisms = new CANBus(kMechanismsPort);

  /** SPARK MAX and SPARK Flex: kicker roller and spindexer. */
  public static final CANPort kSparksPort = CANPort.CAN_S1;

  private CanBuses() {}
}
