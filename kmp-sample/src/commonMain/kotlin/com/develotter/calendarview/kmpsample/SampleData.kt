package com.develotter.calendarview.kmpsample

import com.develotter.calendarview.calendars.chineseCompose.chineseAccessibilityLabel
import com.develotter.calendarview.calendars.gregorian.compose.gregorianAccessibilityLabel
import com.develotter.calendarview.calendars.hijri.compose.hijriAccessibilityLabel
import com.develotter.calendarview.calendars.solarHijri.compose.solarHijriAccessibilityLabel
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.calendars.solarHijriNative.compose.solarHijriNativeAccessibilityLabel
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.selection.CalendarRangePolicy

/** Demo range limit: a day may be selected within one month around today. */
private val SampleRangePolicy = CalendarRangePolicy(minRangeLength = 1, maxRangeLength = 31)

/**
 * Local civil date of today as an epoch day.
 *
 * No calendar module exposes its platform clock publicly except the Solar Hijri engine, so the
 * sample reuses `SolarHijriDate.now()` instead of adding a second clock. That clock is the
 * device-local date on every target: `LocalDate.now()` on Android and JVM, the local date fields
 * of `Date` on JS/Wasm and the local `NSTimeZone` on Apple targets.
 */
internal fun sampleTodayEpochDay(): Long = SolarHijriDate.now().toEpochDay()

/** Localized date of [todayEpochDay] in every supported calendar. */
internal fun sampleTodayLabels(
    todayEpochDay: Long,
    locale: CalendarLocale? = null,
): Map<DemoCalendar, String> =
    DemoCalendar.entries.associateWith { calendar ->
        sampleCalendarLabel(calendar, todayEpochDay, locale)
    }

/** Date inspector lines for [epochDay], one per calendar that supports the day. */
internal fun sampleDateDetails(
    epochDay: Long,
    locale: CalendarLocale? = null,
): List<String> {
    val language = locale ?: CalendarLocale.English
    fun prefix(calendar: DemoCalendar): String =
        "${SampleStrings.calendarName(calendar, language)}: "

    return buildList {
        add(prefix(DemoCalendar.Gregorian) + gregorianAccessibilityLabel(epochDay, locale))
        hijriAccessibilityLabel(epochDay, locale = locale)?.let {
            add(prefix(DemoCalendar.Hijri) + it)
        }
        solarHijriAccessibilityLabel(epochDay, locale)?.let {
            add(prefix(DemoCalendar.SolarHijri) + it)
        }
        solarHijriNativeAccessibilityLabel(epochDay, locale)?.let {
            add(prefix(DemoCalendar.SolarHijriNative) + it)
        }
        chineseAccessibilityLabel(epochDay)?.let {
            add(prefix(DemoCalendar.Chinese) + it)
        }
    }
}

/**
 * Whether the demo range policy accepts [epochDay] relative to [todayEpochDay]. The Playground
 * uses it as the enabled predicate for the restricted-date mode.
 */
internal fun sampleRangePolicyAccepts(epochDay: Long, todayEpochDay: Long): Boolean =
    SampleRangePolicy.allows(epochDay, todayEpochDay)

private fun sampleCalendarLabel(
    calendar: DemoCalendar,
    epochDay: Long,
    locale: CalendarLocale?,
): String {
    val language = locale ?: CalendarLocale.English
    return when (calendar) {
        DemoCalendar.Gregorian -> gregorianAccessibilityLabel(epochDay, locale)
        DemoCalendar.Hijri ->
            hijriAccessibilityLabel(epochDay, locale = locale) ?: SampleStrings.outOfRange(language)

        DemoCalendar.SolarHijri ->
            solarHijriAccessibilityLabel(epochDay, locale) ?: SampleStrings.outOfRange(language)

        DemoCalendar.SolarHijriNative ->
            solarHijriNativeAccessibilityLabel(epochDay, locale) ?: SampleStrings.outOfRange(language)

        DemoCalendar.Chinese ->
            chineseAccessibilityLabel(epochDay) ?: SampleStrings.outOfRange(language)
    }
}
