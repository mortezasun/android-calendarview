# Setup

Verified on 2026-12-07 on Linux (OpenJDK `17.0.21`, Android SDK Platform `37.1`, Build-Tools
`36.0.0`) and on 2026-12-25 on Windows (Android Studio JBR 25, Android SDK Platform `37.1`,
Gradle `9.9.4`) against the Kotlin `2.5.0` / Compose Multiplatform `1.13.0` tree (`master`).
The GitHub workflows configure Temurin JDK 17; their historical `3.0.0` runs and the
post-release checks are recorded in [PROJECT_STATUS.md](PROJECT_STATUS.md).

## Required tools

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 17 | Minimum and default for AGP 9.5 and Kotlin `2.5.0` compiler; local & CI verification use JDK 17 (`17.0.21`). |
| Gradle | 9.9.4 | Provided by the wrapper; do not install a separate Gradle. |
| Android Gradle Plugin | 9.5.3 | Resolved from `google()` via `gradle/libs.versions.toml`. |
| Android SDK Platform | API 37.1 | SDK Manager package `platforms;android-37.1`. Required by `compileSdk` `37` (`minorApiLevel = 1`) for Compose Multiplatform `1.13.0`. |
| Android SDK Build-Tools | 36.0.0 | Minimum and locally verified version for AGP 9.5. |
| Android SDK Platform-Tools | current | Only needed to install/run the APK on a device. |
| Node.js / Yarn / Chrome | managed + system Chrome | Gradle fetches Node/Yarn/Binaryen via central Ivy repos; headless Chrome is needed for `jsBrowserTest` and `wasmJsBrowserTest`. |

`targetSdk` is 37; `minSdk` is 27 on the library modules and `:calendarviewsample`, and 30 on
`:calendarwearsample`. Java/Kotlin target is JVM 17. Kotlin compilation goes through
AGP 9's built-in Kotlin support; the `kotlin-android` plugin is intentionally not applied in the
modules, and the Kotlin version in the catalog matches Kotlin Multiplatform (`2.5.0`).

## Android SDK configuration

The repository does not contain `local.properties`; it is gitignored. Either

- set `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to the SDK directory, or
- create `local.properties` locally with `sdk.dir=/absolute/path/to/Android/Sdk`.

Do not commit that file.

Install the required packages:

```bash
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-37.1" "build-tools;36.0.0"
```

## Build and run

```bash
# The wrapper is tracked without the executable bit in some clones
chmod +x gradlew

# Build the demo app; this compiles :library and all calendar modules
./gradlew :calendarviewsample:assembleDebug

# APK
# calendarviewsample/build/outputs/apk/debug/calendarviewsample-debug.apk

# Install on a connected device/emulator
adb install -r calendarviewsample/build/outputs/apk/debug/calendarviewsample-debug.apk
```

The demo app has two activities: `LauncherActivity` (configurable calendar screen, including the
synchronized calendar inside an `AlertDialog`) and `HeatMapViewActivity` (heatmap screen).
`LauncherActivity` is the launcher entry point.

The Wear OS sample app is a separate module (`:calendarwearsample`, `minSdk` 30) with
`CalendarWearActivity` as its launcher and a Glance Wear widget service:

```bash
./gradlew :calendarwearsample:assembleDebug
# calendarwearsample/build/outputs/apk/debug/calendarwearsample-debug.apk
adb install -r calendarwearsample/build/outputs/apk/debug/calendarwearsample-debug.apk
```

The KMP sample has a separate Android host app:

```bash
./gradlew :kmp-sample-android:assembleDebug
# KMP sample APK
# kmp-sample-android/build/outputs/apk/debug/kmp-sample-android-debug.apk
```

`:kmp-sample-android` is a small application module that wraps the `:kmp-sample` library in an
installable debug APK. The launcher activity, label and theme come from the library manifest.

Building only the core library:

```bash
./gradlew :library:assembleAndroidMain
```

## Build setup

- The KMP modules use `kotlin { android { ... } }`, apply `com.android.lint` and opt in to
  `withHostTest {}`/`withDeviceTest {}`; `src/androidTest/java` is mapped into
  `androidDeviceTest`.
- Compose dependencies use the explicit `org.jetbrains.compose.*` coordinates from
  `gradle/libs.versions.toml`; the deprecated plugin dependency accessors are not used.
- `kotlin.native.ignoreDisabledTargets=true` in `gradle.properties` keeps configuration quiet on
  hosts that cannot build the iOS targets.

## Tests and lint

```bash
./gradlew jvmTest                                 # 294 KMP JVM tests across all 7 modules
./gradlew testAndroidHostTest                     # 278 tests on the Android host (+21 in :kmp-sample)
./gradlew :calendarviewsample:testDebugUnitTest   # 89 sample JVM tests
./gradlew :calendarwearsample:testDebugUnitTest   # 10 Wear sample unit tests
./gradlew :calendar-glance:testAndroidHostTest    # 7 Android host tests (included in 278)
./gradlew jsNodeTest jsBrowserTest                # 287 JS tests per runner in Node & Chrome
./gradlew :calendar-chinese-native:wasmJsNodeTest # 16 Wasm engine tests on Node.js
./gradlew wasmJsBrowserTest                       # 287 Wasm tests in Chrome across all 7 modules (+21 in :kmp-sample)
./gradlew :calendar-chinese-native:linuxX64Test   # 16 Kotlin/Native Linux x64 tests
./gradlew :calendar-chinese-native:mingwX64Test   # 16 Kotlin/Native Windows tests (Windows host)
./gradlew lint                                    # Android Lint for the seven Android KMP modules and both sample apps
python3 scripts/check-docs.py                     # version, test-count, branch-trigger and relative-link guards

