package com.develotter.calendarwearsample

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WearEpochDayTest {

    private val fixedToday = GregorianYearMonth(2026, 12).atDay(18)

    @Test
    fun missingExtraFallsBackToFixedToday() {
        assertEquals(fixedToday, normalizeWearEpochDay(null, fixedToday))
    }

    @Test
    fun wrongTypeExtraFallsBackToFixedToday() {
        val wrongExtras = listOf(20_468, "20468", 20_468.0, true)
        for (wrongExtra in wrongExtras) {
            assertEquals(
                "wrong-type extra $wrongExtra",
                fixedToday,
                normalizeWearEpochDay(wrongExtra, fixedToday),
            )
        }
    }

    @Test
    fun validExplicitDateIsPreserved() {
        val explicitEpochDay = GregorianYearMonth(2026, 1).atDay(15)
        assertEquals(explicitEpochDay, normalizeWearEpochDay(explicitEpochDay, fixedToday))
    }

    @Test
    fun epochDayZeroIsAPreservedDate() {
        assertEquals(GregorianYearMonth(1970, 1), GregorianYearMonth.fromEpochDay(0L))
        assertEquals(0L, normalizeWearEpochDay(0L, fixedToday))
    }

    @Test
    fun negativeEpochDayIsAPreservedDate() {
        val lastDayOf1969 = GregorianYearMonth(1969, 12).atDay(31)
        assertTrue(lastDayOf1969 < 0)
        assertEquals(lastDayOf1969, normalizeWearEpochDay(lastDayOf1969, fixedToday))
    }

    @Test
    fun longExtremesFallBackToFixedToday() {
        assertEquals(fixedToday, normalizeWearEpochDay(Long.MIN_VALUE, fixedToday))
        assertEquals(fixedToday, normalizeWearEpochDay(Long.MAX_VALUE, fixedToday))
    }

    @Test
    fun supportedRangeAcceptsBoundariesAndRejectsNeighbors() {
        assertEquals(
            MIN_SUPPORTED_WEAR_EPOCH_DAY,
            normalizeWearEpochDay(MIN_SUPPORTED_WEAR_EPOCH_DAY, fixedToday),
        )
        assertEquals(
            MAX_SUPPORTED_WEAR_EPOCH_DAY,
            normalizeWearEpochDay(MAX_SUPPORTED_WEAR_EPOCH_DAY, fixedToday),
        )
        assertEquals(
            fixedToday,
            normalizeWearEpochDay(MIN_SUPPORTED_WEAR_EPOCH_DAY - 1, fixedToday),
        )
        assertEquals(
            fixedToday,
            normalizeWearEpochDay(MAX_SUPPORTED_WEAR_EPOCH_DAY + 1, fixedToday),
        )
    }

    @Test
    fun supportedBoundariesRenderFullGregorianMonths() {
        val minMonth = GregorianYearMonth.fromEpochDay(MIN_SUPPORTED_WEAR_EPOCH_DAY)
        val maxMonth = GregorianYearMonth.fromEpochDay(MAX_SUPPORTED_WEAR_EPOCH_DAY)
        assertEquals(GregorianYearMonth(-999_999_999, 1), minMonth)
        assertEquals(GregorianYearMonth(999_999_999, 12), maxMonth)
        assertEquals(MIN_SUPPORTED_WEAR_EPOCH_DAY, minMonth.atDay(1))
        assertEquals(MAX_SUPPORTED_WEAR_EPOCH_DAY, maxMonth.atDay(31))

        val minData = gregorianMonthData(month = minMonth, todayEpochDay = fixedToday)
        val maxData = gregorianMonthData(month = maxMonth, todayEpochDay = fixedToday)
        assertEquals(31, minData.days.size)
        assertEquals(31, maxData.days.size)
        assertEquals(MIN_SUPPORTED_WEAR_EPOCH_DAY, minData.days.first().epochDay)
        assertEquals(MAX_SUPPORTED_WEAR_EPOCH_DAY, maxData.days.last().epochDay)
        assertTrue(minData.title.isNotBlank())
        assertTrue(maxData.title.isNotBlank())
        assertTrue(minData.days.all { it.accessibilityLabel.isNotBlank() })
        assertTrue(maxData.days.all { it.accessibilityLabel.isNotBlank() })
    }
}
