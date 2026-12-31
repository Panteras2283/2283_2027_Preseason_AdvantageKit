<div align="center">

[English](README.md) · **Español**

<img src="docs/banner.svg" alt="Panteras 2283" width="100%">

# Pretemporada 2027 · AdvantageKit

**El código de HURAKÁN, hecho para ver y reproducir todo lo que pasó en el robot. En dos proyectos: uno para roboRIO y otro para Systemcore.**

[![Check](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml/badge.svg)](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml)
![roboRIO WPILib 2026](https://img.shields.io/badge/roboRIO-WPILib_2026-ac2b37?style=flat-square)
![Systemcore WPILib 2027.1 beta](https://img.shields.io/badge/Systemcore-WPILib_2027.1_beta-6f42c1?style=flat-square)
![AdvantageKit](https://img.shields.io/badge/AdvantageKit-26_%7C_27_beta-111?style=flat-square)

[🧭 ¿Cuál abro?](#-cuál-abro) · [🚀 Empieza](#-empieza) · [🎮 Controles](#-controles) · [🧩 Cómo funciona](#-cómo-funciona) · [🤝 Manda un cambio](#-manda-un-cambio) · [🗺️ Mapa](MAP.es.md) · [📖 Wiki](https://github.com/Panteras2283/2283_Wiki)

</div>

## 🧭 ¿Cuál abro?

Depende del controlador que tenga el robot.

```mermaid
flowchart LR
  Q{"¿Qué controlador<br/>tiene el robot?"} -->|roboRIO| A["📁 AdvantageKit_TalonFXSwerveTemplate<br/>WPILib 2026"]
  Q -->|Systemcore| B["🧪 Systemcore_Playground<br/>WPILib 2027.1 beta"]
```

| | `AdvantageKit_TalonFXSwerveTemplate` | [`Systemcore_Playground`](Systemcore_Playground/README.es.md) |
|---|---|---|
| Controlador | roboRIO | **Solo Systemcore** |
| WPILib y Java | 2026.2.1, Java 17 | 2027.1 beta, Java 25 |
| Número de equipo | ⚠️ 6328, el de la plantilla | 2283 |
| Autónomos | PathPlanner: el de ejemplo de la plantilla y 6 pruebas de medición | Todavía no: PathPlanner no tiene versión 2027.1 |
| Simulación | Swerve | Swerve y todos los mecanismos |
| Origen de la cancha | Esquina azul | Centro |

El playground empezó como copia del proyecto de roboRIO, para el mismo robot y con casi los mismos botones. Todavía no se ha probado en un robot. Están separados: un cambio en uno no llega al otro.

> [!WARNING]
> El proyecto de roboRIO todavía dice equipo **6328** en `wpilib_preferences.json`, así que al subir código busca el robot de ese equipo. Pregunta al líder de programación antes de hacerlo.

## 🚀 Empieza

¿Primera vez programando el robot? Ve antes a [tu primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md).

**¿Systemcore?** Sigue mejor [la guía del playground](Systemcore_Playground/README.es.md#-empieza): trae todos los pasos. Estos son para roboRIO:

1. **Instala [WPILib 2026.2.1](https://github.com/wpilibsuite/allwpilib/releases/tag/v2026.2.1).** Puede estar en la misma laptop que la de 2027.
2. **Clona:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. No lo pongas dentro de OneDrive: ahí no compila.
3. **Abre la carpeta de adentro:** `AdvantageKit_TalonFXSwerveTemplate`, con el WPILib VS Code de 2026. Si abres la de afuera, WPILib no la reconoce.
4. **Compila:** `Ctrl+Shift+P` (en Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simula:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, marca **Sim GUI** (aquí viene apagada) y elige **Teleoperated**. Solo se simula el swerve.

> [!CAUTION]
> Sube código solo con un mentor o líder de programación presente. La primera vez, robot sobre bloques y llantas en el aire. Avisa en voz alta antes de habilitar y ten a alguien en la Driver Station: `Enter` deshabilita y la barra espaciadora es el paro de emergencia.

> [!WARNING]
> Subir código (`deploy`) desde un branch que empiece con `event` hace antes un commit automático de todo lo que cambiaste en el repo, también en el otro proyecto (`eventDeploy` en `build.gradle`). Sirve para no perder nada en competencia; fuera de ahí, usa otro nombre.

### Cada vez que arranque el código

Al prender el robot, subir código o reiniciarlo.

- [ ] **Intake abajo y torreta al centro, antes de que arranque.** El código toma esa posición como cero; si no, se corren los topes de la torreta y las posiciones del intake.
- [ ] **Frente:** pon el robot como dice el renglón **Start** del piloto en [Controles](#-controles) y presiónalo. Si no, en una de las alianzas el robot se maneja al revés.

<details>
<summary>📖 Palabras que vas a ver</summary>

- **Intake:** mete las piezas. **Spindexer:** las acomoda girando. **Kicker:** las empuja al shooter, que las dispara.
- **CANivore:** adaptador de CTRE que le da al swerve su propio cable CAN.
- **Firmware:** el programa que vive dentro de cada motor o sensor.
- **Log:** la grabación de todo lo que midió el robot.
- **Branch:** tu copia para trabajar. **PR:** pedir que tu cambio entre a `main`.

</details>

## 🎮 Controles

Son los mismos en los dos proyectos, salvo donde se indica.

### 🕹️ Piloto (puerto 0)

| Botón | Qué hace |
|---|---|
| **Stick izquierdo** | Mover, relativo a la cancha |
| **Stick derecho X** | Girar |
| **A** | Llantas en X mientras lo tengas presionado |
| **Start** | Fijar el frente. Systemcore: robot de espaldas a ti. roboRIO: de espaldas a ti en azul y **de frente a ti en rojo** |
| **RB** y **cruceta ↑** (mantener) | El robot va solo a una posición guardada, una por botón; suelta para detenerlo. Solo en roboRIO. ⚠️ Solo con la cancha libre, después de **Start** y con las cámaras viendo etiquetas. En rojo la posición sale en espejo, no girada: revísala antes |

B y LB no hacen nada aquí, aunque [en Laguna](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md) sí.

Con los sticks, la velocidad máxima baja sola: 1.0 m/s con `SHOOTING` prendido y 3.5 m/s al meter piezas. La **Y** del operador sola no la baja.

### 🕹️ Operador (puerto 1)

| Botón | Qué hace |
|---|---|
| **LB** | Prende o apaga `IDLE` (la torreta apunta) |
| **RB** | Prende o apaga `SHOOTING` |
| **Stick izquierdo X** | Corregir la torreta hasta 10° en `SHOOTING`. Con más de 2° deja de meter piezas |
| **X** (mantener) | `UNJAM`: spindexer en reversa |
| **Y** (mantener) | Disparar sin esperar velocidad. No apunta: la torreta se queda donde estaba |
| **Start** (mantener) | Desatascar: spindexer en reversa y sacudir el intake. ⚠️ En roboRIO el shooter y el kicker siguen girando si estaban prendidos; en Systemcore se apagan |
| **A** (mantener) | Sacudir el intake |
| **Cruceta ↓** (mantener) | Bajar el intake y meter piezas |
| **Cruceta ↑** (mantener) | Sacar piezas |
| **Cruceta ←** | Subir el intake. ⚠️ Baja solo al presionar o soltar otro botón del intake, o al volver a habilitar: no metas las manos |

> [!CAUTION]
> `IDLE` y `SHOOTING` se quedan prendidos al deshabilitar. Al volver a habilitar, la torreta se mueve y el shooter gira, y puede disparar. Apágalos antes.

Salen de `configureBindings()` en `RobotContainer.java`: [roboRIO](AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/RobotContainer.java) y [Systemcore](Systemcore_Playground/src/main/java/frc/robot/RobotContainer.java).

## 🧩 Cómo funciona

El código nunca habla directo con un motor. Cada mecanismo pasa por una interfaz `IO`, y así el mismo código corre en el robot, en la computadora o reproduciendo un log.

```mermaid
flowchart TD
  B["🎮 Botón o autónomo"] --> C["Comando<br/>commands/"]
  C --> S["Subsistema<br/>subsystems/"]
  S --> I{{"Interfaz IO"}}
  I -->|robot| R["IOReal<br/>motores y sensores"]
  I -->|computadora| M["IOSim<br/>física simulada"]
  I -->|log grabado| P["IO vacía<br/>reproduce el log"]
  S --> L[("📈 Log<br/>AdvantageScope")]
```

Esa es la meta. En el proyecto de roboRIO por ahora solo lo hace el swerve: los mecanismos usan `IOReal` en todos los modos, también en simulación.

Qué clase usa cada mecanismo en cada proyecto está en [MAP.es.md](MAP.es.md). En simulación las cámaras no ven nada.

### Disparo

`superstructure.java` coordina torreta, shooter, kicker y spindexer. Si hay varias peticiones a la vez, gana el de más arriba.

```mermaid
flowchart TD
  U["🔴 UNJAM<br/>X, o spindexer atorado al disparar"] --> H["🟢 SHOOTING<br/>RB del operador"]
  H --> D["🟡 IDLE<br/>LB del operador"]
  D --> O["⚫ OFF<br/>torreta al centro, todo apagado"]
```

En `SHOOTING` solo entran piezas cuando la torreta está a menos de 2° **y** el shooter ya alcanzó su velocidad (±15%) al menos una vez desde que activaste el disparo.

### Dónde está cada cosa

Casi todos los archivos se llaman igual en los dos proyectos; [MAP.es.md](MAP.es.md) los lista.

| Quiero cambiar… | Archivo |
|---|---|
| Un botón | `RobotContainer.java` |
| Un ID CAN o un PID de mecanismo | `IntakeConstants.java`, `KickerConstants.java`, `ShooterConstants.java`, `SpindexerConstants.java`, `TurretConstants.java` |
| El swerve | `TunerConstants.java`. Sale de Tuner X, pero no lo regeneres sin copiar `driveGains`: se escaló a mano y todavía falta ajustarlo |
| Velocidad del shooter según la distancia | `ShootingTables.java` |
| Metas de tiro en la cancha | `superstructure.java` |
| Qué cámaras hay | `RobotContainer.java` |
| Posiciones de RB y cruceta ↑ | `Constants.java`. Solo en roboRIO |
| El puerto CAN de los mecanismos | `CanBuses.java`. Solo en Systemcore |
| Tamaño de la cancha | roboRIO: `Constants.java`. Systemcore: `FieldConstants.java` |

La lista completa de motores, IDs y librerías está en [**MAP.es.md**](MAP.es.md), que se genera leyendo el código.

## 🤝 Manda un cambio

```mermaid
flowchart LR
  A["🌿 Branch<br/>o tu fork"] --> B["💻 Cambio"] --> C["🔨 Compila<br/>y simula"] --> D["📬 Draft PR"] --> E["👀 Lo revisa<br/>otra persona"] --> F["✅ main"]
```

- ¿Sin permiso en el repo? Haz un **Fork** y manda el PR desde ahí, como en [tu primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md).
- Ábrelo como **draft** y márcalo como listo cuando ya lo probaste en el simulador. Nada llega al robot sin eso. En el proyecto de roboRIO el simulador solo prueba el swerve: los mecanismos pruébalos en bloques, con un mentor.
- **Idioma:** el código, los commits y los PR van en inglés. La documentación va en inglés y español: si cambias un `.md`, cambia también su `.es.md`.
- Un tema y un proyecto por PR. Di qué se probó en el robot y qué no.
- GitHub compila los dos proyectos en cada PR y busca IDs CAN repetidos en cada uno. Si [MAP.es.md](MAP.es.md) quedó viejo, te avisa.
- Si cambiaste IDs, archivos o librerías: `python3 tools/repo_map.py` (en Windows, `py tools/repo_map.py`).
- El repo es público: nada de contraseñas ni datos de estudiantes.

## 🤖 Para Claude

[`CLAUDE.md`](CLAUDE.md) (en español, [`CLAUDE.es.md`](CLAUDE.es.md)) tiene las reglas y dónde buscar; [`MAP.es.md`](MAP.es.md), el mapa del código.

## 📚 Más

- [Wiki del equipo](https://panteras2283.github.io/2283_Wiki/): [primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md), [CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md), [cables](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/cables/index.md), [ajustar un mecanismo](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.md), [Systemcore](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) y [código de otros años](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md).
- [HURAKÁN 2026](https://github.com/Panteras2283/2283_2026_Rebuilt_Laguna/tree/bf1bb334775830165524f1f95541d5f4f65d6d27/SwerveWithPathPlanner): el código con el que compitió en Laguna, para roboRIO.
- Basado en la [plantilla TalonFX Swerve de AdvantageKit](https://docs.advantagekit.org/getting-started/template-projects/talonfx-swerve-template). Cada proyecto trae las licencias de AdvantageKit y WPILib.
