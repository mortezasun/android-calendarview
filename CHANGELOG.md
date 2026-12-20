# Changelog

## 3.2.0 - 2026-12-20

Feature release on Kotlin `2.5.0` and Compose Multiplatform `1.13.0`; additive on top of `3.1.1`,
with hidden overloads that keep compiled `3.1.1` consumers binary-compatible.

### Added

- `CalendarScaffold`, a controlled month grid with an optional adaptive agenda that stacks below the
  grid under 720 dp and sits beside it at wider widths; the host owns selection, anchor and data.
- `CalendarVisibleDateWindow`, the `calendarVisibleDateWindow(...)` helpers and the
  `onVisibleWindowChange` callback for observing inclusive rendered date bounds as epoch days; the
  data-based `CalendarMonthGrid` keeps a hidden `3.1.1` overload.
- Booking examples in the Android and Multiplatform samples, the Wasm demo and the standalone
  Android consumer, covering range selection, unavailable dates, an agenda and calendar switching
  that preserves the selection.
- Android-only `:calendar-glance` module with `GlanceCalendarWidget`, `GlanceCalendarMonthGrid`,
  `GlanceCalendarHeatmap` and `WidgetBitmapUtils`, wired into the BOM, publishing, API guard, Dokka
  and docs; the Android sample adds a Home Screen widget and the separate `:calendarwearsample`
  Wear OS sample app adds a Remote Compose widget (ADR 0010).
- `calendarMonthMinWidth(showWeekNumbers, dayWidth, weekNumberColumnWidth)` in `:library` returns the
  336 dp / 376 dp minimum that keeps 48 dp day cells; the sample delegates to it.
- `GregorianChineseCalendarMonth` now accepts `isDateEnabled` and `dayContent` like the other month
  composables. A hidden overload keeps the previous `3.1.1` signature for compiled consumers.
- A scheduled macOS `macosArm64Test` job in the `Native runtime` workflow, alongside the Windows
  `mingwX64Test` job; the native summary now covers one results directory per module.
- A `Documentation guards` workflow for version, branch-trigger and relative-link drift.
- A Pages site that publishes Dokka at `/api/`, the Wasm sample at `/demo/` and a landing page.
- A reusable `Release` workflow that refuses to move a tag, requires green checks, and attaches the
  APK, desktop app image, Wasm demo and checksums to the GitHub Release.
- `TabularHijriDateProvider` (16-based 30-year civil cycle) with `isLeapYear`/`lengthOfMonth`, and
  a [`docs/HIJRI_CONVENTIONS.md`](docs/HIJRI_CONVENTIONS.md) guide that states its epoch, leap rule
  and one-day differences from Umm al-Qura.
- Published-artifact consumers for JS (Node.js), Wasm (Node.js) and the Compose JVM artifact.
- Platform, headless-engine, compatibility, contribution and security documentation, plus
  Dependabot configuration and an issue form. The pre-2026-11-24 project-status log is split into
  `docs/history/PROJECT_STATUS-2026-11.md`, leaving the active status page focused on current state.

### Fixed

- Arrow-key navigation now consumes the key when it targets a disabled day, keeping keyboard focus
  in place instead of moving it away.
- `AGENTS.md` and `docs/GETTING_STARTED.md` now state the `3.2.0` version instead of `3.1.1`.
- The Wasm demo is built and published instead of leaving the sample distribution unverified.

## 3.1.1 - 2026-12-04

Patch release with locale tag normalization, expanded Compose UI test coverage, CI reliability improvements, and aligned Android sample app. Binary-compatible with `3.1.0` and `3.0.0`.

### Fixed

- Normalized underscore-separated locale tags (such as `de_DE` and `fa_IR`) in `CalendarLocale.language`.
- Added automatic single retry on transient Maven Central HTTP 429 rate-limits in CI workflows (`scripts/run-gradle-with-retry.sh`).

### Changed

