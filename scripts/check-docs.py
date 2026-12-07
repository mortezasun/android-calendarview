#!/usr/bin/env python3
"""Guards the documentation against the drift this repository has already shipped.

Checks:
  * the root publication version is repeated consistently in the files that describe the current
    release (README, Getting Started, AGENTS, the sample, the status header and the consumer BOMs);
  * the instrumentation inventory quoted in the current-state docs matches the `@Test` methods
    under the `androidTest` source sets;
  * every workflow branch trigger targets the documented `master` branch;
  * relative Markdown links resolve to a file in the repository.

Run with `python3 scripts/check-docs.py`. No third-party packages are required.
"""

from __future__ import annotations

import re
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
FAILURES: list[str] = []


def fail(message: str) -> None:
    FAILURES.append(message)


def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        fail(f"{relative}: file is missing")
        return ""
    return path.read_text(encoding="utf-8")


root_version_match = re.search(
    r'^\s*version\s*=\s*"([^"]+)"\s*$',
    read("build.gradle.kts"),
    re.MULTILINE,
)
if not root_version_match:
    fail("build.gradle.kts: could not read the root publication version")
    VERSION = ""
else:
    VERSION = root_version_match.group(1)

if VERSION:
    agents = read("AGENTS.md")
    heading = re.search(r"^## Current work: Kotlin Multiplatform `([^`]+)`", agents, re.MULTILINE)
    if not heading:
        fail("AGENTS.md: missing the 'Current work: Kotlin Multiplatform `x.y.z`' heading")
    elif heading.group(1) != VERSION:
        fail(f"AGENTS.md: current work says {heading.group(1)}, root version is {VERSION}")

    getting_started = read("docs/GETTING_STARTED.md")
    toolchain = re.search(r"Toolchain \(`([^`]+)`", getting_started)
    if not toolchain:
        fail("docs/GETTING_STARTED.md: missing the 'Toolchain (`x.y.z`' sentence")
    elif toolchain.group(1) != VERSION:
        fail(
            f"docs/GETTING_STARTED.md: toolchain line says {toolchain.group(1)}, "
            f"root version is {VERSION}"
        )

    sample = read("calendarviewsample/build.gradle.kts")
    version_name = re.search(r'versionName\s*=\s*"([^"]+)"', sample)
    if not version_name:
        fail("calendarviewsample/build.gradle.kts: missing versionName")
    elif version_name.group(1) != VERSION:
        fail(
            f"calendarviewsample/build.gradle.kts: versionName is {version_name.group(1)}, "
            f"root version is {VERSION}"
        )

    status = read("docs/PROJECT_STATUS.md")
    status_version = re.search(r"^Version: `([^`]+)`", status, re.MULTILINE)
    if not status_version:
        fail("docs/PROJECT_STATUS.md: missing the 'Version: `x.y.z`' header")
    elif status_version.group(1) != VERSION:
        fail(
            f"docs/PROJECT_STATUS.md: header says {status_version.group(1)}, "
            f"root version is {VERSION}"
        )

    readme = read("README.md")
    latest = re.search(r"Latest Stable Release \(`([^`]+)`\)", readme)
    if not latest:
        fail("README.md: missing the 'Latest Stable Release (`x.y.z`)' line")
    elif latest.group(1) != VERSION:
        fail(f"README.md: latest release says {latest.group(1)}, root version is {VERSION}")

    for relative in (
        "README.md",
        "docs/GETTING_STARTED.md",
        "docs/PLATFORM_GUIDES.md",
        "docs/HEADLESS_ENGINES.md",
    ):
        text = read(relative)
        for coordinate in re.finditer(
            r"android-calendarview:(calendar-[A-Za-z-]+|library):([0-9][^\"\s)]*)",
            text,
        ):
            if coordinate.group(2) != VERSION:
                fail(
                    f"{relative}: {coordinate.group(1)} dependency uses "
                    f"{coordinate.group(2)}, root version is {VERSION}"
                )

    for consumer in (
        "tools/consumer-check/jvm-consumer/build.gradle.kts",
        "tools/consumer-check/android-consumer/build.gradle.kts",
        "tools/consumer-check/js-consumer/build.gradle.kts",
        "tools/consumer-check/wasm-consumer/build.gradle.kts",
        "tools/consumer-check/desktop-consumer/build.gradle.kts",
    ):
        text = read(consumer)
        fallback = re.search(r'getOrElse\("([^"]+)"\)', text)
        if not fallback:
            fail(f"{consumer}: missing the calendarVersion fallback")
        elif fallback.group(1) != VERSION:
            fail(
                f"{consumer}: calendarVersion defaults to {fallback.group(1)}, "
                f"root version is {VERSION}"
            )

# --- Instrumentation inventory -------------------------------------------------------------
# The `@Test` methods under the androidTest source sets are the source of truth for the counts the
# current-state docs quote. A new module with device tests must be added to these groups and to
# every documented inventory below, otherwise this guard fails.
INSTRUMENTATION_GROUPS = {
    "library": ("library",),
    "sample": ("calendarviewsample",),
    "engine": ("calendar-gregorian", "calendar-hijri", "calendar-solarHijri"),
}
TEST_ANNOTATION = re.compile(r"@Test\b")
NUMBER_WORDS = {
    "one": 1,
    "two": 2,
    "three": 3,
    "four": 4,
    "five": 5,
    "six": 6,
    "seven": 7,
    "eight": 8,
    "nine": 9,
    "ten": 10,
}


