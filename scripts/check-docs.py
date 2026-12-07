#!/usr/bin/env python3
"""Guards the documentation against the drift this repository has already shipped.

Checks:
  * the root publication version is repeated consistently in the files that describe the current
    release (README, Getting Started, AGENTS, the sample, the status header and the consumer BOMs);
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
