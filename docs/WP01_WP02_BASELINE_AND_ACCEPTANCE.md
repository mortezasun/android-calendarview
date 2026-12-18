# WP01 / WP02 — Verification baseline and booking acceptance

## WP01 — Baseline status

Tested revision: `master` at `07d814395aca3d281e40f19d85c2a4c8472caff7` (commit "docs: define WP01 baseline and WP02 acceptance matrix"). The working tree was clean before this result update. The initial baseline text named `3fd17e1`; this record supersedes it for `07d8143`, whose only difference from `3fd17e1` is this document. Results below are local runs, not CI evidence; GitHub Actions was not queried for this SHA.

Environment recorded on 2026-12-18 (UTC):

| Item | Value |
| --- | --- |
| OS | Windows 11 10.0 amd64 (Git Bash, MINGW64_NT-10.0-26300) |
| Gradle | `9.9.4` from the wrapper (`gradle/wrapper/gradle-wrapper.properties`, bumped in `6084f86`) |
| JVM | Android Studio JBR OpenJDK `25.0.4.1` (launcher and daemon); no standalone JDK 17 was installed on PATH or in the usual locations |
| Kotlin / Compose / AGP | Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, AGP `9.5.3` from `gradle/libs.versions.toml` |
| Android SDK | Untracked `local.properties` sets `sdk.dir`; Platform `37.1` installed (also `37.0` and `37.2`); Build-Tools `36.0.0` and `37.0.0` |
| Browser / JS | Chrome `159.0.8154.113`; Node `v26.13.1` |
| Python | Native Windows `python3` is the Microsoft Store stub; Python `3.14.4` in WSL Ubuntu ran the docs guard |
| Emulator | AVDs `Pixel_10a` and `Wear_OS_Large_Round` are installed. An `emulator-5554` device was attached at the start of the session and disconnected before any check was run. No emulator or instrumentation check belongs to WP01. |

Tests and builds ran with `JAVA_HOME` pointing at the Android Studio JBR and `PATH` including its `bin`.

| Check | Command | Result |
| --- | --- | --- |
| Shared JVM | `./gradlew :library:jvmTest` | **Passed** — `BUILD SUCCESSFUL`; 118 tests, 0 failures/errors/skipped, executed on this SHA. |
| Android sample | `./gradlew :calendarviewsample:assembleDebug :calendarviewsample:testDebugUnitTest` | **Passed** — `BUILD SUCCESSFUL`; debug APK built. `testDebugUnitTest` was `UP-TO-DATE` in this invocation; `./gradlew :calendarviewsample:testDebugUnitTest --rerun` passed with 69 tests, 0 failures/errors/skipped. |
| Docs guard | `python3 scripts/check-docs.py` (run as `wsl.exe -d Ubuntu -- python3 scripts/check-docs.py` from the repository directory) | **Passed** — `Documentation guards passed (version 3.1.1).` |
| Desktop, if available | `./gradlew :kmp-sample:desktopTest` | **Passed** — `BUILD SUCCESSFUL`; 10 tests, 0 failures/errors/skipped on the forced `--rerun` (the first invocation was `UP-TO-DATE`). |
| Web, if available | `./gradlew :library:wasmJsBrowserTest` | **Passed** — `BUILD SUCCESSFUL` in 41 s; headless Chrome; 115 tests, 0 failures/errors/skipped. |

WP01 is complete for these commands on `07d8143`. Concurrency/branch CI, lint, instrumentation on a device, JS Node/browser suites, the root `wasmJsBrowserTest` across all modules, and Apple/native platform checks were not part of this baseline and remain unverified here. No check was blocked.

Observed drift (recorded, not changed in this package): the wrapper resolves Gradle `9.9.4` (bumped in `6084f86`), and the catalog pins Dokka `2.3.1`. Current-state docs still cite Gradle `9.9.3` (`AGENTS.md`, `docs/SETUP.md`, `docs/GETTING_STARTED.md`, `docs/COMPATIBILITY.md`, `docs/DEVELOPMENT.md`, and the header of `docs/PROJECT_STATUS.md`) and Dokka `2.3.0` (`docs/SETUP.md`, `docs/DEVELOPMENT.md`). Historical entries and the earlier benchmark record keep their original versions. The `:kmp-sample` entry points were confirmed: `App(todayEpochDay)` in `commonMain` is shared by `MainActivity` (Android, hosted by `:kmp-sample-android`), desktop `Main.kt` and Wasm `Main.kt`; each platform entry supplies the first day of the current Gregorian month.

## WP02 — Deterministic booking reference

Freeze the sample clock to 2026-03-18 (epoch day 20530). Start in Gregorian March 2026. Select an inclusive March 21–23 range (epoch days 20533–20535); mark March 24 (epoch day 20536) unavailable with the caller-provided reason `Sold out`. Show one fixture agenda entry on March 21. Use March 21 (epoch day 20533) as the navigation anchor when switching the primary calendar to Solar Hijri. Assert date identity by epoch day, not by localized labels. Use English and Persian locales with deterministic data and no network.

