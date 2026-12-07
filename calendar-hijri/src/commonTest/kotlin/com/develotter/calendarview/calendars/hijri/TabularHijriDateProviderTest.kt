package com.develotter.calendarview.calendars.hijri

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TabularHijriDateProviderTest {
    @Test
    fun theEpochIsOneMuharramOneAh() {
        val epochDay = -492_148L // 19 July 622, proleptic Gregorian
        assertEquals(HijriDate(1, 1, 1), TabularHijriDateProvider.dateForEpochDay(epochDay))
        assertEquals(epochDay, TabularHijriDateProvider.epochDayFor(HijriDate(1, 1, 1)))
    }

    @Test
    fun knownCivilMappingsMatchTheConvention() {
        assertEquals(
            HijriDate(1445, 9, 1),
            TabularHijriDateProvider.dateForEpochDay(19_793L), // 2024-03-11
        )
        assertEquals(19_793L, TabularHijriDateProvider.epochDayFor(HijriDate(1445, 9, 1)))

        // Umm al-Qura places 1 Muharram 1446 on 2024-07-07; the civil tabular convention is one day later.
        assertEquals(
            HijriDate(1446, 1, 1),
            TabularHijriDateProvider.dateForEpochDay(19_912L),
        )
        assertEquals(19_912L, TabularHijriDateProvider.epochDayFor(HijriDate(1446, 1, 1)))
    }

    @Test
    fun leapYearsFollowTheSixteenBasedCycle() {
        assertTrue(TabularHijriDateProvider.isLeapYear(1445))
        assertFalse(TabularHijriDateProvider.isLeapYear(1446))
        assertTrue(TabularHijriDateProvider.isLeapYear(1447))
        assertFalse(TabularHijriDateProvider.isLeapYear(1448))

        for (year in 1..30) {
            val start = TabularHijriDateProvider.epochDayFor(HijriDate(year, 1, 1))
            val next = TabularHijriDateProvider.epochDayFor(HijriDate(year + 1, 1, 1))
            assertEquals(if (TabularHijriDateProvider.isLeapYear(year)) 355L else 354L, next - start)
        }
    }

    @Test
    fun monthLengthsAgreeWithConsecutiveMonthStarts() {
        for (year in 1440..1450) {
            for (month in 1..12) {
                val length = TabularHijriDateProvider.lengthOfMonth(year, month)
                assertTrue(length in 29..30)
                val start = TabularHijriDateProvider.epochDayFor(HijriDate(year, month, 1))
                val next = if (month == 12) {
                    HijriDate(year + 1, 1, 1)
                } else {
                    HijriDate(year, month + 1, 1)
                }
                assertEquals(
                    length.toLong(),
                    TabularHijriDateProvider.epochDayFor(next) - start,
                )
            }
        }
    }

    @Test
    fun everyDayInADenseRangeRoundTrips() {
        for (epochDay in 19_000L..21_000L) {
            val date = TabularHijriDateProvider.dateForEpochDay(epochDay)
            assertTrue(date.month in 1..12)
            assertTrue(date.dayOfMonth in 1..30)
            assertEquals(epochDay, TabularHijriDateProvider.epochDayFor(date))
        }
    }

    @Test
    fun invalidMonthLengthIsRejected() {
        // 1446 is not a leap year, so 30 Dhu al-Hijjah does not exist.
        assertFailsWith<IllegalArgumentException> {
            TabularHijriDateProvider.epochDayFor(HijriDate(1446, 12, 30))
        }
        // 1445 is a leap year and the same date is valid.
        assertEquals(
            19_911L, // 2024-07-07
            TabularHijriDateProvider.epochDayFor(HijriDate(1445, 12, 30)),
        )
    }
}
