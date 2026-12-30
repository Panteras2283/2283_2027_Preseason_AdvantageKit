#!/usr/bin/env python3
"""Generates MAP.md and MAP.es.md from the code, and checks that the docs do not lie.

  python3 tools/repo_map.py           writes both maps
  python3 tools/repo_map.py --check   writes nothing; this is what GitHub runs on every PR

--check fails if a CAN ID is repeated on the same bus, if the constant behind an ID is missing,
or if the README, CLAUDE.md (both languages) or the PR template mention a file that does not exist.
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

ROOT = Path(__file__).resolve().parent.parent
PROJECT = "AdvantageKit_TalonFXSwerveTemplate"
JAVA = f"{PROJECT}/src/main/java/frc/robot"
SUBS = f"{JAVA}/subsystems"
TUNER = f"{JAVA}/generated/TunerConstants.java"
BUSES = f"{JAVA}/CanBuses.java"
CONTAINER = f"{JAVA}/RobotContainer.java"
DOCS = ["README.md", "README.es.md", "CLAUDE.md", "CLAUDE.es.md", ".github/pull_request_template.md"]
MAPS = {"en": "MAP.md", "es": "MAP.es.md"}

MOTORS = {"TalonFX", "TalonFXS", "SparkMax", "SparkFlex"}
MODES = [("REAL", r"case REAL\s*->"), ("SIM", r"case SIM\s*->"), ("REPLAY", r"default\s*->")]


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
    code = (f"{PROJECT}/src/", f"{PROJECT}/vendordeps/")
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


def mechanism_buses():
    """{"CanBuses.kSparksPort": "Systemcore S1", …}: which Systemcore port each bus is on."""
    code = strip_comments(read(BUSES))
    ports, buses = {}, {}
    pattern = r"(CANPort|CANBus)\s+(\w+)\s*=\s*(?:new CANBus\(\s*)?((?:CANPort\.CAN_)?\w+)\s*\)?\s*;"
    for kind, name, value in re.findall(pattern, code):
        bus = f"Systemcore {value[12:]}" if value.startswith("CANPort.CAN_") else ports.get(value)
        if bus:
            (ports if kind == "CANPort" else buses)[name] = bus
    if not ports or not buses:
        raise NotUnderstood(f"could not find the `CANPort.CAN_…` ports in {BUSES}")
    return {f"CanBuses.{n}": b for n, b in {**ports, **buses}.items()}


def devices(files):
    """[(bus, id, device, role, file)] for everything on CAN."""
    rows = []

    tuner = strip_comments(read(TUNER))
    bus = re.search(r'new CANBus\(\s*"([^"]+)"', tuner)
    bus = bus.group(1) if bus else "?"
    ids = int_constants(tuner)
    for module in ("FrontLeft", "FrontRight", "BackLeft", "BackRight"):
        for part, device in (
            ("DriveMotor", "TalonFX"), ("SteerMotor", "TalonFX"), ("Encoder", "CANcoder")
        ):
            rows.append((bus, find_id(ids, f"k{module}{part}Id", TUNER), device, f"Swerve {module} {part}", TUNER))
    rows.append((bus, find_id(ids, "kPigeonId", TUNER), "Pigeon2", GYRO, TUNER))

    # In 2027 the bus is explicit. CTRE: new TalonFX(ID, bus). REV: new SparkMax(port, ID, type).
    pattern = re.compile(
        r"new (TalonFXS?|SparkMax|SparkFlex|CANcoder|CANdi|CANdle|CANrange|Pigeon2)"
        r"\(\s*([^,()]+?)\s*(?:,\s*([^,()]+?)\s*)?[,)]"
    )
    buses = {**mechanism_buses(), "TunerConstants.kCANBus": bus}
    seen = {}
    for file in files:
        # drive/ and generated/ come from TunerConstants, above
        if not (file.startswith(f"{JAVA}/") and file.endswith(".java")) or file.startswith(
            (f"{SUBS}/drive/", f"{JAVA}/generated/")
        ):
            continue
        for device, arg, port in pattern.findall(strip_comments(read(file))):
            if device.startswith("Spark"):
                arg, port = port, arg
            parts = re.fullmatch(r"(?:\w+\.)*(\w+Constants)\.(\w+)", arg)
            cls, constant = parts.groups() if parts else ("", "")
            source = next((a for a in files if a.endswith(f"/{cls}.java")), None)
            if arg.isdigit():  # hard-coded ID: listed anyway, to catch clashes
                on_bus = buses.get(port) or port.strip('"') or "?"
                rows.append((on_bus, int(arg), device, HARD_CODED, file))
                WARNINGS.append(f"{Path(file).name}: move ID {arg} to its constants file")
                continue
            if not source:
                WARNINGS.append(f"{Path(file).name}: unknown ID in `new {device}({arg})`; it is not in the map")
                continue
            # Two IO versions of one mechanism (IOReal, IOTalonFX) use the same motor
            if seen.setdefault((Path(file).parent, cls, constant), file) != file:
                continue
            on_bus = buses.get(port)
            if not on_bus:
                on_bus = port.strip('"') or "?"
                WARNINGS.append(f"{Path(file).name}: `new {device}({arg})` does not use CanBuses.java or TunerConstants")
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
    count = Counter((b, family(e), i) for b, i, e, _, _ in rows)
    return [key for key, times in count.items() if times > 1]


def io_by_mode():
    """{subsystem: {mode: IO class}} from the switch in RobotContainer."""
    code = strip_comments(read(CONTAINER))
    cuts = [(mode, re.search(pattern, code)) for mode, pattern in MODES]
    cuts = [(mode, m.start()) for mode, m in cuts if m]
    if [m for m, _ in sorted(cuts, key=lambda c: c[1])] != [m for m, _ in MODES]:
        WARNINGS.append("RobotContainer.java: the REAL/SIM/default switch changed; the per-mode table is not in the map")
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
        "folders": "Folders",
        "aliases": "`🤖/` is `{}/` and `📦/` is `{}/`.",
        "folder_table": "| Folder | Files |",
        "root": "root",
        "modes": "Which class talks to the hardware in each mode",
        "modes_note": "Taken from the `switch` in `RobotContainer.java`. The `…Blank` classes do nothing; AdvantageKit generates them at build time.",
        "subsystem": "Subsystem",
        "can": "CAN IDs",
        "totals": "**{} motors** and {} sensors.",
        "can_note": "The CANivore name is set in `TunerConstants.java` and the mechanism ports in `CanBuses.java`.",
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
        "folders": "Carpetas",
        "aliases": "`🤖/` es `{}/` y `📦/` es `{}/`.",
        "folder_table": "| Carpeta | Archivos |",
        "root": "raíz",
        "modes": "Qué clase habla con el hardware en cada modo",
        "modes_note": "Sale del `switch` de `RobotContainer.java`. Las `…Blank` no hacen nada; las genera AdvantageKit al compilar.",
        "subsystem": "Subsistema",
        "can": "IDs CAN",
        "totals": "**{} motores** y {} sensores.",
        "can_note": "El nombre de la CANivore se cambia en `TunerConstants.java` y los puertos de los mecanismos en `CanBuses.java`.",
        "mechanisms": "Mecanismos",
        "ids_in": "IDs en {}.",
        "id_table": "| ID | Equipo | Función |",
        "libraries": "Librerías",
        "library_table": "| Librería | Versión |",
        "bundled": "incluida en WPILib",
        "roles": {GYRO: "Giroscopio", HARD_CODED: "⚠️ ID escrito a mano"},
    },
}


def generate(files, rows, modes, lang):
    t = TEXT[lang]
    s = [f"# 🗺️ {t['title']}", "", t["switch"], "", f"> {t['generated']}", ""]

    s += [f"## {t['folders']}", "", t["aliases"].format(JAVA, PROJECT), "", t["folder_table"], "|---|---|"]
    folders = {}
    for a in files:
        folders.setdefault(Path(a).parent.as_posix(), []).append(Path(a).name)
    for folder, names in sorted(folders.items()):
        sample = ", ".join(sorted(names)[:14]) + (" …" if len(names) > 14 else "")
        short = (folder + "/").replace(JAVA + "/", "🤖/").replace(PROJECT + "/", "📦/")
        s.append(f"| {t['root'] if folder == '.' else f'`{short}`'} | {sample} |")

    s += ["", f"## {t['modes']}", "", t["modes_note"], "",
          f"| {t['subsystem']} | REAL | SIM | REPLAY |", "|---|---|---|---|"]
    for cls, by_mode in sorted(modes.items()):
        s.append(f"| {cls} | " + " | ".join(by_mode.get(m, "—") for m, _ in MODES) + " |")

    motors = sum(1 for _, _, device, _, _ in rows if device in MOTORS)
    s += ["", f"## {t['can']}", "", t["totals"].format(motors, len(rows) - motors), "", t["can_note"]]
    for bus in dict.fromkeys(b for b, *_ in rows):
        sources = ", ".join(dict.fromkeys(f"`{Path(o).name}`" for b, _, _, _, o in rows if b == bus))
        group = t["mechanisms"] if bus.startswith("Systemcore") else "CANivore"
        s += ["", f"### {group} · {bus}", "", t["ids_in"].format(sources), "", t["id_table"], "|--:|---|---|"]
        s += [f"| {i} | {device} | {t['roles'].get(role, role)} |" for b, i, device, role, _ in rows if b == bus]

    s += ["", f"## {t['libraries']}", "", t["library_table"], "|---|---|"]
    gradle = read(f"{PROJECT}/build.gradle")
    wpilib = re.search(r'GradleRIO"\s+version\s+"([^"]+)"', gradle)
    s.append(f"| WPILib (GradleRIO) | {wpilib.group(1) if wpilib else '?'} |")
    for a in files:
        if a.startswith(f"{PROJECT}/vendordeps/") and a.endswith(".json"):
            data = json.loads(read(a))
            # The ones that ship with WPILib carry a fixed 1.0.0, which says nothing
            bundled = any(j.get("version") == "wpilib" for j in data["javaDependencies"]) and not data["mavenUrls"]
            s.append(f"| {data['name']} | {t['bundled'] if bundled else data['version']} |")
    return "\n".join(s) + "\n"


def broken_paths(files):
    """Files mentioned in `backticks` or links that no longer exist."""
    names = {Path(a).name for a in files}
    bad = []
    for doc in DOCS:
        if not (ROOT / doc).is_file():
            continue
        text = re.sub(r"```.*?```", "", read(doc), flags=re.S)
        for target in re.findall(r'(?:\]\(|src=")(?!https?:|#|\.\./\.\./)([^)#"\s]+)', text):
            if not ((ROOT / doc).parent / target).exists():
                bad.append(f"{doc}: link to {target}")
        for quote in re.findall(r"`([\w./-]+\.(?:java|json|gradle|py|yml|md|svg|auto))(?::\d+)?`", text):
            exists = (ROOT / quote).exists() if "/" in quote else quote in names
            if not exists and not any(a.endswith("/" + quote) for a in files):
                bad.append(f"{doc}: `{quote}`")
    return bad


def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")  # Windows consoles
    try:
        files = sorted(set(repo_files()) | set(MAPS.values()))
        rows, modes = devices(files), io_by_mode()
        maps = {MAPS[lang]: generate(files, rows, modes, lang) for lang in MAPS}
    except subprocess.CalledProcessError:
        print("✗ this is not a git repo: clone it instead of downloading the ZIP")
        return 1
    except (NotUnderstood, FileNotFoundError) as e:
        print("✗", e, "(if the code is right, update tools/repo_map.py)")
        return 1

    problems = [f"repeated CAN ID: {device} {i} on bus {bus}" for bus, device, i in duplicates(rows)]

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
