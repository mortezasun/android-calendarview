# Project status

Last updated: 2026-12-30 (UTC)
Version: `3.2.0` (Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, AGP `9.5.3`, Compose BOM `2026.12.00`, Gradle `9.9.4`)
Distribution: JitPack + GitHub Releases (Maven Central publishing removed for now).

## Native runtime CI failure triage (`master`, 2026-12-30)

- **Follow-up on runs `52655369810` and `52745875003` (`7b1bc65`).** Both root causes were
  confirmed from the job logs via `gh`:
  1. **`linux-arm64` (job `163250347177`):** Kotlin/Native `2.5.0` prints
     `The Kotlin/Native compiler does not support your current host platform: linux-aarch64.`
     Because of this host restriction, Gradle does not register
     `:calendar-chinese-native:linuxArm64Test` on `ubuntu-24.04-arm` and fails with
     `TaskSelectionException: Cannot locate tasks that match ':calendar-chinese-native:linuxArm64Test' as task 'linuxArm64Test' is ambiguous`.
     In `.github/workflows/native-runtime.yml`, `linux-arm64` is now split into
     `linux-arm64-build` (on `ubuntu-latest`, running
     `:calendar-chinese-native:linkDebugTestLinuxArm64` and uploading `test.kexe`) and
     `linux-arm64` (on `ubuntu-24.04-arm`, executing `test.kexe --ktest_logger=GTEST` natively with
     zero-test failure enforcement and check-run failure annotations).
  2. **`ios-simulator-arm64` (job `162950406294`):** 286 of 287 tests passed; the single failure
     was `HijriMonthDataTest.titleAndSecondaryHelpersFormatAndGuardOutOfRangeEpochDays`
     (`Expected <null>, actual <16>`). Apple's `NSCalendarIdentifierIslamicUmmAlQura` does not
     throw for out-of-range epoch days like `-1_000_000L`. `HijriPlatform.apple.kt` now enforces
     the Umm al-Qura range matching `java.time.chrono.HijrahChronology` (`-31_826L..74_838L` /
     years `1300..1600`) in `fromEpochDay`, `toEpochDay`, `lengthOfMonth`, and
     `formatShortDayMonthYear`, throwing `IllegalArgumentException` so `runCatching` helpers return
     `null` as documented.
  3. **Diagnostics:** `scripts/run-gradle-with-retry.sh` now saves the failing Gradle log to
     `.ci-diagnostics/gradle-failure.txt` and emits a short `::error::` annotation in GitHub
     Actions.
  4. **Runner capacity:** `macos-arm64` and `ios-simulator-arm64` in run `52745875003` (and
     `macos-arm64` in run `52655369810`) were cancelled with
     `The job was not acquired by Runner of type hosted`. No workflow change was made for capacity.
- **Unverified / open:** Changes have not yet been committed, pushed or observed in a new GitHub
  Actions run. `macosArm64Test`, `iosSimulatorArm64Test` and native `ubuntu-24.04-arm` execution
  cannot run on this Linux x86_64 host and remain unverified until observed green in CI.
- **Earlier analysis of run `52524540039`.** The nightly `Native runtime` workflow has failed on every run
  since the non-Windows jobs were added; only `windows-mingw-x64` is green. Three causes were
  identified from the job steps, check annotations and source (the raw logs and artifacts need a
  signed-in GitHub account and could not be read): (1) `scripts/install-android-sdk.sh` never found
  the `sdkmanager` that `android-actions/setup-android@v4` unpacks into a versioned
  `cmdline-tools/<version>/bin` directory, so `linux-arm64` failed before any test ran;
  (2) the `Summarize native test results` step ran with `if: always()` even when the test step was
  skipped or had failed, and its "missing result directory" errors masked the real cause;
  (3) the Apple jobs ran the root lifecycle task without `--continue`, so the first failing module
  (`:library` on both Apple jobs) silently skipped the remaining modules.
- **Fixes applied.** `scripts/install-android-sdk.sh` now prefers a `sdkmanager` on `PATH` (deriving
  the SDK root from its location), searches versioned `cmdline-tools/*/bin` folders, and falls back
  to an OS-specific default SDK root (`~/.android/sdk` on Linux instead of the macOS-only path).
  In `.github/workflows/native-runtime.yml` the test step got the id `tests` and `--continue`, the
  summary step is gated on `steps.tests.outcome != 'skipped'`, its missing-directory errors name the
  test-step outcome, and failed tests are republished as check annotations parsed from the JUnit XML
  so they are visible without a signed-in account. `docs/CI.md` was updated accordingly.
- **Checks (2026-12-30, Windows host, WSL bash).** `bash -n` passed for the edited script; the
  sdkmanager resolution was exercised against fake SDK layouts (PATH-resolved versioned
  `cmdline-tools/22.0/bin`, `ANDROID_SDK_ROOT` with versioned and `latest` layouts, and the
  missing-SDK error path) and the summary-step logic against a fixture results tree (annotation
  extraction with `%` escaping, missing-module error with failure context, step summary table,
  exit code 1). Not run: the actual workflow, because it needs GitHub-hosted macOS/Linux ARM
  runners. The underlying Apple test failure (which module/test fails in `macosArm64Test` /
  `iosSimulatorArm64Test`) is still unknown; the `--continue` flag and the new annotations should
  surface it on the next nightly run. The 7 GB `macos-15` memory limit documented in `docs/CI.md`
  remains a suspected cause.

## KMP sample accessibility review (`master`, 2026-12-25)

- **Heading semantics.** The `:kmp-sample` app bar page title, `SampleSectionTitle` and the
  settings card titles now carry `semantics { heading() }`, so screen readers can navigate between
  sections. The rest of the sample already had labels, roles and heatmap descriptions. No library
  API changed.
- **Checks (Windows):** `:kmp-sample:desktopTest :kmp-sample:compileAndroidMain` passed. Not run:
  TalkBack/screen-reader acceptance on a device, Wasm and Android host suites for this change.

## Dependency update audit (`master`, 2026-12-25)

