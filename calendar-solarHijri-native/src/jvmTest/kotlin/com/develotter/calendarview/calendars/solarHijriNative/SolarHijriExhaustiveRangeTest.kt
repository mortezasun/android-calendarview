package com.develotter.calendarview.calendars.solarHijriNative

import kotlin.test.Test

/**
 * Walks every supported Solar Hijri day instead of sampling years.
 *
 * The supported range spans more than a million days across the Borkowski break table, so a
 * single wrong leap flag or month length can survive random sampling. Month lengths are checked
 * against the actual day sequence, not only against [SolarHijriEngine.daysInMonth] itself.
 */
class SolarHijriExhaustiveRangeTest {
    @Test
    fun everySupportedEpochDayRoundTripsThroughItsMonth() {
        var year = Int.MIN_VALUE
        var month = 0
        var dayInMonth = 0

        for (epochDay in SolarHijriEngine.MIN_EPOCH_DAY..SolarHijriEngine.MAX_EPOCH_DAY) {
            val date = SolarHijriDate.fromEpochDay(epochDay)

            if (date.year != year || date.month != month) {
                if (year != Int.MIN_VALUE) {
                    val expected = SolarHijriEngine.daysInMonth(year, month)
                    if (dayInMonth != expected) {
                        error("$year-$month had $dayInMonth days, expected $expected")
                    }
                }
                year = date.year
                month = date.month
                dayInMonth = 0
            }

            dayInMonth += 1
            if (date.day != dayInMonth) {
                error("$date on epoch day $epochDay has day ${date.day}, expected $dayInMonth")
            }
            val roundTrip = date.toEpochDay()
            if (roundTrip != epochDay) {
                error("$date round-tripped to $roundTrip, expected $epochDay")
            }
        }

        val expected = SolarHijriEngine.daysInMonth(year, month)
        if (dayInMonth != expected) {
            error("$year-$month had $dayInMonth days, expected $expected")
        }
    }
}