- Added `:library` Compose instrumentation tests for `CalendarDayView`, `calendarDayContent` / `calendarWeekendAppearance`, `CalendarMonthPicker`, and `HeatmapLegend`.
- Unified `:calendarviewsample` into a 3-tab navigation shell (`Home`, `Calendars`, `Heatmaps`) covering all `3.1.0` features, including first day of week, `CalendarDayView`, `CalendarMonthPicker`, selection presets, `CalendarDateWindow`, `CalendarRangeDrag`, `HeatmapBuckets` + `HeatmapLegend`, and dialog modes for both calendar and heatmap.
- Cleaned up template comments in `library/src/main/res/xml/data_extraction_rules.xml`.

## 3.1.0 - 2026-12-03

Multiplatform target expansion, new calendar views and helpers, and stable Kotlin `2.5.0` / Compose Multiplatform `1.13.0` toolchain update. Binary-compatible with `3.0.0`.

### Added

- Multiplatform targets: `jvm`, `macosArm64`, `js`, and `wasmJs` across all six Compose modules, plus `linuxArm64`, `mingwX64`, `macosArm64`, `js`, and `wasmJs` on `:calendar-chinese-native`, backed by shared `appleMain` and `webMain` platform adapters.
- Caller-selected locale (`CalendarLocale` with `en`, `de`, `fa`, `ar`, `fr`, `es`, `zh`, `supportedLanguages`, `systemDefault()`, `isRightToLeft`, `ProvideCalendarLocaleLayoutDirection`, and JVM `Locale.asCalendarLocale()`) across all engines (ADR 0007).
- Cross-calendar secondary labels (`secondaryLabel`, `secondaryAccessibilityLabel`, and engine helper functions) across month, week, and agenda views.
- New stateless views and helpers: `CalendarDayView` (with `layoutDayEvents`), `CalendarMonthPicker` (ADR 0008), `CalendarDateWindow`, `CalendarRangeDrag`, `calendarDayContent` / `CalendarDayAppearance` / `calendarWeekendAppearance`, `CalendarSelection.presets(...)`, `HeatmapBuckets` and `HeatmapLegend`, opt-in `useIsoWeekNumber` (`isoWeekNumber` / `isoWeekYear`), `CalendarMonthColumns(maxColumns = ...)`, and unified first-day-of-week helpers (ADR 0009).
- Opt-in keyboard navigation (`keyboardNavigation`, `onMonthStep`) on `CalendarMonthGrid` and all engine month composables.
- Dokka `2.3.0` API documentation (`:dokkaGenerate`) and a standalone JVM `:benchmarks` module.

### Changed

- Updated toolchain to Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, AGP `9.5.3`, Compose BOM `2026.12.00`, Gradle `9.9.3`, and `compileSdk 37.1`.
- Scoped `-Xexpect-actual-classes` to the five modules declaring internal platform adapters and hardened `api-check.sh`, `klib-api-check.sh`, and `verify-publication.sh` for all 60 publication directories.
- Refreshed `:calendarviewsample` and `:kmp-sample` to demonstrate multi-calendar pairing, locales, picker, heatmap legend, and first-day-of-week configuration.

### Fixed

- Fixed `appleMain` local civil day, time-zone/calendar ID, and Hijri noon-anchor handling.
- Fixed Hijri accessibility weekday alignment when `OffsetHijriDateProvider` shifts dates.
- Fixed `rememberSolarHijriMonthState` and `rememberSolarHijriNativeMonthState` to keep `currentEpochDay` current via `rememberUpdatedState` without resetting navigation.

## 3.0.0 - 2026-11-16

Kotlin Multiplatform release for Android, the JVM and iOS.

### Breaking changes

- Public callbacks and predicates use epoch days (`Long`), ISO weekday numbers (`Int`) and
  injected `currentEpochDay` providers instead of `java.time` types and `Locale`.
- `YearMonth`, `HijrahDate` and `JalaliCalendar` are replaced by `GregorianYearMonth`,
  `HijriDate` and `SolarHijriDate`; the hidden `java.time` overloads are removed.
- `:calendar-solarHijri` is a facade over `:calendar-solarHijri-native`;
  `ir.huri:jalalicalendar` is no longer used or published.

### Added

- Kotlin Multiplatform source sets, iOS platform actuals, iOS klib publication and a KLIB ABI
  snapshot guard.