- **Stable updates.** `activityCompose` `1.13.0` → `1.13.1` (patch; `ComponentActivity.reportFullyDrawn()`
  catches a framework `SecurityException` while still updating `FullyDrawnReporter`) and
  `kotlinx-benchmark` `0.5.0` → `0.6.0` (symmetric multithreaded benchmarks, explicit API mode for
  the runtime and plugin, removal of the deprecated Gradle configuration API, JS/Wasm executor and
  report formatting fixes). All other catalog entries, the Gradle wrapper `9.9.4`, foojay `1.0.0`
  and JMH `1.37` were already the newest stable release; `glanceWear`, `composeRemote` and
  `wearComposeRemote` were already the newest prerelease. No code adaptation was needed: the
  library does not call `reportFullyDrawn()` and the benchmark annotations remain public under
  explicit API mode. Benchmark version references in SETUP, DEVELOPMENT and BENCHMARKS were
  updated, and the already-recorded Gradle `9.9.4` / Dokka `2.3.1` drift was corrected in the
  current-state toolchain lines of AGENTS, GETTING_STARTED, SETUP, DEVELOPMENT, COMPATIBILITY and
  this header.
- **Checks (2026-12-25, Windows, Android Studio JBR 25, SDK 37.1):**
  `./gradlew build --max-workers=2` passed (1,511 tasks, 10m 53s, 0 failed tasks) with Android lint
  for all ten lint-enabled modules, JS/Wasm Node and browser suites,
  `:calendar-chinese-native:mingwX64Test` and 1,612 tests in the host-suite results (0 failures,
  errors or skipped; `:library:jvmTest`, `:kmp-sample:desktopTest` and
  `:kmp-sample:wasmJsBrowserTest` were up-to-date from the previous verified runs).
  `:benchmarks:mainBenchmark` completed all four JVM benchmarks on kotlinx-benchmark `0.6.0` and
  JMH `1.37` (JMH prints its known `sun.misc.Unsafe` deprecation warning on JDK 25).
  `:library:compileAndroidDeviceTest :calendarviewsample:compileDebugAndroidTestKotlin` compiled
  (one pre-existing unused-return-value warning in `CalendarSampleUiTest.kt`). Dependency insight
  resolved `androidx.activity:activity-compose:1.13.1`/`activity:1.13.1` and
  `kotlinx-benchmark-runtime:0.6.0` with no resolved old versions. `scripts/check-commonmain-purity.sh`,
  `scripts/api-check.sh` (after `:calendar-chinese-native:clean :calendar-chinese-native:jvmJar`
  removed a stale `3.1.1` engine jar from an earlier build) and `scripts/check-docs.py` passed;
  `:calendar-chinese-native:build` re-ran green in 37s after that clean.
  `scripts/klib-api-check.sh` still reports the known Windows CRLF diffs, but all seven KLIB dumps
  match after CRLF normalization.
  Not run: device instrumentation execution, Apple/Linux ARM native runtime, Dokka and publication
  consumers.

## Wasm demo date fix and KMP sample makeover (`master`, 2026-12-21)

- **Review follow-up (Linux).** `sampleTodayEpochDay()` is documented as the device-local date on
  every target (`LocalDate.now()` on Android/JVM, local `Date` fields on JS/Wasm, local
  `NSTimeZone` on Apple; Apple runtime not run on this host). `SampleTodayTest` was added, so
  `:kmp-sample` has 21 tests. `SampleLayoutTest` covers the row split behind
  `SampleAdaptiveGrid` (`sampleGridRows`); no Compose UI test dependency was added, so rendering
  of `SampleAdaptiveGrid` and `SampleContentFrame` is still not tested automatically.
  `:kmp-sample:desktopTest`, `testAndroidHostTest` and `wasmJsBrowserTest` each ran 21/21 with 0
  failures, errors or skipped tests, and `scripts/check-commonmain-purity.sh` and
  `scripts/check-docs.py` passed.
- **Wrong "today" in the Wasm demo.** All three `:kmp-sample` entry points passed
  `GregorianYearMonth.now().atDay(1)` to `App(todayEpochDay)`, so the demo showed the first day of
  the current month as today (on 2026-12-21 it showed Tuesday, 1 December 2026) and every month
  grid highlighted day 1. The sample now reads today through `sampleTodayEpochDay()` in
  `SampleData.kt`, which reuses the platform clock of the Solar Hijri engine already in the sample
  (`SolarHijriDate.now().toEpochDay()` on Android, desktop and Wasm). Home labels, the today
  marker, Playground restricted dates, heatmap year and default anchors all use the real local
  date again. No library API changed and the sample needs no platform clock code of its own.
- **Wasm/KMP code review.** The `webMain` and `wasmJsMain` platform hooks (local civil date from
  `Date` getters, `Intl.DateTimeFormat` with UTC noon so the time zone cannot shift a day,
  `Intl.Locale` week start and browser `Intl` Umm al-Qura conversion) were compared with their JS
  and JVM counterparts and stayed unchanged; the wrong dates traced to the sample entry point, not
  the engine. The browser `Intl` Umm al-Qura conversion stays browser-dependent, as documented.
- **Responsive makeover with vector icons.** `:kmp-sample` now has an adaptive shell (sidebar from
  1000 dp, navigation rail from 640 dp, modal drawer below), page content centered at a 1120 dp
  maximum with the top bar title aligned to that frame, palette-driven light/dark color schemes
  with rounded shapes, a Home hero with the localized today line, a responsive grid of the five
  calendar cards, booking and explore cards, card sections on Settings, and a sample-local outline
  icon set built from SVG path data as Compose `ImageVector`s (directional icons mirror in RTL).
  The Calendars page puts its controls beside the month preview on wide windows, and its compact
  controls scroll within half the height while the picked-day details stay docked above the
  preview. No new dependency was added.
- **Checks (2026-12-21, Windows, Android Studio JBR 25, SDK 37.1):**
  `./gradlew :kmp-sample:desktopTest :kmp-sample:compileAndroidMain
  :kmp-sample:wasmJsBrowserDistribution` passed; desktop tests 16/16 with 0 failures, errors or
  skipped tests, and `./gradlew :kmp-sample:wasmJsBrowserTest :kmp-sample-android:assembleDebug`
  passed with 16 Wasm browser tests (0 failures). `bash scripts/check-commonmain-purity.sh` and
  `python3 scripts/check-docs.py` passed. The production Wasm distribution was served on
  `127.0.0.1:4173` and checked in the browser with an empty console: Home showed Monday,
  21 December 2026, Hijri 12 Rajab 1448, Solar Hijri 30 Azar 1405 and Chinese 11th Month day 13;
  the Gregorian calendar opened December 2026 with day 21 marked as today; at 1600x1000 the Home
  3-column grid and the Calendars controls-plus-preview side panel rendered with the top bar title
  aligned to the centered 1120 dp frame; the 700-wide rail and 460-wide drawer layouts rendered,
  and Persian RTL flipped the shell while the card chevrons and booking arrow pointed left.
  Not checked: iOS/macOS runtime, Android device UI and manual accessibility passes.

