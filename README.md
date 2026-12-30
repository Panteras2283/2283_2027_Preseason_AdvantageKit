<div align="center">

**English** · [Español](README.es.md)

<img src="docs/banner.svg" alt="Panteras 2283" width="100%">

# 2027 Preseason · AdvantageKit

**HURAKÁN's code, built so you can watch and replay everything that happened on the robot. In two projects: one for roboRIO and one for Systemcore.**

[![Check](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml/badge.svg)](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml)
![roboRIO WPILib 2026](https://img.shields.io/badge/roboRIO-WPILib_2026-ac2b37?style=flat-square)
![Systemcore WPILib 2027.1 beta](https://img.shields.io/badge/Systemcore-WPILib_2027.1_beta-6f42c1?style=flat-square)
![AdvantageKit](https://img.shields.io/badge/AdvantageKit-26_%7C_27_beta-111?style=flat-square)

[🧭 Which one do I open?](#-which-one-do-i-open) · [🚀 Get started](#-get-started) · [🎮 Controls](#-controls) · [🧩 How it works](#-how-it-works) · [🤝 Send a change](#-send-a-change) · [🗺️ Map](MAP.md) · [📖 Wiki](https://github.com/Panteras2283/2283_Wiki)

</div>

## 🧭 Which one do I open?

It depends on the controller on the robot.

```mermaid
flowchart LR
  Q{"Which controller<br/>does the robot have?"} -->|roboRIO| A["📁 AdvantageKit_TalonFXSwerveTemplate<br/>WPILib 2026"]
  Q -->|Systemcore| B["🧪 Systemcore_Playground<br/>WPILib 2027.1 beta"]
```

| | `AdvantageKit_TalonFXSwerveTemplate` | [`Systemcore_Playground`](Systemcore_Playground/README.md) |
|---|---|---|
| Controller | roboRIO | **Systemcore only** |
| WPILib and Java | 2026.2.1, Java 17 | 2027.1 beta, Java 25 |
| Team number | ⚠️ 6328, the template's | 2283 |
| Autonomous | PathPlanner: the template's example and 6 measurement tests | Not yet: PathPlanner has no 2027.1 version |
| Simulation | Swerve | Swerve and every mechanism |
| Field origin | Blue corner | Center |

The playground started as a copy of the roboRIO project, for the same robot and with almost the same buttons. It has not been tested on a robot yet. They are separate: a change in one does not reach the other.

> [!WARNING]
> The roboRIO project still says team **6328** in `wpilib_preferences.json`, so it looks for that team's robot when you deploy. Ask the programming lead before you do.

## 🚀 Get started

First time programming the robot? Go to [your first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.en.md) first.

**Systemcore?** Follow [the playground's guide](Systemcore_Playground/README.md#-get-started) instead: it has every step. These are for roboRIO:

1. **Install [WPILib 2026.2.1](https://github.com/wpilibsuite/allwpilib/releases/tag/v2026.2.1).** It can live on the same laptop as 2027.
2. **Clone:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. Do not put it inside OneDrive: it does not build there.
3. **Open the inner folder:** `AdvantageKit_TalonFXSwerveTemplate`, with 2026 WPILib VS Code. If you open the outer one, WPILib does not recognize it.
4. **Build:** `Ctrl+Shift+P` (on Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simulate:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, check **Sim GUI** (it is off by default here) and pick **Teleoperated**. Only the swerve is simulated.

> [!CAUTION]
> Deploy only with a mentor or the programming lead present. The first time, put the robot on blocks with the wheels off the ground. Call it out loud before enabling and keep someone at the Driver Station: `Enter` disables and the space bar is the emergency stop.

> [!WARNING]
> Deploying (`deploy`) from a branch whose name starts with `event` first makes an automatic commit of everything you changed in the repo, including the other project (`eventDeploy` in `build.gradle`). It is there so nothing gets lost at a competition; anywhere else, use another name.

### Every time the code starts

When you turn the robot on, deploy or restart the code.

- [ ] **Intake down and turret centered, before it starts.** The code takes that position as zero; otherwise the turret limits and the intake positions shift.
- [ ] **Heading:** place the robot as the driver's **Start** row says in [Controls](#-controls) and press it. Otherwise the robot drives backwards on one of the alliances.

<details>
<summary>📖 Words you will see</summary>

- **Intake:** pulls the game pieces in. **Spindexer:** spins to line them up. **Kicker:** pushes them into the shooter, which fires them.
- **CANivore:** CTRE adapter that gives the swerve its own CAN wire.
- **Firmware:** the program that lives inside each motor or sensor.
- **Log:** the recording of everything the robot measured.
- **Branch:** your copy to work on. **PR:** asking for your change to go into `main`.

</details>

## 🎮 Controls

They are the same in both projects, except where it says so.

### 🕹️ Driver (port 0)

| Button | What it does |
|---|---|
| **Left stick** | Move, relative to the field |
| **Right stick X** | Turn |
| **A** | Wheels in an X while you hold it |
| **Start** | Set the heading. Systemcore: face the robot away from you. roboRIO: face it away from you on blue and **toward you on red** |
| **RB** and **D-pad ↑** (hold) | The robot drives itself to a saved position, one per button; let go to stop. roboRIO only. ⚠️ Only with a clear field, after **Start** and with the cameras seeing tags. On red the position is mirrored, not rotated: check it first |

B and LB do nothing here, although they do [in Laguna](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.en.md).

On the sticks, the top speed drops by itself: 1.0 m/s with `SHOOTING` on and 3.5 m/s while feeding game pieces. The operator's **Y** alone does not lower it.

### 🕹️ Operator (port 1)

| Button | What it does |
|---|---|
| **LB** | Turns `IDLE` on or off (the turret aims) |
| **RB** | Turns `SHOOTING` on or off |
| **Left stick X** | Correct the turret up to 10° in `SHOOTING`. Past 2° it stops feeding game pieces |
| **X** (hold) | `UNJAM`: spindexer in reverse |
| **Y** (hold) | Shoot without waiting for speed. It does not aim: the turret stays where it was |
| **Start** (hold) | Clear a jam: spindexer in reverse and shake the intake. ⚠️ On roboRIO the shooter and kicker keep spinning if they were on; on Systemcore they stop |
| **A** (hold) | Shake the intake |
| **D-pad ↓** (hold) | Lower the intake and pull game pieces in |
| **D-pad ↑** (hold) | Push game pieces out |
| **D-pad ←** | Raise the intake. ⚠️ It lowers by itself when you press or let go of another intake button, or enable again: hands off |

> [!CAUTION]
> `IDLE` and `SHOOTING` stay on when you disable. When you enable again, the turret moves and the shooter spins, and it can shoot. Turn them off first.

They come from `configureBindings()` in `RobotContainer.java`: [roboRIO](AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/RobotContainer.java) and [Systemcore](Systemcore_Playground/src/main/java/frc/robot/RobotContainer.java).

## 🧩 How it works

The code never talks to a motor directly. Each mechanism goes through an `IO` interface, so the same code runs on the robot, on the computer or replaying a log.

```mermaid
flowchart TD
  B["🎮 Button or autonomous"] --> C["Command<br/>commands/"]
  C --> S["Subsystem<br/>subsystems/"]
  S --> I{{"IO interface"}}
  I -->|robot| R["IOReal<br/>motors and sensors"]
  I -->|computer| M["IOSim<br/>simulated physics"]
  I -->|recorded log| P["Empty IO<br/>replays the log"]
  S --> L[("📈 Log<br/>AdvantageScope")]
```

That is the goal. In the roboRIO project only the swerve does it so far: the mechanisms use `IOReal` in every mode, even in simulation.

[MAP.md](MAP.md) shows which class each mechanism uses in each project. In simulation the cameras see nothing.

### Shooting

`superstructure.java` coordinates the turret, shooter, kicker and spindexer. If there are several requests at once, the one higher up wins.

```mermaid
flowchart TD
  U["🔴 UNJAM<br/>X, or spindexer jammed while shooting"] --> H["🟢 SHOOTING<br/>operator RB"]
  H --> D["🟡 IDLE<br/>operator LB"]
  D --> O["⚫ OFF<br/>turret centered, everything off"]
```

In `SHOOTING`, game pieces only go in when the turret is within 2° **and** the shooter has reached its speed (±15%) at least once since you turned shooting on.

### Where everything is

Most files have the same name in both projects; [MAP.md](MAP.md) lists them.

| I want to change… | File |
|---|---|
| A button | `RobotContainer.java` |
| A CAN ID or a mechanism PID | `IntakeConstants.java`, `KickerConstants.java`, `ShooterConstants.java`, `SpindexerConstants.java`, `TurretConstants.java` |
| The swerve | `TunerConstants.java`. It comes from Tuner X, but do not regenerate it without copying `driveGains`: it was scaled by hand and still needs tuning |
| Shooter speed by distance | `ShootingTables.java` |
| Shooting targets on the field | `superstructure.java` |
| Which cameras there are | `RobotContainer.java` |
| Positions for RB and D-pad ↑ | `Constants.java`. roboRIO only |
| The mechanisms' CAN port | `CanBuses.java`. Systemcore only |
| Field size | roboRIO: `Constants.java`. Systemcore: `FieldConstants.java` |

The full list of motors, IDs and libraries is in [**MAP.md**](MAP.md), which is generated from the code.

## 🤝 Send a change

```mermaid
flowchart LR
  A["🌿 Branch<br/>or your fork"] --> B["💻 Change"] --> C["🔨 Build<br/>and simulate"] --> D["📬 Draft PR"] --> E["👀 Someone else<br/>reviews it"] --> F["✅ main"]
```

- No permission on the repo? Make a **Fork** and send the PR from there, as in [your first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.en.md).
- Open it as a **draft** and mark it ready once you have tested it in the simulator. Nothing reaches the robot without that. In the roboRIO project the simulator only tests the swerve: try the mechanisms on blocks, with a mentor.
- **Language:** code, commits and PRs are in English. Docs are in English and Spanish: if you change a `.md`, change its `.es.md` too.
- One topic and one project per PR. Say what was tested on the robot and what was not.
- GitHub builds both projects on every PR and looks for repeated CAN IDs in each one. If [MAP.md](MAP.md) is out of date, it warns you.
- If you changed IDs, files or libraries: `python3 tools/repo_map.py` (on Windows, `py tools/repo_map.py`).
- The repo is public: no passwords and no student data.

## 🤖 For Claude

[`CLAUDE.md`](CLAUDE.md) (in Spanish, [`CLAUDE.es.md`](CLAUDE.es.md)) has the rules and where to look; [`MAP.md`](MAP.md) has the map of the code.

## 📚 More

- [Team wiki](https://panteras2283.github.io/2283_Wiki/): [first day](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.en.md), [CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.en.md), [wiring](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/cables/index.en.md), [tuning a mechanism](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.en.md), [Systemcore](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.en.md) and [code from other years](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.en.md).
- [HURAKÁN 2026](https://github.com/Panteras2283/2283_2026_Rebuilt_Laguna/tree/bf1bb334775830165524f1f95541d5f4f65d6d27/SwerveWithPathPlanner): the code it competed with in Laguna, for roboRIO.
- Based on the [AdvantageKit TalonFX Swerve template](https://docs.advantagekit.org/getting-started/template-projects/talonfx-swerve-template). Each project carries the AdvantageKit and WPILib licenses.