- Property tests for Gregorian, Hijri, Solar Hijri and Chinese date round-trips and boundaries.
- Accessibility coverage for day descriptions, RTL and a 200% font scale.
- `commonMain` purity guard and a minified Android published-artifact consumer.

### Verification

- 165 JVM, 148 Android-host, 62 sample and 16 Kotlin/Native tests passed; 44 instrumented tests
  on phone and tablet API 29 emulators gate the release.
- Lint, JVM API guard, KLIB ABI guard, isolated publication verification and JVM/minified
  Android consumers passed. See [3.0.0 release notes](docs/releases/3.0.0.md).

### Known open gates

- iOS runtime/simulator tests and an `iosApp` sample need macOS/Xcode.
- No physical-device, foldable, TalkBack or full locale/form-factor acceptance matrix.
- JitPack is the only configured remote repository; Maven Central upload is not configured.

## 2.4.0 - 2026-11-14

Self-written Chinese lunisolar calendar: a dependency-free Kotlin Multiplatform engine and an
optional Compose facade.

### Added

- `:calendar-chinese-native`: validating `ChineseMonth`/`ChineseDate` values with explicit leap
  months, epoch-day conversion, leap-aware navigation, generated `1901..2099` data, and
  `jvm()`/`linuxX64()` targets with no foreign calendar or Android dependency.
- `:calendar-chinese-compose`: `ChineseCalendarMonth`, `GregorianChineseCalendarMonth`,
  month/week data, saveable state, heatmaps and shared selection/renderer integration.
- Sample playground, BOM/JitPack entries, API dumps and CI verification for both modules.

### Compatibility

- Additive release: existing public API dumps for `library`, `calendar-gregorian`,
  `calendar-hijri`, `calendar-solarHijri` and `calendar-solarHijri-native` are unchanged.
- No existing module depends on the new Chinese modules.

### Verification

- 211 JVM tests (197 Android + 14 KMP), 14 linuxX64 tests, sample build, API guard and
  publication/consumer checks passed; all four workflows were green on `4dc484a`.

### Known open gates

- Real-device/fold/TalkBack/large-font/full-RTL matrix and target-hardware benchmark acceptance
  remain open.
- The AGP 9.5.1 buildscript advisories have no owner/expiry acceptance; the runtime OSV scan
  reported no findings. See `docs/CHINESE_CALENDAR_QUALITY.md`.

## 2.3.0 - 2026-11-12

New dependency-free `:calendar-solarHijri-native` module (Borkowski engine, immutable `SolarHijriDate`, injectable `Clock`).

### Added

- New `:calendar-solarHijri-native` module (`com.develotter.calendarview.calendars.solarHijriNative`) with zero external calendar library dependencies:
  - `SolarHijriEngine`: pure-Kotlin port of the Borkowski (1996) break-table algorithm (`-61..3177` AP, MIT-licensed `jalaali-js` logic, attributed in `NOTICE`), using a single leap-year source (`jalCal`).
  - `SolarHijriDate`: `@Immutable` `Comparable` value type with `plusDays`/`minusDays`/`plusMonths`/`minusMonths` (clamping), `withYear`/`withMonth`/`withDayOfMonth`, `toEpochDay()` matching `LocalDate.toEpochDay()`, and `now(clock: Clock)`.
  - `SolarHijriLocale`: Persian (`fa`), Dari (`fa-AF` / `prs`), and English month names with locale-aware digits.
  - Compose parity: `SolarHijriNativeCalendarMonth`, `SolarHijriNativeMonthData`, `SolarHijriNativeWeekData`, `SolarHijriNativeMonthState` (`rememberSolarHijriNativeMonthState` with `Clock` support and engine-bound clamping), and blank/disabled adjacent-cell guards at `-61-01` and `3177-12`.
- Added `:calendar-solarHijri-native` to `:calendar-bom`, `jitpack.yml`, `scripts/api-check.sh`, CI verification/publishing workflows, and the `calendarviewsample` demo app (`SampleCalendar.SolarHijriNative`).

### Compatibility

- 100% binary-compatible with `2.2.1`, `2.2.0`, `2.1.0`, and `2.0.1`. `:calendar-solarHijri` and its public API (`api/calendar-solarHijri.api`) remain completely unchanged.