# Isolated consumers of the just-published artifacts (publishToMavenLocal first)
./gradlew -p tools/consumer-check :jvm-consumer:run :desktop-consumer:run \
  :js-consumer:jsNodeProductionRun :wasm-consumer:wasmJsNodeTest \
  -PconsumerRepo="$HOME/.m2/repository"
./gradlew :library:compileAndroidDeviceTest :calendarviewsample:compileDebugAndroidTestKotlin
```

`commonTest` holds 287 shared tests across the seven library modules (`library` 119, `calendar-gregorian`
35, `calendar-hijri` 37, `calendar-solarHijri` 22, `calendar-solarHijri-native` 37,
`calendar-chinese-native` 16, `calendar-chinese-compose` 21): selection engine and saved-state
snapshots, month-cell and visible-window building, heatmap data and style validation, the Hijri
date-provider mapping, and engine month/week builders. `jvmTest` runs 294 tests (`commonTest` 287 + 3
`CalendarLocaleJavaTest` cases in `:library` + 1 `ChineseJvmBenchmarkTest` + 3 exhaustive
range tests in `:calendar-chinese-native`, `:calendar-solarHijri-native` and `:calendar-hijri`).
`testAndroidHostTest` runs 278 tests across the seven Android KMP modules (plus 21 in `:kmp-sample`).
The seven shared KMP modules execute their `commonTest` suites on `jsNodeTest`, `jsBrowserTest`, and
`wasmJsBrowserTest` (287 each; `wasmJsBrowserTest` at the root adds 21 `:kmp-sample` tests);
`:calendar-chinese-native` additionally runs 16 engine fixtures on `wasmJsNodeTest` and `linuxX64Test`.
The Android sample apps keep 99 JVM tests in `src/test` in total (`:calendarviewsample` 89,
`:calendarwearsample` 10), including one cross-engine epoch-day sweep. The
JVM-only exhaustive sweeps walk each engine's full supported range and do not change the JS or
Wasm counts.

Dokka and performance checks are available without joining the normal test gate:

```bash
./gradlew :dokkaGenerate            # HTML API reference in build/dokka/html
./gradlew :benchmarks:mainBenchmark # JVM performance smoke run; not part of check/build
```

Dokka `2.3.1` documents all eight published modules. The `:benchmarks` module uses
kotlinx-benchmark `0.6.0`; see [BENCHMARKS.md](BENCHMARKS.md).

`src/androidTest` holds the 85 instrumentation tests (33 in `:library` covering selection,
heatmaps, month header, week/agenda views, keyboard/focus, accessibility, scaffold/visible-window
reporting and template check, 49 in
`:calendarviewsample` covering sample acceptance, the Phase 1 boundary catalog, booking reference,
UI baseline recording, Chinese/Solar Hijri regression tests, adaptive layout and state restoration,
plus one template check in each of
`:calendar-gregorian`, `:calendar-hijri` and `:calendar-solarHijri`). The KMP modules map that directory into
`androidDeviceTest`, so
`compileAndroidDeviceTest` and `compileDebugAndroidTestKotlin` prove they compile without an
emulator; executing them requires a device or emulator.

## Dependencies and repositories

Repositories are defined centrally in `settings.gradle.kts` with
`RepositoriesMode.FAIL_ON_PROJECT_REPOS`:

- `google()` for AGP and AndroidX/Material,
- `mavenCentral()` for Kotlin, Compose Multiplatform, and JUnit,
- `https://jitpack.io` for JitPack consumption,
- Ivy endpoints for Node.js, Yarn, and Binaryen toolchains (so Kotlin/JS and Kotlin/Wasm stay
  compliant with `FAIL_ON_PROJECT_REPOS` after clearing per-plugin URLs in `build.gradle.kts`).

No module declares a third-party calendar dependency: the Hijri chronology comes from the
platform, and the Solar Hijri and Chinese engines are self-written.

## Secrets

The project needs no API keys, tokens or signing secrets for debug builds. Release signing is not
configured in the repository. Never commit keystores, `local.properties`, credentials or private
keys.

## Public API guard

The release AARs have a checked-in JVM API dump (public and protected members) in `api/`. After
assembling them, run:

```bash
./gradlew assembleAndroidMain :calendar-chinese-native:jvmJar
bash scripts/api-check.sh
```

`bash scripts/api-check.sh --update` regenerates the dumps after an intentional API change. The
script needs a JDK (`javap`, `jar`) and `unzip`; CI runs it in the assemble job. It compares
public and protected JVM signatures only, not Kotlin default values, annotations or source
compatibility.
Kotlin/Native ABI is guarded separately by `bash scripts/klib-api-check.sh` against
`api/klib/*.abi`; `bash scripts/check-commonmain-purity.sh` verifies that `commonMain` stays free
of platform APIs.

