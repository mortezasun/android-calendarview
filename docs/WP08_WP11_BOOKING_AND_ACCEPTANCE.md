# WP08–WP11 — Reference booking screen, adaptive layout, accessibility and reasons

This record covers Phase 2. The booking fixture, reasons and host policy live only in the two existing samples; no new module or dependency was added. The additive public `:library` API later approved for WP12–WP15 (`CalendarScaffold`, `CalendarVisibleDateWindow` and `onVisibleWindowChange`) is used by both samples and the published-artifact consumer; see
[WP12_WP13_SCAFFOLD_DECISION.md](WP12_WP13_SCAFFOLD_DECISION.md) and
[WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md).

## WP08 — Reference booking screen

- **Android (`:calendarviewsample`).** `SampleDestination.Booking` opens
  `CalendarBookingScreen`; the Home showcase also has an `Open Booking Reference` button and a
  booking journey hint. The screen uses `CalendarScaffold`, `CalendarAgenda`,
  `CalendarSelectionState`, `CalendarRangePolicy`, `calendarVisibleDateWindow` and the engine
  month builders. It has no backend, persistence or network code.
- **Multiplatform (`:kmp-sample`).** `DemoPage.Booking` opens `SampleBookingScreen` in the shared
  common UI (Android, desktop and Wasm). The screen and fixture use the same absolute epoch days
  and the sample's existing localized strings in English, German, Persian and Arabic. The screen
  compiles for desktop, Wasm and Android, and its fixture/controller/string tests run on the
  desktop JVM. The shared screen was exercised in the locally served Wasm demo on 2026-12-19
  (see [WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md));
  desktop UI automation was not run. Emulator UI acceptance below used the Android sample.
- **Deterministic fixture.** Today and initial anchor are `20530` (2026-03-18); the selected
  range is `20533..20535` (2026-03-21..23); `20536` (2026-03-24) is disabled with the caller-owned
  reason `Sold out` / `فروش رفته`; the single agenda entry is on `20533`. The range policy is
  `minRangeLength = 3` (inclusive: two nights) and `maxRangeLength = 14`. The selected range is
  stored as absolute epoch days, not localized labels.
- **Workflow.** Previous/Next/Today resolve the visible month in the active engine. Opening the
  March 21 agenda entry moves the host anchor to `20533` without changing the shared selection.
  Switching the primary calendar to `SolarHijriNative` keeps anchor `20533` and selection
  `20533..20535`; returning to Month shows Farvardin 1405 containing day `20533`. The sample's
  month stepping resolves the anchor to the first day of the target month, matching the existing
  sample navigation rule.
- **Controlled public composition.** `CalendarScaffold` combines one controlled month grid with
  an optional agenda slot and forwards the visible-window callback; booking data, availability,
  anchoring, localization and request guarding stay in the caller. See
  [WP12_WP13_SCAFFOLD_DECISION.md](WP12_WP13_SCAFFOLD_DECISION.md) and
  [WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md).

## WP09 — Adaptive layout

Both booking screens use the public `CalendarScaffold` with `expandedMinWidth = 720.dp`. Below it,
the calendar and agenda are stacked (agenda below); at or above it they are side by side (the
samples use `calendarWeight = 0.56f`, 56% calendar / 44% agenda; the scaffold default is `0.55f`).
State stays in the host, so resizing keeps the anchor and selection. The sample-only layout enum,
threshold helper and `onPaneBounds` geometry callbacks were removed.
`CalendarBookingUiTest.adaptiveLayoutPlacesAgendaBelowOnCompactAndBesideOnWideWhileKeepingRange`
resizes one mounted booking screen between `360.dp` and `1000.dp` and checks the unclipped bounds of
the test-tagged month and agenda panes plus the preserved range and anchor.
`CalendarBookingUiTest.largeFontScaleKeepsBookingStateAndUnavailableReasonReachable`
renders at `fontScale = 2f` and checks that selection, anchor, range rule, unavailable state and
agenda title stay reachable.

## WP10 — Accessibility, keyboard and RTL

- **States.** Day cells expose selected state through the grid's `selectable` semantics; the
  today description is appended through `todayDescription`; disabled cells use disabled semantics
  and cannot be selected; keyboard focus has a separate border and focus state. The booking
  tests assert today, selected, focused and unavailable nodes through accessibility semantics.
  The focused border colour itself was not manually inspected.
