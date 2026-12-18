#!/usr/bin/env python3
"""Guards the documentation against the drift this repository has already shipped.

Checks:
  * the root publication version is repeated consistently in the files that describe the current
    release (README, Getting Started, AGENTS, the samples, the status header and the consumer BOMs);
  * the instrumentation inventory and the JVM, Android-host, sample, JS and Wasm test counts
    quoted in the current-state docs match the `@Test` methods in the test source sets;
  * every workflow branch trigger targets the documented `master` branch;
  * relative Markdown links resolve to a file in the repository.

Run with `python3 scripts/check-docs.py`. No third-party packages are required.
"""

from __future__ import annotations

import re
import sys
from dataclasses import dataclass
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

    for module in ("calendarviewsample", "calendarwearsample"):
        sample = read(f"{module}/build.gradle.kts")
        version_name = re.search(r'versionName\s*=\s*"([^"]+)"', sample)
        if not version_name:
            fail(f"{module}/build.gradle.kts: missing versionName")
        elif version_name.group(1) != VERSION:
            fail(
                f"{module}/build.gradle.kts: versionName is {version_name.group(1)}, "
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
ENGINE_MODULES = INSTRUMENTATION_GROUPS["engine"]
COMPOSE_TESTS = "docs/COMPOSE_TESTS.md"
TEST_ANNOTATION = re.compile(r"@(?:[A-Za-z_][\w.]*\.)?Test\b")
CLASS_INVENTORY = re.compile(r"`(?P<name>[A-Za-z][A-Za-z0-9]*Test)` \((?P<count>\d+) tests?\)")
GENERATED_TEMPLATE = "ExampleInstrumentedTest"
# Word numbers the documented sentences spell out; extend if a count is spelled differently.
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
    """Count `@Test` annotations outside comments and string/char literals."""
    source = path.read_text(encoding="utf-8")
    total = 0
    index = 0
    state = "code"
    block_depth = 0
    while index < len(source):
        char = source[index]
        if state == "code":
            if source.startswith("//", index):
                state = "line"
                index += 2
            elif source.startswith("/*", index):
                state = "block"
                block_depth = 1
                index += 2
            elif source.startswith('"""', index):
                state = "raw"
                index += 3
            elif char == '"':
                state = "string"
                index += 1
            elif char == "'":
                state = "char"
                index += 1
            else:
                annotation = TEST_ANNOTATION.match(source, index)
                if annotation:
                    total += 1
                    index = annotation.end()
                else:
                    index += 1
        elif state == "line":
            if char == "\n":
                state = "code"
            index += 1
        elif state == "block":
            if source.startswith("/*", index):
                block_depth += 1
                index += 2
            elif source.startswith("*/", index):
                block_depth -= 1
                index += 2
                if block_depth == 0:
                    state = "code"
            else:
                index += 1
        elif state == "raw":
            if source.startswith('"""', index):
                state = "code"
                index += 3
            else:
                index += 1
        elif state == "string":
            if char == "\\":
                index += 2
            elif char == '"':
                state = "code"
                index += 1
            else:
                index += 1
        else:
            if char == "\\":
                index += 2
            elif char == "'":
                state = "code"
                index += 1
            else:
                index += 1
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
    for module in ENGINE_MODULES:
        if module_tests[module] > 1:
            fail(
                f"{module}: {module_tests[module]} @Test methods, but the docs describe one "
                "engine template test per module"
            )
    counts = {
        "library": module_tests["library"],
        "sample": module_tests["calendarviewsample"],
        "engine_templates": sum(1 for module in ENGINE_MODULES if module_tests[module]),
        "modules": sum(1 for tests in module_tests.values() if tests),
        "total": module_tests["library"]
        + module_tests["calendarviewsample"]
        + sum(module_tests[module] for module in ENGINE_MODULES),
    }
    return counts, module_tests


@dataclass(frozen=True)
class CountClaim:
    """One documented sentence or command comment quoting a counted test inventory."""

    relative: str
    label: str
    pattern: str
    numbers: dict[str, str]
    engine_group: str | None = None
    grouped: tuple[str, tuple[str, ...]] | None = None
    word: tuple[str, str] | None = None
    per_module: str | None = None
    modules_group: str | None = None


INSTRUMENTATION_CLAIMS = (
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "current inventory summary",
        r"inventory: \*\*(?P<total>\d+) test methods\*\* \((?P<library>\d+) library, "
        r"(?P<sample>\d+) sample, plus one engine template test each in (?P<engine>[^)]*)\)",
        {"total": "total", "library": "library", "sample": "sample"},
        engine_group="engine",
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "expanded-suite status",
        r"The expanded (?P<grouped>\d+)-test library/sample suite has not run in CI",
        {},
        grouped=("grouped", ("library", "sample")),
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "test inventory",
        r"suite contains \*\*(?P<total>\d+) test methods\*\* across (?P<modules_word>[a-z]+) "
        r"modules: \*\*(?P<library>\d+) in `:library`\*\*, \*\*(?P<sample>\d+) in "
        r"`:calendarviewsample`\*\*, and \*\*one `ExampleInstrumentedTest` in each of "
        r"(?P<engine>[^*]+)\*\*",
        {"total": "total", "library": "library", "sample": "sample"},
        engine_group="engine",
        word=("modules_word", "modules"),
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "engine template inventory",
        r"\((?P<per_module>\d+) tests? per module\)",
        {},
        per_module="per_module",
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "verification summary",
        r"grown to \*\*(?P<library>\d+) library and (?P<sample>\d+) sample tests\*\* "
        r"\((?P<grouped>\d+) total\); counting the (?P<engine_word>[a-z]+) engine "
        r"`ExampleInstrumentedTest` templates .*?inventory of \*\*(?P<total>\d+) tests\*\*",
        {"library": "library", "sample": "sample", "total": "total"},
        grouped=("grouped", ("library", "sample")),
        word=("engine_word", "engine_templates"),
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "workflow scope",
        r"builds and runs only `:library` and `:calendarviewsample` \((?P<grouped>\d+) tests\)",
        {},
        grouped=("grouped", ("library", "sample")),
    ),
    CountClaim(
        "docs/COMPOSE_TESTS.md",
        "compile-check note",
        r"All (?P<total>\d+) compile locally",
        {"total": "total"},
    ),
    CountClaim(
        "docs/SAMPLE_UI_TESTS.md",
        "sample inventory status",
        r"contributes \*\*(?P<sample>\d+) of the (?P<total>\d+)\*\* checked-in instrumentation "
        r"tests \((?P<library>\d+) in `:library`, (?P<sample_again>\d+) in "
        r"`:calendarviewsample`, plus one generated template test in each of (?P<engine>[^)]*)\)",
        {"sample": "sample", "total": "total", "library": "library", "sample_again": "sample"},
        engine_group="engine",
    ),
    CountClaim(
        "docs/SAMPLE_UI_TESTS.md",
        "expanded-suite status",
        r"the expanded suite \((?P<library>\d+) library and (?P<sample>\d+) sample tests\) "
        r"has not run",
        {"library": "library", "sample": "sample"},
    ),
    CountClaim(
        "docs/SAMPLE_UI_TESTS.md",
        "compile-check note",
        r"Those (?P<total>\d+) tests are compile-verified",
        {"total": "total"},
    ),
    CountClaim(
        "docs/SAMPLE_UI_TESTS.md",
        "workflow scope",
        r"execution of the expanded (?P<grouped>\d+)-test library/sample suite",
        {},
        grouped=("grouped", ("library", "sample")),
    ),
    CountClaim(
        "docs/SETUP.md",
        "instrumentation inventory",
        r"holds the (?P<total>\d+) instrumentation tests \((?P<library>\d+) in `:library` "
        r".*?, (?P<sample>\d+) in `:calendarviewsample` .*?, plus one template check in each of "
        r"(?P<engine>[^)]*)\)",
        {"total": "total", "library": "library", "sample": "sample"},
        engine_group="engine",
    ),
    CountClaim(
        "docs/DEVELOPMENT.md",
        "instrumentation compile note",
        r"proves all (?P<total>\d+) instrumentation tests compile",
        {"total": "total"},
    ),
    CountClaim(
        "AGENTS.md",
        "library instrumentation command",
        r"# (?P<library>\d+) instrumented tests \(compile only, no emulator\)",
        {"library": "library"},
    ),
    CountClaim(
        "AGENTS.md",
        "sample instrumentation command",
        r"# (?P<sample>\d+) sample instrumentation tests \(compile only\)",
        {"sample": "sample"},
    ),
)


