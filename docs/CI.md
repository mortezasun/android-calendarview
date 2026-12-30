# CI workflows

Workflows live in `.github/workflows/`. Verification, publishing and documentation-guard workflows
run on pushes and pull requests for `master`; the documentation, native runtime and distribution
smoke workflows use the triggers described below. Library artifacts are not published, signed or deployed
by the verification workflows; the documentation workflow can deploy the site to GitHub Pages, and
the separate `Release` workflow creates a tag and GitHub Release only when a maintainer dispatches
it. Verification and publishing jobs use read-only repository permissions.

## Android verification

`.github/workflows/android-verification.yml` runs five independent jobs:

- **assemble**: `:calendarviewsample:assembleDebug :calendarwearsample:assembleDebug
  assembleAndroidMain :calendar-chinese-native:jvmJar
  :calendar-bom:generatePomFileForCalendarBomPublication`
  followed by `bash scripts/check-commonmain-purity.sh` and `bash scripts/api-check.sh`.
- **unit-tests**: `jvmTest :kmp-sample:desktopTest testAndroidHostTest
  :calendarviewsample:testDebugUnitTest :calendarwearsample:testDebugUnitTest jsNodeTest
  jsBrowserTest :calendar-chinese-native:wasmJsNodeTest wasmJsBrowserTest` plus the Python suites
  in `scripts/` and `tools/chinese-calendar/`.
- **native-engine**: `:calendar-chinese-native:linuxX64Test`, plus cross-compilation of
  `:calendar-chinese-native:linuxArm64MainKlibrary` and
  `:calendar-chinese-native:mingwX64MainKlibrary`.
- **lint**: `lint` for the seven Android KMP modules and both sample apps.
- **klib-api**: cross-compiles Apple KLIBs (`iosArm64MainKlibrary`,
  `iosSimulatorArm64MainKlibrary`, `macosArm64MainKlibrary`, `:calendar-chinese-native:iosX64MainKlibrary`)
  and runs `bash scripts/klib-api-check.sh` against the checked-in `api/klib/*.abi` snapshots.

The KMP library plugin creates no Android test or lint tasks, so the modules apply
`com.android.lint` and opt in to `withHostTest`/`withDeviceTest`; see
[ADR 0006](decisions/0006-kotlin-multiplatform-calendar-modules.md).

## Documentation guards

`.github/workflows/docs-guards.yml` runs `python3 scripts/check-docs.py` on every push and pull
request to `master`, and on demand. It has no Java or Android dependency and fails fast on:

- a current-version mismatch between the root `build.gradle.kts`, `AGENTS.md`'s current-work
  heading, the Getting Started toolchain line, the sample `versionName` lines, the status header, the
  README release line, the dependency snippets, or the consumer version fallbacks;
- an instrumentation inventory mismatch between the `@Test` methods under the `androidTest`
  source sets and the counts quoted in `docs/COMPOSE_TESTS.md` (module totals and per-class
  entries), `docs/SAMPLE_UI_TESTS.md`, `docs/SETUP.md`, `docs/DEVELOPMENT.md` or `AGENTS.md`;
- a JVM, Android-host, sample, JS or Wasm test-count mismatch between the `@Test` methods in the
  `commonTest`, `jvmTest` and sample `src/test` source sets and the counts quoted in
  `docs/SETUP.md`, `docs/DEVELOPMENT.md` or `AGENTS.md`, or a module whose targets or test tasks
  no longer match the wiring those counts assume;
- a workflow branch trigger other than `master`, or a `docs/CI.md` claim that the removed `update`
  branch or the merged KMP development line is still active;
- a relative Markdown link in the README, AGENTS, CONTRIBUTING, SECURITY or `docs/**` that does
  not resolve to a repository file.

The same job runs `gradle/actions/wrapper-validation` before the Python guard, so a replaced Gradle
wrapper jar fails the workflow.

## API documentation and the live demo

`.github/workflows/docs.yml` runs on pushes to `master` and via `workflow_dispatch`. It
executes `:dokkaGenerate` and `:kmp-sample:wasmJsBrowserDistribution`, then assembles one Pages
site: `/api/` (Dokka), `/demo/` (the Wasm sample) and `/` (`site/index.html`, which links both).
It always uploads the `dokka-html` and `pages-site` artifacts, and deploys with
`actions/deploy-pages` only when the repository Pages source reports `build_type: workflow`.

With any other Pages state the artifacts are the documented fallback. The job needs `pages: write`
and `id-token: write`, but no library publication credentials. For the post-release tooling run
`43863485535` the build job succeeded and uploaded `dokka-html`; the Pages deploy job was skipped
because the repository Pages source was not `build_type: workflow` and the Pages site returned
HTTP 404. Enabling Pages with GitHub Actions as the source remains a maintainer repository setting.

The README has no screenshot gallery yet: capturing the Android or Compose Desktop UI needs an
emulator or a display, so the checked-in demo and the generated API docs are the current visual
surface.

