package consumer

import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WasmConsumerTest {
    @Test
    fun publishedWasmEngineConvertsAndRoundTrips() {
        val newYear = ChineseDate.of(2024, monthNumber = 1, isLeapMonth = false, dayOfMonth = 1)
        assertEquals(19763L, newYear.toEpochDay())
        assertEquals(newYear, ChineseDate.fromEpochDay(19763L))
        assertTrue(ChineseCalendarEngine.isSupported(19763L))
    }

    @Test
    fun publishedWasmEngineExposesLeapMonths() {
        val leapMonth = ChineseCalendarEngine.leapMonth(2023)
        assertEquals(ChineseMonth.of(2023, 2, isLeapMonth = true), leapMonth)
        assertTrue((leapMonth?.startEpochDay() ?: 0L) > 0L)
    }
}
