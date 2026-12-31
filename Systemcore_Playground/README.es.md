<div align="center">

[English](README.md) · **Español**

# 🧪 Systemcore Playground

**El código de HURAKÁN en Systemcore y WPILib 2027, para probar el controlador de 2027 sin tocar el proyecto de roboRIO.**

![Systemcore only](https://img.shields.io/badge/Systemcore-only-6f42c1?style=flat-square)
![WPILib 2027.1 beta](https://img.shields.io/badge/WPILib-2027.1_beta-ac2b37?style=flat-square)
![Java 25](https://img.shields.io/badge/Java-25-f89820?style=flat-square)
![AdvantageKit 27 beta](https://img.shields.io/badge/AdvantageKit-27_beta-111?style=flat-square)
![Phoenix 6 27 beta](https://img.shields.io/badge/CTRE-Phoenix_6_27_beta-2ea44f?style=flat-square)

[⬅️ Volver al repo](../README.es.md) · [🚀 Empieza](#-empieza) · [🚦 Estado](#-estado) · [🔀 Qué es distinto](#-qué-es-distinto-del-proyecto-de-roborio) · [🗺️ Mapa](../MAP.es.md#systemcore_playground--systemcore)

</div>

> [!CAUTION]
> **Solo para Systemcore.** No corre en roboRIO: para eso, abre `AdvantageKit_TalonFXSwerveTemplate`. Todavía no se ha probado en un robot: lee [Estado](#-estado) antes de subirlo.

## 🚀 Empieza

1. **Instala [WPILib 2027.1 beta](https://github.com/wpilibsuite/allwpilib/releases/tag/v2027.1-1.0-beta).** Trae Java 25 y su propio VS Code. Pide Windows 11, macOS 15 o más nuevo, o Ubuntu 26.04.
2. **Clona:** `git clone https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit.git`. No lo pongas dentro de OneDrive: ahí no compila.
3. **Abre esta carpeta:** `Systemcore_Playground`, con el VS Code de 2027. Si abres la de afuera, WPILib no la reconoce.
4. **Compila:** `Ctrl+Shift+P` (en Mac, `Cmd+Shift+P`) → **WPILib: Build Robot Code**.
5. **Simula:** `Ctrl+Shift+P` → **WPILib: Simulate Robot Code**, marca **Sim GUI** (aquí viene apagada) elige **Teleoperated** y luego **Enable**. Para ver el robot, abre AdvantageScope → **File** → **Connect to Simulator** → `Odometry/Robot`. Si el teclado no lo mueve, arrastra **Keyboard 0** a **Joystick[0]** en la ventana del simulador.

Los avisos para subir código, los controles y cómo está organizado el código están en el [README principal](../README.es.md), que marca lo que es distinto en Systemcore.

## 🚦 Estado

Revisado el 30 de diciembre de 2026. Todo 2027 está en beta: vuelve a revisar las versiones después del kickoff (9 de enero).

| Pieza | Versión del código | Qué necesita el hardware |
|---|---|---|
| WPILib y GradleRIO | 2027.1-1.0-beta | Systemcore con imagen 2027.1.x y FIRST Driver Station 2027.1 |
| AdvantageKit | 27.0.0-beta-1 | AdvantageScope 27 |
| Phoenix 6 | 27.0.0-beta-1 | Firmware 27.0.x en Talon FX, CANcoder, Pigeon 2 y CANivore |
| REVLib | 2027.0.0-beta-1 | Firmware 27.0.1 en SPARK MAX y SPARK Flex |
| PhotonLib | v2027.0.0-beta-1 | La misma versión en el coprocesador. Con otra, **el código del robot se cae** |
| Limelight | incluida en WPILib | Firmware 2027.0. No subas de ahí sin revisar `VisionIOLimelight.java` |

### Lo que está bloqueado

- **Autónomos y posiciones automáticas:** PathPlanner no tiene versión para WPILib 2027.1; la última (2027.0.0-alpha-4.1) es para un alpha anterior. La lista solo trae `None` y pruebas de medición. Las 9 posiciones y sus ganancias siguen en el proyecto de roboRIO.
- **La cancha 2027:** las metas y el tamaño son los de 2026 (REBUILT).

### Antes de moverlo por primera vez

- [ ] **Systemcore:** actualizado y con el número de equipo. La [guía de la wiki](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) lo lleva de la caja a habilitado.
- [ ] **Cableado:** intake en el puerto **S1** de Systemcore, shooter y torreta en **S3**, kicker y spindexer en **S4**, y swerve en la CANivore. Si no es así, cambia `CanBuses.java`.
- [ ] **CAN:** mide 60 Ω en cada bus con el robot apagado. Luego préndelo y revisa que ninguna alerta diga `Disconnected`. Si algo falta, sigue la [guía de CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md).
- [ ] **CANivore:** en `robot.local`, con **Add Package**, instala en Systemcore el paquete [`canivore-usb`](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) de CTRE.
- [ ] **Firmware:** motores y sensores de CTRE con Phoenix Tuner X Preview; los SPARK con REV Hardware Client 2.
- [ ] **Memoria USB:** ponle una a Systemcore, en formato FAT32. Sin ella no hay log de AdvantageKit, solo el de CTRE.
- [ ] **Limelight:** al pasar a firmware 2027, cambia tú el signo de *side* y *pitch* en cada pipeline, una sola vez.
- [ ] **PhotonVision:** vuelve a importar la cancha (**2026-rebuilt-welded**, de WPILib 2027). Una guardada de 2026 trae el origen viejo.
- [ ] **Cámaras:** con el robot quieto en un lugar conocido, compara `Vision/Camera0` y `Vision/Camera1` con dónde está de verdad. Repítelo si cambias su firmware.
- [ ] **Sentido:** en bloques, revisa que el stick hacia adelante lo aleje de ti en **las dos** alianzas. Presiona **Start** otra vez cada que cambies de alianza.
- [ ] **Torreta:** compara en AdvantageScope hacia dónde apunta antes de meter piezas.

### Los puertos CAN

Cada grupo de mecanismos tiene su puerto, así un cable roto solo tumba a ese grupo:

| Puerto | Qué va ahí | IDs |
|---|---|---|
| S0 | PDH, y Pneumatic Hub si se usa. Es el mismo bus que los pines CAN de PWR/BRIDGE | ninguno en el código todavía |
| S1 | Intake | 23, 30, 31, 33 |
| S2 | Libre, para CAN FD o por si falla la CANivore | |
| S3 | Shooter y torreta | 27, 29, 25 |
| S4 | Kicker y spindexer, con los dos SPARK | 26, 32, 28 |
| CANivore | Swerve | 10 a 22 |

Cada puerto necesita su propio terminador de 120 Ω en la punta. Los Talon FX y los SPARK pueden ir juntos en S4 porque Systemcore arranca cada puerto en **CAN clásico**: no pases ese puerto a CAN FD. La CANivore del swerve sí usa CAN FD, y ahí todo es de CTRE.

## 🔀 Qué es distinto del proyecto de roboRIO

- **Librerías:** WPILib 2027.1, AdvantageKit 27, Phoenix 6 27, REVLib 2027 y PhotonLib 2027. Sin PathPlanner.
- **CAN:** cada motor de los mecanismos dice en qué puerto va, en `CanBuses.java`.
- **Simulación:** todos los mecanismos tienen la suya, y reproducir un log ya no crea motores reales.
- **Alertas:** cada motor de los mecanismos avisa si se desconecta, con su ID. En Elastic o AdvantageScope, abre `AdvantageKit/RealOutputs/Alerts`.
- **Botones:** el código los nombra por posición: `faceDown` es A, `faceRight` es B, `faceLeft` es X y `faceUp` es Y.

La lista completa, con los errores que se corrigieron, está en [el PR que lo agregó](https://github.com/Panteras2283/2283_2027_Preseason_AdvantageKit/pull/2). Para ver cada línea que cambió:

```bash
git diff HEAD:AdvantageKit_TalonFXSwerveTemplate HEAD:Systemcore_Playground
```

### La cancha cambió de origen

WPILib 2027 pone el **(0, 0) en el centro**, con +X hacia la pared **azul**. Antes era la esquina azul, con +X hacia la roja. Un número de 2026 copiado tal cual compila, pero apunta mal.

```mermaid
flowchart LR
  R["🟥 Pared roja<br/>x = −8.27"] --- C(("0, 0")) --- A["🟦 Pared azul<br/>x = +8.27"]
```

Para pasar un punto de 2026: `x = 8.27 − x`, `y = 4.035 − y`, y al ángulo súmale 180°.

En alianza azul maneja al revés hasta que presiones **Start** con el robot de espaldas a ti. El proyecto de roboRIO es distinto: ahí la que sale al revés es la roja, y en rojo se presiona **Start** con el robot **de frente a ti**.

### Autónomo

Se elige en la **FIRST Driver Station**, ya no en el dashboard. Elige siempre uno, aunque sea `None`, que no hace nada: en simulación, sin elegir no te deja habilitar. Los del grupo **Tests: these move the robot** son para medir; no los elijas en un partido.

## 📚 Más

- [Guía de Systemcore](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/systemcore/index.md) y [guía de CAN](https://github.com/Panteras2283/2283_Wiki/blob/main/docs/can/index.md), en la wiki del equipo.
- [Novedades de WPILib 2027](https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html) y [sistema de coordenadas](https://docs.wpilib.org/en/latest/docs/software/basic-programming/coordinate-system.html).
- Licencias: [AdvantageKit](AdvantageKit-License.md) y [WPILib](WPILib-License.md).
