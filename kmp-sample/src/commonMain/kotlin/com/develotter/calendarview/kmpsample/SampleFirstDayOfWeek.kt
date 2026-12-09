package com.develotter.calendarview.kmpsample

import androidx.compose.runtime.compositionLocalOf
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.locale.CalendarLocale

/**
 * First-day-of-week choice of the Playground. [iso] uses ISO-8601 numbering (1 = Monday ..
 * 7 = Sunday); `null` keeps the default of each calendar engine.
 */
internal enum class DemoFirstDayOfWeek(val iso: Int?) {
    CalendarDefault(null),
    Monday(1),
    Tuesday(2),
    Wednesday(3),
    Thursday(4),
    Friday(5),
    Saturday(6),
    Sunday(7),
}

/**
 * First day of the week (ISO 1..7) that the Playground dialog preview follows. `null` keeps the
 * default of each calendar engine. The Playground provides it around its dialog so the platform
 * entry points do not need to forward it.
 */
internal val LocalPlaygroundFirstDayOfWeek = compositionLocalOf<Int?> { null }

/**
 * Weekday column order for an explicit [firstDay] (ISO 1..7), or `null` for the calendar default.
 * The labels come from the Gregorian month data, so they follow [locale] and the reader direction
 * exactly like the month grids do.
 */
internal fun sampleWeekdayOrderPreview(firstDay: Int?, locale: CalendarLocale? = null): String? {
    if (firstDay == null) return null
    require(firstDay in 1..7) { "firstDay must be in 1..7: $firstDay" }
    return gregorianMonthData(
        month = GregorianYearMonth.fromEpochDay(0L),
        firstDayOfWeek = firstDay,
        todayEpochDay = 0L,
        locale = locale,
    ).weekdayLabels.joinToString(" · ")
}
