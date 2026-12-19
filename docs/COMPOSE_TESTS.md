# Compose instrumentation checks

Last CI emulator execution: 2026-11-16 (`3.0.0` release commit `a0c686e`: 44/44 tests passed in both
emulator workflows; the earlier `1a24725` run passed 42/42 before the accessibility tests were
added). Current `master` inventory: **85 test methods** (33 library, 49 sample, plus one engine
template test each in `:calendar-gregorian`, `:calendar-hijri` and `:calendar-solarHijri`),
compile-verified on Linux with Kotlin `2.5.0` / Compose Multiplatform `1.13.0` / Platform `37.1`.
The expanded 82-test library/sample suite has not run in CI since the `3.0.0` execution; the three
engine templates are compile-checked only. Locally, the same expanded suite passed on a headless
`Pixel_10a` AVD (API 37 / Android 17) on 2026-12-19: **33 library and 49 sample tests** (82/82),
including the Phase 1 keyboard/focus and boundary-catalog tests, the booking/UI baseline tests and
the scaffold/visible-window tests.

Historical post-migration execution for `1a24725`: 42/42 tests passed in both the tablet and
phone workflows with the `junit4.v2` rules.

Historical: the 2.1.0 release-tree runs passed the then 26 tests on API 29 on 2026-11-11; see
[PROJECT_STATUS.md](PROJECT_STATUS.md) for the run IDs.

## Test inventory

The checked-in Android instrumentation suite contains **85 test methods** across five modules:
**33 in `:library`**, **49 in `:calendarviewsample`**, and **one `ExampleInstrumentedTest` in each
of `:calendar-gregorian`, `:calendar-hijri` and `:calendar-solarHijri`**. The Compose tests use the
rules from `androidx.compose.ui.test.junit4.v2` and therefore use the standard test dispatcher. The
five generated `ExampleInstrumentedTest` files (`:library`, `:calendarviewsample` and the three
engine modules) are plain `AndroidJUnit4` tests. The source inventory is:

### `:library`

- `CalendarSelectionComposeTest` (4 tests): cleared-selection restoration, range
  restoration, mode changes and disabled/selected grid-cell semantics.
- `CalendarHeatmapComposeTest` (7 tests): both orientations, click reporting by epoch
  day, RTL weekday mirroring, caller-owned selection, disabled days and the minimum
  touch target for small cells.
- `CalendarMonthHeaderComposeTest` (2 tests): disabled navigation and the optional
  localized today suffix in a day description.
- `CalendarProductViewsComposeTest` (4 tests): week grid and agenda rendering, click reporting,
  `CalendarWeekGrid(data = ...)` convenience overload, and secondary-calendar subtitles/accessibility labels.
- `CalendarAccessibilityComposeTest` (3 tests): day descriptions plus selected semantics, RTL with a
  200% font scale, and `CalendarMonthGrid(data = ...)` secondary-label blank-cell handling.
- `CalendarDayAppearanceComposeTest` (1 test): `calendarWeekendAppearance` / `calendarDayContent`
  weekend styling and labels, with selection preserved across a day click.
- `CalendarDayViewComposeTest` (1 test): `CalendarDayView` hour labels, overlapping-event layout,
  clipping outside `firstHour`/`lastHour` and event-click dispatch.
- `CalendarMonthPickerAndLegendComposeTest` (2 tests): `CalendarMonthPicker` year stepping with
  month-selection reporting, and `HeatmapLegend` bucket labels and descriptions.
- `CalendarKeyboardNavigationComposeTest` (5 tests): opt-in arrow/Enter/Space reporting without
grid-owned selection, ordinary recomposition focus stability, disabled-day touch/arrow rejection,
edge/page month-step delegation, and RTL horizontal direction.
- `CalendarScaffoldComposeTest` (3 tests): `CalendarScaffold` agenda placement beside/below the
  month grid with click forwarding, visible-window callback deduplication and month-change
  reporting through the scaffold, and direct data-based grid adjacent-day window reporting.
- `ExampleInstrumentedTest` (1 test): generated package check.

### `:calendarviewsample`

