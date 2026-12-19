# WP14 / WP15 — Public visible date window and sample async provider

Status: implemented on `master` (2026-12-19). WP14/WP15 now expose the rendered interval in
`:library` `commonMain` and use it in both samples and the Android consumer. Prefetch,
cancellation, caching, loading and retry policy stay with the caller; the sample fixture and
latest-request guard remain sample-only.

## WP14 — Existing callback audit and public API

| Surface | What it reports | What it does not report |
| --- | --- | --- |
| Engine month states (`remember*MonthState`) | Current visible month descriptor, previous/next/today availability and navigation | No rendered epoch-day interval or adjacent-day extent |
| `CalendarMonthList.onMonthActive` | First visible item index, initially and when it changes | No dates; ignores later items partially on screen |
| `CalendarMonthPager.onMonthActive` | Settled page index | No dates, no mid-swipe transient indices |
| `CalendarMonthGrid(data = ...)` with `onVisibleWindowChange` | Inclusive rendered epoch-day window once when it changes | No prefetch/loading policy and no scroll/month-state write-back |
| Selection/keyboard state | Selected epoch days and grid-local keyboard focus | Not viewport or prefetch state |

### Public API

`CalendarVisibleDateWindow(firstEpochDay, lastEpochDay)` is an `@Immutable` value with inclusive
bounds (`firstEpochDay <= lastEpochDay`), `dayCount` (inclusive), and `contains(epochDay)`.
Construction with reversed bounds fails with `IllegalArgumentException`; it is the rendered
interval, not an availability or selectability window.

Public helpers in `com.develotter.calendarview.compose`:

- `calendarVisibleDateWindow(data, showPreviousMonthDays = false, showNextMonthDays = false, fixedSixRows = false): CalendarVisibleDateWindow`
- `calendarVisibleDateWindow(months, visibleIndices, showPreviousMonthDays = false, showNextMonthDays = false, fixedSixRows = false): CalendarVisibleDateWindow?`

The single-month helper validates `days.size in 1..31`, `firstDayOffset in 0..6` and consecutive
chronological current-month epoch days. Extending by adjacent cells checks `Long` overflow and
throws `ArithmeticException` on overflow. The multi-month helper unions the visible windows of
valid, distinct indices: it returns the minimum first day and maximum last day, ignores
out-of-range indices, and returns `null` when no valid index remains. Pass only the settled page
index for a pager; pass every visible panel index for a list, columns or other multi-month layout.
Callers that render adjacent-month cells must also supply `adjacentDayProvider` to the grid.

`CalendarMonthGrid(data = ..., onVisibleWindowChange = ...)` reports the window once on composition
and again only when the rendered window changes. Repeated recomposition with the same window does
not emit again; the callback is held through `rememberUpdatedState` so a changed callback does not
duplicate an unchanged window report. The grid never writes scroll or month state from the
callback. `CalendarScaffold` forwards `onVisibleWindowChange` to the grid. Both booking samples
seed the displayed/prefetched window from the helper for the first frame and Agenda-only mode,
then replace it from `onVisibleWindowChange` whenever the scaffold renders the grid. The raw
`title`/`weekdayLabels`/`days` grid overload has no equivalent callback; use the helper with its
flags when needed. A hidden `@Deprecated(HIDDEN)` `3.1.1` data overload without the new parameter
keeps binary compatibility.

### Boundary rules

1. **Normal month grid.** The interval starts at the first current-month day and ends at the
   last current-month day when adjacent days are off. Blank leading/trailing padding cells never
   add dates.
2. **Adjacent-month cells.** Leading cells extend `firstEpochDay` by `firstDayOffset` only when
   `showPreviousMonthDays = true`; trailing cells extend `lastEpochDay` by the real trailing cell
   count only when `showNextMonthDays = true`. An adjacent day rendered on one side alone extends
   only that side.
3. **Partial weeks.** The normal row count is `ceil((firstDayOffset + days.size) / 7)`. Only real
   adjacent dates that those trailing cells expose are included; with adjacent days disabled, a
   partial week contributes only its current-month dates.
4. **Fixed six rows.** `fixedSixRows = true` uses 42 cells for trailing extent when next-month
   days are shown, so the extra trailing cells extend `lastEpochDay`; blank cells still add no
   date when `showNextMonthDays = false`.
5. **Paging input.** The booking screens track their single rendered month grid and do not embed
   a pager. Tests model settled paging by passing only the settled page index to the multi-month
   helper; mid-swipe neighbouring pages are not included, avoiding transient requests.
6. **Multiple visible months.** The union spans all valid visible panel indices; duplicate and
   out-of-range indices are ignored, and an empty valid set returns `null`.

## Sample request deduplication and latest-response guard

`BookingWindowController` remains deterministic sample-only code in both samples:

- A request is identified by `(window, configuration)`. The configuration key includes the
  primary calendar and locale (the Android key also records adjacent-day/fixed-row flags). The
  same window/configuration repeated by recomposition returns `null`, so no duplicate request is
  emitted and there is no feedback loop into scroll or month state.
- A new window/configuration gets a monotonically increasing id. `deliver(response)` accepts
  only the latest id with matching window and configuration in both samples; a late or
  mismatched response is rejected and `loadedResponseFor` checks the loaded payload as well.
- `loadedResponseFor(...)` returns data only when it matches both the latest request and the
  caller's current window/configuration. Changing pages therefore hides the previous window's
  loaded data until the new response arrives; a late response can never be displayed as the
  current window's data.
- Only the latest request/response and counters are retained; there is no request history cache
  and no unbounded cache in either sample. Locale and calendar are explicit request-key fields,
  so a locale or calendar change requests a fresh response for the same dates.
- Loading state, cancellation, caching and retry remain caller concerns. The demo provider is a
  synchronous local fake whose response carries `Sold out` in `reasons` only when the requested
  window contains epoch day `20536`. The screens show the visible window and the guarded loaded
  window (including the returned reason when present); day-cell labels still use the fixture
  reason directly so the calendar is usable before the response arrives.

## WP15 — Deterministic tests

Public helper tests in `library/src/commonTest/.../CalendarVisibleDateWindowTest.kt` cover
inclusive membership and invalid bounds, all adjacent/fixed-row/partial-week boundary rules,
multi-month union with invalid/duplicate/empty indices, and overflow rejection. Device tests in
`CalendarScaffoldComposeTest` verify that the data-based grid reports adjacent-day windows and
deduplicates, and that scaffold callback reporting deduplicates and follows a month change.

Sample JVM/common tests simulate rapid March → April paging, deliver the late March response,
and assert that it is rejected and not shown for April. They then deliver April and a stale
March response after it, verify late-response rejection, and switch locale/calendar to prove
the request key and reasons are rebuilt:

- Android: `CalendarBookingFixtureTest.windowControllerDeduplicatesRecompositionAndIgnoresLateResponses`.
- KMP: `SampleBookingFixtureTest.windowControllerDeduplicatesRequestsAndIgnoresLateResponses`.
- Both screens wire the controller, but the local fake delivers synchronously, so the late-response
  guard is proven by the deterministic fixture tests rather than by a device timing test.

The sample-only `VisibleDateWindow` types and `visibleDateWindow`/`visibleDateWindowForMonths`
helpers were removed; callers use the public API. Verification results are in
[WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md).
