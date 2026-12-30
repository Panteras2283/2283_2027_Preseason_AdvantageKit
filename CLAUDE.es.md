# Panteras 2283 · Pretemporada 2027

[English](CLAUDE.md) · **Español**

> Traducción para personas. Claude lee [`CLAUDE.md`](CLAUDE.md), en inglés; si cambias uno, cambia el otro.

Código de robot FRC para **Systemcore**: WPILib 2027.1 beta, Java 25, AdvantageKit 27, Commands v2. No es roboRIO. El proyecto está en `AdvantageKit_TalonFXSwerveTemplate/`; corre Gradle desde ahí. Responde corto, en el idioma en que te escriban.

**Antes de explorar, lee `MAP.md`**: carpetas, IDs CAN, qué clase IO usa cada modo y versiones. Los controles, versiones y lo que está bloqueado están en `README.md`.

## Reglas

1. **Branch y PR.** Nunca subas directo a `main`. Un tema por PR, con `.github/pull_request_template.md` lleno. Ábrelo como **draft** hasta que alguien lo pruebe en el simulador.
2. **No corras `deploy`.** Mueve un robot real, y en un branch `event…` además hace commit de todo. Lo corre una persona junto al robot.
3. **Lo que mueve el robot no se cambia de paso.** IDs CAN, inversiones, PID, límites de corriente, topes, offsets y tablas de tiro solo si te lo pidieron, en su propio commit, con el valor anterior y el motivo.
4. **No inventes números.** Un valor físico sale de una medición, de CAD o del fabricante. Si es estimado, dilo en el código.
5. **Di qué no probaste.** Compilar no es simular, y simular no es probar en el robot.
6. **Repo público.** Nada de contraseñas, llaves ni datos de estudiantes.
7. **El idioma principal es inglés.** Código, comentarios, alertas, nombres de archivos, commits y PR, en inglés. La documentación va en inglés y español: `README.md` y `README.es.md`, `CLAUDE.md` y `CLAUDE.es.md`, siempre en el mismo commit. `MAP.md` y `MAP.es.md` los genera el script.

## 2027 no es 2026

Lo que sabes de WPILib 2026 ya no aplica. Ante la duda, lee el [changelog oficial](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html); casi todos los ejemplos de internet son viejos.

| 2026 | 2027 |
|---|---|
| `edu.wpi.first.…` | `org.wpilib.…` |
| Origen en la esquina azul, +X hacia rojo | Origen en el **centro**, +X hacia la pared **azul** |
| Invertir el stick en alianza **roja** | Invertirlo en alianza **azul** |
| Rojo = azul girado 180°: `(largo - x, ancho - y)` | Rojo = azul girado 180°: `(-x, -y)`. Solo si la cancha 2027 también es girada; si es de espejo, `(-x, y)`. Confírmalo tras el kickoff |
| `new TalonFX(id)`, `new SparkMax(id, tipo)` | `new TalonFX(id, CanBuses.kMechanisms)`, `new SparkMax(CanBuses.kSparksPort, id, tipo)` |
| `CommandXboxController`, `.a()`, `.pov(180)` | Aquí, `CommandGamepad`, `.faceDown()`, `.dpadDown()`. Zona muerta propia de 10%, y una diagonal de la cruceta presiona **dos** botones |
| `ChassisSpeeds.vxMetersPerSecond` | `ChassisVelocities.vx` |
| `kZero`, `kBlue`, `kForward` | `ZERO`, `BLUE`, `FORWARD` |
| `DriverStation.getAlliance()` | `MatchState.getAlliance()` |
| `teleopInit()`, `testInit()` | `teleopStart()`, `utilityStart()` |
| `new XIO() {}` | `new XIOBlank()`, que genera `@GenerateBlank` |
| `LoggedDashboardChooser` para autónomos | `OpModeChooser`: sale en la Driver Station |

## Pide → Haz

`🤖/` es `AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/`.