## Release `3.2.0` (`master`, 2026-12-20)

- **Release published and verified.** PR #7 merged into `master` as `d3140e1` on 2026-12-20; the
  `3.2.0` tag and the GitHub Release (`latest`, not draft or prerelease) point to that commit, and
  the release notes match `docs/releases/3.2.0-changelog.md`. The Release workflow (`50627640839`)
  passed and attached the unsigned release APK, the Linux x64 desktop app image, the Wasm demo
  and `SHA256SUMS`; all three downloaded artifacts match the checksums. The six push workflows on
  `d3140e1` passed: Android verification, Android publishing verification, Android
  instrumentation, Android tablet verification, API documentation and Documentation guards.
- **JitPack build.** Tag `3.2.0` built on JitPack with status `ok` (JDK 17, commit `d3140e1`) and
  published 62 module directories, including `calendar-glance` and `calendar-glance-android`.
  `bash scripts/check-jitpack-release.sh 3.2.0` passed for all 9 modules, and the BOM, `library`
  and `calendar-glance` POMs and the `calendar-glance-android` AAR returned HTTP 200.
- **Open follow-ups.** The PR #7 description still has the pre-merge draft text. The scheduled
  Distribution smoke has not run on the `3.2.0` tree yet; the next nightly run checks it, and the
  local release script passed. Manual TalkBack, 200% font scaling and desktop keyboard checks
  remain manual. The nightly Native runtime run `50612278391` on the pre-merge commit `1d2fb1d`
  failed in the `macos-arm64`, `ios-simulator-arm64` and `linux-arm64` jobs; only Windows is
  observed green, and the job logs were not inspected.

## Release preparation `3.2.0` (`release/3.2.0`, 2026-12-20)

- **JVM API guard correction.** The hosted assemble job (`50611799382`, artifact `17360412843`)
  failed because three `internal` top-level month-cell helpers shared by the grid and visible-window
  code compile to public static methods on `CalendarMonthCellsKt`: `validateCalendarMonthDays`,
  `calendarMonthCellCount` and `addExactEpochDay`. They were added to `api/library.api` after
  `javap` review; Kotlin visibility and the existing hidden `3.1.1` overloads are unchanged.
- **Phone instrumentation heap limit.** Hosted run `50611799374` failed
  `CalendarSampleUiTest.heatmapsTabRendersIntegratedHeatmapViewAndDialog` with `OutOfMemoryError`
  on the API 29 phone job, while the tablet job passed the same 82 tests with a 512m heap growth
  limit. The phone job now raises `dalvik.vm.heapgrowthlimit` to 512m and restarts the framework
  before the tests, matching the tablet job; no test was changed or skipped. Run `50622796597`
  passed the API 29 phone job and the minSdk 27 smoke without the setting first.

## Calendar roadmap WP08–WP19 (`master`, 2026-12-19)

- **Booking, scaffold, visible window and integration (WP08–WP18).** Both samples keep the
  deterministic fixed-clock WP08–WP11 booking reference (JVM fixture, range and unavailable-day
  reasons, adaptive layout, RTL/large-font/keyboard behavior, calendar switch). After approval,
  WP12/WP13 extracted the public controlled `CalendarScaffold` into `:library` (month grid plus
  optional agenda slot, adaptive stacking at `720.dp`, ambient RTL, forwarded grid options) and
  WP14/WP15 added the public `CalendarVisibleDateWindow` value, `calendarVisibleDateWindow(...)`
  helpers and `onVisibleWindowChange` on the data-based `CalendarMonthGrid`/`CalendarScaffold`.
  A hidden `@Deprecated(HIDDEN)` `3.1.1` grid overload keeps binary compatibility. Both samples
  and the published-artifact consumer now use these APIs; sample-only layout and visible-window
  helpers were removed, while request deduplication/latest-response guarding stays in the sample
  controller. WP16 added the Android UI recording baseline and WP17 found component costs below
  1 ms/month, so no production optimization or cache was added. WP18 verified the published
  artifacts with a minimal month screen and booking example in `tools/consumer-check/android-consumer`.
  `:library` gained the additive API/ABI recorded in `api/library.api` and `api/klib/library.abi`;
  no new module, dependency, release version, BOM, publishing, Wear or Apple change was made.
- **Discoverability and WP19 evidence.** Android Home now shows the booking journey hint, retains
  `Open Booking Reference` and adds a `Booking Reference & Calendar Switch` feature card; KMP Home
  has a localized booking card with `Open booking reference` in English, German, Persian and
  Arabic; the landing page mentions the booking journey in its Wasm demo card. The Pages output
  was assembled locally from Dokka and the Wasm production distribution (24 MB) and served on
  `127.0.0.1:4173` without deployment or Pages setting changes. The booking journey was verified
  in the browser: Home card → booking screen → March 21–23 selected → `Check-in` agenda entry moved
  the anchor to `20533` with selection preserved → Solar Hijri Native showed Farvardin 1405 with
  window `20533–20563` → Month showed days 1–3 selected and day 4 `Sold out`. Browser console logs
  were empty and local assets returned 200/304.
- **Test inventories:** `:library` JVM 118 → 122; `:calendarviewsample` JVM 90 → 89 (obsolete
  threshold test removed); `:kmp-sample` 17 → 16 (same removal); samples total 100 → 99;
  instrumentation 82 → 85 (33 library, 49 sample, 3 engine templates). Root JVM count 290 → 294,
  Android-host 274 → 278, JS/Wasm per runner 283 → 287, commonTest 283 → 287.