def count_test_annotations(path: Path) -> int:
    total = 0
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.lstrip().startswith(("//", "*", "/*")):
            continue
        total += len(TEST_ANNOTATION.findall(line))
    return total


def instrumentation_inventory() -> tuple[dict[str, int], dict[str, int]]:
    module_group = {
        module: group
        for group, modules in INSTRUMENTATION_GROUPS.items()
        for module in modules
    }
    module_tests = dict.fromkeys(module_group, 0)
    for pattern in ("*/src/androidTest/**/*.kt", "*/src/androidTest/**/*.java"):
        for path in ROOT.glob(pattern):
            module = path.relative_to(ROOT).parts[0]
            tests = count_test_annotations(path)
            if module not in module_tests:
                if tests:
                    fail(
                        f"{module}: {tests} androidTest test method(s) are outside the "
                        "documented inventory groups in scripts/check-docs.py"
                    )
                continue
            module_tests[module] += tests
    engine_modules = INSTRUMENTATION_GROUPS["engine"]
    for module in engine_modules:
        if module_tests[module] > 1:
            fail(
                f"{module}: {module_tests[module]} @Test methods, but the docs describe one "
                "engine template test per module"
            )
    counts = {
        "library": module_tests["library"],
        "sample": module_tests["calendarviewsample"],
        "engine_templates": sum(1 for module in engine_modules if module_tests[module]),
        "total": module_tests["library"]
        + module_tests["calendarviewsample"]
        + sum(module_tests[module] for module in engine_modules),
    }
    return counts, module_tests


def documented_inventory(
    relative: str,
    pattern: str,
    label: str,
    groups: dict[str, str],
    counts: dict[str, int],
) -> re.Match[str] | None:
    """Match a documented inventory sentence after collapsing its line wrapping."""
    match = re.search(pattern, " ".join(read(relative).split()))
    if not match:
        fail(
            f"{relative}: could not read the documented {label}; update scripts/check-docs.py "
            "if the sentence moved"
        )
        return None
    for group, key in groups.items():
        documented = int(match.group(group))
        if documented != counts[key]:
            fail(
                f"{relative}: {label} says {documented} {key.replace('_', ' ')}, "
                f"androidTest sources have {counts[key]}"
            )
    return match


def documented_engine_modules(
    relative: str,
    label: str,
    match: re.Match[str] | None,
    group: str,
    module_tests: dict[str, int],
) -> None:
    if match is None:
        return
    documented = set(re.findall(r"`:([A-Za-z0-9-]+)`", match.group(group)))
    expected = {
        module for module in INSTRUMENTATION_GROUPS["engine"] if module_tests[module]
    }
    if documented != expected:
        fail(
            f"{relative}: {label} lists {', '.join(sorted(documented)) or 'no engine modules'}; "
            f"androidTest sources have {', '.join(sorted(expected)) or 'none'}"
        )


COUNTS, MODULE_TESTS = instrumentation_inventory()

COMPOSE_TESTS = "docs/COMPOSE_TESTS.md"
match = documented_inventory(
    COMPOSE_TESTS,
    r"inventory: \*\*(?P<total>\d+) test methods\*\* \((?P<library>\d+) library, "
    r"(?P<sample>\d+) sample, plus one engine template test each in (?P<engine>[^)]*)\)",
    "current inventory summary",
    {"total": "total", "library": "library", "sample": "sample"},
    COUNTS,
)
documented_engine_modules(
    COMPOSE_TESTS, "current inventory summary", match, "engine", MODULE_TESTS
)

match = documented_inventory(
    COMPOSE_TESTS,
    r"suite contains \*\*(?P<total>\d+) test methods\*\* across five modules: "
    r"\*\*(?P<library>\d+) in `:library`\*\*, \*\*(?P<sample>\d+) in `:calendarviewsample`\*\*, "
    r"and \*\*one `ExampleInstrumentedTest` in each of (?P<engine>[^*]+)\*\*",
    "test inventory",
    {"total": "total", "library": "library", "sample": "sample"},
    COUNTS,
)
documented_engine_modules(COMPOSE_TESTS, "test inventory", match, "engine", MODULE_TESTS)

match = documented_inventory(
    COMPOSE_TESTS,
    r"grown to \*\*(?P<library>\d+) library and (?P<sample>\d+) sample tests\*\* "
    r"\((?P<grouped>\d+) total\); counting the (?P<engine_word>[a-z]+) engine "
    r"`ExampleInstrumentedTest` templates .*?inventory of \*\*(?P<total>\d+) tests\*\*",
    "verification summary",
    {"library": "library", "sample": "sample", "total": "total"},
    COUNTS,
)
if match is not None:
    if int(match.group("grouped")) != int(match.group("library")) + int(match.group("sample")):
        fail(f"{COMPOSE_TESTS}: verification summary total is not library plus sample")
    if NUMBER_WORDS.get(match.group("engine_word")) != COUNTS["engine_templates"]:
        fail(
            f"{COMPOSE_TESTS}: verification summary names '{match.group('engine_word')}' engine "
            f"templates, androidTest sources have {COUNTS['engine_templates']}"
        )

