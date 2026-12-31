# Panteras 2283 · Pretemporada 2027

[English](CLAUDE.md) · **Español**

> Traducción para personas. Claude lee [`CLAUDE.md`](CLAUDE.md), en inglés; si cambias uno, cambia el otro.

Código de robot FRC, en **dos proyectos separados** para el mismo robot. Corre Gradle desde adentro de cada uno.

| Proyecto | Controlador | Librerías |
|---|---|---|
| `AdvantageKit_TalonFXSwerveTemplate/` | roboRIO | WPILib 2026, Java 17, AdvantageKit 26 |
| `Systemcore_Playground/` | **Solo Systemcore** | WPILib 2027.1 beta, Java 25, AdvantageKit 27 |

Casi todos los archivos se llaman igual en los dos, así que **revisa en qué proyecto estás antes de editar**. Si no te dijeron cuál y no queda claro, pregunta. No copies un cambio de uno a otro sin que te lo pidan: cambian los imports, el origen de la cancha y los constructores CAN.

Responde corto, en el idioma en que te escriban.

**Antes de explorar, lee `MAP.md`**: carpetas, IDs CAN, qué clase IO usa cada modo y versiones. Los controles están en `README.md`; lo que está bloqueado en Systemcore, en `Systemcore_Playground/README.md`.

## Reglas

1. **Branch y PR.** Nunca subas directo a `main`. Un tema y un proyecto por PR, con `.github/pull_request_template.md` lleno. Ábrelo como **draft** hasta que alguien lo pruebe en el simulador. En el proyecto de roboRIO el simulador solo prueba el swerve.
2. **No corras `deploy`.** Mueve un robot real, y en un branch `event…` además hace commit de todo. Lo corre una persona junto al robot.
3. **No cambies de paso nada que mueva el robot.** IDs CAN, inversiones, PID, límites de corriente, topes, offsets y tablas de tiro solo si te lo pidieron, en su propio commit, con el valor anterior y el motivo.
4. **No inventes números.** Un valor físico sale de una medición, de CAD o del fabricante. Si es estimado, dilo en el código.
5. **Di qué no probaste.** Compilar no es simular, y simular no es probar en el robot.
6. **Repo público.** Nada de contraseñas, llaves ni datos de estudiantes.
7. **El idioma principal es inglés.** Código, comentarios, alertas, nombres de archivos, commits y PR, en inglés. La documentación va en inglés y español: cada `.md` tiene su `.es.md`, y se cambian siempre en el mismo commit. `MAP.md` y `MAP.es.md` los genera el script.

## Systemcore_Playground: 2027 no es 2026

Esta tabla es solo para el playground. Ahí no aplica lo que sabes de WPILib 2026. Ante la duda, lee el [changelog oficial](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html); casi todos los ejemplos de internet son viejos.

| 2026 | 2027 |
|---|---|
| `edu.wpi.first.…` | `org.wpilib.…` |
| Origen en la esquina azul, +X hacia rojo | Origen en el **centro**, +X hacia la pared **azul** |
| Invertir el stick en alianza **roja** | Invertirlo en alianza **azul** |
| Rojo = azul girado 180°: `(largo - x, ancho - y)` | Rojo = azul girado 180°: `(-x, -y)`. Solo si la cancha 2027 también es girada; si es de espejo, `(-x, y)`. Confírmalo tras el kickoff |
| `new TalonFX(id)`, `new SparkMax(id, tipo)` | `new TalonFX(id, CanBuses.kFeeding)`, `new SparkMax(CanBuses.kFeedingPort, id, tipo)` |
| `CommandXboxController`, `.a()`, `.pov(180)` | Aquí, `CommandGamepad`, `.faceDown()`, `.dpadDown()`. Zona muerta propia de 10%, y una diagonal de la cruceta presiona **dos** botones |
| `ChassisSpeeds.vxMetersPerSecond` | `ChassisVelocities.vx` |
| `kZero`, `kBlue`, `kForward` | `ZERO`, `BLUE`, `FORWARD` |
| `DriverStation.getAlliance()` | `MatchState.getAlliance()` |
| `teleopInit()`, `testInit()` | `teleopStart()`, `utilityStart()` |
| `new XIO() {}` | `new XIOBlank()`, que genera `@GenerateBlank` |
| `LoggedDashboardChooser` para autónomos | `OpModeChooser`: sale en la Driver Station |

## Si te piden → Haz

`🤖/` es `src/main/java/frc/robot/` dentro del proyecto que te pidieron.