## 2.2.1 - 2026-11-12

Adaptive layout hardening, minimum touch targets, fold geometry, state restoration suite and tablet CI.

### Added and Improved

- Month width enforcement (`CalendarSampleMonthWidth.kt`) guaranteeing full 48 dp day cell touch targets (336 dp without week numbers, 376 dp with 40 dp week numbers), verified in `CalendarSampleMonthWidthTest`.
- Adaptive viewport, agenda, and dialog heights (`CalendarSamplePaneHeights.kt`) clamped to prevent clipping in landscape or compact heights, verified in `CalendarSamplePaneHeightTest` and `CalendarSampleSecondaryHeightTest`.
- RTL and insets-aware fold geometry handling (`CalendarSampleFoldGeometry.kt`), verified in `CalendarSampleFoldGeometryTest`.
- Continuous layout and fold transition tests (`CalendarSampleAdaptiveLayoutTest`) validating state continuity across compact, wide, vertical fold, horizontal fold, no fold, week toggle, and calendar engine switches.
- Genuine `SavedInstanceState` restoration tests (`CalendarSampleStateRestorationTest.kt`) using Compose's `StateRestorationTester`, asserting survival of all 17 sample properties and selection range endpoints and interior.
- Automated Android Tablet CI workflow (`android-tablet.yml`) verifying all instrumentation tests on a 1600x2560 240 dpi API 29 tablet emulator.
- Consolidated adaptive documentation (`docs/ADAPTIVE_LAYOUT.md`, `docs/ADAPTIVE_HEIGHTS.md`, `docs/ADAPTIVE_REVIEW_FIXES.md`, `docs/ADAPTIVE_TABLET_CI.md`).

### Compatibility

- 100% binary-compatible with `2.2.0`, `2.1.0` and `2.0.1`. All public/protected JVM APIs across `:library` and all three calendar engines remain unchanged.
- `:library` and the calendar engines remain completely dependency-free of window/fold packages.

## 2.2.0 - 2026-11-12

Adaptive layout, multi-window and foldable release.

### Added

- Adaptive layout and state contract (`docs/ADAPTIVE_LAYOUT.md`) defining month width thresholds
  (336 dp without week numbers, 376 dp with 40 dp week numbers), narrow-container fallbacks,
  and active-month rules.
- Width constraint and monotonicity tests in `CalendarMonthColumnsTest`.
- Adaptive two-pane layout (`CalendarSampleAdaptiveLayout`) switching at 840 dp available width
  (Material expanded window width), placing controls beside calendar content.
- Foldable and hinge-aware posture support via `androidx.window:window:1.5.1` (sample-only),
  supporting vertical book posture and horizontal tabletop posture with separation gaps.
- Adaptive dialog viewport height calculation clamped between 240 dp and 360 dp to prevent
  vertical overflow in landscape and compact height containers.
- Adaptive two-pane layout for `HeatMapViewActivity`.
- Modularized sample architecture: `CalendarSampleState`, `CalendarSampleControls`, `CalendarSampleScreen`.
- State restoration tests (`CalendarSampleStateTest`, `CalendarSampleUiTest`) verifying state
  survival across activity recreation and configuration changes.

### Compatibility

- 100% binary-compatible with `2.1.0`. All public/protected JVM APIs across `:library` and all
  three calendar engines remain unchanged.
- `:library` and the calendar engines remain completely dependency-free of window/fold packages.

## 2.1.0 - 2026-11-11

Released. Tag `2.1.0` points to `bd046a188d9a661e657affe580c7a7fa1a3e98ba`;
the GitHub Release and JitPack tag build are published.

### Added

- `CalendarMonthData`, the calendar-independent month contract implemented by all three engines.
- `CalendarMonthData.toHeatmap()` and the map-based overload, replacing hand-written adapters.
- `CalendarMonthHeader` and the engine month states `GregorianMonthState`, `HijriMonthState`
  and `SolarHijriMonthState`, including saveable visible-month state, inclusive bounds,
  today navigation and per-engine titles.
