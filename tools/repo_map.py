#!/usr/bin/env python3
"""Generates MAP.md and MAP.es.md from the code, and checks that the docs do not lie.

  python3 tools/repo_map.py           writes both maps
  python3 tools/repo_map.py --check   writes nothing; this is what GitHub runs on every PR

The repo has two robot projects, and each one is read on its own: they use the same CAN IDs.
--check fails if a CAN ID is repeated on the same bus of one project, if the constant behind an ID
is missing, or if the READMEs, CLAUDE.md or the PR template mention a file that does not exist.
It only warns, without failing, if a map is out of date or if it did not understand some code.
Uses only the standard library of Python 3.9 or newer. It never touches the robot code.
"""

import json
import os
import re
import subprocess
import sys
from collections import Counter
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
PROJECTS = {"AdvantageKit_TalonFXSwerveTemplate": "roboRIO", "Systemcore_Playground": "Systemcore"}
DOCS = [
    "README.md", "README.es.md", "CLAUDE.md", "CLAUDE.es.md", ".github/pull_request_template.md",
    "Systemcore_Playground/README.md", "Systemcore_Playground/README.es.md",
]
MAPS = {"en": "MAP.md", "es": "MAP.es.md"}

MOTORS = {"TalonFX", "TalonFXS", "SparkMax", "SparkFlex"}
MODES = [("REAL", r"case REAL\s*->"), ("SIM", r"case SIM\s*->"), ("REPLAY", r"default\s*->")]


def java(project):
    return f"{project}/src/main/java/frc/robot"


def read(path):
    return (ROOT / path).read_text(encoding="utf-8", errors="replace")


def strip_comments(text):
    # Strings go first: that way "http://..." is not a comment, and "/*" inside // does not open one.
    pattern = r'"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*.*?\*/'
    return re.sub(pattern, lambda m: m[0] if m[0][0] == '"' else " ", text, flags=re.S)


def repo_files():
    """Tracked files, plus new code not added yet. Leaves out build/ and logs."""
    def git(*options):
        output = subprocess.run(
            ["git", "ls-files", "-z", *options],
            cwd=ROOT, capture_output=True, text=True, encoding="utf-8", check=True,
        ).stdout
        return {a for a in output.split("\0") if a and (ROOT / a).is_file()}

    # Of the untracked files only code counts: a .DS_Store or some notes never reach GitHub.
    code = tuple(f"{p}/{folder}/" for p in PROJECTS for folder in ("src", "vendordeps"))
    untracked = {a for a in git("-o", "--exclude-standard") if a.startswith(code)}
    return sorted(git("-c") | untracked)


def int_constants(text):
    return {n: int(v) for n, v in re.findall(r"\bint\s+(\w+)\s*=\s*(\d+)\s*;", text)}


WARNINGS = []  # things the script did not understand, but that are not the PR author's mistake


class NotUnderstood(Exception):
    """The code changed shape and this script no longer understands it: update the script."""


def find_id(ids, name, source):
    if name not in ids:
        raise NotUnderstood(f"could not find `int {name} = number;` in {source}")
    return ids[name]


def bus_name(text, buses):
    """The bus behind `CanBuses.kMechanisms`, `CANPort.CAN_S1` or `new CANBus("name")`; None if unknown."""
    port = re.search(r"\bCANPort\.CAN_(S\d)\b", text)
    name = re.search(r'"([^"]*)"', text)
    if port:
        return f"Systemcore {port[1]}"
    if name:
        return buses.get(name[1], name[1] or None)
    inner = re.fullmatch(r"new CANBus\(\s*([\w.]+)\s*\)", text)
    return buses.get(inner[1] if inner else text)


def mechanism_buses(project):
    """{"CanBuses.kSparksPort": "Systemcore S1", …}: which Systemcore port each bus is on."""
    path = f"{java(project)}/CanBuses.java"
    local = {}
    for name, value in re.findall(r"\bCAN(?:Port|Bus)\s+(\w+)\s*=\s*([^;]+?)\s*;", strip_comments(read(path))):
        local[name] = bus_name(value, local)
    if not any(local.values()):
        raise NotUnderstood(f"could not find the buses in {path}")
    return {f"CanBuses.{n}": b for n, b in local.items() if b}