- `CalendarSampleUiTest` (15 tests): Home showcase + explorer navigation, Calendars explorer with
  dynamic secondary-calendar pairing and `Month`/`Week`/`Agenda` segmented modes, the
  first-day-of-week/month-picker dialog, integrated Heatmaps tab, list/pager navigation, dialog
  selection, dialog pager swipe, caption content, caption visibility, header language switching,
  activity restoration and main-viewport selection tests.
- `ChineseComposeRegressionTest` (8 tests): Chinese month-state restoration, boundary
  windows in Single/Pager mode, invalid-anchor recovery, Gregorian overlay navigation and
  agenda label rebuilding.
- `SolarHijriComposeRegressionTest` (2 tests): `rememberSolarHijriNativeMonthState` and
  `rememberSolarHijriMonthState` saved-instance restoration and updated `currentEpochDay` callback
  wiring without resetting visible month navigation.
- `CalendarSampleAdaptiveLayoutTest` (4 tests) and `CalendarSampleStateRestorationTest`
  (5 tests): adaptive geometry/fold probes, and saved-state restoration of the sample
  configuration, range selection, display mode, heatmap configuration and first day of week.
- `CalendarPhase1BoundaryCatalogTest` (5 tests): Month/Week/Agenda/Month anchor-range context
  and ordinary recomposition, primary-calendar switch and secondary-label independence, Chinese
  leap month, distinct Hijri providers on one epoch day, and first-day-of-week range preservation.
- `CalendarBookingUiTest` (6 tests): booking reference flow with agenda, calendar switch and
  preserved selection; unavailable-day rejection and localized reason; Persian RTL and reasons;
  keyboard focus/activation and RTL arrows; adaptive pane placement with range/anchor preserved;
  and reachability at 200% Compose font scale.
- `CalendarPerformanceBaselineTest` (3 tests): WP16 recording harness for first visible month,
  rapid paging with markers and secondary-calendar switching; it writes raw per-run results and
  asserts workload sanity only, never timing thresholds.
- `ExampleInstrumentedTest` (1 test): generated package check.

### Engine modules

- `:calendar-gregorian`, `:calendar-hijri` and `:calendar-solarHijri` each keep the generated
  `ExampleInstrumentedTest` (1 test per module) that asserts the instrumented package name.

## Main-viewport selection regression

`selectingVisibleDayInMainViewportUpdatesSelection` and
`touchingVisibleDayInMainViewportUpdatesSelection` select Gregorian/Single in the real
launcher, find the first day of the current month in the main viewport, assert that it is
displayed, clickable and not selected, then select it. One test uses the semantics click;
the other uses a real touch click. Each starts from a fresh activity state, so the second
click cannot clear the first selection.

Both tests check the rendered day and the selection summary:

```kotlin
dayNode.assertIsDisplayed()
dayNode.assertHasClickAction()
dayNode.assertIsNotSelected()
// select, then:
dayNode.assertIsSelected()
compose.onNodeWithText(selected.toString()).assertExists()
```

The search uses a marker-tolerant content-description substring. The tests do not open a
dialog and do not set selection state directly.

### Why the first attempt failed

The day was below the small API-29 screen. The main viewport is a 480 dp `Column` inside
the sample's page; `performScrollTo()` on the day scrolls that inner `Column`, not the
outer page. The page therefore still clipped the day. The helper now finds the outer
scroll node by requiring a descendant with the `Window month` label and scrolls that page
with its `ScrollBy` semantics action so the label sits at the top before the day assertions.
A fixed 300 px swipe left lower day rows clipped on the 1080x2424 `Pixel_10a` screen (which
caused the dynamic secondary-label test to fail during Phase 1 runtime verification); the
deterministic delta keeps the 480 dp viewport on screen without pushing captions above it.
This was a test-setup bug, not a production selection bug: after the outer page scroll, both
the semantics click and the touch click update the day and the summary successfully.

## Dialog restoration remains a separate contract

`selectedDateAndVisibleMonthSurviveActualActivityRecreation` keeps selecting through the
real dialog, checks the shared summary and visible month, calls
`compose.activityRule.scenario.recreate()`, then checks the summary, the visible month
and the rendered `Selected` semantics after navigating back to the selected month.