The `:benchmarks` module is intentionally not part of any CI workflow. Run
`:benchmarks:mainBenchmark` locally for the JVM baseline; its configuration and measured result
are in [BENCHMARKS.md](BENCHMARKS.md).

## Native runtime

`.github/workflows/native-runtime.yml` executes native test binaries instead of only cross-compiling
them. It runs nightly and through `workflow_dispatch`; it is deliberately not a pull-request gate
yet, because the first cold run downloads the Kotlin/Native toolchain and should not block
contributors. Add `push`/`pull_request` triggers once the matrix is green on `master`.

| Matrix entry | Runner | Task | Result directories |
|---|---|---|---|
| `windows-mingw-x64` | `windows-latest` | `:calendar-chinese-native:mingwX64Test` | one engine directory |
| `macos-arm64` | `macos-15` | `macosArm64Test` (all modules with the macOS target) | one directory per module |
| `ios-simulator-arm64` | `macos-15` | `iosSimulatorArm64Test` (all modules with the iOS simulator target) | one directory per module |
| `linux-arm64-build` + `linux-arm64` | `ubuntu-latest` → `ubuntu-24.04-arm` | `:calendar-chinese-native:linkDebugTestLinuxArm64` → `test.kexe --ktest_logger=GTEST` | GTest log summary |

`macos-15` is the arm64 label; `macos-15-intel` is the x64 image. The standard arm64 runner has
3 cores and 7 GB RAM, so a cold seven-module Kotlin/Native build can run out of memory. The retry
wrapper covers transient failures; if the job hits `OutOfMemoryError`, split the matrix per module
before promoting it to a pull-request gate.

All Gradle matrix entries set up Temurin JDK 17 and install the documented Android SDK packages,
because the multi-module build configures the Android modules even when only a native task runs.
Windows uses `scripts/install-android-sdk.ps1` (which resolves `sdkmanager.bat` from the SDK root
instead of PATH); macOS and Ubuntu use `scripts/install-android-sdk.sh` for the same packages. The
Windows checkout disables Git CRLF conversion before checkout so `gradlew` and `scripts/*.sh` keep
their LF endings. All Gradle jobs cache `~/.konan` under a key derived from the runner OS,
architecture and `gradle/libs.versions.toml`, and all reuse `scripts/run-gradle-with-retry.sh` for
the transient `HTTP 429` case; on final failure the wrapper saves the Gradle output to
`.ci-diagnostics/gradle-failure.txt` and emits a concise `::error::` annotation in GitHub Actions.

The native test step (id `tests`) runs the Gradle task with `--continue`, so one failing module
does not silently skip the remaining modules of the root lifecycle task. The job summary is written
by `scripts/summarize-native-test-results.sh`; the summarize step runs only when the test step was
not skipped, so its errors cannot mask an earlier failure. Failed tests are republished as check
annotations, because raw job logs require a signed-in GitHub account. The matrix declares the
modules that must produce results; the workflow fails when any of those directories is missing (the
error names the test-step outcome), and
the script accepts one directory per module, prints a row per module, and fails when any directory
executed no test (empty results, or every test skipped). An empty or unexpectedly skipped native
execution therefore cannot look green.
The root `macosArm64Test` task executes the `commonTest` logic suites of every module that declares
the macOS target; Compose UI tests stay emulator/device-verified.

The iOS simulator matrix entry runs on the same `macos-15` image. Before Gradle starts, it resolves
the first available iPhone in `simctl`, boots that UDID, waits for `bootstatus`, and exports the
UDID as `IOS_TEST_DEVICE`; the root build pins the `iosSimulatorArm64Test` task to it.

Kotlin/Native `2.5.0` does not support `linux-aarch64` as a host compiler, so
`:calendar-chinese-native:linuxArm64Test` is not registered on `ubuntu-24.04-arm`. The
`linux-arm64-build` job therefore cross-compiles `:calendar-chinese-native:linkDebugTestLinuxArm64`
on `ubuntu-latest` (`linux-x86_64`) and uploads `test.kexe`; the `linux-arm64` job downloads and
executes it natively on `ubuntu-24.04-arm` with `--ktest_logger=GTEST`, failing on non-zero exit
or zero executed tests. Neither the macOS/iOS simulator jobs nor `linux-arm64` have been observed
green yet; until they are, iOS simulator, macOS and `linuxArm64` remain unverified at runtime,
while the other iOS targets stay cross-compiled and KLIB-ABI-checked only.

## Android instrumentation and tablet

`.github/workflows/android-instrumentation.yml` compiles
`:library:assembleAndroidDeviceTest` and `:calendarviewsample:assembleDebugAndroidTest`, starts an
API 29 `google_apis` x86_64 emulator and runs `scripts/run-connected-tests.sh`. The script runs
`:library:connectedAndroidDeviceTest` and `:calendarviewsample:connectedDebugAndroidTest` and
preserves each exit status. Before the tests it raises `dalvik.vm.heapgrowthlimit` to 512m and
restarts the framework, the same emulator setting the tablet job uses, because the API 29 image
defines no heap growth limit and the sample heatmap screen can hit ART's 16 MB default
intermittently.