def devices(project, files):
    """[(bus, id, device, role, file)] for everything on CAN in one project."""
    rows = []
    files = [a for a in files if a.startswith(f"{project}/")]  # both projects use the same file names
    rio = PROJECTS[project] == "roboRIO"
    tuner_file = f"{java(project)}/generated/TunerConstants.java"

    tuner = strip_comments(read(tuner_file))
    bus = re.search(r'new CANBus\(\s*"([^"]+)"', tuner)
    bus = bus.group(1) if bus else "?"
    ids = int_constants(tuner)
    for module in ("FrontLeft", "FrontRight", "BackLeft", "BackRight"):
        for part, device in (
            ("DriveMotor", "TalonFX"), ("SteerMotor", "TalonFX"), ("Encoder", "CANcoder")
        ):
            rows.append((bus, find_id(ids, f"k{module}{part}Id", tuner_file), device, f"Swerve {module} {part}", tuner_file))
    rows.append((bus, find_id(ids, "kPigeonId", tuner_file), "Pigeon2", GYRO, tuner_file))

    # Systemcore: new TalonFX(ID, bus) and new SparkMax(port, ID, type), always with the bus.
    # roboRIO: new TalonFX(ID) and new SparkMax(ID, type), on the only CAN bus it has.
    pattern = re.compile(
        r"new (?:[\w.]+\.)?(TalonFXS?|SparkMax|SparkFlex|CANcoder|CANdi|CANdle|CANrange|Pigeon2)"
        r"\(\s*([^,()]+?)\s*(?:,\s*((?:[^,()]|\([^()]*\))+?)\s*)?[,)]"
    )
    own_bus = dict.fromkeys(("", "rio", "CANBus.roboRIO()"), "roboRIO")  # three ways to say the same bus
    buses = {**(own_bus if rio else mechanism_buses(project)), "TunerConstants.kCANBus": bus}
    seen = {}
    for file in files:
        if not file.endswith(".java"):
            continue
        for device, arg, port in pattern.findall(strip_comments(read(file))):
            if device.startswith("Spark"):
                arg, port = (arg, "") if rio else (port, arg)
            if arg.startswith(("constants.", "TunerConstants.")):  # the swerve, already added above
                continue
            on_bus = bus_name(port, buses)
            if not on_bus:
                on_bus = "?"
                WARNINGS.append(f"{file}: unknown bus in `new {device}({arg})`; its ID was not checked for clashes")
            parts = re.fullmatch(r"(?:\w+\.)*(\w+Constants)\.(\w+)", arg)
            cls, constant = parts.groups() if parts else ("", "")
            source = next((a for a in files if a.endswith(f"/{cls}.java")), None)
            if arg.isdigit():  # hard-coded ID: listed anyway, to catch clashes
                rows.append((on_bus, int(arg), device, HARD_CODED, file))
                WARNINGS.append(f"{file}: move ID {arg} to its constants file")
                continue
            if not source:
                WARNINGS.append(f"{file}: unknown ID in `new {device}({arg})`; it is not in the map")
                continue
            # Two IO versions of one mechanism (IOReal, IOTalonFX) use the same motor
            if seen.setdefault((Path(file).parent, cls, constant), file) != file:
                continue
            number = find_id(int_constants(strip_comments(read(source))), constant, source)
            system = cls.removesuffix("Constants")
            part = re.sub(r"(motor)?id$", "", constant, flags=re.I)
            role = system if part in ("", system) else f"{system} {part}"
            rows.append((on_bus, number, device, role, source))
    return sorted(rows)


def duplicates(rows):
    # Manufacturer and device type are part of the CAN address: a TalonFX 5 and a CANcoder 5 can
    # live together. The real clash is same bus, same type and same number.
    family = lambda device: "TalonFX" if device.startswith("TalonFX") else (
        "SPARK" if device.startswith("Spark") else device)
    count = Counter((b, family(e), i) for b, i, e, _, _ in rows if b != "?")
    return [key for key, times in count.items() if times > 1]


def io_by_mode(project):
    """{subsystem: {mode: IO class}} from the switch in RobotContainer."""
    code = strip_comments(read(f"{java(project)}/RobotContainer.java"))
    cuts = [(mode, re.search(pattern, code)) for mode, pattern in MODES]
    cuts = [(mode, m.start()) for mode, m in cuts if m]
    if [m for m, _ in sorted(cuts, key=lambda c: c[1])] != [m for m, _ in MODES]:
        WARNINGS.append(f"{project}: the REAL/SIM/default switch in RobotContainer.java changed; the per-mode table is not in the map")
        return {}
    table = {}
    for n, (mode, start) in enumerate(cuts):
        end = cuts[n + 1][1] if n + 1 < len(cuts) else code.find("if (", start)
        for cls, io in re.findall(r"new (\w+)\(\s*new (\w+IO\w*)\(", code[start:end]):
            table.setdefault(cls, {})[mode] = io
        module = re.search(r"new (ModuleIO\w*)\(", code[start:end])
        if module:
            table.setdefault("Drive", {})[mode] = module.group(1)
    return table