It proves activity recreation, not process death. The dialog test and the main-viewport
tests intentionally cover different entry paths. The dialog path working does not by
itself prove selection in the main viewport.

## Caption contracts

`everyCalendarAndLocaleRendersTheExpectedCaptionContent` checks the calculated localized
title for all three engines and the `en`, `de`, `fa` and `ar` locales with
`assertExists()`. It does not claim that every pager/list instance displays the title.
`gregorianCaptionIsDisplayedInSingleMainViewport` scrolls to the Single-mode title and
uses `assertIsDisplayed()`; that is the separate visibility contract.

## Emulator workflow

`.github/workflows/android-instrumentation.yml` runs on `master` pushes, pull
requests targeting that branch and manual dispatch. It uses `ubuntu-24.04`, installs the
documented compile SDK and build tools, compiles both instrumentation APKs, then starts API 29
`google_apis` x86_64 with animations disabled. API 29 is a runtime baseline, not a full
Android matrix.

`scripts/run-connected-tests.sh` runs both `:library:connectedAndroidDeviceTest` and
`:calendarviewsample:connectedDebugAndroidTest`, preserves failure status with
`pipefail`, and dumps Logcat in an EXIT trap. It is the command used by the emulator step.
The workflow has a 45-minute timeout; reports and test APKs are retained for seven days.

The workflow now has a separate summary step that parses the JUnit XML and emits public
check annotations with the exact library and sample test counts. The failure reporter is
limited to a failure of the emulator step itself, so a failure in compilation, artifact
upload or another later step is not mislabelled as a connected-test failure.

## Verification status

The full core and sample instrumentation run **43065898948** for commit
`f7010a58fa59ea6a56836a207f9a27ac92e73efa` completed successfully on API 29. Its
emulator step succeeded, and the two main-viewport tests, the dialog restoration test and
the caption tests were part of the executed suite. That run predates the KMP migration and the
test-count summary step; the suite held 26 tests at that commit (16 library, 10 sample).

For the `3.0.0` release commit `a0c686e` both emulator workflows passed all 44 tests then in the
suite ([tablet](https://github.com/mortezasun/android-calendarview/actions/runs/43854430879),
[phone](https://github.com/mortezasun/android-calendarview/actions/runs/43854430766)). The current
`master` tree on Kotlin `2.5.0` / Compose Multiplatform `1.13.0` / Platform `37.1` has grown to
**33 library and 49 sample tests** (82 total); counting the three engine `ExampleInstrumentedTest`
templates that the earlier 44 figure left out gives the current inventory of **85 tests**. All 85
compile locally on Linux; the expanded 33-library/49-sample suite passed locally on the
`Pixel_10a` AVD (API 37 / Android 17) on 2026-12-19, and the three engine templates remain
compile-checked only. The CI workflow builds and runs only `:library` and `:calendarviewsample`
(82 tests), and has not rerun the expanded suite since `3.0.0`.
The earlier `1a24725` runs passed the then-42 tests
([tablet](https://github.com/mortezasun/android-calendarview/actions/runs/43836063797),
[phone](https://github.com/mortezasun/android-calendarview/actions/runs/43836063805)); the
preceding `3bb7fdd` runs also passed 42/42. An earlier tablet run
([43824943413](https://github.com/mortezasun/android-calendarview/actions/runs/43824943413))
exposed 12 sample failures caused by a missing `ComponentActivity` declaration; `ui-test-manifest`
now attaches to the sample debug variant and failed cases are published for both workflows.

Remaining limits:

- Activity recreation is covered; real process death is not.
- API 29 on the hosted emulator is not a physical-device acceptance test or a full API,
  locale, form-factor or rotation matrix.
- The main-viewport tests use the actual launcher callbacks and real day nodes, but they
  do not test drag-range selection or a host-owned dialog; the picker grid itself is covered by
  `CalendarMonthPickerAndLegendComposeTest` in `:library`.
- Pager/list gestures are covered only by the existing navigation and dialog tests.
- The workflow uses action major-version refs, not pinned commit SHAs.

## References

- https://developer.android.com/develop/ui/compose/testing
- https://developer.android.com/develop/ui/compose/testing/common-patterns
- https://github.com/ReactiveCircus/android-emulator-runner
