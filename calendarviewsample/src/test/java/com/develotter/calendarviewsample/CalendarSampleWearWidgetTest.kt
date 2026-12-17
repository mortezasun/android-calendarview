package com.develotter.calendarviewsample

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarSampleWearWidgetTest {

    @Test
    fun selectVisibleWearWeeks_smallReturnsSingleWeekContainingToday() {
        val month = GregorianYearMonth(2026, 12)
        val today = month.atDay(10)
        val data = gregorianMonthData(month = month, firstDayOfWeek = 1, todayEpochDay = today)

        val rows = selectVisibleWearWeeks(data, todayEpochDay = today, maxWeeks = 1)

        assertEquals(1, rows.size)
        assertEquals(7, rows.first().size)
        assertTrue(rows.first().any { it?.epochDay == today && it.isToday })
    }

    @Test
    fun selectVisibleWearWeeks_largeCentersAroundTodayAndClampsMonthBounds() {
        val month = GregorianYearMonth(2026, 12)
        val firstDay = month.atDay(1)
        val midDay = month.atDay(16)
        val lastDay = month.atDay(31)

        val startRows = selectVisibleWearWeeks(
            gregorianMonthData(month = month, firstDayOfWeek = 1, todayEpochDay = firstDay),
            todayEpochDay = firstDay,
            maxWeeks = 3,
        )
        assertEquals(3, startRows.size)
        assertTrue(startRows.first().any { it?.epochDay == firstDay })

        val midRows = selectVisibleWearWeeks(
            gregorianMonthData(month = month, firstDayOfWeek = 1, todayEpochDay = midDay),
            todayEpochDay = midDay,
            maxWeeks = 3,
        )
        assertEquals(3, midRows.size)
        assertTrue(midRows[1].any { it?.epochDay == midDay })

        val endRows = selectVisibleWearWeeks(
            gregorianMonthData(month = month, firstDayOfWeek = 1, todayEpochDay = lastDay),
            todayEpochDay = lastDay,
            maxWeeks = 3,
        )
        assertEquals(3, endRows.size)
        assertTrue(endRows.last().any { it?.epochDay == lastDay })
    }
}
