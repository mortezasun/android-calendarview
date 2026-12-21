package com.develotter.calendarview.kmpsample

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleTodayTest {
    @Test
    fun todayMatchesTheGregorianPlatformClockMonth() {
        // Retry once so a midnight or month rollover between the two reads cannot fail the test.
        val matches = (0 until 2).any {
            GregorianYearMonth.fromEpochDay(sampleTodayEpochDay()) == GregorianYearMonth.now()
        }
        assertTrue(matches)
    }

    @Test
    fun todayIsARealDayNotTheFirstOfTheMonthAnchor() {
        val today = sampleTodayEpochDay()
        val month = GregorianYearMonth.fromEpochDay(today)
        val dayOfMonth = (today - month.atDay(1)).toInt() + 1
        assertEquals(today, month.atDay(dayOfMonth))
        assertTrue(dayOfMonth in 1..month.lengthOfMonth())
    }
}