| Pide | Haz |
|---|---|
| Cambiar un botón | `configureBindings()` en `RobotContainer.java` → tabla de controles de `README.md` y `README.es.md` |
| Cambiar un ID CAN | `*Constants.java` del mecanismo (swerve: `TunerConstants.java`) → `python3 tools/repo_map.py`, que avisa si el ID se repite |
| Ajustar un PID | Pasos en la [guía de ajuste](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.md); su código de prueba es de 2026. En Systemcore cambia los `import` y `SmartDashboard`, que ya no existe (publica con `Telemetry.log` y lee con `Tunables.addDouble`). Los números van en `*Constants.java`. Revisa las unidades en `*IOReal.java`: TalonFX usa rotaciones (del motor en intake y shooter, de la torreta en `Turret`) y SPARK usa RPM |
| Mecanismo nuevo | Copia la forma de `🤖/subsystems/shooter/`: `X`, `XConstants`, `XIO` con `@AutoLog` (y `@GenerateBlank` en Systemcore), `XIOReal`, `XIOSim`, y una `Alert` por motor que se active si falta → conéctalo en los tres modos de `RobotContainer.java` → `tools/repo_map.py` |
| Dato nuevo en el log | Campo en `XIOInputs` → llénalo en `XIOReal` y `XIOSim`. Un valor calculado: `@AutoLogOutput` o `Logger.recordOutput` |
| Puntería o disparo | `superstructure.java` → `ShootingPhysics.java` → `ShootingTables.java` |
| Visión | `Vision.java` decide qué acepta; `VisionIOLimelight.java` y `VisionIOPhotonVision.java` leen |
| Autónomo | `autoChooser` en `RobotContainer.java`. roboRIO: PathPlanner. Systemcore: PathPlanner no tiene versión para 2027.1, no agregues su vendordep de alpha |
| Actualizar una librería | Su `vendordeps/*.json`. En Systemcore, su `wpilibVersion` debe ser igual al `projectVersion` de `wpilib_preferences.json`, y también cambia la tabla de `Systemcore_Playground/README.md` y su `.es.md` → `tools/repo_map.py` |
| Un motor no responde | [Guía de CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md): luces, 60 Ω y partir el bus. En Systemcore cada motor tiene su alerta `Disconnected …`, con el ID en los mecanismos y el módulo en el swerve; en roboRIO solo avisan el swerve, la torreta y el flywheel derecho |
| Conceptos, cables, Systemcore | [Wiki](https://github.com/Panteras2283/2283_Wiki/tree/main/docs). Enlázala, no la copies aquí |

## Cosas que sorprenden

En los dos proyectos:

- `XIOInputsAutoLogged` y `BuildConstants` no están en el repo: los crea Gradle al compilar.
- Compilar reformatea el código (`spotlessApply`). No arregles formato a mano; revisa el diff antes del commit.
- El código usa 18 motores, justo el [límite que FIRST adelantó para 2027](https://www.firstinspires.org/community-blog/2026-event-robot-rule-preview-for-2027-season-part-1).
- `generated/TunerConstants.java` sale de Tuner X, pero `driveGains` está escalado a mano para AdvantageKit. Regenerarlo lo pierde.
- La torreta y el intake toman su posición como cero cada vez que arranca el código, y `IDLE` y `SHOOTING` se quedan prendidos al deshabilitar.
- `simMode` en `Constants.java` elige entre simular y reproducir un log.

Solo en `AdvantageKit_TalonFXSwerveTemplate`:

- `wpilib_preferences.json` todavía dice equipo 6328, el de la plantilla. No lo cambies sin que te lo pidan.
- Los mecanismos usan `XIOReal` en todos los modos: sus clases `XIOSim` existen, pero no están conectadas.
- Start siempre pone el rumbo en 0°, que en alianza roja es mirar hacia el piloto.
- `flipPoseToRed` en `Constants.java` pone en espejo las posiciones de RB y cruceta ↑, aunque la cancha 2026 es girada 180°.

Solo en `Systemcore_Playground`:

- `XIOBlank` tampoco está en el repo: lo crea `@GenerateBlank` al compilar.
- Las metas de tiro son de la cancha 2026, ya pasadas al origen de 2027.
- La Limelight 2027.0 todavía entrega posiciones con el origen viejo; `VisionIOLimelight.java` las convierte. PhotonVision ya viene en el nuevo, salvo que el coprocesador conserve una cancha subida en 2026.
- S0 de Systemcore es el mismo bus que los pines CAN de PWR/BRIDGE. Es para el PDH. Los mecanismos se reparten por función en `CanBuses.java`: S1 intake, S3 shooter y torreta, S4 kicker y spindexer. S2 queda libre.
- Los puertos de Systemcore arrancan en CAN clásico, y por eso los SPARK conviven con los Talon FX. No llames `setCANBusMode` ni `setSystemcoreCANSpeed` en un puerto con SPARK.
- Al prender, el rumbo es 0°, que en 2027 es mirar a la pared azul. En alianza azul hay que presionar Start antes de manejar.

## Antes del PR

```bash
(cd Systemcore_Playground && sh gradlew build)   # o el otro proyecto. Windows: .\gradlew build
python3 tools/repo_map.py            # actualiza MAP.md y MAP.es.md
python3 tools/repo_map.py --check    # lo mismo que corre GitHub
```
