#!/usr/bin/env python3
"""Genera MAPA.md leyendo el código, y revisa que la documentación no mienta.

  python3 tools/mapa.py            escribe MAPA.md
  python3 tools/mapa.py --revisa   no escribe nada; es lo que corre GitHub en cada PR

--revisa falla si hay un ID CAN repetido en un mismo bus, si no encuentra la constante de un ID
o si README.md, CLAUDE.md o la plantilla de PR citan un archivo que no existe.
Solo avisa, sin fallar, si MAPA.md está viejo o si hay algo del código que no entendió.
Solo usa la biblioteca estándar de Python 3.9 o superior. No toca el código del robot.
"""

import json
import os
import re
import subprocess
import sys
from collections import Counter
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
PROYECTO = "AdvantageKit_TalonFXSwerveTemplate"
JAVA = f"{PROYECTO}/src/main/java/frc/robot"
SUBS = f"{JAVA}/subsystems"
TUNER = f"{JAVA}/generated/TunerConstants.java"
BUSES = f"{JAVA}/CanBuses.java"
CONTENEDOR = f"{JAVA}/RobotContainer.java"
DOCS = ["README.md", "CLAUDE.md", ".github/pull_request_template.md"]

MOTORES = {"TalonFX", "TalonFXS", "SparkMax", "SparkFlex"}
MODOS = [("REAL", r"case REAL\s*->"), ("SIM", r"case SIM\s*->"), ("REPLAY", r"default\s*->")]


def lee(ruta):
    return (RAIZ / ruta).read_text(encoding="utf-8", errors="replace")


def sin_comentarios(texto):
    # Las cadenas van primero: así "http://..." no es comentario, ni "/*" dentro de // abre uno.
    patron = r'"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*.*?\*/'
    return re.sub(patron, lambda m: m[0] if m[0][0] == '"' else " ", texto, flags=re.S)


def archivos():
    """Archivos versionados, más el código nuevo que falte agregar. No salen build/ ni logs."""
    def git(*opciones):
        salida = subprocess.run(
            ["git", "ls-files", "-z", *opciones],
            cwd=RAIZ, capture_output=True, text=True, encoding="utf-8", check=True,
        ).stdout
        return {a for a in salida.split("\0") if a and (RAIZ / a).is_file()}

    # Sin versionar solo cuenta el código: un .DS_Store o unas notas no llegan a GitHub.
    codigo = (f"{PROYECTO}/src/", f"{PROYECTO}/vendordeps/")
    nuevos = {a for a in git("-o", "--exclude-standard") if a.startswith(codigo)}
    return sorted(git("-c") | nuevos)


def constantes_int(texto):
    return {n: int(v) for n, v in re.findall(r"\bint\s+(\w+)\s*=\s*(\d+)\s*;", texto)}


AVISOS = []  # cosas que el script no entendió pero no son un error de quien manda el PR


class NoLeido(Exception):
    """El código cambió de forma y este script ya no lo entiende: hay que actualizar el script."""


def busca_id(ids, nombre, origen):
    if nombre not in ids:
        raise NoLeido(f"no encontré `int {nombre} = número;` en {origen}")
    return ids[nombre]


def buses_mecanismos():
    """{"CanBuses.kSparksPort": "Systemcore S1", …}: a qué puerto de Systemcore va cada bus."""
    codigo = sin_comentarios(lee(BUSES))
    puertos, buses = {}, {}
    patron = r"(CANPort|CANBus)\s+(\w+)\s*=\s*(?:new CANBus\(\s*)?((?:CANPort\.CAN_)?\w+)\s*\)?\s*;"
    for tipo, nombre, valor in re.findall(patron, codigo):
        bus = f"Systemcore {valor[12:]}" if valor.startswith("CANPort.CAN_") else puertos.get(valor)
        if bus:
            (puertos if tipo == "CANPort" else buses)[nombre] = bus
    if not puertos or not buses:
        raise NoLeido(f"no encontré los puertos `CANPort.CAN_…` en {BUSES}")
    return {f"CanBuses.{n}": b for n, b in {**puertos, **buses}.items()}