def check_claims(
    claims: tuple[CountClaim, ...],
    counts: dict[str, int],
    module_tests: dict[str, int],
    module_names: tuple[str, ...],
    source_label: str,
) -> None:
    normalized: dict[str, str] = {}
    for claim in claims:
        if claim.relative not in normalized:
            normalized[claim.relative] = " ".join(read(claim.relative).split())
        match = re.search(claim.pattern, normalized[claim.relative])
        if not match:
            fail(
                f"{claim.relative}: could not read the documented {claim.label}; "
                "update scripts/check-docs.py if the sentence moved"
            )
            continue
        for group, key in claim.numbers.items():
            documented = int(match.group(group))
            if documented != counts[key]:
                fail(
                    f"{claim.relative}: {claim.label} says {documented} "
                    f"{key.replace('_', ' ')}, {source_label} have {counts[key]}"
                )
        if claim.grouped:
            group, keys = claim.grouped
            documented = int(match.group(group))
            counted = sum(counts[key] for key in keys)
            if documented != counted:
                fail(
                    f"{claim.relative}: {claim.label} says {documented} for "
                    f"{' plus '.join(keys)}, {source_label} have {counted}"
                )
        if claim.word:
            group, key = claim.word
            word = match.group(group)
            if NUMBER_WORDS.get(word) != counts[key]:
                fail(
                    f"{claim.relative}: {claim.label} says '{word}' "
                    f"{key.replace('_', ' ')}, {source_label} have {counts[key]}"
                )
        if claim.per_module:
            documented = int(match.group(claim.per_module))
            per_module = {module_tests[module] for module in module_names}
            if per_module != {documented}:
                noun = "test" if documented == 1 else "tests"
                fail(
                    f"{claim.relative}: {claim.label} says {documented} {noun} per engine "
                    f"module, {source_label} have "
                    f"{', '.join(str(n) for n in sorted(per_module))}"
                )
        if claim.modules_group:
            documented = {
                name: int(count)
                for name, count in re.findall(
                    r"`([A-Za-z][A-Za-z0-9-]*)` (\d+)", match.group(claim.modules_group)
                )
            }
            if set(documented) != set(module_names):
                fail(
                    f"{claim.relative}: {claim.label} lists "
                    f"{', '.join(sorted(documented)) or 'no modules'}; the guard models "
                    f"{', '.join(sorted(module_names))}"
                )
            for module, documented_count in documented.items():
                if module in module_tests and documented_count != module_tests[module]:
                    fail(
                        f"{claim.relative}: {claim.label} says {documented_count} tests in "
                        f"{module}, its test source set has {module_tests[module]}"
                    )
        if claim.engine_group:
            documented = set(re.findall(r"`:([A-Za-z0-9-]+)`", match.group(claim.engine_group)))
            expected = {module for module in module_names if module_tests[module]}
            if documented != expected:
                fail(
                    f"{claim.relative}: {claim.label} lists "
                    f"{', '.join(sorted(documented)) or 'no engine modules'}; {source_label} "
                    f"have {', '.join(sorted(expected)) or 'none'}"
                )


