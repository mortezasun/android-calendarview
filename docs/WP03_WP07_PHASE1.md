# WP03–WP07 — Phase 1 date concepts, context, availability and boundary catalog

Phase 1 adds targeted regression coverage, a small keyboard-focus fix found by running the tests
on an Android emulator, and this record. No public API, ABI, Wear sample or Apple configuration
changed. The working tree is based on `master` `07d8143` plus the uncommitted WP01/WP02
documentation changes and these Phase 1 changes.

## WP03 — Four date concepts and interaction ownership

| Concept | Owner and state | Actions that change it | Actions that must not change it |
| --- | --- | --- | --- |
| Selected days or range | Caller-owned `CalendarSelection` / `CalendarSelectionState` (the sample keeps it in `rememberCalendarSelectionState`) | `onDayClick`, `selectRange`, `clear`; an allowed day click in Month, Week or Agenda; an allowed keyboard activation reported by the grid | Changing today, moving the visible month/anchor, switching primary or secondary calendar, changing view mode, first day of week, locale, RTL or font scale |
| Today marker | Calendar engine snapshot (`CalendarDayCell.isToday`, built from the caller's clock/today input) | Changing the clock/today input or rebuilding the snapshot with a new today | Selection, navigation anchor, keyboard focus |
| Navigation anchor / visible month | Caller or host month state; in the sample `CalendarSampleState.anchor`; in engines `remember*MonthState` / `initialMonth` | Previous/Next, Today, month picker, settled viewport scroll, keyboard month steps through the host, primary-calendar switch resolution/clamp | Selection (the current sample's Month, Week and Agenda day clicks do not move the anchor; WP08 adds an agenda entry that must move it to its day) |
| Keyboard focus | Grid-local view state (`CalendarMonthGrid.focusedEpochDay`), only when `keyboardNavigation = true` | Tab/request focus, arrow keys, focus loss; cleared when the grid leaves composition; not saved or restored | Selection is never owned or mutated by the grid. Arrow moves and Enter/Space only report the day through `onDayClick`; the host decides whether selection follows. Arrow moves that leave the rendered cells and Page Up/Down call `onMonthStep` without a day-click callback. |

WP03 evidence (deterministic 2026-03-18 fixture, epoch day 20530):

- `CalendarPhase1RegressionTest.wp03_todayIsIndependentOfSelectionAndNavigationAnchor` — changing today moves only `isToday`; day identities, labels, selection endpoints (20533–20535) and the March 2026 anchor month stay unchanged.
- `CalendarPhase1RegressionTest.wp03_navigationAndSelectionChangeIndependently` — `ui.move(1)` moves the anchor without touching selection; clearing or rebuilding selection leaves the anchor unchanged.
- `CalendarKeyboardNavigationComposeTest` (executed on `Pixel_10a`, API 37; 5/5 passed) — focus stays local to the grid; arrow moves report `onDayClick` without selecting; Enter/Space report the focused day; edge arrows and Page Up/Down report month steps only; RTL horizontal arrows follow ambient direction. Existing `CalendarSelectionStateTest`, `CalendarSelectionTest`, `CalendarRangePolicyTest`, `CalendarRangeDragTest` and `CalendarDateWindowTest` remain the shared pure-logic evidence and were not duplicated.

No defect was found in this date-concept ownership mapping. A separate runtime failure in disabled-target arrow handling was found and fixed in the grid (see WP06).

## WP04 — Month, Week, Agenda and Month context preservation

Fixture: anchor 2026-03-21 (epoch day 20533), selected range 2026-03-21..23 (epoch days 20533–20535), English locale.

- Switching Month → Week → Agenda → Month changes only the rendered sample surface. `ui.anchor` stays 20533 and the shared selection stays 20533–20535; Month renders March 2026, Week renders the week containing 20533, and Agenda renders `Agenda: March 2026`. Returning to Month rebuilds the viewport from the same anchor without moving selection or the anchor.
- Ordinary recomposition preserves the anchor, selection, viewport state and grid focus. The new Compose tests force a recomposition while the grid/viewport is mounted and assert that the selected day and anchor context remain.
- A weekly surface shows only the seven days of the week containing the anchor. With the WP02 range 20533–20535 crossing a week boundary under some first-day settings, the week grid can display only the visible endpoint(s), while the shared selection still stores both endpoints and the interior; returning to Month shows the full range. The new tests assert the shared endpoints and the anchor day rather than assuming all seven days of a cross-week range are visible at once.
- Existing `CalendarSampleAdaptiveLayoutTest`, `CalendarSampleStateRestorationTest`, `ChineseComposeRegressionTest` (viewport window rebuild/recovery) and the new `CalendarPhase1BoundaryCatalogTest` (executed on `Pixel_10a`, API 37; 5/5 passed) cover resize/fold/restoration and ordinary recomposition at the UI level.

No context loss was reproduced; no production change was made for WP04.

## WP05 — Primary-calendar switching and anchor resolution

The sample keeps the epoch-day anchor and selection separate. `CalendarSampleState.selectCalendar` changes only the primary calendar and its validation error; `CalendarSampleViewport` resolves the target month with `moveSampleMonth(calendar, anchor, 0)`, so the target month contains the anchor epoch day.

- `CalendarPhase1RegressionTest.wp05_switchingPrimaryCalendarResolvesMonthContainingAnchorAndKeepsRange` checks all five `SampleCalendar` entries (`Gregorian`, `Hijri`, `SolarHijri`, `SolarHijriNative`, `Chinese`) at anchor 20533: no error, anchor unchanged, target month starts at the month containing 20533, all selected days 20533–20535 remain in that month, and selection endpoints stay 20533/20535. `SolarHijriNative` resolves Farvardin 1405 (the compatibility `SolarHijri` entry follows the same month).
- `CalendarPhase1RegressionTest.wp05_chineseBoundaryClampKeepsCrossingRangeSelectionAndReportsError` covers both ends of the Chinese supported range. Anchor 1901-02-19 minus one day clamps to `ChineseCalendarEngine.MIN_EPOCH_DAY` with the visible ISO boundary message; anchor 2100-02-08 plus five days clamps to `MAX_EPOCH_DAY` with its message. A range crossing either boundary is kept verbatim (never clipped or rewritten). Both inclusive boundary anchors switch without error; switching away keeps the clamped anchor and selection and clears the error. Existing `ChineseComposeRegressionTest.unsupportedAnchorFallbackKeepsTheSharedSelection` covers the single-selection visible fallback; existing `CalendarSampleStateTest` covers the original clamp assertions and overlay clamp.
- `CalendarPhase1RegressionTest.wp05_nonChineseOutOfRangeSwitchKeepsAnchorAndSelectionAndFailsMonthResolution` pins the existing non-Chinese policy at `SolarHijriEngine.MIN_EPOCH_DAY - 1`: `selectCalendar` does not clamp or rewrite the anchor, selection stays 20533/20535, and target-month resolution (`moveSampleMonth` and month data) fails so the viewport can show its error state instead of inventing a date.
- `CalendarPhase1RegressionTest.wp05_secondaryCalendarSelectionDoesNotMoveAnchorOrChangeSelection` and the sample Compose test cover every `SampleSecondaryCalendar` value: changing only the secondary label leaves primary calendar, anchor and selection untouched while label/accessibility providers resolve.
- `CalendarPhase1BoundaryCatalogTest.primaryCalendarSwitchResolvesContainingMonthAndSecondaryChangeKeepsContext` (executed on `Pixel_10a`, API 37) switches Gregorian → `SolarHijriNative` at 20533, verifies the Farvardin 1405 title and selected cell, changes the secondary label to Hijri, checks the secondary accessibility description appears without moving the context, and switches back to Gregorian.

Remaining gap: only `Chinese` has an explicit sample clamp policy. Non-Chinese out-of-range switches leave anchor and selection untouched and surface an error through month-resolution failure (the sample viewport catches it); a shared clamp policy for other engines would be a later public-API decision. For normal supported anchors all sample calendars resolve as above.

## WP06 — Availability rules across input methods

The intended rules are the existing endpoint-based rules, now covered with the deterministic March 2026 fixture:

- Callers supply one `isDateEnabled` predicate (the sample's optional `±30d` window is one example). Month, Week and Agenda builders forward it to `CalendarDayCell.enabled`; the cell exposes disabled semantics and rejects touch activation. `CalendarSelectionState.onDayClick` and `CalendarSelection` still require the caller to reject disabled dates before dispatch.
- `CalendarRangeDrag.moveTo(epochDay, isDateEnabled)` rejects a disabled endpoint and leaves the current drag end unchanged. `CalendarDateWindow` validates that both endpoints lie inside the window; `CalendarRangePolicy` validates inclusive length. `CalendarSelectionState.selectRange(drag, window)` commits only when both accept, otherwise selection is unchanged.
- A disabled day inside a complete range remains allowed by default. This matches `docs/ADJACENT_MONTH_DAYS.md`: there is no whole-range availability predicate; disabled interiors do not block or invalidate a range whose endpoints are valid. Callers that need a stronger rule must add it themselves; this phase does not add public API for that.
- Keyboard navigation is opt-in. Arrow movement checks the target cell's `enabled` flag; a disabled target consumes the arrow key and keeps focus on the current day (no focus move, no click callback). Without consuming the key, the system moved focus away from the grid when the neighbour was disabled; this was found at runtime and fixed in `CalendarMonthGrid.moveFocus`. Disabled cells use Compose's disabled `selectable`, so they are not enabled activation targets; Enter/Space only report the focused enabled day. Focus is grid-local and is not selection.

Evidence:

- `CalendarPhase1RegressionTest.wp06_windowAndPolicyRejectUnavailableEndpointWithoutChangingSelection` — March 24 (20536) is disabled by a window ending March 23; a drag ending March 24 is rejected and stays at 20533; a window-valid range that violates the policy length is rejected; selection remains the fixture's 20533/20535 endpoints in both cases, and an allowed drag commits the same endpoints.
- `CalendarPhase1RegressionTest.wp06_disabledInteriorDayIsAllowedInsideCompleteRangeByDefault` — March 24 disabled while March 23 and 25 are enabled; a 20535–20537 drag/selection is allowed and `20536 in selection` is true. Endpoint rejection is checked through `moveTo` and the drag value.
- `CalendarKeyboardNavigationComposeTest.disabledDayRejectsTouchAndBlocksArrowFocus` (executed on `Pixel_10a`, API 37) — the disabled cell has disabled semantics and no focus target (`isNotFocusable()`); touch produces no callback; arrow keys toward it from either side consume the key and leave focus and callbacks unchanged; Enter on the adjacent enabled cell reports that enabled day.
- Existing shared evidence reused: `CalendarRangeDragTest`, `CalendarDateWindowTest`, `CalendarSelectionStateTest`, `CalendarSelectionComposeTest`, `GregorianMonthDataTest` disabled-predicate coverage.

The endpoint-only default and disabled-cell activation semantics are unchanged. The runtime fix in `CalendarMonthGrid.moveFocus` only makes a rejected arrow key consume the event so focus stays on the current day. WP08/WP11 still need the March 24 `Sold out` reason and localized reason presentation; the sample's current availability control remains the `±30d` window.

## WP07 — Small UI boundary catalog

| Scenario | Deterministic fixture | Expected behavior | Coverage |
| --- | --- | --- | --- |
| WP02 booking core | Today 2026-03-18 (20530); anchor/range 2026-03-21..23 (20533–20535); March 24 unavailable (20536) | Today moves alone; range and anchor survive mode changes and calendar switches; unavailable endpoint is rejected; disabled interior remains allowed by endpoint-only policy | New `CalendarPhase1RegressionTest` WP03–WP06 tests; `CalendarPhase1BoundaryCatalogTest` (executed on `Pixel_10a`, API 37) |
| Chinese leap month | `ChineseDate(2023, 2, true, 1)` = 2023-03-22 (19438), title `2023 Leap 2nd Month`; range inside the leap month; next regular month 3rd month; previous regular 2nd month | Leap identity/title preserved; month navigation crosses leap → regular month and back; selection endpoints unchanged; Agenda title keeps the leap month | `wp07_chineseLeapMonthKeepsIdentityAndRangeWhileNavigating`; `chineseLeapMonthRendersAndKeepsRangeAcrossViewModes` (executed on `Pixel_10a`, API 37); existing `ChineseComposeDataTest`, `CalendarSampleNavigationTest` |
| Chinese supported-range boundary | `MIN_EPOCH_DAY` = 1901-02-19; `MAX_EPOCH_DAY` = 2100-02-08; out-of-range anchor above/below; range crossing either boundary | Clamp the anchor to the nearest supported epoch day, show the boundary error, keep selection verbatim; inclusive boundaries switch without error | `wp05_chineseBoundaryClampKeepsCrossingRangeSelectionAndReportsError`; existing `CalendarSampleStateTest`, `ChineseComposeRegressionTest` boundary windows/fallback |
| Distinct Hijri conventions | Epoch day 19,913 (2024-07-09): Umm al-Qura vs tabular provider map the same epoch day to different Hijri day labels (`TabularHijriDateProviderTest` pins 19,912 as 1 Muharram 1446 tabular, one day after Umm al-Qura's 1 Muharram 1446) | Same epoch day remains selected and is the same absolute identity; displayed labels/accessibility descriptions differ by provider; provider switch does not move selection | `wp07_distinctHijriProvidersKeepSameEpochSelectionAndChangeLabels`; `distinctHijriProvidersRenderDifferentLabelsWithoutChangingEpochSelection` (executed on `Pixel_10a`, API 37); existing `HijriDateProviderTest`, `TabularHijriDateProviderTest` |
| First-day-of-week with range selected | Range 20533–20535; first day 1..7; English locale | Anchor and selection endpoints unchanged; month title remains March 2026; weekday labels and leading offset rotate; week start changes while epoch identity stays absolute | `wp07_firstDayOfWeekChangeKeepsRangeAndAnchor`; `firstDayOfWeekChangeKeepsRangeSelectionAndAnchor` (executed on `Pixel_10a`, API 37); existing `SampleFirstDayOfWeekTest` parity tests |
| Solar Hijri primary switch | Anchor 20533 during Nowruz → Farvardin 1405 | Target month contains 20533; range 20533–20535 remains selected; `SolarHijri` and `SolarHijriNative` behave the same for the fixture | `wp05_switchingPrimaryCalendarResolvesMonthContainingAnchorAndKeepsRange`; `primaryCalendarSwitchResolvesContainingMonthAndSecondaryChangeKeepsContext` (executed on `Pixel_10a`, API 37) |
| Secondary label only | All `SampleSecondaryCalendar` values; then Hijri secondary with `SolarHijriNative` primary | Primary calendar, anchor and selection unchanged; labels/accessibility descriptions update | `wp05_secondaryCalendarSelectionDoesNotMoveAnchorOrChangeSelection`; sample Compose test (executed on `Pixel_10a`, API 37) |
| Ambient RTL keyboard direction | 7-day keyboard-enabled grid in `LayoutDirection.Rtl` | Horizontal Left moves +1 day and Right moves −1 day in RTL; reported epoch day follows visual direction | `CalendarKeyboardNavigationComposeTest.rtlHorizontalArrowsFollowVisualOrder` (executed on `Pixel_10a`, API 37); existing `CalendarAccessibilityComposeTest` RTL/large-font render check; Persian RTL booking remains a WP02/WP10 acceptance item |

Solar Hijri secondary range guards already exist in `SampleSecondaryCalendarTest` and the engine range guards exist in `SolarHijriNative` tests; they were not duplicated. No Wear or Apple surface was touched.

## Checks

| Check | Command | Result |
| --- | --- | --- |
| Library and sample JVM tests | `./gradlew :library:jvmTest :calendarviewsample:testDebugUnitTest` (JDK from Android Studio JBR `25.0.4.1`, SDK 37.1, Windows 11) | **Passed** — `BUILD SUCCESSFUL`; `:library:jvmTest` ran **118 tests, 0 failures/errors/skipped**; `:calendarviewsample:testDebugUnitTest` ran **81 tests, 0 failures/errors/skipped**, including all 12 new `CalendarPhase1RegressionTest` cases. |
| Android instrumentation runtime | `./gradlew :library:connectedAndroidDeviceTest :calendarviewsample:connectedDebugAndroidTest` on headless `Pixel_10a` AVD (API 37 / Android 17, `emulator-5554`) | **Passed** — `BUILD SUCCESSFUL`; `:library:connectedAndroidDeviceTest` ran **30 tests, 0 failures/errors/skipped** (including all 5 new `CalendarKeyboardNavigationComposeTest` cases); `:calendarviewsample:connectedDebugAndroidTest` ran **40 tests, 0 failures/errors/skipped** (including all 5 new `CalendarPhase1BoundaryCatalogTest` cases); **70/70** total. Both instrumentation source sets compiled as part of the connected tasks. |
| Docs guard | `wsl.exe -d Ubuntu -- python3 scripts/check-docs.py` | **Passed** — `Documentation guards passed (version 3.1.1).` |
| Manual TalkBack, 200% font, desktop keyboard, web fixture | WP02 acceptance surfaces | **Not run** — belong to WP02/WP08/WP10/WP11; no platform support is claimed beyond the JVM and emulator checks above. |

Runtime verification fixes: the compose keyboard tests now opt into `InputMode.Keyboard` because Compose 1.13 `selectable` cells are `Focusability.SystemDefined` and cannot gain focus in the default Touch test mode; `CalendarMonthGrid.moveFocus` now consumes an arrow key aimed at a disabled cell; and the existing `CalendarSampleUiTest` viewport helper deterministically scrolls the outer page with `ScrollBy` instead of a fixed 300 px swipe that left lower day rows clipped on this screen.

No public API or ABI file changed (`api/` is untouched). The only production change is `CalendarMonthGrid.moveFocus` consuming a blocked arrow key on a disabled target. The remaining changes are test-only (`InputMode.Keyboard` for the keyboard suite and the sample viewport-scroll helper). Nothing was committed.

## Phase 1 gate — remaining gaps

1. Local `Pixel_10a` API 37 execution passed 30/30 library and 40/40 sample tests. Hosted CI execution of the expanded suite (API 29) and other Android versions/form factors remain open; the three engine template tests remain compile-checked only.
2. WP08/WP11 still own the March 24 unavailable `Sold out` reason, the March 21 agenda entry moving the anchor on open, fixed-clock sample launch, and localized reasons. Current sample day/agenda clicks only change selection.
3. Range availability stays endpoint-only by default. A whole-range availability rule remains a caller responsibility until a later API decision.
4. Only Chinese has an explicit primary-switch clamp policy in the sample; non-Chinese out-of-range switches keep anchor/selection and fail month resolution for the viewport error path, with no shared clamp policy.
5. The WP01 drift note (Gradle `9.9.4` / Dokka `2.3.1` versus current-state docs) remains open and was not changed here.