- `todayDescription` on the month grid and all engine month composables, appending a caller-localized
  *today* label to the accessibility description.
- Heading and grid-collection semantics for month titles and day cells.
- `CalendarWeekGrid`, `CalendarWeekData` and engine `*WeekData` builders for seven-day views.
- `CalendarAgenda` for a bounded vertical day list with selection and markers.
- `CalendarDayMarker`, marker rendering and accessible marker descriptions; optional week-number columns on month and week grids.
- `CalendarMonthColumns` for width-adaptive multi-month layouts.
- `CalendarStyle` / `LocalCalendarStyle` color overrides with MaterialTheme fallbacks.
- `CalendarRangePolicy` and `CalendarSelectionState.selectRange()` for inclusive min/max range limits.
- Dependency-free public JVM API guard: `scripts/api-check.sh`, `api/*.api` and a CI check.

### Compatibility

- Compared the published `2.0.1` JitPack AARs with the release: all 248 public/protected
  JVM members are present with identical descriptors.
- Added hidden delegation overloads for `rememberCalendarSelectionState`,
  `CalendarMonthGrid` and the three engine month composables. They retain the pre-BOM
  parameter lists and default-argument shapes while new source resolves the current APIs.
- The standalone consumer compiles the same `2.0.1`-compatible screen against published
  `2.0.1` and the JitPack `2.1.0` release, and additionally compiles the Hijri provider and
  range-policy APIs.
- The JitPack build publishes the BOM plus `library` and all three engines. A JitPack-only
  consumer resolved all four constrained modules at `2.1.0` without `mavenLocal()`.

### Changed

- `CalendarSelection` has structural equality and is marked `@Immutable`; `CalendarSelectionState`
  is `@Stable` and month/heatmap data classes are `@Immutable`, improving Compose skipping.
- `CalendarSelection.contains` uses an internal set for membership on multiple selections.
- `todayBorderColor` is optional; month, week and agenda views fall back through `LocalCalendarStyle` to MaterialTheme.
- Seven-column month grids now document the 48 dp width caveat for very narrow windows.

### Release verification

- Two complete API 29 instrumentation runs passed on the identical release tree:
  `2eb0fdbc5c1ec9d5cfbeae1570eddd7e9bf37a41` (run 43081287870) and
  `bd046a188d9a661e657affe580c7a7fa1a3e98ba` (run 43082385555).
- Remote verification, JVM tests, lint, publishing verification and the public API guard
  were green for the release commit.
- Tag `2.1.0` and the GitHub Release are published. The JitPack build log reports
  `BUILD SUCCESSFUL` and lists AAR, POM, module metadata and sources for all four modules,
  plus the BOM POM/module metadata. The 2.0.1 tag remains unchanged.
  See [the 2.1.0 release notes](docs/releases/2.1.0.md) for the published summary.

## 2.0.1 - 2026-11-11

Publishing patch for the Compose 2.0 release. No calendar rendering, selection API or
minimum Android version changes are introduced by this patch.

### Fixed

- Invoke the Gradle wrapper through Bash on JitPack instead of relying on its executable bit.
- Explicitly publish the core and all three calendar engines in the JitPack install step.
- Correct release verification documentation and the historical candidate SHA reference.

### Added

- Publishing verification CI with an isolated Maven repository and checks for nonempty
  AAR, POM, Gradle module metadata and sources artifacts for all four modules.

### Release verification

- Release commit `068c57ff90bd8a7e503788a7d951dca65f8f3953` is tagged `2.0.1`; the
  GitHub Release `2.0.1` is published.
- The JitPack build log for the tag
  (`https://jitpack.io/com/github/mortezasun/android-calendarview/2.0.1/build.log`)
  reports `BUILD SUCCESSFUL in 1m` and lists AAR, POM, Gradle module metadata and
  sources artifacts for all four modules.
- An independent consumer project (separate Gradle build, no `mavenLocal()`, no
  `project(...)` or `includeBuild(...)`) built all four configurations from JitPack:
  Gregorian only, Hijri only, Solar Hijri only and all three engines. The shared
  `library:2.0.1` resolved transitively, and the Solar Hijri configuration also resolved
  `ir.huri:jalalicalendar:2.0.0`.
