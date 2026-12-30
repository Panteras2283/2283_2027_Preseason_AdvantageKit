<div align="center">

**English** · [Español](README.es.md)

<img src="docs/banner.svg" alt="Panteras 2283" width="100%">

# 2027 Preseason · AdvantageKit

**HURAKÁN's code on Systemcore and WPILib 2027, built so you can watch and replay everything that happened on the robot.**

[![Check](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml/badge.svg)](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml)
![Systemcore](https://img.shields.io/badge/Systemcore-2027-6f42c1?style=flat-square)
![WPILib 2027.1 beta](https://img.shields.io/badge/WPILib-2027.1_beta-ac2b37?style=flat-square)
![Java 25](https://img.shields.io/badge/Java-25-f89820?style=flat-square)
![AdvantageKit 27 beta](https://img.shields.io/badge/AdvantageKit-27_beta-111?style=flat-square)
![Phoenix 6 27 beta](https://img.shields.io/badge/CTRE-Phoenix_6_27_beta-2ea44f?style=flat-square)

[🚀 Get started](#-get-started) · [🚦 Status](#-status) · [🎮 Controls](#-controls) · [🧩 How it works](#-how-it-works) · [🤝 Send a change](#-send-a-change) · [🗺️ Map](MAP.md) · [📖 Wiki](https://github.com/Panteras2283/2283_Wiki)

</div>

> [!IMPORTANT]
> This code is for **Systemcore with WPILib 2027.1 beta**. It does not run on a roboRIO. It has not been tested on a robot yet: read [Status](#-status) before you deploy it.

## 🚀 Get started

First time programming the robot? Go to [your first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md) first (the team wiki is in Spanish). That guide uses WPILib 2026; both versions can live on the same laptop.

1. **Install [WPILib 2027.1 beta](https://github.com/wpilibsuite/allwpilib/releases/tag/v2027.1-1.0-beta).** It brings Java 25 and its own VS Code. It needs Windows 11, macOS 15 or newer, or Ubuntu 26.04.
2. **Clone:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. Do not put it inside OneDrive: it does not build there.
3. **Open the inner folder:** `AdvantageKit_TalonFXSwerveTemplate`. If you open the outer one, WPILib does not recognize it.
4. **Build:** `Ctrl+Shift+P` (on Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simulate:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, check **Sim GUI** (it is off by default here) and pick **Teleoperated**. To see the robot, open AdvantageScope → **File** → **Connect to Simulator** → `Odometry/Robot`. If the keyboard does not move it, drag **Keyboard 0** onto **Joystick[0]** in the simulator window.

> [!CAUTION]
> Deploy only with a mentor or the programming lead present. The first time, put the robot on blocks with the wheels off the ground. Call it out loud before enabling and keep someone at the Driver Station: `Enter` disables and the space bar is the emergency stop.

> [!WARNING]
> Deploying (`deploy`) from a branch whose name starts with `event` first makes an automatic commit of all your changes (`eventDeploy` in `build.gradle`). It is there so nothing gets lost at a competition; anywhere else, use another name.

<details>
<summary>📖 Words you will see</summary>

- **Intake:** pulls the game pieces in. **Spindexer:** spins to line them up. **Kicker:** pushes them into the shooter, which fires them.
- **CANivore:** CTRE adapter that gives the swerve its own CAN wire.
- **Firmware:** the program that lives inside each motor or sensor.
- **Log:** the recording of everything the robot measured.
- **Branch:** your copy to work on. **PR:** asking for your change to go into `main`.

</details>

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

- **Autonomous and automatic positions:** PathPlanner has no version for WPILib 2027.1; the latest one (2027.0.0-alpha-4.1) is for an earlier alpha. The list only has `None` and measurement tests. What we already had (9 positions and their gains) is still in commit `e9a156a`.
- **The 2027 field:** targets and size are the 2026 ones (REBUILT).

### Before you move it for the first time

- [ ] **Systemcore:** updated and with the team number set. The [wiki guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) takes it from the box to enabled.
- [ ] **Wiring:** mechanisms on Systemcore port **S1** and swerve on the CANivore. If that is not how it is wired, change `CanBuses.java`.
- [ ] **CAN:** measure 60 Ω on each bus, with the robot off, and make sure no alert says `Disconnected`. If something is missing, follow the [CAN guide](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md).
- [ ] **CANivore:** at `robot.local`, with **Add Package**, install CTRE's [`canivore-usb`](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) package on Systemcore.
- [ ] **Firmware:** CTRE motors and sensors with Phoenix Tuner X Preview; SPARKs with REV Hardware Client 2.
- [ ] **USB drive:** put one in Systemcore, formatted as FAT32. Without it nothing gets recorded.
- [ ] **Limelight:** when you move to 2027 firmware, flip the sign of *side* and *pitch* yourself in each pipeline, only once.
- [ ] **PhotonVision:** import the field again (**2026-rebuilt-welded**, from WPILib 2027). One saved in 2026 carries the old origin.
- [ ] **Cameras:** with the robot still in a known spot, compare `Vision/Camera0` and `Vision/Camera1` with where it really is. Repeat it if you change their firmware.
- [ ] **Direction:** on blocks, check that pushing the stick forward drives it away from you on **both** alliances.
- [ ] **Turret:** compare where it points in AdvantageScope before you feed game pieces.

### The CAN ports

Talon FX and SPARK motors can share S1 because Systemcore starts every port in **classic CAN**. Do not switch a port that has SPARKs to CAN FD: move them to another one first and change `kSparksPort`. The swerve's CANivore does use CAN FD, and everything there is CTRE.

### Every time you turn it on

- [ ] **Intake down and turret centered.** The code takes that position as zero; otherwise the turret limits and the intake positions shift.
- [ ] **Heading:** robot facing away from you, then press **Start**. On the blue alliance, without this it drives backwards.

### The field origin moved

WPILib 2027 puts **(0, 0) at the center**, with +X toward the **blue** wall. It used to be the blue corner, with +X toward red. A number copied as is from 2026 compiles, but aims wrong.

```mermaid
flowchart LR
  R["🟥 Red wall<br/>x = −8.27"] --- C(("0, 0")) --- A["🟦 Blue wall<br/>x = +8.27"]
```

To convert a 2026 point: `x = 8.27 − x`, `y = 4.035 − y`, and add 180° to the angle.

## 🎮 Controls

### 🕹️ Driver (port 0)

| Button | What it does |
|---|---|
| **Left stick** | Move, relative to the field |
| **Right stick X** | Turn |
| **A** | Wheels in an X while you hold it |
| **Start** | Set the heading: face it away from you and press |

RB and D-pad ↑ (drive itself to a position) are off until PathPlanner 2027 comes out. B and LB do nothing here either, although they do [in Laguna](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md).

On the sticks, the top speed drops by itself: 1.0 m/s with `SHOOTING` on and 3.5 m/s while feeding game pieces. With the operator's **Y** it does not drop.

### 🕹️ Operator (port 1)

| Button | What it does |
|---|---|
| **LB** | Turns `IDLE` on or off (the turret aims) |
| **RB** | Turns `SHOOTING` on or off |
| **Left stick X** | Correct the turret up to 10° in `SHOOTING`. Past 2° it stops feeding game pieces |
| **X** (hold) | `UNJAM`: spindexer in reverse |
| **Y** (hold) | Shoot without waiting for speed. It does not aim: the turret stays where it was |
| **Start** (hold) | Clear a jam: shooter and kicker off, spindexer in reverse and shake the intake |
| **A** (hold) | Shake the intake |
| **D-pad ↓** (hold) | Lower the intake and pull game pieces in |
| **D-pad ↑** (hold) | Push game pieces out |
| **D-pad ←** | Raise the intake. ⚠️ It lowers by itself when you use another intake button or enable again: hands off |

The code names buttons by position: `faceDown` is A, `faceRight` is B, `faceLeft` is X and `faceUp` is Y. They come from `configureBindings()` in [`RobotContainer.java`](AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/RobotContainer.java).

## 🧩 How it works

The code never talks to a motor directly. Each mechanism goes through an `IO` interface, so the same code runs on the robot, on the computer or replaying a log.

```mermaid
flowchart TD
  B["🎮 Button or autonomous"] --> C["Command<br/>commands/"]
  C --> S["Subsystem<br/>subsystems/"]
  S --> I{{"IO interface"}}
  I -->|robot| R["IOReal<br/>motors and sensors"]
  I -->|computer| M["IOSim<br/>simulated physics"]
  I -->|recorded log| P["IOBlank<br/>replays the log"]
  S --> L[("📈 Log<br/>AdvantageScope")]
```

[MAP.md](MAP.md#which-class-talks-to-the-hardware-in-each-mode) shows which class each mechanism uses. In simulation the cameras see nothing.

Every motor warns you if it disconnects; the mechanism ones include their ID. In Elastic or AdvantageScope, open `AdvantageKit/RealOutputs/Alerts`.

### Shooting

`superstructure.java` coordinates the turret, shooter, kicker and spindexer. If there are several requests at once, the one higher up wins.

```mermaid
flowchart TD
  U["🔴 UNJAM<br/>X, or spindexer jammed while shooting"] --> H["🟢 SHOOTING<br/>operator RB"]
  H --> D["🟡 IDLE<br/>operator LB"]
  D --> O["⚫ OFF<br/>turret centered, everything off"]
```

In `SHOOTING`, game pieces only go in when the turret is within 2° **and** the shooter has reached its speed (±15%) since you turned shooting on.

### Where everything is

| I want to change… | File |
|---|---|
| A button | `RobotContainer.java` |
| A CAN ID or a mechanism PID | `IntakeConstants.java`, `KickerConstants.java`, `ShooterConstants.java`, `SpindexerConstants.java`, `TurretConstants.java` |
| The mechanisms' CAN port | `CanBuses.java` |
| The swerve | `TunerConstants.java`. It comes from Tuner X, but do not regenerate it without copying `driveGains`: it is tuned by hand |
| Shooter speed by distance | `ShootingTables.java` |
| Shooting targets on the field | `superstructure.java` |
| Field size | `FieldConstants.java` |
| Which cameras there are | `RobotContainer.java` |

The full list of motors, IDs and libraries is in [**MAP.md**](MAP.md), which is generated from the code.

### Autonomous

You pick it in the **FIRST Driver Station**, no longer in the dashboard. Always pick one, even if it is `None`, which does nothing: in simulation, it does not let you enable without a pick. The ones in the **Tests: these move the robot** group are for measuring; do not pick them in a match.

## 🤝 Send a change

```mermaid
flowchart LR
  A["🌿 Branch<br/>or your fork"] --> B["💻 Change"] --> C["🔨 Build<br/>and simulate"] --> D["📬 Draft PR"] --> E["👀 Someone else<br/>reviews it"] --> F["✅ main"]
```

- No permission on the repo? Make a **Fork** and send the PR from there, as in [your first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md).
- Open it as a **draft** and mark it ready once you have tested it in the simulator. Nothing reaches the robot without that.
- **Language:** code, commits and PRs are in English. Docs are in English and Spanish: if you change `README.md`, change `README.es.md` too.
- One topic per PR. Say what was tested on the robot and what was not.
- GitHub builds every PR and looks for repeated CAN IDs. If [MAP.md](MAP.md) is out of date, it warns you.
- If you changed IDs, files or libraries: `python3 tools/repo_map.py` (on Windows, `py tools/repo_map.py`).
- The repo is public: no passwords and no student data.

## 🤖 For Claude

[`CLAUDE.md`](CLAUDE.md) (in Spanish, [`CLAUDE.es.md`](CLAUDE.es.md)) has the rules and where to look; [`MAP.md`](MAP.md) has the map of the code.

## 📚 More

- [Team wiki](https://panteras2283.github.io/2283_Wiki/), in Spanish: [first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md), [CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md), [wiring](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/cables/index.md), [tuning a mechanism](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.md), [Systemcore](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) and [code from other years](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md).
- [What is new in WPILib 2027](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html) and its [coordinate system](https://docs.wpilib.org/en/latest/docs/software/basic-programming/coordinate-system.html).
- [HURAKÁN 2026](https://github.com/Panteras2283/2283_2026_Rebuilt_Laguna/tree/bf1bb334775830165524f1f95541d5f4f65d6d27/SwerveWithPathPlanner): the code it competed with in Laguna, for roboRIO.
- Based on the [AdvantageKit TalonFX Swerve template](https://docs.advantagekit.org/getting-started/template-projects/talonfx-swerve-template). Licenses: [AdvantageKit](AdvantageKit_TalonFXSwerveTemplate/AdvantageKit-License.md) and [WPILib](AdvantageKit_TalonFXSwerveTemplate/WPILib-License.md).