`.github/workflows/android-tablet.yml` runs the same tests on an API 29 `pixel_2` AVD resized to
1600×2560 at 240 dpi after building the sample, both instrumentation APKs, the JVM/host tests and
lint. The job records the applied `wm size` and `wm density` values and fails before the tests
when either override is missing, so it cannot silently run in the AVD's default phone window. The
script also raises `dalvik.vm.heapgrowthlimit` to 512m and restarts the framework, because the API
29 image defines no value and ART builds app heaps in zygote at boot; without the restart app
processes keep ART's 16 MB default, which the tablet-sized heatmap screen exhausts. Its APK build
raises the shared retry wrapper to four attempts with a 45 s delay, because repository
rate-limiting stopped that build before any test on recent runs.

`Android instrumentation` also has a separate `minSdk 27 library smoke` job that runs only
`:library:connectedAndroidDeviceTest` on API 27, while the full core and sample suites stay on API
29. The API 27 job is green on `f624537` (25 tests, 0 failures); docs-only pushes skip the
instrumentation and tablet workflows through `paths-ignore`.

Both emulator workflows publish failed test cases as public check-run annotations through
`scripts/report-instrumented-failures.py`; the raw logs and uploaded artifacts still require a
signed-in GitHub account.

Instrumentation runs require KVM on the runner and are not executed on every machine; compiling
the device-test sources (`compileAndroidDeviceTest`) works without an emulator.

## Publishing verification

`.github/workflows/android-publishing.yml` publishes the eight modules and the BOM to an isolated
local Maven repository, runs `scripts/verify-publication.sh`, then builds the tracked consumers in
`tools/consumer-check` against that repository only:

| Consumer | What it proves |
|---|---|
| `:jvm-consumer:run` | the BOM and the pure-engine JVM artifact resolve and run |
| `:android-consumer:assembleRelease` | the Compose Android artifact resolves through the BOM and survives R8 |
| `:desktop-consumer:run` | the Compose module's JVM artifact resolves and its month data runs headlessly |
| `:js-consumer:jsNodeProductionRun` | the published Kotlin/JS engine artifact resolves and runs on Node.js |
| `:wasm-consumer:wasmJsNodeTest` | the published Kotlin/Wasm engine artifact resolves and runs on Node.js |

All consumers take `-PcalendarVersion` (default: the root version) and resolve the candidate
repository from `-PconsumerRepo`. The verifier checks all 62 published artifact directories (root
metadata, `<module>-android` AARs, `<module>-jvm` JARs,
`-iosarm64`/`-iossimulatorarm64`/`-macosarm64`/`-js`/`-wasm-js` KLIBs, plus the Chinese engine's
`-linuxx64`/`-linuxarm64`/`-mingwx64`/`-iosx64` KLIBs, POM dependencies, `.module`
`files[]`/`available-at` references, and BOM constraints). Linux CI cross-compiles the Apple,
Windows and Linux ARM binaries; the `Native runtime` workflow executes the Windows binaries and
has scheduled macOS, iOS simulator and Linux ARM jobs that are not yet observed green.

## Distribution smoke

`.github/workflows/distribution-smoke.yml` runs nightly and on demand. It executes
`scripts/check-jitpack-release.sh`, which asks the JitPack build-status API for the root version
and then checks the published build log for every module POM of that release (eight modules plus
the BOM for `3.2.0`). Reading the status and log avoids JitPack's transient cold-cache 404s. It
needs no SDK or Gradle execution and fails when the build failed or a module is missing. The
script adds `calendar-glance` for 3.2.0 and later while keeping the seven-module list for
historical 3.1.x checks.

## Release

`.github/workflows/release.yml` is a manual and reusable (`workflow_call`) release job. It:

1. refuses a requested version that differs from the root `build.gradle.kts` version;
2. refuses to move an existing tag or replace an existing GitHub Release;
3. requires `Android verification`, `Android publishing verification`, `API documentation` and
   `Documentation guards` to be green on the checked-out commit;
4. builds the unsigned release APK, the Linux x64 Compose Desktop app image, the Wasm demo and
   `SHA256SUMS`;
5. creates the tag at the checked-out commit and publishes the GitHub Release with those files.

The release job grants `contents: write` for the tag/release and `actions: read` for the
verification-run lookup. It performs no JitPack or Maven Central upload; the original one-off
`publish-3-0-0.yml` workflow was removed, and this is the replacement for future releases, which
still need explicit maintainer approval through the manual dispatch.

## Environment

JDK 17 (Temurin), the repository Gradle wrapper and the documented SDK packages
(`platform-tools`, `platforms;android-37.1`, `build-tools;36.0.0`). Diagnostics and reports are
uploaded for seven days. A workflow commit is not evidence of a successful run; check the run
for the exact commit in the Actions tab.
