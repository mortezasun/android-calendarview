package com.develotter.calendarview.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarVisibleDateWindowTest {
    private fun syntheticMonth(
        startEpochDay: Long,
        firstDayOffset: Int,
        dayCount: Int,
    ): CalendarMonthData = object : CalendarMonthData {
        override val title: String = "Synthetic"
        override val weekdayLabels: List<String> =
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        override val firstDayOffset: Int = firstDayOffset
        override val days: List<CalendarDayCell> = (0 until dayCount).map { index ->
            CalendarDayCell(
                epochDay = startEpochDay + index,
                label = "${index + 1}",
                accessibilityLabel = "Day ${index + 1}",
            )
        }
    }

    @Test
    fun windowIsInclusiveOrderedAndChecksMembership() {
        val window = CalendarVisibleDateWindow(100L, 102L)
        assertEquals(3L, window.dayCount)
        assertTrue(100L in window)
        assertTrue(101L in window)
        assertTrue(102L in window)
        assertFalse(99L in window)
        assertFalse(103L in window)
        assertEquals(1L, CalendarVisibleDateWindow(5L, 5L).dayCount)
        assertFailsWith<IllegalArgumentException> { CalendarVisibleDateWindow(5L, 4L) }
        assertEquals(
            Long.MAX_VALUE,
            CalendarVisibleDateWindow(Long.MIN_VALUE, -2L).dayCount,
        )
        assertFailsWith<IllegalArgumentException> {
            CalendarVisibleDateWindow(Long.MIN_VALUE, Long.MAX_VALUE)
        }
        assertFailsWith<IllegalArgumentException> {
            CalendarVisibleDateWindow(-1L, Long.MAX_VALUE)
        }
    }

    @Test
    fun windowExtendsOnlyForRenderedAdjacentDatesAndPartialWeeks() {
        val month = syntheticMonth(startEpochDay = 100L, firstDayOffset = 2, dayCount = 30)
        assertEquals(CalendarVisibleDateWindow(100L, 129L), calendarVisibleDateWindow(month))
        assertEquals(
            CalendarVisibleDateWindow(100L, 129L),
            calendarVisibleDateWindow(month, fixedSixRows = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(98L, 129L),
            calendarVisibleDateWindow(month, showPreviousMonthDays = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 132L),
            calendarVisibleDateWindow(month, showNextMonthDays = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(98L, 132L),
            calendarVisibleDateWindow(
                month,
                showPreviousMonthDays = true,
                showNextMonthDays = true,
            ),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 139L),
            calendarVisibleDateWindow(month, showNextMonthDays = true, fixedSixRows = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(98L, 139L),
            calendarVisibleDateWindow(
                month,
                showPreviousMonthDays = true,
                showNextMonthDays = true,
                fixedSixRows = true,
            ),
        )

        val partialWeek = syntheticMonth(startEpochDay = 100L, firstDayOffset = 3, dayCount = 1)
        assertEquals(CalendarVisibleDateWindow(100L, 100L), calendarVisibleDateWindow(partialWeek))
        assertEquals(
            CalendarVisibleDateWindow(97L, 103L),
            calendarVisibleDateWindow(partialWeek, true, true),
        )
        assertEquals(
            CalendarVisibleDateWindow(97L, 100L),
            calendarVisibleDateWindow(partialWeek, showPreviousMonthDays = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 103L),
            calendarVisibleDateWindow(partialWeek, showNextMonthDays = true),
        )
    }

    @Test
    fun multiMonthWindowUnionsValidVisiblePanelsAndIgnoresInvalidIndices() {
        val first = syntheticMonth(startEpochDay = 100L, firstDayOffset = 2, dayCount = 30)
        val second = syntheticMonth(startEpochDay = 130L, firstDayOffset = 0, dayCount = 30)
        val months = listOf(first, second)
        assertEquals(
            CalendarVisibleDateWindow(100L, 159L),
            calendarVisibleDateWindow(months, listOf(0, 1)),
        )
        assertEquals(
            CalendarVisibleDateWindow(130L, 159L),
            calendarVisibleDateWindow(months, listOf(1)),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 159L),
            calendarVisibleDateWindow(months, listOf(0, 1, 99, -1, 0)),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 164L),
            calendarVisibleDateWindow(
                months,
                listOf(0, 1),
                showNextMonthDays = true,
            ),
        )
        assertNull(calendarVisibleDateWindow(months, emptyList()))
        assertNull(calendarVisibleDateWindow(months, listOf(99, -1)))
        assertNull(calendarVisibleDateWindow(emptyList(), listOf(0)))
    }

    @Test
    fun windowRejectsInvalidMonthsAndOffsetOverflow() {
        assertFailsWith<IllegalArgumentException> {
            calendarVisibleDateWindow(syntheticMonth(100L, 0, 0))
        }
        assertFailsWith<IllegalArgumentException> {
            calendarVisibleDateWindow(syntheticMonth(100L, 7, 30))
        }
        val nonConsecutive = object : CalendarMonthData {
            override val title: String = "Broken"
            override val weekdayLabels: List<String> =
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            override val firstDayOffset: Int = 0
            override val days: List<CalendarDayCell> = listOf(
                CalendarDayCell(100L, "1", "Day 1"),
                CalendarDayCell(102L, "2", "Day 2"),
            )
        }
        assertFailsWith<IllegalArgumentException> {
            calendarVisibleDateWindow(nonConsecutive)
        }

        val nearMax = syntheticMonth(
            startEpochDay = Long.MAX_VALUE - 1L,
            firstDayOffset = 0,
            dayCount = 2,
        )
        assertFailsWith<ArithmeticException> {
            calendarVisibleDateWindow(nearMax, showNextMonthDays = true)
        }
        val nearMin = syntheticMonth(
            startEpochDay = Long.MIN_VALUE,
            firstDayOffset = 1,
            dayCount = 2,
        )
        assertFailsWith<ArithmeticException> {
            calendarVisibleDateWindow(nearMin, showPreviousMonthDays = true)
        }
    }
}
