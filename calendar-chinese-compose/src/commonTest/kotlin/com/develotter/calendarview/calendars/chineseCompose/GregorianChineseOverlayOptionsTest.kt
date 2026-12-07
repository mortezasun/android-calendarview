package com.develotter.calendarview.calendars.chineseCompose

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GregorianChineseOverlayOptionsTest {
    @Test
    fun disabledGregorianDaysAreMarkedInTheOverlay() {
        val month = GregorianYearMonth(2024, 2)
        val disabled = month.atDay(10)
        val data = gregorianOverlayData(
            month = month,
            firstDayOfWeek = 1,
            todayEpochDay = 0L,
            isDateEnabled = { it != disabled },
        )

        assertFalse(data.days.single { it.epochDay == disabled }.enabled)
        assertTrue(data.days.filter { it.epochDay != disabled }.all { it.enabled })
    }

    @Test
    fun theOverlayKeepsAllDaysEnabledByDefault() {
        val data = gregorianOverlayData(GregorianYearMonth(2024, 2), firstDayOfWeek = 1, todayEpochDay = 0L)

        assertTrue(data.days.all { it.enabled })
    }
}
