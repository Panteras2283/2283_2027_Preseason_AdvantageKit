<div align="center">

**English** · [Español](README.es.md)

# 🧪 Systemcore Playground

**HURAKÁN's code on Systemcore and WPILib 2027, to try out the 2027 controller without touching the roboRIO project.**

![Systemcore only](https://img.shields.io/badge/Systemcore-only-6f42c1?style=flat-square)
![WPILib 2027.1 beta](https://img.shields.io/badge/WPILib-2027.1_beta-ac2b37?style=flat-square)
![Java 25](https://img.shields.io/badge/Java-25-f89820?style=flat-square)
![AdvantageKit 27 beta](https://img.shields.io/badge/AdvantageKit-27_beta-111?style=flat-square)
![Phoenix 6 27 beta](https://img.shields.io/badge/CTRE-Phoenix_6_27_beta-2ea44f?style=flat-square)

[⬅️ Back to the repo](../README.md) · [🚀 Get started](#-get-started) · [🚦 Status](#-status) · [🔀 What is different](#-what-is-different-from-the-roborio-project) · [🗺️ Map](../MAP.md#systemcore_playground--systemcore)

</div>

> [!CAUTION]
> **Systemcore only.** It does not run on a roboRIO: for that, open `AdvantageKit_TalonFXSwerveTemplate`. It has not been tested on a robot yet: read [Status](#-status) before you deploy it.

## 🚀 Get started

1. **Install [WPILib 2027.1 beta](https://github.com/wpilibsuite/allwpilib/releases/tag/v2027.1-1.0-beta).** It brings Java 25 and its own VS Code. It needs Windows 11, macOS 15 or newer, or Ubuntu 26.04.
2. **Clone:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. Do not put it inside OneDrive: it does not build there.
3. **Open this folder:** `Systemcore_Playground`, with the 2027 VS Code. If you open the outer one, WPILib does not recognize it.
4. **Build:** `Ctrl+Shift+P` (on Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simulate:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, check **Sim GUI** (it is off by default here) pick **Teleoperated** and then **Enable**. To see the robot, open AdvantageScope → **File** → **Connect to Simulator** → `Odometry/Robot`. If the keyboard does not move it, drag **Keyboard 0** onto **Joystick[0]** in the simulator window.

The deploy warnings, the controls and how the code is organized are in the [main README](../README.md), which marks what is different on Systemcore.

## 🚦 Status

Checked on December 30, 2026. Everything 2027 is in beta: check the versions again after kickoff (January 9).

| Part | Version in the code | What the hardware needs |
|---|---|---|
| WPILib and GradleRIO | 2027.1-1.0-beta | Systemcore with a 2027.1.x image and FIRST Driver Station 2027.1 |
| AdvantageKit | 27.0.0-beta-1 | AdvantageScope 27 |
| Phoenix 6 | 27.0.0-beta-1 | Firmware 27.0.x on Talon FX, CANcoder, Pigeon 2 and CANivore |
| REVLib | 2027.0.0-beta-1 | Firmware 27.0.1 on SPARK MAX and SPARK Flex |
| PhotonLib | v2027.0.0-beta-1 | The same version on the coprocessor. With a different one, **the robot code crashes** |
| Limelight | bundled with WPILib | Firmware 2027.0. Do not go past it without checking `VisionIOLimelight.java` |

### What is blocked

- **Autonomous and automatic positions:** PathPlanner has no version for WPILib 2027.1; the latest one (2027.0.0-alpha-4.1) is for an earlier alpha. The list only has `None` and measurement tests. The 9 positions and their gains are still in the roboRIO project.
- **The 2027 field:** targets and size are the 2026 ones (REBUILT).

### Before you move it for the first time

- [ ] **Systemcore:** updated and with the team number set. The [wiki guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.en.md) takes it from the box to enabled.
- [ ] **Wiring:** intake on Systemcore port **S1**, shooter and turret on **S3**, kicker and spindexer on **S4**, and swerve on the CANivore. If that is not how it is wired, change `CanBuses.java`.
- [ ] **CAN:** measure 60 Ω on each bus with the robot off. Then turn it on and make sure no alert says `Disconnected`. If something is missing, follow the [CAN guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.en.md).
- [ ] **CANivore:** at `robot.local`, with **Add Package**, install CTRE's [`canivore-usb`](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) package on Systemcore.
- [ ] **Firmware:** CTRE motors and sensors with Phoenix Tuner X Preview; SPARKs with REV Hardware Client 2.
- [ ] **USB drive:** put one in Systemcore, formatted as FAT32. Without it there is no AdvantageKit log, only CTRE's.
- [ ] **Limelight:** when you move to 2027 firmware, flip the sign of *side* and *pitch* yourself in each pipeline, only once.
- [ ] **PhotonVision:** import the field again (**2026-rebuilt-welded**, from WPILib 2027). One saved in 2026 carries the old origin.
- [ ] **Cameras:** with the robot still in a known spot, compare `Vision/Camera0` and `Vision/Camera1` with where it really is. Repeat it if you change their firmware.
- [ ] **Direction:** on blocks, check that pushing the stick forward drives it away from you on **both** alliances. Press **Start** again each time you change alliance.
- [ ] **Turret:** compare where it points in AdvantageScope before you feed game pieces.

### The CAN ports

Each group of mechanisms has its own port, so a broken wire only takes down that group:

| Port | What goes there | IDs |
|---|---|---|
| S0 | PDH, and Pneumatic Hub if used. Same bus as the CAN pins on PWR/BRIDGE | none in the code yet |
| S1 | Intake | 23, 30, 31, 33 |
| S2 | Free, for CAN FD or if the CANivore fails | |
| S3 | Shooter and turret | 27, 29, 25 |
| S4 | Kicker and spindexer, with both SPARKs | 26, 32, 28 |
| CANivore | Swerve | 10 to 22 |

Each port needs its own 120 Ω terminator at the far end. Talon FX and SPARK motors can share S4 because Systemcore starts every port in **classic CAN**: do not switch that port to CAN FD. The swerve's CANivore does use CAN FD, and everything there is CTRE.

## 🔀 What is different from the roboRIO project

- **Libraries:** WPILib 2027.1, AdvantageKit 27, Phoenix 6 27, REVLib 2027 and PhotonLib 2027. No PathPlanner.
- **CAN:** each mechanism motor says which port it is on, in `CanBuses.java`.
- **Simulation:** every mechanism has one, and log replay no longer creates real motors.
- **Alerts:** each mechanism motor warns you if it disconnects, with its ID. In Elastic or AdvantageScope, open `AdvantageKit/RealOutputs/Alerts`.
- **Buttons:** the code names them by position: `faceDown` is A, `faceRight` is B, `faceLeft` is X and `faceUp` is Y.

The full list, with the bugs that were fixed, is in [the PR that added it](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/pull/2). To see every line that changed:

```bash
git diff HEAD:AdvantageKit_TalonFXSwerveTemplate HEAD:Systemcore_Playground
```

### The field origin moved

WPILib 2027 puts **(0, 0) at the center**, with +X toward the **blue** wall. It used to be the blue corner, with +X toward red. A number copied as is from 2026 compiles, but aims wrong.

```mermaid
flowchart LR
  R["🟥 Red wall<br/>x = −8.27"] --- C(("0, 0")) --- A["🟦 Blue wall<br/>x = +8.27"]
```

To convert a 2026 point: `x = 8.27 − x`, `y = 4.035 − y`, and add 180° to the angle.

On the blue alliance it drives backwards until you press **Start** with the robot facing away from you. The roboRIO project is different: there the reversed one is red, and on red you press **Start** with the robot facing **toward you**.

### Autonomous

You pick it in the **FIRST Driver Station**, no longer in the dashboard. Always pick one, even if it is `None`, which does nothing: in simulation you cannot enable until you pick one. The ones in the **Tests: these move the robot** group are for measuring; do not pick them in a match.

## 📚 More

- [Systemcore guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.en.md) and [CAN guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.en.md), in the team wiki.
- [What is new in WPILib 2027](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html) and its [coordinate system](https://docs.wpilib.org/en/latest/docs/software/basic-programming/coordinate-system.html).
- Licenses: [AdvantageKit](AdvantageKit-License.md) and [WPILib](WPILib-License.md).
