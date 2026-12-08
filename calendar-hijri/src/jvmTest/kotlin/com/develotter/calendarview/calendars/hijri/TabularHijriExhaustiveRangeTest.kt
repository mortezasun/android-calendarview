package com.develotter.calendarview.calendars.hijri

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Exercises the self-written tabular Hijri arithmetic on every day from 1900 through 2100.
 *
 * The Umm al-Qura provider delegates to the platform chronology and is therefore not an
 * independent oracle on the JVM. The tabular provider is the project's own arithmetic, so this
 * sweep can catch a wrong leap-year rule, month start or epoch offset.
 */
class TabularHijriExhaustiveRangeTest {
    @Test
    fun everyEpochDayRoundTripsThroughTheTabularArithmetic() {
        val firstEpochDay = LocalDate.of(1900, 1, 1).toEpochDay()
        val lastEpochDay = LocalDate.of(2100, 12, 31).toEpochDay()
        var year = Int.MIN_VALUE
        var month = 0
        var dayInMonth = 0

        for (epochDay in firstEpochDay..lastEpochDay) {
            val date = TabularHijriDateProvider.dateForEpochDay(epochDay)

            if (date.year != year || date.month != month) {
                if (year != Int.MIN_VALUE) {
                    val expected = TabularHijriDateProvider.lengthOfMonth(year, month)
                    if (dayInMonth != expected) {
                        error("Tabular Hijri $year-$month had $dayInMonth days, expected $expected")
                    }
                }
                year = date.year
                month = date.month
                // The window starts mid-month, so seed the counter with the first observed day.
                dayInMonth = if (dayInMonth == 0) date.dayOfMonth - 1 else 0
            }

            dayInMonth += 1
            if (date.dayOfMonth != dayInMonth) {
                error("$date on epoch day $epochDay has day ${date.dayOfMonth}, expected $dayInMonth")
            }
            val length = TabularHijriDateProvider.lengthOfMonth(date.year, date.month)
            if (date.dayOfMonth !in 1..length) {
                error("$date on epoch day $epochDay is outside its month length $length")
            }
            assertEquals(epochDay, TabularHijriDateProvider.epochDayFor(date))
        }

        val expected = TabularHijriDateProvider.lengthOfMonth(year, month)
        if (dayInMonth != expected) {
            error("Tabular Hijri $year-$month had $dayInMonth days, expected $expected")
        }

        // The documented convention fixes 1 Muharram 1446 AH at 2024-07-08.
        assertEquals(
            LocalDate.of(2024, 7, 8).toEpochDay(),
            TabularHijriDateProvider.epochDayFor(HijriDate(1446, 1, 1)),
        )
    }
}