def check_class_inventory() -> None:
    """Match each per-class count in the inventory list to its androidTest file."""
    documented = {
        name: int(count)
        for name, count in CLASS_INVENTORY.findall(" ".join(read(COMPOSE_TESTS).split()))
        if name != GENERATED_TEMPLATE
    }
    files: dict[str, list[Path]] = {}
    for pattern in ("*/src/androidTest/**/*.kt", "*/src/androidTest/**/*.java"):
        for path in ROOT.glob(pattern):
            files.setdefault(path.stem, []).append(path)
    for name, documented_count in documented.items():
        matches = files.get(name, [])
        if len(matches) != 1:
            fail(
                f"{COMPOSE_TESTS}: the inventory names {name}, but no single androidTest "
                "file matches it"
            )
            continue
        actual = count_test_annotations(matches[0])
        if actual != documented_count:
            fail(
                f"{COMPOSE_TESTS}: {name} lists {documented_count} test(s), its androidTest "
                f"file has {actual}"
            )
    tested = {
        path.stem
        for paths in files.values()
        for path in paths
        if path.stem != GENERATED_TEMPLATE and count_test_annotations(path) > 0
    }
    missing = tested - set(documented)
    if missing:
        fail(f"{COMPOSE_TESTS}: the inventory omits {', '.join(sorted(missing))}")


INSTRUMENTATION_COUNTS, INSTRUMENTATION_MODULES = instrumentation_inventory()
check_claims(
    INSTRUMENTATION_CLAIMS,
    INSTRUMENTATION_COUNTS,
    INSTRUMENTATION_MODULES,
    ENGINE_MODULES,
    "androidTest sources",
)
check_class_inventory()

