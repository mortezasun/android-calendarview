package com.develotter.calendarview.calendars.chineseNative

import kotlin.test.Test

/**
 * Walks every supported epoch day instead of sampling the range.
 *
 * A wrong month boundary or a one-day table error can hide between random samples for years.
 * This sweep also checks that month lengths match the actual sequence of days, so the table,
 * the conversion and [ChineseCalendarEngine.lengthOfMonth] cannot disagree.
 */
class ChineseExhaustiveRangeTest {
    @Test
    fun everySupportedEpochDayRoundTripsThroughItsMonth() {
        var year = Int.MIN_VALUE
        var monthNumber = 0
        var leapMonth = false
        var dayInMonth = 0

        for (epochDay in ChineseCalendarEngine.MIN_EPOCH_DAY..ChineseCalendarEngine.MAX_EPOCH_DAY) {
            val date = ChineseCalendarEngine.fromEpochDay(epochDay)

            if (date.year != year || date.monthNumber != monthNumber || date.isLeapMonth != leapMonth) {
                if (year != Int.MIN_VALUE) {
                    val previousMonth = ChineseMonth.of(year, monthNumber, leapMonth)
                    val expected = ChineseCalendarEngine.lengthOfMonth(previousMonth)
                    if (dayInMonth != expected) {
                        error("$previousMonth had $dayInMonth days, expected $expected")
                    }
                }
                year = date.year
                monthNumber = date.monthNumber
                leapMonth = date.isLeapMonth
                dayInMonth = 0
            }

            dayInMonth += 1
            if (date.dayOfMonth != dayInMonth) {
                error("$date on epoch day $epochDay has day ${date.dayOfMonth}, expected $dayInMonth")
            }
            val roundTrip = ChineseCalendarEngine.toEpochDay(date)
            if (roundTrip != epochDay) {
                error("$date round-tripped to $roundTrip, expected $epochDay")
            }
        }

        val lastMonth = ChineseMonth.of(year, monthNumber, leapMonth)
        val expected = ChineseCalendarEngine.lengthOfMonth(lastMonth)
        if (dayInMonth != expected) {
            error("$lastMonth had $dayInMonth days, expected $expected")
        }
    }
}