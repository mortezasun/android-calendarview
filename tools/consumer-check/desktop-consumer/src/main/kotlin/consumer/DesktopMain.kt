package consumer

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.locale.CalendarLocale

fun main() {
    val month = GregorianYearMonth(2026, 12)
    val data = gregorianMonthData(
        month = month,
        firstDayOfWeek = 1,
        todayEpochDay = 0L,
        locale = CalendarLocale.English,
    )
    check(data.days.size == month.lengthOfMonth()) { "Unexpected Gregorian day count" }
    check(data.title.isNotBlank()) { "Missing month title" }
    check(data.weekdayLabels.size == 7) { "Unexpected weekday label count" }
    println(
        "Desktop artifact OK: title=${data.title} days=${data.days.size} " +
            "first=${data.days.first().epochDay} weekdays=${data.weekdayLabels.joinToString(",")}",
    )
}