# --- Unit-test inventory ---------------------------------------------------------------------
# The same @Test counting feeds the JVM, Android-host, sample, JS and Wasm counts the docs quote.
# The seven KMP modules target jvm, js and wasmJs; all but the pure :calendar-chinese-native
# engine also target Android. The Android-only :calendar-glance module is modeled separately.
# :calendarviewsample, :calendarwearsample and :kmp-sample are separate sample suites.
# The count is static: it sees @Test annotations, not Gradle test filters or @Ignore.
LIBRARY_MODULES = (
    "library",
    "calendar-gregorian",
    "calendar-hijri",
    "calendar-solarHijri",
    "calendar-solarHijri-native",
    "calendar-chinese-native",
    "calendar-chinese-compose",
)
UNIT_TEST_SOURCE_SETS = {
    **{module: {"commonTest", "jvmTest"} for module in LIBRARY_MODULES},
    "calendar-glance": {"androidHostTest"},
    "calendarviewsample": {"test"},
    "calendarwearsample": {"test"},
    "kmp-sample": {"commonTest"},
}


def count_test_directory(relative: str) -> int:
    total = 0
    for pattern in ("**/*.kt", "**/*.java"):
        for path in (ROOT / relative).glob(pattern):
            total += count_test_annotations(path)
    return total


def test_inventory() -> tuple[dict[str, int], dict[str, int]]:
    common = {
        module: count_test_directory(f"{module}/src/commonTest") for module in LIBRARY_MODULES
    }
    jvm = {module: count_test_directory(f"{module}/src/jvmTest") for module in LIBRARY_MODULES}
    common_total = sum(common.values())
    glance_host = count_test_directory("calendar-glance/src/androidHostTest")
    sample = count_test_directory("calendarviewsample/src/test")
    wear_sample = count_test_directory("calendarwearsample/src/test")
    counts = {
        "common": common_total,
        "jvm": common_total + sum(jvm.values()),
        "library_jvm": jvm["library"],
        "chinese_compose_jvm": jvm["calendar-chinese-compose"],
        # Shared suites of the six Android KMP modules plus the Android-only Glance host tests.
        "android_host": common_total - common["calendar-chinese-native"] + glance_host,
        "glance_host": glance_host,
        "kmp_sample": count_test_directory("kmp-sample/src/commonTest"),
        "sample": sample,
        "wear_sample": wear_sample,
        "samples_total": sample + wear_sample,
        "js": common_total,
        "wasm_browser": common_total,
        "per_runner": common_total,
        "wasm_node": common["calendar-chinese-native"],
    }
    return counts, common


def check_unmodeled_test_sources() -> None:
    for source_dir in ROOT.glob("*/src/*"):
        if not source_dir.is_dir() or source_dir.name == "androidTest":
            continue
        module = source_dir.relative_to(ROOT).parts[0]
        if source_dir.name in UNIT_TEST_SOURCE_SETS.get(module, set()):
            continue
        tests = count_test_directory(str(source_dir.relative_to(ROOT)))
        if tests:
            fail(
                f"{source_dir.relative_to(ROOT)}: {tests} @Test methods in an unmodeled "
                "test source set; extend scripts/check-docs.py"
            )


ANDROID_TARGET = re.compile(r"^\s+android\s*\{", re.MULTILINE)


def gradle_block(build: str, header: str) -> str | None:
    """Return the brace-balanced body of a Gradle target block, if declared."""
    match = re.search(header, build, re.MULTILINE)
    if not match:
        return None
    start = build.find("{", match.start())
    if start < 0:
        return None
    depth = 0
    for index in range(start, len(build)):
        char = build[index]
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return build[start : index + 1]
    return None


def check_sample_targets() -> None:
    """The 79 sample tests and the +10 counts depend on the sample module wiring."""
    for module in ("calendarviewsample", "calendarwearsample"):
        sample = read(f"{module}/build.gradle.kts")
        if sample and not re.search(r"android\.application", sample):
            fail(
                f"{module}: no Android application plugin, but its sample tests "
                "need testDebugUnitTest"
            )
    build = read("kmp-sample/build.gradle.kts")
    if not build:
        return
    if ANDROID_TARGET.search(build) is None:
        fail(
            "kmp-sample: no Android target, but the docs add its 10 tests to "
            "testAndroidHostTest"
        )
    wasm = gradle_block(build, r"^\s+wasmJs\s*\{")
    if wasm is None:
        fail("kmp-sample: no wasmJs target, but the docs add its 10 tests to wasmJsBrowserTest")
    elif not re.search(r"^\s+browser\s*\{", wasm, re.MULTILINE):
        fail("kmp-sample: no browser tests in its wasmJs target, but the docs add them")
    if re.search(r"^\s+js\s*\{", build, re.MULTILINE):
        fail("kmp-sample: declares a js target, but the documented JS count excludes it")
    if re.search(r"^\s+jvm\s*(?:\(\s*\)|\{)", build, re.MULTILINE):
        fail("kmp-sample: declares a plain jvm target, but the documented JVM count excludes it")


