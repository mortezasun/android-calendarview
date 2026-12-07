package consumer

import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseFormat
import com.develotter.calendarview.calendars.chineseNative.ChineseMonth
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle

fun main() {
    val newYear = ChineseDate.of(2024, monthNumber = 1, isLeapMonth = false, dayOfMonth = 1)
    check(newYear.toEpochDay() == 19763L) { "Expected 2024-02-10 at epoch 19763" }
    check(ChineseDate.fromEpochDay(19763L) == newYear) { "Chinese date round-trip failed" }

    val leapMonth = ChineseCalendarEngine.leapMonth(2023)
        ?: error("2023 must expose leap month 2L")
    check(leapMonth == ChineseMonth.of(2023, 2, isLeapMonth = true))
    check(leapMonth.startEpochDay() > 0)

    println(
        "JS engine OK: dataset=${ChineseCalendarEngine.DATASET_VERSION} " +
            "range=${ChineseCalendarEngine.MIN_YEAR}..${ChineseCalendarEngine.MAX_YEAR} " +
            "leap=${ChineseFormat.monthTitle(leapMonth, ChineseTextStyle.English)} " +
            "newYearEpochDay=${newYear.toEpochDay()}",
    )
}
