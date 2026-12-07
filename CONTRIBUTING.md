# Contributing

Thanks for improving `android-calendarview`. This guide covers the local workflow for changes to the
Kotlin Multiplatform library and its calendar engines. Read [AGENTS.md](AGENTS.md) first; it contains
the binding architecture and change rules.

## Before you start

- All code, comments, KDoc, documentation and commit messages are **English only**.
- Keep the change **minimal and focused**. Do not reformat untouched files, rename unrelated
  symbols, or add a dependency without explicit approval.
- The calendar engines must stay self-written pure Kotlin. Do not add an ICU wrapper, copy external
  calendar code or data tables, or claim a platform that has no runtime evidence.
- Read [ARCHITECTURE.md](docs/ARCHITECTURE.md) for the module graph and
  [DEVELOPMENT.md](docs/DEVELOPMENT.md) for recurring implementation patterns.

## Toolchain

The verified local toolchain is JDK 17, Android SDK Platform `37.1`
(`platforms;android-37.1`), Build-Tools `36.0.0`, Node.js/Yarn, and headless Chrome. Gradle is
provided by the wrapper. [SETUP.md](docs/SETUP.md) documents the SDK and environment details.

## Build and test

Run the checks that cover your change. The commands below are the repository's documented checks:

```bash
# Build the library modules through the Android sample
bash ./gradlew :calendarviewsample:assembleDebug

# Shared logic suites
bash ./gradlew jvmTest testAndroidHostTest :calendarviewsample:testDebugUnitTest
bash ./gradlew jsNodeTest jsBrowserTest :calendar-chinese-native:wasmJsNodeTest wasmJsBrowserTest
bash ./gradlew :calendar-chinese-native:linuxX64Test

# Static checks
bash ./gradlew lint
bash scripts/check-commonmain-purity.sh
bash ./gradlew :library:compileAndroidDeviceTest :calendarviewsample:compileDebugAndroidTestKotlin
```

Native runtime tests for Apple and `linuxArm64` cannot run on an x86_64 Linux host. The Windows
engine test (`:calendar-chinese-native:mingwX64Test`) needs a Windows host. Report any check you
could not run and why in the pull request.

## Public API, KLIB and purity guards

Public composable signatures are API. Add new options as **defaulted parameters before the trailing
lambdas** so existing calls keep compiling. When an existing signature must change, keep a
`@Deprecated(..., level = DeprecationLevel.HIDDEN)` overload with the previous parameter list, as the
engine modules already do.

```bash
# Rebuild the Android AARs and engine JVM jar, then compare the JVM API
bash ./gradlew assembleAndroidMain :calendar-chinese-native:jvmJar
bash scripts/api-check.sh
bash scripts/api-check.sh --update        # only after an intentional API change

# Compare the iosArm64 public ABI
bash ./gradlew iosArm64MainKlibrary
bash scripts/klib-api-check.sh
bash scripts/klib-api-check.sh --update   # only after an intentional API change
```

The checked-in `api/*.api` and `api/klib/*.abi` files make API changes reviewable. Never update a
dump just to silence a failing check: confirm the change is intentional and reflected in KDoc,
README or the usage guide. See [COMPATIBILITY.md](docs/COMPATIBILITY.md) for the versioning policy.

## Code style

- 4-space indentation, KDoc in English, trailing commas where the file already uses them.
- Package layout stays under `src/commonMain/kotlin` or the platform source set.
- Public composables are stateless and controlled; the caller owns selection, navigation and the
  visible month.
- Day identity is always the epoch day (`Long`). Do not key selection or callbacks by formatted
  dates or calendar-specific objects.
- Do not edit generated or build output (`build/`, `.gradle/`, `.kotlin/`).
- Do not weaken tests, lint or build settings to make a check pass.

## Commits and pull requests

- Keep one logical change per commit and include only the files that belong to it.
- Update the documentation named in the table in [AGENTS.md](AGENTS.md): README for user-facing
  features, SETUP for toolchain changes, PROJECT_STATUS for a completed session, and the API dumps
  for public API changes.
- Include the checks you ran (and any you could not run) in the pull request description.
- Do not force-push or merge into `master` without maintainer approval. Do not rewrite published
  history or move release tags.

## Reporting a bug

Use the [bug report form](.github/ISSUE_TEMPLATE/bug_report.yml) and include the module and version,
target, Kotlin/Compose versions, locale and font scale, a minimal reproduction, and expected versus
actual behavior. For a security issue, follow [SECURITY.md](SECURITY.md) instead of opening a public
issue.

CI runs on Linux, plus the emulator and native runtime workflows described in [CI.md](docs/CI.md).
A workflow commit is not evidence of a successful run; link the exact run when reporting a result.