| Pide | Haz |
|---|---|
| Cambiar un botón | `configureBindings()` en `RobotContainer.java` → tabla de controles de `README.md` y `README.es.md` |
| Cambiar un ID CAN | `*Constants.java` del mecanismo (swerve: `TunerConstants.java`) → `python3 tools/repo_map.py`, que avisa si el ID se repite |
| Ajustar un PID | Pasos en la [guía de ajuste](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.md); su código de prueba es de 2026: cambia los `import` y `SmartDashboard`, que ya no existe (publica con `Telemetry.log` y lee con `Tunables.addDouble`). Los números van en `*Constants.java`. Revisa las unidades en `*IOReal.java`: TalonFX usa rotaciones (del motor en intake y shooter, de la torreta en `Turret`) y SPARK usa RPM |
| Mecanismo nuevo | Copia la forma de `🤖/subsystems/shooter/`: `X`, `XConstants`, `XIO` con `@AutoLog` y `@GenerateBlank`, `XIOReal`, `XIOSim`, y una `Alert` por motor que se active si falta → conéctalo en los tres modos de `RobotContainer.java` → `tools/repo_map.py` |
| Dato nuevo en el log | Campo en `XIOInputs` → llénalo en `XIOReal` y `XIOSim`. Un valor calculado: `@AutoLogOutput` o `Logger.recordOutput` |
| Puntería o disparo | `superstructure.java` → `ShootingPhysics.java` → `ShootingTables.java` |
| Visión | `Vision.java` decide qué acepta; `VisionIOLimelight.java` y `VisionIOPhotonVision.java` leen |
| Autónomo | `autoChooser` en `RobotContainer.java`. PathPlanner no tiene versión para 2027.1: no agregues su vendordep de alpha |
| Actualizar una librería | El `wpilibVersion` de su `vendordeps/*.json` debe ser igual al `projectVersion` de `wpilib_preferences.json` → tabla de `README.md` y `README.es.md` → `tools/repo_map.py` |
| Un motor no responde | [Guía de CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md): luces, 60 Ω y partir el bus. La alerta `Disconnected …` trae el ID en los mecanismos y el módulo en el swerve |
| Conceptos, cables, Systemcore | [Wiki](https://github.com/Panteras2283/2283_Wiki/tree/main/docs). Enlázala, no la copies aquí |

## Cosas que sorprenden

- `XIOInputsAutoLogged`, `XIOBlank` y `BuildConstants` no están en el repo: los crea Gradle al compilar.
- Compilar reformatea el código (`spotlessApply`). No arregles formato a mano; revisa el diff antes del commit.
- Las metas de tiro son de la cancha 2026, ya pasadas al origen de 2027.
- La Limelight 2027.0 todavía entrega posiciones con el origen viejo; `VisionIOLimelight.java` las convierte. PhotonVision ya viene en el nuevo, salvo que el coprocesador conserve una cancha subida en 2026.
- S0 de Systemcore es el mismo bus que los pines CAN de PWR/BRIDGE. Por eso los mecanismos van en S1.
- Los puertos de Systemcore arrancan en CAN clásico, y por eso los SPARK conviven con los Talon FX. No llames `setCANBusMode` ni `setSystemcoreCANSpeed` en un puerto con SPARK.
- El código usa 18 motores, justo el [límite que FIRST adelantó para 2027](https://www.firstinspires.org/community-blog/2026-event-robot-rule-preview-for-2027-season-part-1).
- `generated/TunerConstants.java` sale de Tuner X, pero `driveGains` está escalado a mano para AdvantageKit. Regenerarlo lo pierde.
- Al prender, el rumbo es 0°, que en 2027 es mirar a la pared azul. En alianza azul hay que presionar Start antes de manejar.
- `simMode` en `Constants.java` elige entre simular y repetir un log.

## Antes del PR

```bash
(cd AdvantageKit_TalonFXSwerveTemplate && sh gradlew build)   # Windows: .\gradlew build
python3 tools/repo_map.py            # actualiza MAP.md y MAP.es.md
python3 tools/repo_map.py --check    # lo mismo que corre GitHub
```