GYRO, HARD_CODED = "Gyro", "⚠️ Hard-coded ID"
TEXT = {
    "en": {
        "title": "Repo map",
        "switch": "**English** · [Español](MAP.es.md)",
        "generated": "Generated by `python3 tools/repo_map.py`. Do not edit it by hand: change the code and run it again.",
        "shared": "Shared files",
        "folders": "Folders",
        "aliases": "Here, `🤖/` is `{}/` and `📦/` is `{}/`.",
        "folder_table": "| Folder | Files |",
        "root": "root",
        "modes": "Which class talks to the hardware in each mode",
        "modes_note": {
            "roboRIO": "Taken from the `switch` in `RobotContainer.java`. A bare `ModuleIO` does nothing.",
            "Systemcore": "Taken from the `switch` in `RobotContainer.java`. The `…Blank` classes do nothing; AdvantageKit generates them at build time.",
        },
        "still_real": " Outside the swerve, simulation and replay still create the real motor classes.",
        "subsystem": "Subsystem",
        "can": "CAN IDs",
        "totals": "**{} motors** and {} sensors.",
        "can_note": {
            "roboRIO": "The CANivore name is set in `TunerConstants.java`. The mechanisms are on the roboRIO's own CAN bus.",
            "Systemcore": "The CANivore name is set in `TunerConstants.java` and the mechanism ports in `CanBuses.java`.",
        },
        "mechanisms": "Mechanisms",
        "ids_in": "IDs in {}.",
        "id_table": "| ID | Device | Role |",
        "libraries": "Libraries",
        "library_table": "| Library | Version |",
        "bundled": "bundled with WPILib",
        "roles": {},
    },
    "es": {
        "title": "Mapa del repo",
        "switch": "[English](MAP.md) · **Español**",
        "generated": "Generado por `python3 tools/repo_map.py`. No lo edites a mano: cambia el código y vuelve a correrlo.",
        "shared": "Archivos compartidos",
        "folders": "Carpetas",
        "aliases": "Aquí, `🤖/` es `{}/` y `📦/` es `{}/`.",
        "folder_table": "| Carpeta | Archivos |",
        "root": "raíz",
        "modes": "Qué clase habla con el hardware en cada modo",
        "modes_note": {
            "roboRIO": "Sale del `switch` de `RobotContainer.java`. `ModuleIO` a secas no hace nada.",
            "Systemcore": "Sale del `switch` de `RobotContainer.java`. Las `…Blank` no hacen nada; las genera AdvantageKit al compilar.",
        },
        "still_real": " Fuera del swerve, la simulación y la reproducción de logs todavía crean las clases de los motores reales.",
        "subsystem": "Subsistema",
        "can": "IDs CAN",
        "totals": "**{} motores** y {} sensores.",
        "can_note": {
            "roboRIO": "El nombre de la CANivore se cambia en `TunerConstants.java`. Los mecanismos van en el bus CAN del roboRIO.",
            "Systemcore": "El nombre de la CANivore se cambia en `TunerConstants.java` y los puertos de los mecanismos en `CanBuses.java`.",
        },
        "mechanisms": "Mecanismos",
        "ids_in": "IDs en {}.",
        "id_table": "| ID | Dispositivo | Función |",
        "libraries": "Librerías",
        "library_table": "| Librería | Versión |",
        "bundled": "incluida en WPILib",
        "roles": {GYRO: "Giroscopio", HARD_CODED: "⚠️ ID escrito a mano"},
    },
}


def folder_table(files, t, project=""):
    s = [t["folder_table"], "|---|---|"]
    folders = {}
    for a in files:
        folders.setdefault(Path(a).parent.as_posix(), []).append(Path(a).name)
    for folder, names in sorted(folders.items()):
        sample = ", ".join(sorted(names)[:14]) + (" …" if len(names) > 14 else "")
        short = folder + "/"
        if project:
            short = short.replace(java(project) + "/", "🤖/").replace(project + "/", "📦/")
        s.append(f"| {t['root'] if folder == '.' else f'`{short}`'} | {sample} |")
    return s