## Publishing

All six Compose KMP modules apply `maven-publish` under
`com.github.mortezasun.android-calendarview:<module>:<version>` (`library`, `calendar-gregorian`,
`calendar-hijri`, `calendar-solarHijri`, `calendar-solarHijri-native`, `calendar-chinese-compose`)
and publish root metadata plus `-android` AAR, `-jvm` JAR, and `-iosarm64`, `-iossimulatorarm64`,
`-macosarm64`, `-js`, and `-wasm-js` KLIB variants (8 artifact directories each, including sources
jars). The Android-only `:calendar-glance` module applies `maven-publish` too and publishes root
metadata plus an `-android` AAR (2 artifact directories).
`:calendar-chinese-native` publishes Kotlin Multiplatform metadata plus `-jvm`, `-linuxx64`,
`-linuxarm64`, `-mingwx64`, `-iosx64`, `-iosarm64`, `-iossimulatorarm64`, `-macosarm64`, `-js`, and
`-wasm-js` variants under the same group (11 artifact directories; Android consumers use its JVM
variant). The group and version are defined once in the root `build.gradle.kts`; the artifact id is
the module name. `:calendar-bom` publishes a `java-platform` POM with constraints for all eight
modules (`62` published artifact directories in total). `calendarviewsample` and
`calendarwearsample` are not published.
`jitpack.yml` pins JDK 17 for the JitPack build and publishes the BOM together with the modules.

```bash
./gradlew \
  :library:publishToMavenLocal \
  :calendar-gregorian:publishToMavenLocal \
  :calendar-hijri:publishToMavenLocal \
  :calendar-solarHijri:publishToMavenLocal \
  :calendar-solarHijri-native:publishToMavenLocal \
  :calendar-chinese-native:publishToMavenLocal \
  :calendar-chinese-compose:publishToMavenLocal \
  :calendar-glance:publishToMavenLocal \
  :calendar-bom:publishToMavenLocal
```

Artifacts land in `~/.m2/repository/com/github/mortezasun/android-calendarview/`. Verify all 62
publication directories, archive contents, and every Gradle Module Metadata reference, then run the
isolated JVM and minified Android release consumers (pass the same Maven repository used above):

```bash
bash scripts/verify-publication.sh /tmp/m2-review 3.2.0
./gradlew -p tools/consumer-check :jvm-consumer:run :android-consumer:assembleRelease \
  -PconsumerRepo=/tmp/m2-review
```

The consumer build is standalone: it has no `project(...)` or `includeBuild(...)` reference and
does not default to `mavenLocal()`. Check the generated POMs: each Compose `calendar-*` module
must depend on `...:library` in compile scope (and `calendar-solarHijri` on
`calendar-solarHijri-native`; `calendar-chinese-compose` on `calendar-chinese-native` and
`calendar-gregorian`), no calendar module may carry a third-party calendar dependency (the Hijri
chronology comes from the platform; the Solar Hijri and Chinese engines are self-written), and the
BOM must list all eight modules in `dependencyManagement` with the root version. The Chinese
engine POM must not reference AndroidX, Compose, Java date libraries or another calendar module.
The shared POM fields (name, description, URL, license, developer, SCM) come from the root build.
Maven Central signing and upload are not configured. JitPack built release `2.1.0` and `3.0.0`
(`a0c686e`) cleanly; see [PROJECT_STATUS.md](PROJECT_STATUS.md) and
[RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md).

## Known setup problems

1. **Old SDK command-line tools cannot see API 37.1.** They fail with
   `Package platforms;android-37 not found` or `Failed to find package 'platforms;android-37.1'`.
   Update the command-line tools, then install `platforms;android-37.1` — Compose Multiplatform
   `1.13.0` requires `minorApiLevel = 1` in its AAR metadata.
2. **`./gradlew: Permission denied`.** The repository tracks `gradlew` without the executable bit.
   Run `chmod +x gradlew` or `bash ./gradlew` (do not commit mode changes unless requested).
3. **Missing SDK location.** Without `ANDROID_HOME` or `local.properties`, Gradle stops during
   configuration with "SDK location not found".
4. **No JDK installed.** AGP 9.5 and Kotlin `2.5.0` require JDK 17 (`17.0.21` used locally).
5. **Kotlin/Native, JS and Wasm toolchains.** `:calendar-chinese-native:linuxX64Test`, Apple/MinGW
   KLIB tasks, and `jsBrowserTest`/`wasmJsBrowserTest` download the Kotlin/Native bundle, Node.js,
   Yarn, and Binaryen on first use; browser tests additionally require Chrome/Chromium and
   generate `kotlin-js-store/` lockfiles locally (`kotlin-js-store/` is ignored in `.gitignore`).
6. **`kotlinStoreYarnLock` mismatch after JS build changes.** If `kotlin-js-store/` exists locally
   and JS/Wasm targets change, run `./gradlew kotlinUpgradeYarnLock`.