def dispositivos(lista):
    """[(bus, id, dispositivo, función, archivo)] de todo lo que está en CAN."""
    filas = []

    tuner = sin_comentarios(lee(TUNER))
    bus = re.search(r'new CANBus\(\s*"([^"]+)"', tuner)
    bus = bus.group(1) if bus else "?"
    ids = constantes_int(tuner)
    for modulo in ("FrontLeft", "FrontRight", "BackLeft", "BackRight"):
        for pieza, equipo in (
            ("DriveMotor", "TalonFX"), ("SteerMotor", "TalonFX"), ("Encoder", "CANcoder")
        ):
            filas.append((bus, busca_id(ids, f"k{modulo}{pieza}Id", TUNER), equipo, f"Swerve {modulo} {pieza}", TUNER))
    filas.append((bus, busca_id(ids, "kPigeonId", TUNER), "Pigeon2", "Giroscopio", TUNER))

    # En 2027 el bus va explícito. CTRE: new TalonFX(ID, bus). REV: new SparkMax(puerto, ID, tipo).
    patron = re.compile(
        r"new (TalonFXS?|SparkMax|SparkFlex|CANcoder|CANdi|CANdle|CANrange|Pigeon2)"
        r"\(\s*([^,()]+?)\s*(?:,\s*([^,()]+?)\s*)?[,)]"
    )
    buses = {**buses_mecanismos(), "TunerConstants.kCANBus": bus}
    visto = {}
    for archivo in lista:
        # drive/ y generated/ salen de TunerConstants, arriba
        if not (archivo.startswith(f"{JAVA}/") and archivo.endswith(".java")) or archivo.startswith(
            (f"{SUBS}/drive/", f"{JAVA}/generated/")
        ):
            continue
        for equipo, arg, en in patron.findall(sin_comentarios(lee(archivo))):
            if equipo.startswith("Spark"):
                arg, en = en, arg
            partes = re.fullmatch(r"(?:\w+\.)*(\w+Constants)\.(\w+)", arg)
            clase, constante = partes.groups() if partes else ("", "")
            origen = next((a for a in lista if a.endswith(f"/{clase}.java")), None)
            if arg.isdigit():  # ID escrito a mano: se lista igual, para detectar choques
                en_bus = buses.get(en) or en.strip('"') or "?"
                filas.append((en_bus, int(arg), equipo, "⚠️ ID escrito a mano", archivo))
                AVISOS.append(f"{Path(archivo).name}: pasa el ID {arg} a su archivo de constantes")
                continue
            if not origen:
                AVISOS.append(f"{Path(archivo).name}: no sé qué ID es `new {equipo}({arg})`; no sale en MAPA.md")
                continue
            # Dos versiones de IO del mismo mecanismo (IOReal, IOTalonFX) usan el mismo motor
            if visto.setdefault((Path(archivo).parent, clase, constante), archivo) != archivo:
                continue
            en_bus = buses.get(en)
            if not en_bus:
                en_bus = en.strip('"') or "?"
                AVISOS.append(f"{Path(archivo).name}: `new {equipo}({arg})` no usa CanBuses.java ni TunerConstants")
            numero = busca_id(constantes_int(sin_comentarios(lee(origen))), constante, origen)
            sistema = clase.removesuffix("Constants")
            pieza = re.sub(r"(motor)?id$", "", constante, flags=re.I)
            funcion = sistema if pieza in ("", sistema) else f"{sistema} {pieza}"
            filas.append((en_bus, numero, equipo, funcion, origen))
    return sorted(filas)


def repetidos(filas):
    # El fabricante y el tipo de equipo son parte de la dirección CAN: un TalonFX 5 y un
    # CANcoder 5 pueden convivir. El choque real es mismo bus, mismo tipo y mismo número.
    familia = lambda equipo: "TalonFX" if equipo.startswith("TalonFX") else (
        "SPARK" if equipo.startswith("Spark") else equipo)
    cuenta = Counter((b, familia(e), i) for b, i, e, _, _ in filas)
    return [clave for clave, veces in cuenta.items() if veces > 1]


def io_por_modo():
    """{subsistema: {modo: clase IO}} según el switch de RobotContainer."""
    codigo = sin_comentarios(lee(CONTENEDOR))
    cortes = [(modo, re.search(patron, codigo)) for modo, patron in MODOS]
    cortes = [(modo, m.start()) for modo, m in cortes if m]
    if [m for m, _ in sorted(cortes, key=lambda c: c[1])] != [m for m, _ in MODOS]:
        AVISOS.append("RobotContainer.java: el switch REAL/SIM/default cambió; la tabla por modo no sale en MAPA.md")
        return {}
    tabla = {}
    for n, (modo, inicio) in enumerate(cortes):
        fin = cortes[n + 1][1] if n + 1 < len(cortes) else codigo.find("if (", inicio)
        for clase, io in re.findall(r"new (\w+)\(\s*new (\w+IO\w*)\(", codigo[inicio:fin]):
            tabla.setdefault(clase, {})[modo] = io
        modulo = re.search(r"new (ModuleIO\w*)\(", codigo[inicio:fin])
        if modulo:
            tabla.setdefault("Drive", {})[modo] = modulo.group(1)
    return tabla