match = documented_inventory(
    "docs/SAMPLE_UI_TESTS.md",
    r"contributes \*\*(?P<sample>\d+) of the (?P<total>\d+)\*\* checked-in instrumentation "
    r"tests \((?P<library>\d+) in `:library`, (?P<sample_again>\d+) in `:calendarviewsample`, "
    r"plus one generated template test in each of (?P<engine>[^)]*)\)",
    "sample inventory status",
    {"sample": "sample", "total": "total", "library": "library", "sample_again": "sample"},
    COUNTS,
)
documented_engine_modules(
    "docs/SAMPLE_UI_TESTS.md", "sample inventory status", match, "engine", MODULE_TESTS
)

match = documented_inventory(
    "docs/SETUP.md",
    r"holds the (?P<total>\d+) instrumentation tests \((?P<library>\d+) in `:library` "
    r".*?, (?P<sample>\d+) in `:calendarviewsample` .*?, plus one template check in each of "
    r"(?P<engine>[^)]*)\)",
    "instrumentation inventory",
    {"total": "total", "library": "library", "sample": "sample"},
    COUNTS,
)
documented_engine_modules(
    "docs/SETUP.md", "instrumentation inventory", match, "engine", MODULE_TESTS
)

documented_inventory(
    "docs/DEVELOPMENT.md",
    r"proves all (?P<total>\d+) instrumentation tests compile",
    "instrumentation compile note",
    {"total": "total"},
    COUNTS,
)

documented_inventory(
    "AGENTS.md",
    r"# (?P<library>\d+) instrumented tests \(compile only, no emulator\)",
    "library instrumentation command",
    {"library": "library"},
    COUNTS,
)

documented_inventory(
    "AGENTS.md",
    r"# (?P<sample>\d+) sample instrumentation tests \(compile only\)",
    "sample instrumentation command",
    {"sample": "sample"},
    COUNTS,
)

# Every workflow branch trigger must target the documented default branch. The former `kmp`
# development branch was merged into `master` and deleted.
workflow_dir = ROOT / ".github/workflows"
for workflow in sorted(workflow_dir.glob("*.yml")):
    text = workflow.read_text(encoding="utf-8")
    for branches in re.finditer(r"^\s*branches:\s*\[([^\]]+)\]\s*$", text, re.MULTILINE):
        values = {value.strip() for value in branches.group(1).split(",") if value.strip()}
        unexpected = values - {"master"}
        if unexpected:
            fail(
                f"{workflow.relative_to(ROOT)}: unexpected branch trigger(s) "
                f"{', '.join(sorted(unexpected))}; use master"
            )

ci_doc = read("docs/CI.md")
if "`master`" not in ci_doc:
    fail("docs/CI.md: does not describe the master workflow triggers")
if "`kmp`" in ci_doc:
    fail("docs/CI.md: still claims the deleted kmp branch")
if re.search(r"runs? on (the )?`update`|triggers? on `update`", ci_doc):
    fail("docs/CI.md: still claims an `update` branch trigger")

LINK = re.compile(r"\[[^\]]*\]\(([^)]+)\)")


def markdown_files() -> list[Path]:
    files = [ROOT / "README.md", ROOT / "AGENTS.md"]
    files.extend(sorted((ROOT / "docs").rglob("*.md")))
    for optional in ("CONTRIBUTING.md", "SECURITY.md"):
        path = ROOT / optional
        if path.is_file():
            files.append(path)
    return [path for path in files if path.is_file()]


def check_links(path: Path) -> None:
    in_fence = False
    for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        stripped = line.lstrip()
        if stripped.startswith("```") or stripped.startswith("~~~"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        for match in LINK.finditer(line):
            target = match.group(1).strip()
            if target.startswith("<") and target.endswith(">"):
                target = target[1:-1]
            target = target.split()[0]
            if not target or target.startswith(("#", "http://", "https://", "mailto:", "tel:")):
                continue
            if target.startswith("/"):
                resolved = ROOT / target.lstrip("/")
            else:
                resolved = (path.parent / target).resolve()
            resolved = Path(unquote(str(resolved).split("#", 1)[0]))
            try:
                resolved.relative_to(ROOT)
            except ValueError:
                fail(f"{path.relative_to(ROOT)}:{line_number}: link escapes the repository: {target}")
                continue
            if not resolved.exists():
                fail(f"{path.relative_to(ROOT)}:{line_number}: missing link target: {target}")


for markdown in markdown_files():
    check_links(markdown)

if FAILURES:
    print("Documentation guards failed:", file=sys.stderr)
    for failure in FAILURES:
        print(f"  - {failure}", file=sys.stderr)
    sys.exit(1)

print(f"Documentation guards passed (version {VERSION}).")
