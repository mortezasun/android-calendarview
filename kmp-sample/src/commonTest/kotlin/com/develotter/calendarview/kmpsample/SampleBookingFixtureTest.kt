package com.develotter.calendarview.kmpsample

import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData
import com.develotter.calendarview.compose.CalendarVisibleDateWindow
import com.develotter.calendarview.compose.calendarVisibleDateWindow
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.selection.CalendarSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SampleBookingFixtureTest {
    private val english = CalendarLocale.English
    private val persian = CalendarLocale.Persian

    @Test
    fun fixtureConstantsAndInitialGregorianMonthAreDeterministic() {
        assertEquals("2026-03-18", bookingIsoDate(BookingFixture.TODAY_EPOCH_DAY))
        assertEquals("2026-03-21", bookingIsoDate(BookingFixture.RANGE_START_EPOCH_DAY))
        assertEquals("2026-03-23", bookingIsoDate(BookingFixture.RANGE_END_EPOCH_DAY))
        assertEquals("2026-03-24", bookingIsoDate(BookingFixture.UNAVAILABLE_EPOCH_DAY))
        assertEquals(BookingFixture.RANGE_START_EPOCH_DAY, BookingFixture.AGENDA_EPOCH_DAY)

        val data = bookingMonthData(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            english,
        )
        assertEquals("March 2026", data.title)
        assertEquals(20513L, data.days.first().epochDay)
        assertEquals(20543L, data.days.last().epochDay)
        assertEquals(listOf(BookingFixture.TODAY_EPOCH_DAY), data.days.filter { it.isToday }.map { it.epochDay })
        assertEquals(
            listOf(20533L, 20534L, 20535L),
            data.days.filter { it.epochDay in 20533L..20535L }.map { it.epochDay },
        )
        assertEquals(20536L, BookingFixture.UNAVAILABLE_EPOCH_DAY)
    }

    @Test
    fun solarHijriSwitchResolvesTargetMonthAtAnchorAndAgendaEntryFollowsMonth() {
        val solar = bookingMonthData(BookingCalendar.SolarHijriNative, 20533L, english)
        assertTrue(solar.title.contains("1405"), "Expected Farvardin 1405 but was ${solar.title}")
        assertTrue(solar.days.any { it.epochDay == 20533L })
        assertTrue(solar.days.any { it.epochDay == 20535L })

        val entry = bookingAgendaEntry(BookingCalendar.Gregorian, 20530L, english)
        assertNotNull(entry)
        assertEquals(20533L, entry.epochDay)
        assertEquals(20533L, bookingAgendaEntry(BookingCalendar.SolarHijriNative, 20533L, english)?.epochDay)
        assertNull(bookingAgendaEntry(BookingCalendar.Gregorian, 20562L, english))

        val february = GregorianYearMonth(2026, 2).atDay(1)
        val march = GregorianYearMonth(2026, 3).atDay(1)
        assertEquals(february, bookingMoveMonth(BookingCalendar.Gregorian, 20530L, -1))
        assertEquals(march, bookingMoveMonth(BookingCalendar.Gregorian, february, 1))
    }

    @Test
    fun dayReasonIsLocalizedAndUnavailableDayRejectsSelection() {
        val englishData = bookingMonthData(BookingCalendar.Gregorian, 20530L, english)
        val unavailableEnglish = englishData.days.first { it.epochDay == 20536L }
        assertFalse(unavailableEnglish.enabled)
        assertTrue(unavailableEnglish.accessibilityLabel.endsWith("Sold out"))
        assertEquals("Sold out", bookingDayReason(20536L, english))

        val persianData = bookingMonthData(BookingCalendar.Gregorian, 20530L, persian)
        val unavailablePersian = persianData.days.first { it.epochDay == 20536L }
        assertFalse(unavailablePersian.enabled)
        assertTrue(unavailablePersian.accessibilityLabel.endsWith("فروش رفته"))
        assertEquals("فروش رفته", bookingDayReason(20536L, persian))

        assertFalse(bookingIsDateEnabled(20536L))
        assertTrue(bookingIsDateEnabled(20533L))
        assertNull(bookingDayReason(20533L, english))
        assertTrue(englishData.days.first { it.epochDay == 20533L }.enabled)
    }

    @Test
    fun rangePolicyShowsTwoNightRuleAndRejectsShortRanges() {
        assertEquals("Minimum stay: two nights.", SampleStrings.bookingRangeRule(english))
        assertEquals("حداقل اقامت: دو شب.", SampleStrings.bookingRangeRule(persian))
        assertTrue(BookingFixture.rangePolicy.allows(20533L, 20535L))
        assertFalse(BookingFixture.rangePolicy.allows(20533L, 20534L))
        assertFalse(BookingFixture.rangePolicy.allows(20533L, 20547L))
        assertTrue(BookingFixture.rangePolicy.allows(20533L, 20546L))

        val state = CalendarSelectionState(
            CalendarSelection.empty(TypeSelectDay.Range),
            BookingFixture.rangePolicy,
        )
        state.onDayClick(20533L)
        state.onDayClick(20534L)
        assertEquals(listOf(20533L), state.selection.selectedDays)
        state.onDayClick(20535L)
        assertEquals(listOf(20533L, 20535L), state.selection.selectedDays)
    }

    @Test
    fun visibleWindowCoversRenderedCellsAndAdjacentFlags() {
        val month = syntheticMonth(startEpochDay = 100L, firstDayOffset = 2, dayCount = 30)
        assertEquals(CalendarVisibleDateWindow(100L, 129L), calendarVisibleDateWindow(month))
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
            calendarVisibleDateWindow(month, showPreviousMonthDays = true, showNextMonthDays = true),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 139L),
            calendarVisibleDateWindow(month, fixedSixRows = true, showNextMonthDays = true),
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

        val march = bookingMonthData(BookingCalendar.Gregorian, 20530L, english)
        assertEquals(CalendarVisibleDateWindow(20513L, 20543L), calendarVisibleDateWindow(march))

        val next = syntheticMonth(startEpochDay = 130L, firstDayOffset = 0, dayCount = 30)
        assertEquals(
            CalendarVisibleDateWindow(100L, 159L),
            calendarVisibleDateWindow(listOf(month, next), listOf(0, 1)),
        )
        assertEquals(
            CalendarVisibleDateWindow(130L, 159L),
            calendarVisibleDateWindow(listOf(month, next), listOf(1)),
        )
        assertEquals(
            CalendarVisibleDateWindow(100L, 159L),
            calendarVisibleDateWindow(listOf(month, next), listOf(0, 1, 99)),
        )
        assertNull(calendarVisibleDateWindow(listOf(month, next), emptyList()))
        assertFailsWith<IllegalArgumentException> { CalendarVisibleDateWindow(5L, 4L) }
    }

    @Test
    fun windowControllerDeduplicatesRequestsAndIgnoresLateResponses() {
        val controller = BookingWindowController()
        val englishConfig = BookingWindowConfiguration(BookingCalendar.Gregorian, "en")
        val persianConfig = BookingWindowConfiguration(BookingCalendar.Gregorian, "fa")
        val solarConfig = BookingWindowConfiguration(BookingCalendar.SolarHijriNative, "en")
        val march = CalendarVisibleDateWindow(20513L, 20543L)
        val april = CalendarVisibleDateWindow(20544L, 20573L)

        val first = controller.request(march, englishConfig)
        assertNotNull(first)
        assertEquals(1L, first.id)
        assertNull(controller.request(march, englishConfig))
        assertEquals(1, controller.requestCount)

        val second = controller.request(april, englishConfig)
        assertNotNull(second)
        assertEquals(2L, second.id)
        val lateMarch = fakeBookingWindowResponse(first)
        assertFalse(controller.deliver(lateMarch))
        assertEquals(1, controller.rejectedResponses)
        assertNull(controller.loadedWindow)

        val aprilResponse = fakeBookingWindowResponse(second)
        assertTrue(controller.deliver(aprilResponse))
        assertEquals(april, controller.loadedWindow)
        assertTrue(controller.loadedReasons.isEmpty())

        val third = controller.request(march, persianConfig)
        assertNotNull(third)
        assertEquals(3L, third.id)
        val persianResponse = fakeBookingWindowResponse(third)
        assertEquals("فروش رفته", persianResponse.reasons[BookingFixture.UNAVAILABLE_EPOCH_DAY])
        assertTrue(controller.deliver(persianResponse))
        assertEquals(march, controller.loadedWindow)
        assertTrue(controller.loadedResponseFor(march, persianConfig) == persianResponse)

        // A new page request hides the previous window's loaded data until it is delivered.
        val fourth = controller.request(april, englishConfig)
        assertNotNull(fourth)
        assertEquals(4L, fourth.id)
        assertNull(controller.loadedResponseFor(april, englishConfig))
        assertNull(controller.loadedResponseFor(march, persianConfig))
        assertFalse(controller.deliver(persianResponse))
        assertNull(controller.loadedResponseFor(april, englishConfig))
        val secondAprilResponse = fakeBookingWindowResponse(fourth)
        assertTrue(controller.deliver(secondAprilResponse))
        assertTrue(controller.loadedResponseFor(april, englishConfig) == secondAprilResponse)

        val fifth = controller.request(april, solarConfig)
        assertNotNull(fifth)
        assertEquals(5L, fifth.id)
        assertNull(controller.request(april, solarConfig))
    }

    private fun syntheticMonth(
        startEpochDay: Long,
        firstDayOffset: Int,
        dayCount: Int,
    ): CalendarMonthData = object : CalendarMonthData {
        override val title: String = "Synthetic"
        override val weekdayLabels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        override val firstDayOffset: Int = firstDayOffset
        override val days: List<CalendarDayCell> = (0 until dayCount).map { index ->
            CalendarDayCell(
                epochDay = startEpochDay + index,
                label = "${index + 1}",
                accessibilityLabel = "Day ${index + 1}",
            )
        }
    }
}