def check_test_targets() -> None:
    """The quoted counts assume these Gradle targets and test tasks still exist."""
    for module in LIBRARY_MODULES:
        build = read(f"{module}/build.gradle.kts")
        if not build:
            continue
        if not re.search(r"^\s+jvm\s*(?:\(\s*\)|\{)", build, re.MULTILINE):
            fail(f"{module}: no plain jvm target, but the documented JVM count includes it")
        js = gradle_block(build, r"^\s+js\s*\{")
        if js is None:
            fail(f"{module}: no js target, but the documented JS count includes it")
        else:
            if not re.search(r"^\s+nodejs\s*(?:\(\s*\)|\{)", js, re.MULTILINE):
                fail(f"{module}: no nodejs() in its js target, but jsNodeTest is documented")
            if not re.search(r"^\s+browser\s*\{", js, re.MULTILINE):
                fail(
                    f"{module}: no browser tests in its js target, but jsBrowserTest is "
                    "documented"
                )
        wasm = gradle_block(build, r"^\s+wasmJs\s*\{")
        if wasm is None:
            fail(f"{module}: no wasmJs target, but the documented Wasm count includes it")
        elif not re.search(r"^\s+browser\s*\{", wasm, re.MULTILINE):
            fail(
                f"{module}: no browser tests in its wasmJs target, but wasmJsBrowserTest "
                "is documented"
            )
        has_android = ANDROID_TARGET.search(build) is not None
        if module == "calendar-chinese-native":
            if has_android:
                fail(
                    "calendar-chinese-native: declares an Android target, but the docs count "
                    "seven Android modules and exclude it"
                )
        elif not has_android:
            fail(
                f"{module}: no Android target, but the documented Android-host count "
                "includes it"
            )
    glance_build = read("calendar-glance/build.gradle.kts")
    if glance_build:
        if ANDROID_TARGET.search(glance_build) is None:
            fail("calendar-glance: no Android target, but its host tests are documented")
        if not re.search(r"withHostTest", glance_build):
            fail("calendar-glance: no withHostTest, but its host tests are documented")
    check_sample_targets()


