# WP18 — Copyable integration path

This page is the supported dependency setup, minimal month view and complete booking example.
The examples use only published artifacts; the complete versions are compiled in
`tools/consumer-check` against a local published repository.

## Supported dependencies

Add JitPack (or your local Maven repository containing the same coordinates) in
`settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

For version `3.1.1`, use the BOM so all calendar modules resolve to one version. A booking screen
needs the shared primitives, Gregorian UI and (for the calendar switch) native Solar Hijri:

```kotlin
dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:3.1.1"))
    implementation("com.github.mortezasun.android-calendarview:library")
    implementation("com.github.mortezasun.android-calendarview:calendar-gregorian")
    implementation("com.github.mortezasun.android-calendarview:calendar-solarHijri-native")
    // Existing sample dependency used by the same consumer module:
    implementation("com.github.mortezasun.android-calendarview:calendar-chinese-compose")

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
}
```

Other engines use the same BOM without a version: `calendar-hijri`, `calendar-solarHijri`,
`calendar-chinese-native`, `calendar-chinese-compose` and the Android-only `calendar-glance`.
See [GETTING_STARTED.md](GETTING_STARTED.md) for the full coordinate list and platform notes.

## Minimal month view

Use an engine month composable when you need a standard month grid and simple navigation. The
caller owns the month state and selection; the header only dispatches navigation:

```kotlin
val monthState = rememberGregorianMonthState(
    initialMonth = GregorianYearMonth.fromEpochDay(todayEpochDay),
)
val selection = rememberCalendarSelectionState(
    mode = TypeSelectDay.Range,
    rangePolicy = CalendarRangePolicy(minRangeLength = 2, maxRangeLength = 14),
)
CalendarMonthHeader(
    title = monthState.title(locale = CalendarLocale.English),
    state = monthState,
    previousMonthContentDescription = "Previous month",
    nextMonthContentDescription = "Next month",
    todayLabel = "Today",
)
GregorianCalendarMonth(
    month = monthState.month,
    selection = selection.selection,
    onDateClick = { epochDay ->
        if (isBookable(epochDay)) selection.onDayClick(epochDay)
    },
    todayEpochDay = todayEpochDay,
    todayDescription = "Today",
    isDateEnabled = ::isBookable,
    locale = CalendarLocale.English,
    keyboardNavigation = true,
    onMonthStep = { step ->
        if (step > 0) monthState.next() else monthState.previous()
    },
)
```

The compiled version is
[`MinimalMonthScreen.kt`](../tools/consumer-check/android-consumer/src/main/kotlin/consumer/android/MinimalMonthScreen.kt).
It imports only published `:library`, `:calendar-gregorian` and Compose APIs.

## Low-level primitives, scaffold and engine month composables

- **Engine month composable (`GregorianCalendarMonth`, `HijriCalendarMonth`,
  `SolarHijriNativeCalendarMonth`, `ChineseCalendarMonth`, …)** is the higher-level option for
  one engine and one month grid. It builds the engine snapshot internally and accepts selection,
  markers, secondary labels, availability, locale, keyboard navigation and custom day content.
- **`CalendarScaffold`** is the controlled, cross-calendar composition for booking-style screens.
  It renders one `CalendarMonthGrid` from caller-owned `CalendarMonthData` and an optional agenda
  slot. With agenda content it stacks the panes below `expandedMinWidth` (default `720.dp`) and
  places them side by side at or above it, with `calendarWeight` (default `0.55f`) and
  `paneSpacing` (default `12.dp`). Without agenda content the grid fills the width. It owns no
  selection, anchor, calendar choice, markers, copy or data; `onMonthStep` and `onDayClick` stay
  host policy. Pane placement follows ambient layout direction and state survives resizes.
- **Low-level primitives (`CalendarMonthGrid`, `CalendarAgenda`, `CalendarMonthPager/List`,
  `CalendarSelectionState`, engine `*MonthData` builders)** remain independently usable. Use
  `CalendarMonthGrid` directly for week numbers, custom weekday cells or a separate month-header
  layout; use `CalendarAgenda` directly for an agenda-only screen.

## Complete booking example

The complete, compiled source is
[`BookingExampleScreen.kt`](../tools/consumer-check/android-consumer/src/main/kotlin/consumer/android/BookingExampleScreen.kt).
It is intentionally small enough to copy into an application and adapt. Its flow is:

1. **Host state.** Keep `anchorEpochDay`, primary calendar choice, locale tag, RTL layout
   direction and the selection state in the host (`rememberSaveable` / `remember`).
   `CalendarBookingScreen` in the Android sample shows the same structure with separate
   Previous/Next/Today controls and separate view modes.
2. **Select the engine snapshot.** Build `gregorianMonthData(...)` or
   `solarHijriNativeMonthData(...)` with fixed `todayEpochDay`, `locale`, and the caller's
   `isDateEnabled` predicate. The example appends `Sold out` to the unavailable March 24 cell's
   accessibility label while leaving its `enabled = false` flag.
3. **Own selection.** Create selection with
   `rememberCalendarSelectionState(mode = TypeSelectDay.Range, rangePolicy = CalendarRangePolicy(minRangeLength = 3, maxRangeLength = 14))`.
   On every day click (touch, keyboard or agenda), reject disabled epoch days before calling
   `onDayClick`. The range policy accepts March 21–23 (inclusive three days = two nights) and
   rejects shorter or longer complete ranges. Selection is never derived from localized labels.
4. **Configure the scaffold.** Pass `data`, `selection`, `onDayClick`, `onMonthStep`, markers,
   `todayDescription`, `secondaryLabel`/`secondaryAccessibilityLabel` (when needed),
   `keyboardNavigation = true`, custom `header`/`dayContent` and an `agendaContent` slot that
   renders the title and a bounded `CalendarAgenda`. The scaffold forwards these options to
   `CalendarMonthGrid`; for week numbers or a separate month header, use the grid directly.
5. **Keep the anchor independent.** Month navigation moves the anchor to the target month
   (the sample convention is the first day of that month). Opening the fixture agenda entry for
   March 21 moves the anchor to epoch day `20533` without changing selection. Switching the
   primary calendar keeps the epoch-day anchor and selection and resolves the target month
   containing that anchor.
6. **Adapt placement.** Supply `agendaContent` to `CalendarScaffold`. Below `expandedMinWidth`
   (default `720.dp`) the calendar and agenda stack; at or above it they are in a weighted `Row`
   (`calendarWeight` defaults to `0.55f`; the samples use `0.56f`). Resizing keeps state because
   the anchor and selection live in the host, not in the pane layout. RTL follows the ambient
   layout direction.
7. **Localize reasons.** Keep day-level copy (`Sold out` / `فروش رفته`) and range-level copy
   (`Minimum stay: two nights.` / `حداقل اقامت: دو شب.`) in caller strings. The library ships no
   UI copy. RTL is host-owned through `LocalLayoutDirection`.
8. **Report the visible date window.** Pass `onVisibleWindowChange` to `CalendarScaffold` or to
   `CalendarMonthGrid(data = ...)`. The grid reports an inclusive `CalendarVisibleDateWindow`
   (first/last rendered epoch day, `dayCount`, `contains`) once on composition and again only
   when the rendered window changes; it never writes navigation or scroll state. The
   `calendarVisibleDateWindow(data, ...)` helper computes the same interval for a month snapshot.
   For paged, list or multi-column layouts, call
   `calendarVisibleDateWindow(months, visibleIndices, ...)` with the settled/visible panel indices;
   it unions valid panels, ignores out-of-range indices and returns `null` for an empty set. Both
   booking samples seed the first frame and Agenda-only view from `calendarVisibleDateWindow(data)`
   and replace that state from the callback whenever the scaffold renders the month grid. The
   Android and KMP samples keep request deduplication and latest-response acceptance in the host
   `BookingWindowController`; see [WP14_WP15_VISIBLE_WINDOW.md](WP14_WP15_VISIBLE_WINDOW.md).

## Ownership summary

| Responsibility | Owner |
| --- | --- |
| Calendar engine snapshot, labels and availability flags | Caller builds through engine `*MonthData` APIs using the engine's calendar rules |
| Selection mode, selected epoch days and range policy | Caller (`CalendarSelectionState` + `CalendarRangePolicy`); grids/scaffold/agenda only report clicks |
| Navigation anchor, Today, month stepping and calendar switching | Caller; month states/primitives/scaffold only render or report steps |
| Markers, agenda entries, reasons and localized strings | Caller data and copy |
| Today identity and clock | Caller supplies `todayEpochDay`; engines do not own booking time |
| Adaptive calendar/agenda pane placement | `CalendarScaffold`; agenda content and layout thresholds are caller-configurable |
| Visible date-window value, calculation and grid callback | `:library` (`CalendarVisibleDateWindow`, `calendarVisibleDateWindow`, `onVisibleWindowChange`) |
| Prefetch, cancellation, caching, loading states, retry and response guarding | Caller (the samples use a deterministic local controller) |
| RTL layout direction | Caller via `LocalLayoutDirection` (optionally using `CalendarLocale.isRightToLeft`) |

## Verification against published artifacts

`tools/consumer-check` is a standalone build with no `project(...)` or `includeBuild(...)`
dependencies. Its Android consumer resolves `library`, `calendar-gregorian`,
`calendar-solarHijri-native` and `calendar-chinese-compose` only from the local repository passed
by `-PconsumerRepo=...`.

Verified on 2026-12-19 (Windows, Android Studio JBR, SDK 37.1):

```bash
./gradlew :library:publishToMavenLocal :calendar-gregorian:publishToMavenLocal \
  :calendar-hijri:publishToMavenLocal :calendar-solarHijri:publishToMavenLocal \
  :calendar-solarHijri-native:publishToMavenLocal :calendar-chinese-native:publishToMavenLocal \
  :calendar-chinese-compose:publishToMavenLocal :calendar-glance:publishToMavenLocal \
  :calendar-bom:publishToMavenLocal -Dmaven.repo.local=<local-repo>

./gradlew -p tools/consumer-check :android-consumer:assembleRelease \
  -PconsumerRepo=<local-repo> -PcalendarVersion=3.1.1
```

Both commands passed. The consumer release build compiled `MinimalMonthScreen`,
`BookingExampleScreen` (using `CalendarScaffold` and the public visible-window helper) and the
existing `ChineseScreen`, then completed R8 minification and release packaging. This verifies
compilation/packaging against published AARs; it does not claim runtime observation of the
consumer app on a device. The sample booking UI is verified separately on the emulator as
recorded in [WP08_WP11_BOOKING_AND_ACCEPTANCE.md](WP08_WP11_BOOKING_AND_ACCEPTANCE.md) and
[WP19_DISCOVERABILITY_AND_VERIFICATION.md](WP19_DISCOVERABILITY_AND_VERIFICATION.md).