def genera(lista):
    s = [
        "# 🗺️ Mapa del repo", "",
        "> Generado por `python3 tools/mapa.py`. No lo edites a mano: cambia el código y vuelve a correrlo.",
        "",
    ]

    s += ["## Carpetas", "",
          f"`🤖/` es `{JAVA}/` y `📦/` es `{PROYECTO}/`.", "",
          "| Carpeta | Archivos |", "|---|---|"]
    carpetas = {}
    for a in lista:
        carpetas.setdefault(Path(a).parent.as_posix(), []).append(Path(a).name)
    for carpeta, nombres in sorted(carpetas.items()):
        muestra = ", ".join(sorted(nombres)[:14]) + (" …" if len(nombres) > 14 else "")
        corta = (carpeta + "/").replace(JAVA + "/", "🤖/").replace(PROYECTO + "/", "📦/")
        s.append(f"| {'raíz' if carpeta == '.' else f'`{corta}`'} | {muestra} |")

    s += ["", "## Qué clase habla con el hardware en cada modo", "",
          "Sale del `switch` de `RobotContainer.java`. Las `…Blank` no hacen nada; las genera AdvantageKit al compilar.", "",
          "| Subsistema | REAL | SIM | REPLAY |", "|---|---|---|---|"]
    for clase, modos in sorted(io_por_modo().items()):
        s.append(f"| {clase} | " + " | ".join(modos.get(m, "—") for m, _ in MODOS) + " |")

    filas = dispositivos(lista)
    motores = sum(1 for _, _, equipo, _, _ in filas if equipo in MOTORES)
    s += ["", "## IDs CAN", "",
          f"**{motores} motores** y {len(filas) - motores} sensores.", "",
          "El nombre de la CANivore se cambia en `TunerConstants.java` y los puertos de los mecanismos en `CanBuses.java`."]
    for bus in dict.fromkeys(b for b, *_ in filas):
        archivos_bus = dict.fromkeys(f"`{Path(o).name}`" for b, _, _, _, o in filas if b == bus)
        s += ["", f"### {'Mecanismos' if bus.startswith('Systemcore') else 'CANivore'} · {bus}", "",
              f"IDs en {', '.join(archivos_bus)}.", "", "| ID | Equipo | Función |", "|--:|---|---|"]
        s += [f"| {i} | {e} | {f} |" for b, i, e, f, _ in filas if b == bus]

    s += ["", "## Librerías", "", "| Librería | Versión |", "|---|---|"]
    gradle = lee(f"{PROYECTO}/build.gradle")
    rio = re.search(r'GradleRIO"\s+version\s+"([^"]+)"', gradle)
    s.append(f"| WPILib (GradleRIO) | {rio.group(1) if rio else '?'} |")
    for a in lista:
        if a.startswith(f"{PROYECTO}/vendordeps/") and a.endswith(".json"):
            dato = json.loads(lee(a))
            # Las que vienen con WPILib llevan un 1.0.0 fijo, que no dice nada
            incluida = any(j.get("version") == "wpilib" for j in dato["javaDependencies"]) and not dato["mavenUrls"]
            s.append(f"| {dato['name']} | {'incluida en WPILib' if incluida else dato['version']} |")
    return "\n".join(s) + "\n"


def rutas_rotas(lista):
    """Archivos citados entre `comillas` o en enlaces que ya no existen."""
    nombres = {Path(a).name for a in lista}
    malas = []
    for doc in DOCS:
        if not (RAIZ / doc).is_file():
            continue
        texto = re.sub(r"```.*?```", "", lee(doc), flags=re.S)
        for destino in re.findall(r"\]\((?!https?:|#|\.\./\.\./)([^)#\s]+)", texto):
            if not ((RAIZ / doc).parent / destino).exists():
                malas.append(f"{doc}: enlace a {destino}")
        for cita in re.findall(r"`([\w./-]+\.(?:java|json|gradle|py|yml|md|svg|auto))(?::\d+)?`", texto):
            existe = (RAIZ / cita).exists() if "/" in cita else cita in nombres
            if not existe and not any(a.endswith("/" + cita) for a in lista):
                malas.append(f"{doc}: `{cita}`")
    return malas


def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")  # consolas de Windows
    try:
        lista = archivos()
        if "MAPA.md" not in lista:
            lista = sorted(lista + ["MAPA.md"])
        nuevo = genera(lista)
    except subprocess.CalledProcessError:
        print("✗ esto no es un repo de git: clónalo en vez de bajar el ZIP")
        return 1
    except (NoLeido, FileNotFoundError) as e:
        print("✗", e, "(si el código está bien, actualiza tools/mapa.py)")
        return 1
    destino = RAIZ / "MAPA.md"

    problemas = [f"ID CAN repetido: {e} {i} en el bus {b}" for b, e, i in repetidos(dispositivos(lista))]
    problemas += [f"no existe lo que cita {r}" for r in rutas_rotas(lista)]

    if "--revisa" in sys.argv[1:]:
        if not destino.is_file() or destino.read_text(encoding="utf-8") != nuevo:
            AVISOS.append("MAPA.md está viejo: corre `python3 tools/mapa.py` y súbelo")
    else:
        destino.write_bytes(nuevo.encode("utf-8"))  # write_text(newline=) pide Python 3.10
        print("MAPA.md escrito")

    for a in dict.fromkeys(AVISOS):
        print(f"::warning::{a}" if os.environ.get("GITHUB_ACTIONS") else f"⚠ {a}")
    for p in problemas:
        print("✗", p)
    if problemas:
        return 1
    print("✓ Sin errores" + (", pero revisa los avisos" if AVISOS else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main())