TEST_COUNT_CLAIMS = (
    CountClaim(
        "AGENTS.md",
        "JVM test command",
        r"# (?P<jvm>\d+) KMP JVM tests across all 7 modules",
        {"jvm": "jvm"},
    ),
    CountClaim(
        "AGENTS.md",
        "Android-host test command",
        r"# (?P<android_host>\d+) tests on the Android host "
        r"\(\+(?P<kmp_sample>\d+) in :kmp-sample\)",
        {"android_host": "android_host", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "AGENTS.md",
        "Glance host test command",
        r"# (?P<glance_host>\d+) Android host tests",
        {"glance_host": "glance_host"},
    ),
    CountClaim(
        "AGENTS.md",
        "sample test command",
        r"# (?P<sample>\d+) sample unit tests",
        {"sample": "sample"},
    ),
    CountClaim(
        "AGENTS.md",
        "Wear sample test command",
        r"# (?P<wear_sample>\d+) Wear sample unit tests",
        {"wear_sample": "wear_sample"},
    ),
    CountClaim(
        "AGENTS.md",
        "JS test command",
        r"# (?P<js>\d+) JS tests per runner across all 7 modules",
        {"js": "js"},
    ),
    CountClaim(
        "AGENTS.md",
        "Wasm browser test command",
        r"# (?P<wasm_browser>\d+) Wasm tests in headless Chrome across all 7 modules "
        r"\(\+(?P<kmp_sample>\d+) in :kmp-sample\)",
        {"wasm_browser": "wasm_browser", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "AGENTS.md",
        "Wasm node test command",
        r"# (?P<wasm_node>\d+) Wasm tests on Node\.js",
        {"wasm_node": "wasm_node"},
    ),
    CountClaim(
        "docs/GETTING_STARTED.md",
        "Android-host test command",
        r"# (?P<android_host>\d+) tests on the Android host "
        r"\(\+(?P<kmp_sample>\d+) in :kmp-sample\)",
        {"android_host": "android_host", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "JVM test command",
        r"# (?P<jvm>\d+) KMP JVM tests across all 7 modules",
        {"jvm": "jvm"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Android-host test command",
        r"# (?P<android_host>\d+) tests on the Android host "
        r"\(\+(?P<kmp_sample>\d+) in :kmp-sample\)",
        {"android_host": "android_host", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Glance host test command",
        r"# (?P<glance_host>\d+) Android host tests",
        {"glance_host": "glance_host"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "sample test command",
        r"# (?P<sample>\d+) sample JVM tests",
        {"sample": "sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Wear sample test command",
        r"# (?P<wear_sample>\d+) Wear sample unit tests",
        {"wear_sample": "wear_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "JS test command",
        r"# (?P<js>\d+) JS tests per runner in Node & Chrome",
        {"js": "js"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Wasm node test command",
        r"# (?P<wasm_node>\d+) Wasm engine tests on Node\.js",
        {"wasm_node": "wasm_node"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Wasm browser test command",
        r"# (?P<wasm_browser>\d+) Wasm tests in Chrome across all 7 modules "
        r"\(\+(?P<kmp_sample>\d+) in :kmp-sample\)",
        {"wasm_browser": "wasm_browser", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "commonTest inventory",
        r"`commonTest` holds (?P<common>\d+) shared tests across the seven library modules "
        r"\((?P<modules>[^)]*)\)",
        {"common": "common"},
        modules_group="modules",
    ),
    CountClaim(
        "docs/SETUP.md",
        "jvmTest inventory",
        r"`jvmTest` runs (?P<jvm>\d+) tests \(`commonTest` (?P<common>\d+) \+ "
        r"(?P<library_jvm>\d+) `CalendarLocaleJavaTest` cases in `:library` \+ "
        r"(?P<chinese_compose_jvm>\d+) `ChineseJvmBenchmarkTest` \+ "
        r"3 exhaustive range tests",
        {
            "jvm": "jvm",
            "common": "common",
            "library_jvm": "library_jvm",
            "chinese_compose_jvm": "chinese_compose_jvm",
        },
    ),
    CountClaim(
        "docs/SETUP.md",
        "Android-host inventory",
        r"`testAndroidHostTest` runs (?P<android_host>\d+) tests across the seven Android KMP "
        r"modules \(plus (?P<kmp_sample>\d+) in `:kmp-sample`\)",
        {"android_host": "android_host", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "JS/Wasm per-runner inventory",
        r"`wasmJsBrowserTest` \((?P<per_runner>\d+) each; `wasmJsBrowserTest` at the root adds "
        r"(?P<kmp_sample>\d+) `:kmp-sample` tests\)",
        {"per_runner": "per_runner", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "Wasm node inventory",
        r"additionally runs (?P<wasm_node>\d+) engine fixtures on `wasmJsNodeTest`",
        {"wasm_node": "wasm_node"},
    ),
    CountClaim(
        "docs/SETUP.md",
        "sample inventory",
        r"The Android sample apps keep (?P<samples_total>\d+) JVM tests in `src/test` in total "
        r"\(`:calendarviewsample` (?P<sample>\d+), `:calendarwearsample` (?P<wear_sample>\d+)\)",
        {
            "samples_total": "samples_total",
            "sample": "sample",
            "wear_sample": "wear_sample",
        },
    ),
    CountClaim(
        "docs/DEVELOPMENT.md",
        "JVM test step",
        r"\((?P<jvm>\d+) KMP JVM tests\)",
        {"jvm": "jvm"},
    ),
    CountClaim(
        "docs/DEVELOPMENT.md",
        "Android-host test step",
        r"\((?P<android_host>\d+) tests on the Android host runtime plus "
        r"(?P<kmp_sample>\d+) in `:kmp-sample`\)",
        {"android_host": "android_host", "kmp_sample": "kmp_sample"},
    ),
    CountClaim(
        "docs/DEVELOPMENT.md",
        "sample test step",
        r"\((?P<samples_total>\d+) sample tests\)",
        {"samples_total": "samples_total"},
    ),
)

TEST_COUNTS, MODULE_COMMON = test_inventory()
check_unmodeled_test_sources()
check_test_targets()
check_claims(TEST_COUNT_CLAIMS, TEST_COUNTS, MODULE_COMMON, LIBRARY_MODULES, "test sources")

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
