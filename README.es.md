<div align="center">

[English](README.md) · **Español**

<img src="docs/banner.svg" alt="Panteras 2283" width="100%">

# Pretemporada 2027 · AdvantageKit

**El código de HURAKÁN en Systemcore y WPILib 2027, hecho para ver y repetir todo lo que pasó en el robot.**

[![Check](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml/badge.svg)](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/actions/workflows/check.yml)
![Systemcore](https://img.shields.io/badge/Systemcore-2027-6f42c1?style=flat-square)
![WPILib 2027.1 beta](https://img.shields.io/badge/WPILib-2027.1_beta-ac2b37?style=flat-square)
![Java 25](https://img.shields.io/badge/Java-25-f89820?style=flat-square)
![AdvantageKit 27 beta](https://img.shields.io/badge/AdvantageKit-27_beta-111?style=flat-square)
![Phoenix 6 27 beta](https://img.shields.io/badge/CTRE-Phoenix_6_27_beta-2ea44f?style=flat-square)

[🚀 Empieza](#-empieza) · [🚦 Estado](#-estado) · [🎮 Controles](#-controles) · [🧩 Cómo funciona](#-cómo-funciona) · [🤝 Manda un cambio](#-manda-un-cambio) · [🗺️ Mapa](MAP.es.md) · [📖 Wiki](https://github.com/Panteras2283/2283_Wiki)

</div>

> [!IMPORTANT]
> Este código es para **Systemcore con WPILib 2027.1 beta**. No corre en roboRIO. Todavía no se ha probado en un robot: lee [Estado](#-estado) antes de subirlo.

## 🚀 Empieza

¿Primera vez programando el robot? Ve antes a [tu primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md). Esa guía usa WPILib 2026; las dos versiones pueden estar en la misma laptop.

1. **Instala [WPILib 2027.1 beta](https://github.com/wpilibsuite/allwpilib/releases/tag/v2027.1-1.0-beta).** Trae Java 25 y su propio VS Code. Pide Windows 11, macOS 15 o más nuevo, o Ubuntu 26.04.
2. **Clona:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. No lo pongas dentro de OneDrive: ahí no compila.
3. **Abre la carpeta de adentro:** `AdvantageKit_TalonFXSwerveTemplate`. Si abres la de afuera, WPILib no la reconoce.
4. **Compila:** `Ctrl+Shift+P` (en Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simula:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, marca **Sim GUI** (aquí viene apagada) y elige **Teleoperated**. Para ver el robot, abre AdvantageScope → **File** → **Connect to Simulator** → `Odometry/Robot`. Si el teclado no lo mueve, arrastra **Keyboard 0** a **Joystick[0]** en la ventana del simulador.

> [!CAUTION]
> Sube código solo con un mentor o líder de programación presente. La primera vez, robot sobre bloques y llantas en el aire. Avisa en voz alta antes de habilitar y ten a alguien en la Driver Station: `Enter` deshabilita y la barra espaciadora es el paro de emergencia.

> [!WARNING]
> Subir código (`deploy`) desde un branch que empiece con `event` hace antes un commit automático de todos tus cambios (`eventDeploy` en `build.gradle`). Sirve para no perder nada en competencia; fuera de ahí, usa otro nombre.

<details>
<summary>📖 Palabras que vas a ver</summary>

- **Intake:** mete las piezas. **Spindexer:** las acomoda girando. **Kicker:** las empuja al shooter, que las dispara.
- **CANivore:** adaptador de CTRE que le da al swerve su propio cable CAN.
- **Firmware:** el programa que vive dentro de cada motor o sensor.
- **Log:** la grabación de todo lo que midió el robot.
- **Branch:** tu copia para trabajar. **PR:** pedir que tu cambio entre a `main`.

</details>

## 🚦 Estado

Revisado el 30 de diciembre de 2026. Todo 2027 está en beta: vuelve a revisar las versiones después del kickoff (9 de enero).

| Pieza | Versión del código | El equipo necesita |
|---|---|---|
| WPILib y GradleRIO | 2027.1-1.0-beta | Systemcore con imagen 2027.1.x y FIRST Driver Station 2027.1 |
| AdvantageKit | 27.0.0-beta-1 | AdvantageScope 27 |
| Phoenix 6 | 27.0.0-beta-1 | Firmware 27.0.x en Talon FX, CANcoder, Pigeon 2 y CANivore |
| REVLib | 2027.0.0-beta-1 | Firmware 27.0.1 en SPARK MAX y SPARK Flex |
| PhotonLib | v2027.0.0-beta-1 | La misma versión en el coprocesador. Con otra, **el código del robot se cae** |
| Limelight | incluida en WPILib | Firmware 2027.0. No subas de ahí sin revisar `VisionIOLimelight.java` |

### Lo que está bloqueado

- **Autónomos y posiciones automáticas:** PathPlanner no tiene versión para WPILib 2027.1; la última (2027.0.0-alpha-4.1) es para un alpha anterior. La lista solo trae `None` y pruebas de medición. Lo que ya había (9 posiciones y sus ganancias) sigue en el commit `e9a156a`.
- **La cancha 2027:** las metas y el tamaño son los de 2026 (REBUILT).

### Antes de moverlo por primera vez

- [ ] **Systemcore:** actualizado y con el número de equipo. La [guía de la wiki](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) lo lleva de la caja a habilitado.
- [ ] **Cableado:** mecanismos en el puerto **S1** de Systemcore y swerve en la CANivore. Si no es así, cambia `CanBuses.java`.
- [ ] **CAN:** mide 60 Ω en cada bus, con el robot apagado, y que ninguna alerta diga `Disconnected`. Si algo falta, sigue la [guía de CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md).
- [ ] **CANivore:** en `robot.local`, con **Add Package**, instala en Systemcore el paquete [`canivore-usb`](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) de CTRE.
- [ ] **Firmware:** motores y sensores de CTRE con Phoenix Tuner X Preview; los SPARK con REV Hardware Client 2.
- [ ] **Memoria USB:** ponle una a Systemcore, en formato FAT32. Sin ella no se graba nada.
- [ ] **Limelight:** al pasar a firmware 2027, cambia tú el signo de *side* y *pitch* en cada pipeline, una sola vez.
- [ ] **PhotonVision:** vuelve a importar la cancha (**2026-rebuilt-welded**, de WPILib 2027). Una guardada de 2026 trae el origen viejo.
- [ ] **Cámaras:** con el robot quieto en un lugar conocido, compara `Vision/Camera0` y `Vision/Camera1` con dónde está de verdad. Repítelo si cambias su firmware.
- [ ] **Sentido:** en bloques, revisa que el stick hacia adelante lo aleje de ti en **las dos** alianzas.
- [ ] **Torreta:** compara en AdvantageScope hacia dónde apunta antes de meter piezas.

### Los puertos CAN

Los Talon FX y los SPARK pueden ir juntos en S1 porque Systemcore arranca cada puerto en **CAN clásico**. No pases a CAN FD un puerto que tenga SPARK: primero muévelos a otro y cambia `kSparksPort`. La CANivore del swerve sí usa CAN FD, y ahí todo es de CTRE.

### Cada vez que lo prendas

- [ ] **Intake abajo y torreta al centro.** El código toma esa posición como cero; si no, se corren los topes de la torreta y las posiciones del intake.
- [ ] **Frente:** robot mirando en dirección contraria a ti y presiona **Start**. En alianza azul, sin eso maneja al revés.

### La cancha cambió de origen

WPILib 2027 pone el **(0, 0) en el centro**, con +X hacia la pared **azul**. Antes era la esquina azul, con +X hacia la roja. Un número de 2026 copiado tal cual compila, pero apunta mal.

```mermaid
flowchart LR
  R["🟥 Pared roja<br/>x = −8.27"] --- C(("0, 0")) --- A["🟦 Pared azul<br/>x = +8.27"]
```

Para pasar un punto de 2026: `x = 8.27 − x`, `y = 4.035 − y`, y al ángulo súmale 180°.

## 🎮 Controles

### 🕹️ Piloto (puerto 0)

| Botón | Qué hace |
|---|---|
| **Stick izquierdo** | Mover, relativo a la cancha |
| **Stick derecho X** | Girar |
| **A** | Llantas en X mientras lo tengas presionado |
| **Start** | Fijar el frente: ponlo mirando en dirección contraria a ti y presiona |

RB y cruceta ↑ (ir solo a una posición) están apagados hasta que salga PathPlanner 2027. B y LB tampoco hacen nada aquí, aunque [en Laguna](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md) sí.

Con los sticks, la velocidad máxima baja sola: 1.0 m/s con `SHOOTING` prendido y 3.5 m/s al meter piezas. Con **Y** del operador no baja.

### 🕹️ Operador (puerto 1)

| Botón | Qué hace |
|---|---|
| **LB** | Prende o apaga `IDLE` (la torreta apunta) |
| **RB** | Prende o apaga `SHOOTING` |
| **Stick izquierdo X** | Corregir la torreta hasta 10° en `SHOOTING`. Con más de 2° deja de meter piezas |
| **X** (mantener) | `UNJAM`: spindexer en reversa |
| **Y** (mantener) | Disparar sin esperar velocidad. No apunta: la torreta se queda donde estaba |
| **Start** (mantener) | Desatascar: shooter y kicker apagados, spindexer en reversa y sacudir el intake |
| **A** (mantener) | Sacudir el intake |
| **Cruceta ↓** (mantener) | Bajar el intake y meter piezas |
| **Cruceta ↑** (mantener) | Sacar piezas |
| **Cruceta ←** | Subir el intake. ⚠️ Baja solo al usar otro botón del intake o al volver a habilitar: manos fuera |

El código nombra los botones por posición: `faceDown` es A, `faceRight` es B, `faceLeft` es X y `faceUp` es Y. Salen de `configureBindings()` en [`RobotContainer.java`](AdvantageKit_TalonFXSwerveTemplate/src/main/java/frc/robot/RobotContainer.java).

## 🧩 Cómo funciona

El código nunca habla directo con un motor. Cada mecanismo pasa por una interfaz `IO`, y así el mismo código corre en el robot, en la computadora o repitiendo un log.

```mermaid
flowchart TD
  B["🎮 Botón o autónomo"] --> C["Comando<br/>commands/"]
  C --> S["Subsistema<br/>subsystems/"]
  S --> I{{"Interfaz IO"}}
  I -->|robot| R["IOReal<br/>motores y sensores"]
  I -->|computadora| M["IOSim<br/>física simulada"]
  I -->|log grabado| P["IOBlank<br/>repite el log"]
  S --> L[("📈 Log<br/>AdvantageScope")]
```

Qué clase usa cada mecanismo está en [MAP.es.md](MAP.es.md#qué-clase-habla-con-el-hardware-en-cada-modo). En simulación las cámaras no ven nada.

Cada motor avisa si se desconecta; los de los mecanismos, con su ID. En Elastic o AdvantageScope, abre `AdvantageKit/RealOutputs/Alerts`.

### Disparo

`superstructure.java` coordina torreta, shooter, kicker y spindexer. Si hay varios pedidos a la vez, gana el de más arriba.

```mermaid
flowchart TD
  U["🔴 UNJAM<br/>X, o spindexer atorado al disparar"] --> H["🟢 SHOOTING<br/>RB del operador"]
  H --> D["🟡 IDLE<br/>LB del operador"]
  D --> O["⚫ OFF<br/>torreta al centro, todo apagado"]
```

En `SHOOTING` solo entran piezas cuando la torreta está a menos de 2° **y** el shooter ya alcanzó su velocidad (±15%) desde que activaste el disparo.

### Dónde está cada cosa

| Quiero cambiar… | Archivo |
|---|---|
| Un botón | `RobotContainer.java` |
| Un ID CAN o un PID de mecanismo | `IntakeConstants.java`, `KickerConstants.java`, `ShooterConstants.java`, `SpindexerConstants.java`, `TurretConstants.java` |
| El puerto CAN de los mecanismos | `CanBuses.java` |
| El swerve | `TunerConstants.java`. Sale de Tuner X, pero no lo regeneres sin copiar `driveGains`: está ajustado a mano |
| Velocidad del shooter según la distancia | `ShootingTables.java` |
| Metas de tiro en la cancha | `superstructure.java` |
| Tamaño de la cancha | `FieldConstants.java` |
| Qué cámaras hay | `RobotContainer.java` |

La lista completa de motores, IDs y librerías está en [**MAP.es.md**](MAP.es.md), que se genera leyendo el código.

### Autónomo

Se elige en la **FIRST Driver Station**, ya no en el dashboard. Elige siempre uno, aunque sea `None`, que no hace nada: en simulación, sin elegir no te deja habilitar. Las del grupo **Tests: these move the robot** son para medir; no las elijas en un partido.

## 🤝 Manda un cambio

```mermaid
flowchart LR
  A["🌿 Branch<br/>o tu fork"] --> B["💻 Cambio"] --> C["🔨 Compila<br/>y simula"] --> D["📬 Draft PR"] --> E["👀 Lo revisa<br/>otra persona"] --> F["✅ main"]
```

- ¿Sin permiso en el repo? Haz un **Fork** y manda el PR desde ahí, como en [tu primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md).
- Ábrelo como **draft** y márcalo como listo cuando ya lo probaste en el simulador. Nada llega al robot sin eso.
- **Idioma:** el código, los commits y los PR van en inglés. La documentación va en inglés y español: si cambias `README.md`, cambia también `README.es.md`.
- Un tema por PR. Di qué se probó en el robot y qué no.
- GitHub compila cada PR y busca IDs CAN repetidos. Si [MAP.es.md](MAP.es.md) quedó viejo, te avisa.
- Si cambiaste IDs, archivos o librerías: `python3 tools/repo_map.py` (en Windows, `py tools/repo_map.py`).
- El repo es público: nada de contraseñas ni datos de estudiantes.

## 🤖 Para Claude

[`CLAUDE.md`](CLAUDE.md) (en español, [`CLAUDE.es.md`](CLAUDE.es.md)) tiene las reglas y dónde buscar; [`MAP.es.md`](MAP.es.md), el mapa del código.

## 📚 Más

- [Wiki del equipo](https://panteras2283.github.io/2283_Wiki/): [primer día](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/primer-dia/index.md), [CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md), [cables](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/cables/index.md), [ajustar un mecanismo](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/ajuste/index.md), [Systemcore](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) y [código de otros años](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/codigo/index.md).
- [Novedades de WPILib 2027](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html) y [sistema de coordenadas](https://docs.wpilib.org/en/latest/docs/software/basic-programming/coordinate-system.html).
- [HURAKÁN 2026](https://github.com/Panteras2283/2283_2026_Rebuilt_Laguna/tree/bf1bb334775830165524f1f95541d5f4f65d6d27/SwerveWithPathPlanner): el código con el que compitió en Laguna, para roboRIO.
- Basado en la [plantilla TalonFX Swerve de AdvantageKit](https://docs.advantagekit.org/getting-started/template-projects/talonfx-swerve-template). Licencias: [AdvantageKit](AdvantageKit_TalonFXSwerveTemplate/AdvantageKit-License.md) y [WPILib](AdvantageKit_TalonFXSwerveTemplate/WPILib-License.md).