def generate(files, projects, lang):
    t = TEXT[lang]
    s = [f"# 🗺️ {t['title']}", "", t["switch"], "", f"> {t['generated']}", ""]
    s += [f"- [{p}](#{p.lower()}--{c.lower()}): {c}" for p, c in PROJECTS.items()]
    s += ["", f"## {t['shared']}", ""]
    s += folder_table([a for a in files if not a.startswith(tuple(f"{p}/" for p in PROJECTS))], t)
    for project, controller in PROJECTS.items():
        own = [a for a in files if a.startswith(f"{project}/")]
        rows, modes = projects[project]
        s += ["", f"## {project} · {controller}", "", f"### {t['folders']}", "",
              t["aliases"].format(java(project), project), ""] + folder_table(own, t, project)

        real = any(io.endswith("IOReal") for by_mode in modes.values() for m, io in by_mode.items() if m != "REAL")
        s += ["", f"### {t['modes']}", "", t["modes_note"][controller] + (t["still_real"] if real else ""), "",
              f"| {t['subsystem']} | REAL | SIM | REPLAY |", "|---|---|---|---|"]
        for cls, by_mode in sorted(modes.items()):
            s.append(f"| {cls} | " + " | ".join(by_mode.get(m, "—") for m, _ in MODES) + " |")

        motors = sum(1 for _, _, device, _, _ in rows if device in MOTORS)
        s += ["", f"### {t['can']}", "", t["totals"].format(motors, len(rows) - motors), "", t["can_note"][controller]]
        for bus in dict.fromkeys(b for b, *_ in rows):
            sources = ", ".join(dict.fromkeys(f"`{Path(o).name}`" for b, _, _, _, o in rows if b == bus))
            group = t["mechanisms"] if bus.startswith((controller, "?")) else "CANivore"
            s += ["", f"#### {group} · {bus}", "", t["ids_in"].format(sources), "", t["id_table"], "|--:|---|---|"]
            s += [f"| {i} | {device} | {t['roles'].get(role, role)} |" for b, i, device, role, _ in rows if b == bus]

        s += ["", f"### {t['libraries']}", "", t["library_table"], "|---|---|"]
        wpilib = re.search(r'GradleRIO"\s+version\s+"([^"]+)"', read(f"{project}/build.gradle"))
        s.append(f"| WPILib (GradleRIO) | {wpilib.group(1) if wpilib else '?'} |")
        for a in own:
            if a.startswith(f"{project}/vendordeps/") and a.endswith(".json"):
                try:
                    data = json.loads(read(a))
                except ValueError as e:
                    raise NotUnderstood(f"{a} is not valid JSON: {e}")
                # The ones that ship with WPILib carry a fixed 1.0.0, which says nothing
                bundled = any(j.get("version") == "wpilib" for j in data["javaDependencies"]) and not data["mavenUrls"]
                s.append(f"| {data['name']} | {t['bundled'] if bundled else data['version']} |")
    return "\n".join(s) + "\n"


def broken_paths(files):
    """Files mentioned in `backticks` or links that no longer exist."""
    bad = []
    for doc in DOCS:
        if not (ROOT / doc).is_file():
            bad.append(f"tools/repo_map.py: {doc}")
            continue
        folder = Path(doc).parent.as_posix()
        # A README inside a project talks about that project's files, not the other one's
        own = [a for a in files if a.startswith(f"{folder}/")] if folder in PROJECTS else files
        text = re.sub(r"```.*?```", "", read(doc), flags=re.S)
        for target in re.findall(r'(?:\]\(|src=")(?!https?:|#)([^)#"\s]+)', text):
            if not ((ROOT / doc).parent / unquote(target)).exists():
                bad.append(f"{doc}: link to {target}")
        for quote in re.findall(r"`([\w./-]+\.(?:java|json|gradle|py|yml|md|svg|auto))(?::\d+)?`", text):
            if quote in (".md", ".es.md"):  # the file ending on its own, not a file
                continue
            if not ("/" in quote and (ROOT / quote).exists()) and not any(f"/{a}".endswith(f"/{quote}") for a in own):
                bad.append(f"{doc}: `{quote}`")
    return bad


def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")  # Windows consoles
    try:
        files = sorted(set(repo_files()) | set(MAPS.values()))
        projects = {p: (devices(p, files), io_by_mode(p)) for p in PROJECTS}
        maps = {MAPS[lang]: generate(files, projects, lang) for lang in MAPS}
    except subprocess.CalledProcessError:
        print("✗ this is not a git repo: clone it instead of downloading the ZIP")
        return 1
    except (NotUnderstood, FileNotFoundError) as e:
        print("✗", e, "(if the code is right, update tools/repo_map.py)")
        return 1

    problems = [
        f"repeated CAN ID in {p}: {device} {i} on bus {bus}"
        for p, (rows, _) in projects.items() for bus, device, i in duplicates(rows)
    ]

    for name, new in maps.items():
        target = ROOT / name
        if "--check" not in sys.argv[1:]:
            target.write_bytes(new.encode("utf-8"))  # write_text(newline=) needs Python 3.10
            print(f"{name} written")
        elif not target.is_file() or target.read_text(encoding="utf-8") != new:
            WARNINGS.append(f"{name} is out of date: run `python3 tools/repo_map.py` and commit it")
    problems += [f"missing file mentioned in {b}" for b in broken_paths(files)]

    for w in dict.fromkeys(WARNINGS):
        print(f"::warning::{w}" if os.environ.get("GITHUB_ACTIONS") else f"⚠ {w}")
    for p in problems:
        print("✗", p)
    if problems:
        return 1
    print("✓ No errors" + (", but read the warnings" if WARNINGS else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main())
