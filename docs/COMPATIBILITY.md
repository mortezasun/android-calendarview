# Compatibility and versioning

This page states what a consumer can rely on between releases. The exact verified state, including
open platform gates, is tracked in [PROJECT_STATUS.md](PROJECT_STATUS.md).

## Versioning

The project follows **Semantic Versioning** (`MAJOR.MINOR.PATCH`) for the eight published artifacts:

- **MAJOR** for a breaking public API or behavior change that requires consumer action;
- **MINOR** for additive API, new calendar options or new targets;
- **PATCH** for compatible fixes, documentation and metadata corrections.

All modules are released together at the root version. The `:calendar-bom` constrains the same
version for every module, and mixing module versions is not a supported configuration.

## Supported toolchain

The `3.1.x` line is built and published with:

| Component | Version |
|-----------|---------|
| Kotlin | `2.5.0` |
| Compose Multiplatform | `1.13.0` |
| Android Gradle Plugin | `9.5.3` |
| Gradle | `9.9.3` (wrapper) |
| JDK | 17 |
| `compileSdk` | `37.1` |
| `minSdk` | 27 |
| Compose BOM (Android sample) | `2026.12.00` |

A consumer should use a Kotlin/Compose toolchain that can read this metadata. If your project is on
an older Kotlin or Compose line, pin the library version that matches that line rather than assuming
forward compatibility; [GETTING_STARTED.md](GETTING_STARTED.md) lists the coordinates and the
migration notes.

## Target support

The six Compose modules target Android, JVM, `iosArm64`, `iosSimulatorArm64`, `macosArm64`, JS
(browser and Node.js) and Wasm (browser). `:calendar-glance` is Android-only.
`:calendar-chinese-native` adds `linuxX64`, `linuxArm64`, `mingwX64` and `iosX64`, and has no
Android target.

| Target | Artifact is published | Runtime test evidence |
|--------|-----------------------|-----------------------|
| Android | Yes | Emulator instrumentation on API 29 (phone and tablet workflows); API 27 library smoke is green |
| JVM | Yes | `jvmTest` on Linux CI |
| JS (Node.js and browser) | Yes | `jsNodeTest` and `jsBrowserTest` on Linux CI |
| Wasm (Node.js and browser) | Yes | `wasmJsNodeTest` and `wasmJsBrowserTest` on Linux CI |
| Linux x64 | Yes (`:calendar-chinese-native`) | `linuxX64Test` on Linux CI |
| Windows (`mingwX64`) | Yes (`:calendar-chinese-native`) | Scheduled `Native runtime` workflow on `windows-latest`; observed green |
| iOS/macOS (`ios*`, `macosArm64`) | Yes | Cross-compiled and KLIB-ABI-checked; `macosArm64Test` and `iosSimulatorArm64Test` jobs are scheduled in `Native runtime` but not yet observed green |
| Linux ARM64 | Yes (`:calendar-chinese-native`) | Scheduled `linuxArm64Test` on `ubuntu-24.04-arm`; not yet observed green |

"Published" means the artifact and its Gradle Module Metadata are produced by the publication
pipeline; it does not by itself prove execution on that target. Windows and the API 27 library smoke are green; the macOS, iOS simulator and `linuxArm64` jobs are scheduled and dispatchable, and their caveats are removed only after a green run is recorded on `master`.

## API stability and deprecation

Public API is the declarations that appear in `api/*.api` and `api/klib/*.abi`, not internal
implementation classes. The project keeps the public surface reviewable with those checked-in dumps.

- Additive changes are made with **defaulted parameters placed before the trailing lambdas**, so
  existing source calls keep compiling.
- When an existing signature changes, a `@Deprecated(..., level = DeprecationLevel.HIDDEN)` overload
  keeps the previous JVM/native signature for already-compiled consumers. The visible API and its
  hidden compatibility overload are both part of the reviewed dump.
- A source-visible declaration that is planned for removal is marked `@Deprecated` for at least one
  MINOR release before it is removed in the next MAJOR release. Hidden binary overloads may be
  removed only in a MAJOR release.
- Behavior changes that can alter rendered dates are treated as compatibility changes even when the
  signature is unchanged; they are called out in the release notes.

## Platform and sample scope

The Android demo (`:calendarviewsample`), the Wear OS sample (`:calendarwearsample`) and the KMP
sample (`:kmp-sample`) are demonstration projects, not published API. Their screens, state and
build files can change between releases.
Physical-device, foldable and TalkBack acceptance remain manual and are not implied by CI.

For the exact commands used to verify a change, see [CI.md](CI.md) and the "Verified commands"
section of [AGENTS.md](../AGENTS.md).