The matrix is the target acceptance scenario, not a passing test report. Current-sample setup is below; gaps marked for WP08/WP11 are not implemented in this phase.

### Reproduction setup and checks

- **Clock and initial sample state.** `:calendarviewsample` initializes its anchor and Today from `LocalDate.now()` and opens on the Home tab, so it opens on today's month. Set the device or emulator date to 2026-03-18 before launch (or use the WP08 fixed-clock fixture), launch `LauncherActivity`, open the `Calendars` tab, and set: primary `Gregorian`, view `Month`, selection `Range` (the default is `Single`), `Range 2–14 days` off, `±30d window` off, secondary label `2nd: None`, locale `en`, `RTL` off.
- **Explicit February → March navigation.** With the clock frozen to 2026-03-18, the sample opens in March 2026. As a setup step, activate `Previous` once to show February 2026. The matrix step `Navigate February → March` is the next `Next` activation returning to March 2026.
- **Primary-calendar switch.** The sample has two Solar Hijri primary chips, `SolarHijri` and `SolarHijriNative`. Use `SolarHijriNative` for the recorded run; `SolarHijri` is its compatibility facade and must behave the same for this check. Switch only the primary calendar. The target view is the Solar Hijri month containing epoch day 20533 (Farvardin 1405); the selected epoch days stay 20533–20535.
- **Persian RTL.** The sample does not infer layout direction from the locale: select the `fa` locale chip and enable the separate `RTL` switch. Record the Persian RTL check with both active and verify epoch-day identity and selection before and after.
- **Surfaces.** Android touch, Android touch + TalkBack, Persian RTL and Android 200% font scale use `:calendarviewsample`. The desktop keyboard check uses the `:kmp-sample` desktop app (`./gradlew :kmp-sample:run`), whose Gregorian month enables `keyboardNavigation` and whose `todayEpochDay` is currently the first day of the current month. The optional web check uses the `:kmp-sample` Wasm browser build when the reference flow is available.
- **Manual checks.** TalkBack and 200% font scale are manual checks, recorded separately from automated semantics tests.

### Definitions and gaps to close in WP08 / WP11

- **March 21 agenda entry and anchor.** In the sample's `Agenda` view mode, the WP08 fixture must show one entry for March 21 (epoch day 20533). Opening that entry must set the navigation anchor to epoch day 20533. After the switch to `SolarHijriNative`, the `Agenda` view must still show that entry for epoch day 20533 in the target Solar Hijri month; returning to `Month` must show Farvardin 1405 containing epoch day 20533, with anchor 20533 and selection 20533–20535. Current sample behavior: its anchor changes from the visible month, `Previous`/`Next`, Today and the month picker; switching the primary calendar normally keeps the anchor and only clamps it when entering Chinese outside its range; clicking a day changes selection only. The current sample has no March 21 agenda entry: its markers fall on March 1, 8, 15, 22 and 29.
- **March 24 availability and reasons.** The current sample has no per-day unavailable reason; its only availability control is the `±30d window` toggle. WP08 supplies the deterministic March 24 (epoch day 20536) unavailable fixture with the caller-provided reason `Sold out`. WP11 prototypes localized reason text and presentation; the WP02 run requires the English `Sold out` reason to be available on March 24.
- **Desktop and optional web fixtures.** `:kmp-sample` currently supplies the first day of the current month as today, so WP08 must bring the fixed 2026-03-18 fixture and the reference flow there before the desktop keyboard and optional web checks can run; otherwise record those surfaces as not verified.

| Surface | Scenario | Expected result |
| --- | --- | --- |
| Android touch | Navigate February → March; select March 21–23; open the agenda at March 21; switch the primary calendar; return to month | Same selected epoch days and March 21 anchor; the target month contains the anchor and the agenda entry remains associated with it |
| Android touch and TalkBack | Inspect March 24 and attempt to activate it | Localized date and unavailable state are discoverable; the reason is available; selection is unchanged |
| Desktop keyboard | Reach the grid by keyboard; move to an enabled date and activate it; attempt to activate March 24 | Visible focus, enabled date activates, unavailable date does not; no pointer required |
| Persian RTL | Repeat day navigation and calendar switching with Persian locale | Visual order and keyboard movement agree; date identity and selection do not change merely because the locale changes |
| Android large text | Repeat the booking flow at 200% font scale | Date, selection, and unavailable state remain readable or reachable without losing the anchor |
| Web, optional | Repeat selection and primary-calendar switch in the existing browser sample when the reference flow is available | Same epoch-day selection and anchor; otherwise record as not verified |

These are acceptance targets, not claims about current behavior. No production code, Wear work, or Apple configuration changes belong in WP01–02.