- **Checks (final tree, 2026-12-19, Windows, Android Studio JBR, SDK 37.1):**
  `./gradlew :library:jvmTest :calendarviewsample:testDebugUnitTest :kmp-sample:desktopTest`
  passed with 122, 89 and 16 tests respectively, all with 0 failures/errors/skipped. Focused
  compilation (`:library:compileAndroidDeviceTest`,
  `:calendarviewsample:compileDebugAndroidTestKotlin`, `:kmp-sample:compileKotlinWasmJs`) and
  `assembleAndroidMain :calendar-chinese-native:jvmJar iosArm64MainKlibrary` passed.
  `./gradlew :library:connectedAndroidDeviceTest :calendarviewsample:connectedDebugAndroidTest
  --continue` passed on the headless `Pixel_10a` AVD (API 37 / Android 17, `emulator-5554`):
  33 library and 49 sample tests, 0 failures/errors/skipped (82/82), including 3 new
  `CalendarScaffoldComposeTest` tests and 6 booking UI tests; the WP16 performance harness also
  re-ran (final run: first month median 42 ms, paging 299 ms, secondary switch 757 ms; recording
  only and noisy across runs).
  `:dokkaGenerate` and `:kmp-sample:wasmJsBrowserDistribution` passed, the local Pages tree was
  assembled and served, and the browser booking journey passed. All published modules and the BOM
  were installed into a temporary local Maven repository and
  `:android-consumer:assembleRelease` passed with R8/package using the new scaffold/window APIs.
  `scripts/api-check.sh` passed; `api/klib/library.abi` matched with LF line endings while the
  Windows KLIB script still reports CRLF-only diffs on untouched modules. The docs guard passes
  for version 3.1.1. Manual TalkBack, manual device 200% font scaling, desktop keyboard
  interaction, hosted Pages deployment, native Apple/Linux ARM runtime and the three engine
  template tests remain open (templates compile-checked only). Details are in
  [WP08_WP11_BOOKING_AND_ACCEPTANCE.md](WP08_WP11_BOOKING_AND_ACCEPTANCE.md),
  [WP12_WP13_SCAFFOLD_DECISION.md](WP12_WP13_SCAFFOLD_DECISION.md),
  [WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md),
  [WP16_WP17_ANDROID_UI_BASELINE.md](WP16_WP17_ANDROID_UI_BASELINE.md),
  [INTEGRATION_RECIPE.md](INTEGRATION_RECIPE.md) and
  [WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md).

## Calendar roadmap Phase 1 (`master`, 2026-12-18)

- **WP03–WP07 targeted coverage.** Added 12 deterministic sample JVM tests and 10 Compose device
  tests (5 library keyboard/focus tests and 5 sample boundary-catalog tests). Existing selection,
  date-window, range-policy, Chinese, Hijri and first-day-of-week tests were reused rather than
  duplicated. Runtime verification on the `Pixel_10a` emulator found and fixed one grid focus
  defect: an arrow key toward a disabled day now consumes the key instead of letting the system
  move focus away (`CalendarMonthGrid.moveFocus`). Test-harness fixes: the keyboard suite runs
  with `InputMode.Keyboard` (Compose 1.13 `selectable` cells are not focusable in the default
  Touch test mode), and `CalendarSampleUiTest` scrolls the outer page deterministically with
  `ScrollBy` so lower day rows are not clipped. No public API, ABI, Wear or Apple changes.
  Test inventories: sample JVM tests 69 → 81 (samples total 79 → 91); instrumentation 63 → 73
  (30 library, 40 sample, 3 engine templates).
- **Checks (final tree, 2026-12-18, Windows, Android Studio JBR, SDK 37.1):**
  `./gradlew :library:connectedAndroidDeviceTest :calendarviewsample:connectedDebugAndroidTest`
  passed on the headless `Pixel_10a` AVD (API 37 / Android 17, `emulator-5554`): 30 library tests
  and 40 sample tests, 0 failures/errors/skipped (70/70), including all 5 new keyboard tests and
  all 5 new boundary-catalog tests. `./gradlew :library:jvmTest :calendarviewsample:testDebugUnitTest`
  passed with 118 library JVM tests and 81 sample JVM tests, all with 0 failures/errors/skipped
  (all 12 new tests passed). `python3 scripts/check-docs.py` (WSL) passed with version 3.1.1.
  The three engine template instrumentation tests remain compile-checked only. Details, the four
  date concepts, availability rules, boundary catalog and gate gaps are in
  [WP03_WP07_PHASE1.md](WP03_WP07_PHASE1.md).

## Calendar roadmap WP01 baseline (`master`, 2026-12-18)

