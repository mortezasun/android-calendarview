# WP18 — Copyable integration path

This page shows the dependency setup, a minimal month view, and the complete booking example. The booking example requires the 3.2.0 APIs. The public 3.1.1 release does not provide `CalendarScaffold` or `onVisibleWindowChange`.

## Supported dependencies

Add JitPack (or a local Maven repository containing the same coordinates) in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Use the 3.2.0 BOM once JitPack has built the tag, or build and publish the 3.2.0 source to a local Maven repository. The BOM keeps all calendar modules on one version. For the booking screen and the standalone Android consumer:

```kotlin
dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:3.2.0"))
    implementation("com.github.mortezasun.android-calendarview:library")
    implementation("com.github.mortezasun.android-calendarview:calendar-gregorian")
    implementation("com.github.mortezasun.android-calendarview:calendar-solarHijri-native")
    // Used by the standalone consumer's separate Chinese example.
    implementation("com.github.mortezasun.android-calendarview:calendar-chinese-compose")

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
}
```

Other modules use the same BOM without a version: `calendar-hijri`, `calendar-solarHijri`, `calendar-chinese-native`, and the Android-only `calendar-glance`. See [Getting Started](GETTING_STARTED.md) for platform setup.

## Minimal month view

Use an engine composable when you need one month grid. The caller owns the month state and selection; the header dispatches navigation.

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

See the compiled [`MinimalMonthScreen.kt`](../tools/consumer-check/android-consumer/src/main/kotlin/consumer/android/MinimalMonthScreen.kt).

## Complete booking example

See [`BookingExampleScreen.kt`](../tools/consumer-check/android-consumer/src/main/kotlin/consumer/android/BookingExampleScreen.kt) for a working integration using the following flow:

1. Keep the epoch-day anchor, calendar choice, locale, RTL direction, and selection in the host. Selection does not depend on localized labels.
2. Build the month snapshot with `gregorianMonthData(...)` or `solarHijriNativeMonthData(...)`. Mark unavailable days with `isDateEnabled` and put the localized reason in their accessibility label.
3. Reject disabled epoch days before calling `selection.onDayClick(...)`. The example sets a minimum of three inclusive days, so March 21–23 represents a two-night stay.
4. Pass the snapshot, selection, day-click handler, month-step handler, and optional `agendaContent` to `CalendarScaffold`. It stacks the panes below `720.dp` and places them side by side at or above that width. The default calendar weight is `0.55f` and pane spacing is `12.dp`. With no agenda the grid fills the width. Layout follows the host's direction.
5. Change the anchor independently of selection. Opening the March 21 agenda entry moves the anchor to epoch day `20533`; switching calendars resolves the month containing that same anchor.
6. Use `onVisibleWindowChange` to observe the inclusive first and last rendered epoch days. It reports when the rendered window changes, not when selection changes. Use `calendarVisibleDateWindow(data, ...)` for the first frame or Agenda-only mode, and the overload with `months` and `visibleIndices` to combine rendered months in paged or multi-column layouts. Request deduplication, caching, cancellation, and retry are caller responsibilities. See [visible-window design](WP14_WP15_VISIBLE_WINDOW.md).

Use `CalendarMonthGrid` directly for week numbers, custom weekday cells, or a separate month header. Use `CalendarAgenda` directly for an agenda-only screen. Keep strings such as “Sold out” and “Minimum stay: two nights” in the caller's localization resources.

## Verification against local artifacts

The standalone consumer uses no `project(...)` or `includeBuild(...)` substitutions. To repeat the release build from a checkout with the root version set to 3.2.0, use an empty local Maven repository:

```bash
repo=/tmp/calendarview-3.2.0-m2
./gradlew publishToMavenLocal -Dmaven.repo.local="$repo"
./gradlew -p tools/consumer-check :android-consumer:assembleRelease \
  -PconsumerRepo="$repo" -PcalendarVersion=3.2.0
```

The December 19 WP19 run published the development tree into a temporary Maven repository under its then-current version, `3.1.1`, and built the minified Android consumer from those local artifacts. That was not a test of the public JitPack `3.1.1` or `3.2.0` artifacts, and it did not run the consumer app on a device. See [WP19 verification](WP19_DISCOVERABILITY_AND_VERIFICATION.md) and [booking and acceptance](WP08_WP11_BOOKING_AND_ACCEPTANCE.md) for the recorded checks.
