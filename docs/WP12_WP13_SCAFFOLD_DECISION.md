# WP12 / WP13 — Controlled `CalendarScaffold` extraction

Status: implemented on `master` (2026-12-19) after approval of the additive public API. This
supersedes the earlier recipe-only/deferred decision recorded before approval.

## WP12 — Composition audit and final public design

The audit found this repeated host code in the Android and KMP booking samples:

- host-owned navigation anchor and month stepping, including engine month resolution;
- host-owned selection plus range policy and disabled-date filtering before dispatch;
- wiring markers, an agenda pane and an agenda-open action that moves the anchor;
- appending caller-owned unavailable reasons to cells and accessibility labels;
- `BoxWithConstraints` adaptive placement of agenda below/beside the month grid;
- a caller-side visible date-window calculation and latest-request guard (now public, see
  [WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md)).

Only the pane placement and grid forwarding were reusable. The final API is therefore a small
**controlled** composable in `:library` `commonMain` (`CalendarScaffold.kt`):

```kotlin
CalendarScaffold(
    data = data,                       // engine-built CalendarMonthData
    selection = selection,             // host-owned CalendarSelection
    onDayClick = { epochDay -> ... },  // host availability/range policy
    onMonthStep = { step -> ... },     // host navigation policy
    agendaContent = { AgendaPane() },  // optional caller slot
    onVisibleWindowChange = { window -> ... },
)
```

### Ownership and behavior

| Concern | Owner | Why |
| --- | --- | --- |
| `data: CalendarMonthData`, title, weekday labels and cells | Caller / calendar engine | The scaffold forwards the snapshot to `CalendarMonthGrid`; it never builds calendar data. |
| `selection`, `onDayClick`, disabled dates and range policy | Host (`CalendarSelectionState` + `CalendarRangePolicy`) | The host rejects disabled dates and applies range policy before dispatch. The scaffold has no selection state. |
| Navigation anchor, Today, month stepping, calendar switch and agenda-open movement | Host (`onMonthStep`, data changes) | Engine-specific navigation stays in caller code; the scaffold only reports grid steps. |
| `agendaContent` | Host slot | `CalendarAgenda` or any bounded content remains independently usable. |
| Markers, reasons, `dayContent`, `header`, `secondaryLabel`, locale and RTL copy | Host slots/data | Passed through unchanged to the existing grid options. |
| Adaptive pane placement | `CalendarScaffold` | With agenda content, panes stack vertically below `expandedMinWidth` (default `720.dp`) and sit in a weighted `Row` at or above it. `calendarWeight` (default `0.55f`, strictly between 0 and 1) gives the calendar's share of the row; `paneSpacing` defaults to `12.dp`. Without agenda content the grid fills the width. Ambient layout direction is respected, and host state survives resizes. |
| Visible interval | `CalendarVisibleDateWindow` + callback | The scaffold forwards `onVisibleWindowChange` to the grid; prefetch, cancellation, loading, caching and retry stay caller-owned. |

The other forwarded options are `monthModifier`, `showHeader`, `showWeekdayLabels`,
`showPreviousMonthDays`, `showNextMonthDays`, `adjacentDayProvider`, `fixedSixRows`,
`todayDescription`, `todayBorderColor`, `markers`, `secondaryLabel`,
`secondaryAccessibilityLabel`, `keyboardNavigation`, `header` and trailing `dayContent`.
`expandedMinWidth` must be finite and positive, `calendarWeight` finite in `(0, 1)`, and
`paneSpacing` finite and non-negative.

`CalendarMonthGrid` remains the low-level primitive for week numbers, custom weekday cells,
custom month-header layouts or separate grid/agenda placement. Engine month composables remain
the higher-level one-engine/one-month option. No new module or dependency was added.

## WP13 — Extraction and sample/consumer simplification

- **`:calendarviewsample`.** `CalendarBookingScreen` now uses `CalendarScaffold` with the agenda as
  a slot. The sample-only `BookingLayoutKind`, `bookingLayoutKind`, `onPaneBounds`, geometry
  helpers and threshold unit test were removed. `CalendarBookingUiTest` still resizes one mounted
  screen from `360.dp` to `1000.dp`; it now checks the unclipped bounds of the test-tagged
  `booking-month-grid` and `booking-agenda-pane` nodes and verifies the preserved range and anchor.
- **`:kmp-sample`.** `SampleBookingScreen` uses `CalendarScaffold` and the public visible-window
  helper. The local `VisibleDateWindow`, `visibleDateWindow` overloads, `BookingLayoutKind`,
  `bookingLayoutKind`, `EXPANDED_MIN_WIDTH_DP` and threshold test were removed. Agenda-only mode
  remains a caller choice.
- **Rendered-window state.** Both booking screens seed their visible window from
  `calendarVisibleDateWindow(...)` for the first frame and Agenda-only mode, then replace it from
  `CalendarScaffold`'s `onVisibleWindowChange` when the month grid is rendered; the displayed and
  prefetched window follow that state.
- **Published-artifact consumer.** `tools/consumer-check/android-consumer/BookingExampleScreen.kt`
  now uses `CalendarScaffold` and `calendarVisibleDateWindow`; the caller-side layout/window
  helpers were removed.
- **Tests.** `CalendarScaffoldComposeTest` (3 instrumented tests in `:library`) covers adaptive
  placement and click forwarding at wide/compact widths, callback deduplication and month-change
  reporting through the scaffold, and the direct data-based grid adjacent-day window. The four
  cross-platform window tests are in `CalendarVisibleDateWindowTest`; see
  [WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md).
- **API/ABI.** The addition is recorded in `api/library.api` and `api/klib/library.abi`. A hidden
  `@Deprecated(HIDDEN)` `CalendarMonthGrid(data = ...)` overload keeps callers compiled against
  `3.1.1` binary-compatible after the new trailing callback parameter.

Verification results for the final tree are recorded in
[WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md).