- **Baseline recorded.** All five WP01 checks passed locally at `07d8143` on a clean tree (Windows 11, Android Studio JBR 25.0.4.1, Android SDK 37.1, Chrome 159, WSL Python 3.14.4): shared JVM tests, Android sample build and unit tests, docs guard, desktop tests and library Wasm browser tests. Environment, test counts and up-to-date caveats are recorded in [WP01_WP02_BASELINE_AND_ACCEPTANCE.md](WP01_WP02_BASELINE_AND_ACCEPTANCE.md); WP02 remains the agreed acceptance specification for WP08, and no production code changed.
- **Drift observed.** The wrapper resolves Gradle `9.9.4` and the catalog pins Dokka `2.3.1`, while current-state docs (including this file's header) still cite Gradle `9.9.3` / Dokka `2.3.0`; recorded in WP01, not changed.

## Wear epoch-day validation follow-up (`master`, 2026-12-18)

- **Shared date validation.** `CalendarWearActivity` normalizes `EXTRA_EPOCH_DAY` through one
  `normalizeWearEpochDay(rawExtra, todayEpochDay)` helper in `WearEpochDay.kt` for both
  `onCreate` and `onNewIntent`. Missing extras, wrong types and values outside
  `-365243219162..365241780471` fall back to today's local epoch day; epoch day `0` and valid
  negative days are preserved. Eight deterministic tests fix today to 2026-12-18 and cover
  missing, wrong-type, explicit, epoch 0, negative, Long extremes and range-boundary cases. The
  Wear sample now has 10 unit tests and the samples total is 79.
- **Widget compatibility.** The widget service now declares both
  `androidx.glance.wear.action.BIND_WIDGET_PROVIDER` and
  `androidx.wear.tiles.action.BIND_TILE_PROVIDER`, plus the tile preview and schema metadata,
  so the system widget picker lists it on the tile-compatibility host; the tile preview is a
  512x512 square drawable rendered from the compatibility card and satisfies the lint format
  rules. The grid sizes cells from the host-provided `WearWidgetParams` width and height, and
  the full-screen compatibility container uses the multi-week layout with tighter horizontal
  padding.
- **Checks (final tree, 2026-12-18, Windows, Android Studio JBR, SDK 37.1):**
  `./gradlew :calendarwearsample:assembleDebug :calendarwearsample:assembleRelease`,
  `./gradlew :calendarwearsample:testDebugUnitTest :calendarwearsample:lint`,
  `./gradlew :calendarviewsample:assembleDebug :calendarviewsample:testDebugUnitTest`, and
  `python3 scripts/check-docs.py` (run through WSL) all pass. Test results: Wear sample 10 tests
  (0 failures), `:calendarviewsample` 69 tests; the docs guard reports version 3.1.1.
- **Verified on the Wear OS Large Round emulator (API 37, Wear OS 7.1):** the debug APK was
  added through the system widget picker as visible tile container type 0 (tile compatibility)
  and rendered December 2026 with day 18 highlighted. Tapping the widget with the app process
  killed (`am kill`, PID absent) cold-launched `CalendarWearActivity` (new PID, December 2026,
  selected 18). With the activity already open on January 2026 (explicit epoch day 20468,
  selected 15), tapping the widget brought the warm activity back to December 2026 with 18
  selected (same PID). Cold `onCreate` checks after `am kill` (PID absent, new PID each time):
  epoch 0 opened January 1970 with day 1 selected; -1 opened December 1969 with day 31 selected;
  a string extra, `Long.MIN_VALUE`, `Long.MAX_VALUE` and a missing extra opened today
  (December 18, 2026; December 2026 with day 18 selected).
- **Container sizes.** This emulator host advertises only supported container type 0 in its
  widget picker, so `SMALL` and `LARGE` are not exposed through the system widget UI. Through
  the documented debug surface (`add-tile --ei type 1` and `2`, then `show-tile`), `LARGE`
  rendered December 6-26 and `SMALL` rendered December 13-19, both with day 18 selected.
- **Not verified:** a physical watch, a host whose system widget picker exposes partial-height
  `SMALL`/`LARGE` containers, and the release APK on a device. The split entry below records
  its own earlier verification and is superseded by this follow-up for widget coverage.

## Wear OS sample split (`master`, 2026-12-18; historical commit `70ae361`)

*Historical snapshot for commit `70ae361`; the follow-up above supersedes its counts and widget
coverage.*

- **Separate Wear OS module.** `:calendarwearsample` is a Wear OS-only app module (`minSdk` 30).
  It hosts `CalendarWearActivity` (dark Material 3 theme, scrollable Gregorian month grid) and
  the Glance Wear widget (`CalendarSampleWearWidget`, one-week `SMALL` / three-week `LARGE`) with
  its previews, 2 unit tests, manifest entries, resources and icons. `:calendarviewsample` keeps
  the phone demo and no longer depends on Glance Wear or Remote Compose; the sample total stays
  71 tests (`:calendarviewsample` 69, `:calendarwearsample` 2). The module is in
  `settings.gradle.kts`, Android verification and the docs guard.
- **Verified locally (2026-12-18, Windows, JDK 17, SDK 37.1):**
  `:calendarwearsample:assembleDebug`, `:calendarwearsample:assembleRelease`,
  `:calendarwearsample:testDebugUnitTest` (2 tests), `:calendarwearsample:lint`,
  `:calendarviewsample:assembleDebug`, `:calendarviewsample:testDebugUnitTest` (69 tests),
  `:calendarviewsample:lint` and `:calendarviewsample:compileDebugAndroidTestKotlin` pass. The
  debug APK was installed on the Wear OS Large Round emulator (API 37): `CalendarWearActivity`
  opened without a crash, showed the centered December 2026 title, single-letter weekday row,
  two-digit day cells and vertical scrolling, selected today (18) and moved the selection to day
  10 on tap while today kept its border. `EXTRA_EPOCH_DAY` with day 20468 opened January 2026 with
  day 15 selected on a warm launch with the widget's `NEW_TASK | CLEAR_TOP` flags; a cold start
  with the same extra launched without a crash. The widget provider service resolves for the
  `BIND_WIDGET_PROVIDER` action. `python3 scripts/check-docs.py` passes under WSL (no native
  Python on the Windows host).
- **Not verified:** the Glance Wear widget added to the carousel and rendered, or any physical
  watch; the full `./gradlew build`.

## Build verification (`master`, 2026-12-13)

- **Full build verified (2026-12-13, Windows, JDK 17, SDK 37.1):**
  `./gradlew build --max-workers=2` passes (1,415 tasks, 3m 23s), so every host-buildable source
  set and test suite is green. The Android instrumentation sources also compile via
  `compileAndroidDeviceTest` and both sample `compileDebugAndroidTestKotlin` tasks. With the 4 GB
  Gradle heap, a build without `--max-workers=2` can hit `OutOfMemoryError` in the JS/Wasm test
  executable tasks. Apple native and link tasks are skipped on Windows. The KMP sample weekday-order
  test now pins `CalendarLocale.English`, so it no longer depends on the host locale.

## Glance guard follow-up (`master`, 2026-12-17)

- **API guard and release check.** `scripts/api-check.sh` now dumps protected members too, so
  `GlanceCalendarWidget.compositionErrorMessage` is in `api/calendar-glance.api`; the guard passes
  with only that line added. `CHANGELOG.md`, the bug report form, and the module and test counts in
  `AGENTS.md`, `docs/CI.md`, `docs/COMPATIBILITY.md`, `docs/DEVELOPMENT.md` and `docs/SETUP.md`
  include the eighth module; `scripts/check-docs.py` guards the Glance host test count.
  `scripts/check-jitpack-release.sh` still checks the seven modules of the published
  `3.1.1` release; add `calendar-glance` to its list when the version moves to `3.2.0`, because
  the nightly smoke checks the root version.

## Glance widget module (`master`, 2026-12-12)

- **New Android-only module.** `:calendar-glance` adds `GlanceCalendarWidget`,
  `GlanceCalendarMonthGrid`, `GlanceCalendarHeatmap`, and `WidgetBitmapUtils`. It depends on
  `:library` for month/heatmap data and on Jetpack Glance 1.2.0. The module is in the BOM,
  JitPack/publishing lists, API guard, Dokka set, and docs guard.
- **Sample widgets.** `:calendarviewsample` registers a Home Screen Glance widget and `:calendarwearsample`
  registers a Wear OS Glance Wear widget. The Home widget uses a 5x6 cell area with 48dp day slots;
  the month grid pads to six rows so its height stays stable. The Wear widget in `:calendarwearsample`
  uses Remote Compose and switches between a one-week `SMALL` layout and a three-week `LARGE` layout.
  The preview PNGs are 448x168 and 464x288.
- **Verified locally (2026-12-12, Windows, JDK 17, SDK 37.1):**
  `:calendar-glance:testAndroidHostTest` (7 tests), `:calendar-glance:lint`,
  `:calendarviewsample:testDebugUnitTest` (71 tests), `:calendarviewsample:assembleDebug`, and
  `:calendarviewsample:lint` pass. The API guard passes with the new `api/calendar-glance.api`;
  the `:calendar-glance` publication contains root metadata plus an `-android` AAR. The Wear widget
  was installed on a Wear OS Large Round emulator (API 37), added to the carousel, rendered the
  December 2026 grid, and opened `LauncherActivity` on tap.
- **Not verified:** the Home Screen widget was not pinned on a phone emulator; its
  Glance `@Preview` compiles but was not viewed. The latest Wear `EXTRA_EPOCH_DAY` handoff
  was not re-checked on the emulator, and the Wear widget was not checked on a physical watch. The
  full publication verification and the docs guard have not run on this Windows host.

## KMP sample polish (`master`, 2026-12-09)

- **One composition root.** `:kmp-sample` now exposes one `App(todayEpochDay)` in `commonMain`.
  The Android, desktop and Wasm entry points only supply the platform day and call it, so the
  render lambdas that were copied into all three entry points live in one place.
- **Material 3 shell.** The custom header and navigation dialog became a `Scaffold` with a
  `TopAppBar`. From 840 dp the navigation panel is permanent; narrower windows open a
  `ModalNavigationDrawer` from the app bar. The scaffold applies the system-bar insets to the
  page, and the permanent panel pads the safe drawing area.
- **Localized shell.** Calendar names, view, layout, selection and heatmap option labels, screen
  hints and the date-detail prefixes now come from `SampleStrings` in English, German, Persian
  and Arabic; the weekday-order preview reuses the localized Gregorian labels. The parity test
  covers every key. A visual check of the Wasm build showed the German page and the Arabic
  right-to-left layout, with the navigation panel on the right.
- **Playground fixes.** On phone-width or short windows the page scrolls and the month preview
  keeps a fixed 520 dp height; wide, tall windows keep the split view. The single-month view
  passes `showHeader = false` to the engine month and no longer shows a second month title under
  the navigation header.
- **Less duplication.** The heatmap palette reuses `AppThemePalette` and its accent colors; the
  duplicate `DemoHeatmapPalette` color map, the unused English enum labels and the duplicated
  Settings heading are gone. The date inspector now lists the native Solar Hijri entry, like the
  home page.
- **Wasm page.** `index.html` adds a viewport meta tag, a full-height light/dark body and moves the
  loader script after the body, so `ComposeViewport(document.body!!)` gets a sized root.
- **Verified locally (2026-12-09, Linux, JDK 17.0.21, SDK 37.1):**
  `:kmp-sample:desktopTest` (10 tests, 0 failures), `:kmp-sample:testAndroidHostTest`
  (10 tests, 0 failures) and `:kmp-sample:wasmJsBrowserDistribution` (BUILD SUCCESSFUL) pass. The
  Wasm page rendered in the preview browser at 1600x1200, 1024x1200 and 430x900; the compact
  Playground scrolls the page and shows a full month grid, the wide Playground keeps the split
  view with one month title, and the German and Arabic settings pages were inspected (Arabic
  flips the navigation panel to the right). `python3 scripts/check-docs.py` passes.
- **Android host app.** `:kmp-sample-android` is a small `com.android.application` module that
  depends on `:kmp-sample`; the launcher activity, label and theme merge from the sample library,
  so the host module only adds the application id and generates the APK.
  `:kmp-sample-android:assembleDebug` produced
  `kmp-sample-android/build/outputs/apk/debug/kmp-sample-android-debug.apk` (13,458,318 bytes,
  debug certificate). Its merged manifest starts `com.develotter.calendarview.kmpsample.MainActivity`,
  and `AppKt`, `MainActivity` and `androidx.activity.ComponentActivity` are in the DEX.
- **Not checked here:** running the debug APK on a device or emulator, the iOS/macOS artifacts and
  the hosted Pages deployment. No new dependency was added.

## Verification hardening (`master`, 2026-12-08)

- **Exhaustive JVM sweeps.** Added JVM-only tests that walk every supported day: Chinese
  1901–2099, Solar Hijri `-61..3177`, tabular Hijri 1900–2100, and a cross-engine epoch-day sweep
  in the Android sample. The JVM count is now 290 and the sample count 69; `AGENTS.md`,
  `docs/SETUP.md`, `docs/DEVELOPMENT.md` and the docs guard were updated. Local runs: Chinese
  0.043 s, Solar 0.172 s, Hijri 0.048 s, cross-engine 0.075 s.
- **Native runtime matrix.** Added `iosSimulatorArm64Test` on `macos-15` and
  `:calendar-chinese-native:linuxArm64Test` on `ubuntu-24.04-arm`; the Linux ARM entry installs the
  documented SDK and caches `~/.konan` per OS and architecture. The iOS entry resolves and boots an
  available iPhone simulator before Gradle and pins the task to its UDID. Neither entry has run
  yet. Windows is green in the two existing runs; macOS still has no run since its matrix entry was
  added.
- **minSdk 27 smoke.** `Android instrumentation` now has a separate API 27 job running only
  `:library:connectedAndroidDeviceTest`; the full core and sample suites stay on API 29. The job is
  green on `f624537` (`minSdk 27 library smoke`, 25 tests, 0 failures, 3m 34s).
- **Distribution smoke.** Added `scripts/check-jitpack-release.sh` and
  `.github/workflows/distribution-smoke.yml` to check the JitPack build status and build-log POM
  entries nightly, avoiding cold-cache 404s. The script passes against 3.1.1; the scheduled
  workflow has not run yet.
- **CI hygiene.** Docs-only pushes skip the instrumentation and tablet workflows;
  `Documentation guards` validates the Gradle wrapper; added a pull-request template. The
  Dependabot Pages action bumps (`upload-pages-artifact` v5, `deploy-pages` v5) are applied in
  `docs.yml`.
- **Tablet window fix.** `android-tablet.yml` now requests the `pixel_2` hardware profile and
  fails before running tests unless the applied `wm size`/`wm density` report the documented
  1600x2560 at 240 dpi. The runner creates its AVD without a profile (320x640 pixels), where that
  override cannot take effect, so the suite ran in a much smaller window: the failing title nodes
  sat at the 16 dp content edge (compact layout) and four tests asserted month titles below the
  fold on `69c6b8f` and `84733fa4d`. The four tests fail locally at 320x640 pixels at 240 dpi and
  pass in the verified window; local connected runs reported 25 library and 35 sample tests with
  0 failures. The workflow's script is executed line by line, so each applied-window check is a
  single self-contained command.
- **Tablet run outcome.** `Android tablet verification` on `254570b` failed in the emulator step:
  the first guard used a multi-line shell block, which the emulator action cannot run because it
  executes every `script:` line as its own `sh -c` command, so the suites never started. The guard
  now consists of one-line commands, and the window checks and suites were replayed locally under
  the same line-by-line execution. The next run, on `37599d9`, applied the window (25 library and
  34 of 35 sample tests passed) but `CalendarSampleUiTest.heatmapsTabRendersIntegratedHeatmapViewAndDialog`
  failed with `OutOfMemoryError`: the API 29 image defines no `dalvik.vm.heapgrowthlimit`, so the
  app process fell back to ART's 16 MB default (`growth limit 16777216`) and the tablet-sized
  heatmap screen exhausted it. The property alone is not enough because ART creates app heaps in
  zygote at boot: the job now sets it, restarts the framework, re-applies the window, and fails
  before the tests when the property or the window is wrong. The intermediate run on `c20e227`
  stopped in the APK build on repository rate-limiting before any test ran. The run on `f806b18`
  passed with 60 tests (25 library, 35 sample) and 0 failures, but that pass still used the 16 MB
  limit; the heap change was verified locally, where the app's GC targets grow to 27 MB instead of
  clamping at 16 MB. The APK build now retries repository rate-limiting up to four times with a
  45 s delay, because that build stopped before any test on two recent runs. `Android tablet
  verification` on `2a9c8a6` passed with 60 tests (25 library, 35 sample) and 0 failures while
  restarting the framework with the 512m limit. See
  [CI.md](CI.md#android-instrumentation-and-tablet).
- **Not run here:** the new macOS, iOS simulator and Linux ARM jobs, the distribution workflow and
  the Pages deployment. `actionlint 1.7.12`, the targeted tests and
  `python3 scripts/check-docs.py` pass locally.

## Verification, demo and release tooling (`master`, 2026-12-07)

- **Native runtime CI, reviewed and extended.** The pushed Windows job was inspected: CRLF is
  disabled before checkout, JDK 17 and SDK 37.1 are installed, `~/.konan` is cached, Gradle runs
  through the retry wrapper, and the summary fails when no test executed. The plan's missing macOS
  entry is now in the same workflow: `macos-15` runs the root `macosArm64Test` across every module
  with the macOS target, installs the SDK through `scripts/install-android-sdk.sh`, and accepts one
  result directory per module. The workflow requires every expected module directory, and the
  summarizer aggregates them and fails if any module executed no test.
- **Documentation guards.** `.github/workflows/docs-guards.yml` runs `scripts/check-docs.py` on
  `master` pushes and pull requests. It checks the current version across the root build,
  AGENTS, Getting Started, the sample, the status header, the README and the consumer fallbacks;
  verifies the documented instrumentation inventory and the quoted JVM, Android-host, sample,
  JS and Wasm test counts against the `@Test` methods in the test source sets; rejects workflow
  branch triggers outside `master`; and resolves every relative Markdown link. The live `AGENTS.md`/Getting Started `3.1.0` drift is fixed.
- **Pages demo and API docs.** `.github/workflows/docs.yml` now builds Dokka and
  `:kmp-sample:wasmJsBrowserDistribution`, assembles `/api/`, `/demo/` and the landing page from
  `site/index.html`, uploads the site artifact, and keeps the deploy step conditional on the
  repository Pages source being `build_type: workflow`.
- **Release workflow.** `.github/workflows/release.yml` is manual and reusable. It refuses a
  version that differs from the root build, refuses to move an existing tag or release, requires
  the Android verification/publishing, API documentation and documentation-guard workflows to be
  green on the commit, and attaches the unsigned APK, Linux x64 desktop app image, Wasm demo and
  `SHA256SUMS` to the GitHub Release. It grants `actions: read` for the run lookup and uses
  `find -print -quit` so the APK lookup cannot fail from a `head`-induced SIGPIPE under `pipefail`.
- **Published-artifact consumers.** `tools/consumer-check` now also contains a Node.js JS consumer,
  a Wasm Node test consumer and a headless consumer of the Compose module's JVM artifact. The
  publishing workflow runs all five against the isolated repository only.
- **API additions.** `calendarMonthMinWidth(...)` in `:library`; `isDateEnabled` and `dayContent`
  on `GregorianChineseCalendarMonth` with a hidden `3.1.1` binary-compatibility overload; and
  `TabularHijriDateProvider` with `isLeapYear`/`lengthOfMonth` and the
  [Hijri conventions](HIJRI_CONVENTIONS.md) guide. The tabular provider is documented as a civil
  convention, not Umm al-Qura or moon sighting.
- **Trust and integration docs.** Added platform, headless, compatibility, contribution, security,
  Hijri-convention and Maven Central pages, a documentation index, Dependabot configuration and an
  issue form. The Maven Central page records the blocking fact that `com.github.*` cannot be
  verified for Central; enabling it needs an `io.github.mortezasun` migration, signing keys and
  portal credentials.
- **Locally verified (2026-12-07, Linux, JDK 17.0.21, SDK 37.1):**
  `:calendar-hijri:jvmTest :calendar-chinese-native:jvmTest` (BUILD SUCCESSFUL, 1m 41s);
  `:library:jvmTest :calendar-chinese-compose:jvmTest :calendarviewsample:testDebugUnitTest`
  (BUILD SUCCESSFUL, 52s); `:calendar-hijri:jvmTest` after the tabular provider (BUILD SUCCESSFUL,
  28s); all seven modules plus the BOM published to `/tmp/m2-verify` (BUILD SUCCESSFUL, 3m 7s);
  all five consumers against that repository (BUILD SUCCESSFUL, 1m 37s; JVM, desktop and JS
  printed their success lines, and the Wasm Node test and minified Android release completed);
  `:kmp-sample:wasmJsBrowserDistribution` (BUILD SUCCESSFUL, 1m 57s) produced the expected
  `index.html`; `:kmp-sample:createDistributable` produced
  `kmp-sample/build/compose/binaries/main/app/CalendarViewKmpSample`; `:dokkaGenerate` (BUILD
  SUCCESSFUL, 37s) produced `build/dokka/html`; and the exact Pages assembly produced a 23 MB
  `build/pages` tree with `/api/index.html`, `/demo/index.html`, `/demo/kmp-sample.js` and the
  landing `index.html`. `:calendarviewsample:assembleRelease` (BUILD SUCCESSFUL, 1m 34s) produced
  `calendarviewsample/build/outputs/apk/release/calendarviewsample-release-unsigned.apk`, and the
  release collection commands produced the APK, desktop tar, Wasm zip and a `SHA256SUMS` that
  verifies all three. `scripts/api-check.sh` and `scripts/klib-api-check.sh` pass after
  regenerating only the intended additions; `python3 scripts/check-docs.py` passes; `actionlint
  1.7.12` passes all eight workflow files; a duplicate-key-rejecting YAML load passes; and the native
  summarizer was exercised with two synthetic modules plus an empty-results failure. A single
  combined Dokka+Wasm+desktop invocation exhausted the 7.8 GB sandbox and killed the Gradle daemon;
  each task passed when rerun individually.
- **Not run here:** the hosted Windows/macOS jobs, the Pages deployment, the release workflow, Xcode
  or an iOS simulator, physical devices, and `linuxArm64`. Maven Central upload, new locale tables
  (they need native-speaker review), the screenshot gallery (needs an emulator/display) and an
  `iosApp` project (needs Xcode) remain open. The session log before 2026-11-24 is now in
  [docs/history/PROJECT_STATUS-2026-11.md](history/PROJECT_STATUS-2026-11.md);
  [docs/README.md](README.md) is the documentation index.

## Windows native runtime CI (`master`, 2026-12-06)

*Superseded by the 2026-12-07 entry above, which adds the macOS job and the multi-directory summary;
this section records the first Windows-only push.*

- **New workflow:** `.github/workflows/native-runtime.yml` executes
  `:calendar-chinese-native:mingwX64Test` on a hosted `windows-latest` runner (nightly schedule plus
  `workflow_dispatch`). It is deliberately not a pull-request gate yet; the promotion criteria and
  the deferred macOS entries are documented in [CI.md](CI.md).
- **Cross-cutting Windows requirements:** the job disables Git CRLF conversion before checkout, so
  `gradlew` and `scripts/*.sh` keep their LF endings and run under Git Bash; it installs Temurin JDK
  17 and runs `scripts/install-android-sdk.ps1` for the documented SDK packages, because the
  multi-module build configures the Android modules even when only the native task runs; it caches
  `~/.konan` under a key derived from `gradle/libs.versions.toml`; and it reuses
  `scripts/run-gradle-with-retry.sh` for the transient `HTTP 429` case.
- **No false green:** `scripts/summarize-native-test-results.sh` writes the JUnit counts to the job
  summary and fails when no test executed (missing results, or every test skipped), so an empty or
  unexpectedly skipped native execution cannot look like verified Windows support.
- **Verified locally on Windows 11:** `bash ./gradlew :calendar-chinese-native:mingwX64Test` →
  `BUILD SUCCESSFUL` with 16 tests, 0 failures, 0 skipped (14 engine + 2 round-trip suites) in 1m 13s
  after the first-run Kotlin/Native toolchain download; the summarizer reported the same counts, and
  its default guard fails for an empty results directory. The SDK bootstrap script was
  exercised against a temporary SDK tree for its success, `sdkmanager` failure and missing-command
  paths. Environment: Gradle `9.9.3`, launcher JVM `25.0.4.1` (Android Studio JBR), Kotlin/Native
  `2.5.0`.
- **Still open:** the first green scheduled or dispatched `Native runtime` run on `master`. The
  hosted workflow itself cannot be executed from this workspace, so the README caveat for Windows
  stays until that run is recorded; Apple (`ios*`, `macosArm64`) and `linuxArm64` runtime execution
  also remain open and their jobs are intentionally not added in this change.

## Patch release `3.1.1` (`kmp` / `master`, 2026-12-04)

- **Why `3.1.1`:** JitPack's initial `3.1.0` build (`d3572b1`) failed on 2026-12-03 02:19 UTC because
  Google's Maven Central mirror (`maven-central.storage.googleapis.com`) had not yet synced
  `kotlin-stdlib:2.5.0`. The mirror now returns `HTTP 200`, so `3.1.1` provides a clean JitPack tag
  with the sample alignment, new `:library` Compose UI tests, and fixes below.
- **Changes included:**
  - Android sample aligned to a 3-tab shell (`Home`, `Calendars`, `Heatmaps`, commit `1db69d2`)
    covering all `3.1.0` features plus calendar and heatmap dialog modes.
  - `CalendarLocale.language` normalizes underscore-separated tags (`de_DE`, `fa_IR`, `zh_Hant_TW`)
    with unit tests; removed template TODO in `library/src/main/res/xml/data_extraction_rules.xml`.
  - Added `:library` Compose UI tests for `CalendarDayView`, `calendarDayContent` /
    `calendarWeekendAppearance`, `CalendarMonthPicker`, and `HeatmapLegend`.
  - Added `scripts/run-gradle-with-retry.sh` across CI workflows to recover automatically from
    transient cold-cache Maven Central `HTTP 429` rate-limits.

## Release `3.1.0` & CI workflow cleanup (`kmp`, 2026-12-03)

- **Toolchain & version (`d50e571`):** Updated `kotlin` to `2.5.0`, `compose-multiplatform` and
  `compose-material3` to `1.13.0`, `agp` to `9.5.3`, `composeBom` to `2026.12.00`, Gradle wrapper to
  `9.9.3`, and library/sample/consumer coordinates to `3.1.0`.
- **CI on `d50e571`:** `Android verification` (`47012856573`: `assemble`, `unit-tests`,
  `native-engine`, `lint`, `klib-api`), `Android publishing verification` (`47012856581`: 60
  publication directories + isolated JVM & minified Android consumers), and `API documentation`
  (`47012856600`: Dokka) all **passed**. `Android instrumentation` (`47012856830`) and `Android
  tablet verification` (`47012856576`) hit transient Maven Central HTTP `429 Too Many Requests`
  errors during uncached dependency downloads.
- **Workflow cleanup & release prep:** Removed `.github/workflows/archive/` and obsolete
  `publish-3-0-0.yml`, removed legacy `update` branch triggers, added `cache: 'gradle'` to all 5
  active workflows, and removed redundant JVM/lint steps from `android-tablet.yml`. Prepared brief
  release notes (`docs/releases/3.1.0-changelog.md`, `CHANGELOG.md`) and updated `README.md` /
  `docs/GETTING_STARTED.md` to `3.1.0` (JitPack only).
- **Remaining non-blocking hardware gates:** Apple (`ios*`, `macosArm64`), `linuxArm64`, and
  Windows (`mingwX64`) native runtime execution (cross-compiled and KLIB-ABI-checked on Linux).

## Earlier history

Sessions before 2026-11-24 are in [PROJECT_STATUS-2026-11.md](history/PROJECT_STATUS-2026-11.md).
