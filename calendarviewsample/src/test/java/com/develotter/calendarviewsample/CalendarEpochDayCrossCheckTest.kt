package com.develotter.calendarviewsample

import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.hijri.TabularHijriDateProvider
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks the one contract every engine shares: an epoch day survives a round-trip.
 *
 * The window is the Chinese engine's full data range, which all four engines support. Checking
 * the four engines against the same day identity catches a calendar that drifts at a month or
 * year boundary even when its own round-trip test samples only part of the range.
 */
class CalendarEpochDayCrossCheckTest {
    @Test
    fun everySharedEpochDayRoundTripsThroughAllFourCalendars() {
        val firstEpochDay = ChineseCalendarEngine.MIN_EPOCH_DAY
        val lastEpochDay = ChineseCalendarEngine.MAX_EPOCH_DAY

        for (epochDay in firstEpochDay..lastEpochDay) {
            val gregorian = GregorianYearMonth.fromEpochDay(epochDay)
            val dayOfMonth = (epochDay - gregorian.atDay(1) + 1).toInt()
            assertTrue(dayOfMonth in 1..gregorian.lengthOfMonth())
            assertEquals(epochDay, gregorian.atDay(dayOfMonth))

            val chinese = ChineseCalendarEngine.fromEpochDay(epochDay)
            assertEquals(epochDay, ChineseCalendarEngine.toEpochDay(chinese))

            val solarHijri = SolarHijriDate.fromEpochDay(epochDay)
            assertEquals(epochDay, solarHijri.toEpochDay())

            val hijri = TabularHijriDateProvider.dateForEpochDay(epochDay)
            assertEquals(epochDay, TabularHijriDateProvider.epochDayFor(hijri))
        }
    }
}