- **Keyboard.** `keyboardNavigation = true` in both booking grids. The emulator test focuses an
  enabled day, activates with Enter, confirms that a disabled neighbour rejects arrow focus and
  keeps focus on the current day, then verifies that Left in Persian RTL moves in visual order.
- **Persian RTL.** The booking screen switches both the locale and an explicit RTL switch
  (layout direction is host-owned). `persianRtlKeepsContextAndLocalizesUnavailableAndRangeReasons`
  checks localized month title, anchor, selection, range rule, unavailable reason and agenda
  entry while preserving epoch days.
- **Manual TalkBack.** The emulator has a TalkBack package installed, but a manual TalkBack pass
  (spoken output and focus traversal by a person) was **not run**. It is not marked complete.

## WP11 — Localized day and range reasons

Reasons are caller-supplied strings in the sample; the library has no new policy API.

- **Day-level reason.** March 24 is disabled and its cell carries the localized `Sold out` /
  `فروش رفته` reason in its accessibility label and visible label; both booking screens also
  disable selection for that epoch day. Tests cover the disabled semantics, localizing the
  accessibility text and rejecting touch and keyboard selection.
- **Range-level rule.** The fixture copy is `Minimum stay: two nights.` /
  `حداقل اقامت: دو شب.`, matching the inclusive March 21–23 (two-night) WP02 range. It is a
  persistent localized rule label, not feedback for a specific rejected attempt; there is no
  separate maximum-stay copy. Range length is enforced by the existing `CalendarRangePolicy`.
  The sample rejects disabled endpoints before dispatching a click and leaves disabled interiors
  controlled by the existing endpoint-only selection rule.

## WP02 acceptance matrix — observed results

All automated runs used the deterministic fixture on the headless `Pixel_10a` AVD
(`emulator-5554`, API 37 / Android 17) unless stated otherwise. Manual checks are recorded
separately and were not inferred from automated semantics tests.

| Surface | Scenario | Result |
| --- | --- | --- |
| Android touch | Navigate February → March; select March 21–23; open agenda at March 21; switch to Solar Hijri native; return to month | **Passed (automated)** — `CalendarBookingUiTest.bookingReferenceFlowPreservesAnchorAndSelectionAcrossAgendaAndSolarSwitch`; anchor moved to 20533 by the agenda entry, range stayed 20533–20535, target Solar Hijri month contains 20533, returning to Month keeps both selected days. |
| Android touch + TalkBack | Inspect March 24 and try to activate it | **Partial** — automated disabled semantics/reason/localized assertions passed in `unavailableDayIsDisabledAnnouncesReasonAndRejectsTouchSelection` and `persianRtlKeepsContextAndLocalizesUnavailableAndRangeReasons`; manual TalkBack pass **Not run**. |
| Desktop keyboard | Reach the grid, move to enabled day, activate it, reject March 24 | **Not run on desktop** — the shared KMP booking fixture/controller tests and the Android emulator keyboard test passed, but the desktop app was not driven with a keyboard here. |
| Persian RTL | Repeat day navigation/calendar switch with Persian locale | **Passed (automated)** — `persianRtlKeepsContextAndLocalizesUnavailableAndRangeReasons` and the RTL keyboard assertion in `keyboardFocusActivatesEnabledDayRejectsUnavailableAndFollowsRtlDirection`; epoch-day identity and selection stayed unchanged. |
| Android large text | Repeat flow at 200% font scale | **Partial** — automated Compose density `fontScale = 2f` test passed (`largeFontScaleKeepsBookingStateAndUnavailableReasonReachable`); a manual device font-scale pass **Not run**. |
| Web, optional | Repeat selection and calendar switch in the browser sample | **Passed (observed)** — in the locally served Pages Wasm build on 2026-12-19: Home booking card opened Booking, March 21–23 stayed selected through the Check-in agenda entry and Solar Hijri Native switch, and Month showed Farvardin 1405 with 1–3 selected; see [WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md). |

Manual TalkBack, manual 200% font scaling and desktop keyboard interaction remain unverified
surfaces; no completion is claimed for them. Browser interaction and the emulator suite were
observed again on 2026-12-19 as recorded in
[WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md).