- A runtime smoke test on an API 29 emulator rendered all three calendars and selected
  one day in each (`OK (1 test)`).

The smoke test used a software-emulated x86_64 image. Physical-device acceptance remains
waived; see [the release checklist](docs/RELEASE_CHECKLIST.md).

## 2.0.0 - 2026-11-10

Native Jetpack Compose release of `android-calendarview`. See [release checklist](docs/RELEASE_CHECKLIST.md)
and [project status](docs/PROJECT_STATUS.md) for verification evidence.

### Breaking changes

- Replaced the View/XML/ViewBinding UI with native Jetpack Compose. This is not a
  drop-in upgrade for applications using the 1.x View API.
- Removed `MonthView`, `MultiMonthView`, the legacy adapters, `CalendarStatus`,
  `MonthStatus`, `DayStatus`, the legacy calendar status classes and View-based heatmaps.
- Replaced adapter rendering hooks and XML attributes with composable parameters and
  `header`, `weekdayContent` and `dayContent` slots.
- Date identity and selection use absolute epoch days (`Long`) across calendar systems.
- Calendar engines are separately consumable artifacts with a shared Compose core.
  The Jalali dependency belongs only to the Solar Hijri engine.

See the [1.x to 2.0.0 migration matrix](docs/V2_MIGRATION_MAPPING.md) for replacements
and a migration example.

### Added

- Native `GregorianCalendarMonth`, `HijriCalendarMonth` and `SolarHijriCalendarMonth`.
- Shared stateless `CalendarMonthGrid` and immutable `CalendarSelection`, with
  None, Single, Multiple and Range modes.
- `rememberCalendarSelectionState` with saved-state snapshots for selection restoration.
- Calendar-independent `CalendarMonthList` and `CalendarMonthPager`, supporting both axes.
- Adjacent-month days, fixed six-row grids, configurable headers and weekday labels,
  disabled dates and customizable today-border colors.
- Gregorian quarter/year heatmaps and calendar-independent year heatmaps, with
  orientation, cell style, color scale, slots, disabled dates and caller-owned selection.
- Compose sample screens for navigation, dialogs, calendar switching and heatmap options.
- JVM tests, Compose instrumentation tests and GitHub Actions verification workflows.
- Maven publishing for all four library modules, sources jars and JitPack JDK configuration.

### Artifacts

The intended coordinates for the final tag are:

```text
com.github.mortezasun.android-calendarview:library:2.0.0
com.github.mortezasun.android-calendarview:calendar-gregorian:2.0.0
com.github.mortezasun.android-calendarview:calendar-hijri:2.0.0
com.github.mortezasun.android-calendarview:calendar-solarHijri:2.0.0
```

Each engine includes the shared core transitively. The sample app is not a library artifact.
These coordinates must pass the JitPack release smoke test before availability is claimed.

### Build baseline

The repository verification baseline is JDK 17, Android SDK Platform 37, Build-Tools
36.0.0, AGP 9.5.1, Gradle 9.8.2, Kotlin catalog 2.4.21 with AGP built-in Kotlin, and
Compose BOM 2026.09.00. The modules use `minSdk` 27 and `compileSdk` 37. This baseline
is not a claim that every consumer must use identical plugin versions.

### Behavior changes and known limitations

- Gregorian heatmaps highlight today by default. Pass `today = null` for no today border.
- Heatmap visual cells and interactive slots are separate. With the default minimum
  interactive size, `WeeksAsColumns` reserves at least 48 dp on both axes, subject to
  host constraints. `WeeksAsRows` reserves the minimum height but divides the available
  width between seven columns. Its column width is `(viewport - 6 * cellSpacing) / 7`;
  a 48 dp width requires at least `7 * 48 dp + 6 * cellSpacing`.
- Narrow month-grid layouts do not force horizontal scrolling to guarantee 48 dp columns.
- Saved selection is saved-instance state, not durable storage. Do not infer exhaustive
  real-process-death coverage from activity or Compose restoration tests.
- Manual device acceptance and independent JitPack consumption remain release gates;
  historical or local test results do not prove an untested final commit.
