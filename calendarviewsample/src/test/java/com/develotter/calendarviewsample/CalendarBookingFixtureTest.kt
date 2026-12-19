package com.develotter.calendarviewsample

import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.compose.CalendarVisibleDateWindow
import com.develotter.calendarview.compose.calendarVisibleDateWindow
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.selection.CalendarRangePolicy
import com.develotter.calendarview.selection.CalendarSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/**
 * WP08-WP11 and WP14-WP15 sample-side regression tests for the deterministic booking fixture.
 */
class CalendarBookingFixtureTest {
    private val english = Locale.ENGLISH
    private val persian = Locale.forLanguageTag("fa")

    private fun month(calendar: BookingCalendar, anchor: Long, locale: Locale = english) =
        bookingMonthData(calendar, anchor, locale)

    @Test
    fun fixtureConstantsMatchDeterministicMarchCalendar() {
        assertEquals(LocalDate.of(2026, 3, 18), LocalDate.ofEpochDay(BookingFixture.FIXED_TODAY_EPOCH_DAY))
        assertEquals(LocalDate.of(2026, 3, 21), LocalDate.ofEpochDay(BookingFixture.RANGE_START_EPOCH_DAY))
        assertEquals(LocalDate.of(2026, 3, 23), LocalDate.ofEpochDay(BookingFixture.RANGE_END_EPOCH_DAY))
        assertEquals(LocalDate.of(2026, 3, 24), LocalDate.ofEpochDay(BookingFixture.UNAVAILABLE_EPOCH_DAY))
        assertEquals(BookingFixture.RANGE_START_EPOCH_DAY, BookingFixture.AGENDA_EPOCH_DAY)
        assertEquals(3, BookingFixture.MIN_RANGE_LENGTH_DAYS)

        val data = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY)
        assertEquals("March 2026", data.title)
        assertEquals(31, data.days.size)
        assertEquals(
            BookingFixture.FIXED_TODAY_EPOCH_DAY,
            data.days.first { it.isToday }.epochDay,
        )
        assertTrue(data.days.any { it.epochDay == BookingFixture.RANGE_START_EPOCH_DAY })
        assertTrue(data.days.any { it.epochDay == BookingFixture.RANGE_END_EPOCH_DAY })
        assertTrue(data.days.any { it.epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY })
    }

    @Test
    fun unavailableDayIsDisabledAndCarriesLocalizedReason() {
        assertFalse(bookingIsDateEnabled(BookingFixture.UNAVAILABLE_EPOCH_DAY))
        assertTrue(bookingIsDateEnabled(BookingFixture.RANGE_START_EPOCH_DAY))
        assertEquals("Sold out", bookingDayReason(BookingFixture.UNAVAILABLE_EPOCH_DAY, english))
        assertNull(bookingDayReason(BookingFixture.RANGE_START_EPOCH_DAY, english))

        val englishData = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY)
        val englishDay = englishData.days.first { it.epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY }
        assertFalse(englishDay.enabled)
        assertTrue(englishDay.accessibilityLabel.contains("Sold out"))
        assertTrue(
            englishData.days
                .filter { it.epochDay != BookingFixture.UNAVAILABLE_EPOCH_DAY }
                .all { it.enabled },
        )

        val persianStrings = bookingStrings(persian)
        assertEquals("فروش رفته", persianStrings.soldOut)
        assertEquals("حداقل اقامت: دو شب.", persianStrings.rangeRule)
        val persianData = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, persian)
        val persianDay = persianData.days.first { it.epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY }
        assertFalse(persianDay.enabled)
        assertTrue(persianDay.accessibilityLabel.contains("فروش رفته"))
        assertEquals("فروش رفته", bookingDayReason(BookingFixture.UNAVAILABLE_EPOCH_DAY, persian))
    }

    @Test
    fun solarHijriSwitchResolvesTargetMonthContainingAnchorAndKeepsRangeDays() {
        val anchor = BookingFixture.RANGE_START_EPOCH_DAY
        val gregorian = month(BookingCalendar.Gregorian, anchor)
        val solar = month(BookingCalendar.SolarHijriNative, anchor)
        val solarStart = bookingMoveMonth(BookingCalendar.SolarHijriNative, anchor, 0)

        assertEquals("March 2026", gregorian.title)
        assertTrue(solar.title.contains("1405"))
        assertEquals(solarStart, solar.days.first().epochDay)
        assertTrue(solar.days.any { it.epochDay == anchor })
        assertEquals(
            listOf(
                BookingFixture.RANGE_START_EPOCH_DAY,
                BookingFixture.RANGE_END_EPOCH_DAY - 1,
                BookingFixture.RANGE_END_EPOCH_DAY,
            ),
            solar.days
                .map { it.epochDay }
                .filter { it in BookingFixture.RANGE_START_EPOCH_DAY..BookingFixture.RANGE_END_EPOCH_DAY },
        )
        assertEquals(BookingFixture.RANGE_START_EPOCH_DAY, anchor)
        assertEquals("March 2026", month(BookingCalendar.Gregorian, anchor).title)
    }

    @Test
    fun agendaEntryExistsOnlyWhenTargetMonthContainsAgendaEpochDay() {
        val englishEntry = bookingAgendaEntry(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            english,
        )
        assertNotNull(englishEntry)
        assertEquals(BookingFixture.AGENDA_EPOCH_DAY, englishEntry!!.epochDay)
        assertEquals("Check-in", englishEntry.title)

        val solarEntry = bookingAgendaEntry(
            BookingCalendar.SolarHijriNative,
            BookingFixture.AGENDA_EPOCH_DAY,
            english,
        )
        assertNotNull(solarEntry)
        assertEquals(BookingFixture.AGENDA_EPOCH_DAY, solarEntry!!.epochDay)

        val persianEntry = bookingAgendaEntry(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            persian,
        )
        assertEquals("ورود", persianEntry!!.title)

        val previousGregorianMonth = bookingMoveMonth(
            BookingCalendar.Gregorian,
            BookingFixture.RANGE_START_EPOCH_DAY,
            -1,
        )
        assertNull(bookingAgendaEntry(BookingCalendar.Gregorian, previousGregorianMonth, english))
        // 2026-03-18 is still Esfand 1404, which does not contain 2026-03-21.
        assertNull(
            bookingAgendaEntry(
                BookingCalendar.SolarHijriNative,
                BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
                english,
            ),
        )
    }

    @Test
    fun rangeRuleAcceptsFixtureRangeAndRejectsTooShortEndpoint() {
        fun state(): CalendarSelectionState = CalendarSelectionState(
            CalendarSelection.empty(TypeSelectDay.Range),
            CalendarRangePolicy(
                minRangeLength = BookingFixture.MIN_RANGE_LENGTH_DAYS,
                maxRangeLength = BookingFixture.MAX_RANGE_LENGTH_DAYS,
            ),
        )

        val accepted = state()
        accepted.onDayClick(BookingFixture.RANGE_START_EPOCH_DAY)
        accepted.onDayClick(BookingFixture.RANGE_END_EPOCH_DAY)
        assertEquals(
            listOf(BookingFixture.RANGE_START_EPOCH_DAY, BookingFixture.RANGE_END_EPOCH_DAY),
            accepted.selection.selectedDays,
        )
        assertTrue(BookingFixture.RANGE_START_EPOCH_DAY in accepted.selection)
        assertTrue(20534L in accepted.selection)

        val tooShort = state()
        tooShort.onDayClick(BookingFixture.RANGE_START_EPOCH_DAY)
        tooShort.onDayClick(BookingFixture.RANGE_START_EPOCH_DAY + 1)
        assertEquals(listOf(BookingFixture.RANGE_START_EPOCH_DAY), tooShort.selection.selectedDays)

        // Unavailable endpoints are filtered by the screen before selection dispatch; the
        // disabled predicate is asserted here and touch rejection is covered by CalendarBookingUiTest.
        assertFalse(bookingIsDateEnabled(BookingFixture.UNAVAILABLE_EPOCH_DAY))
    }

    @Test
    fun visibleWindowExcludesBlanksAndExtendsOnlyForRenderedAdjacentDays() {
        val data = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY)
        val first = data.days.first().epochDay
        val last = data.days.last().epochDay
        val leading = data.firstDayOffset
        val normalCells = ((leading + data.days.size + 6) / 7) * 7
        val normalTrailing = normalCells - leading - data.days.size
        val fixedTrailing = 42 - leading - data.days.size

        assertEquals(CalendarVisibleDateWindow(first, last), calendarVisibleDateWindow(data))
        assertEquals(LocalDate.of(2026, 3, 1).toEpochDay(), first)
        assertEquals(LocalDate.of(2026, 3, 31).toEpochDay(), last)

        val withAdjacent = calendarVisibleDateWindow(
            data,
            showPreviousMonthDays = true,
            showNextMonthDays = true,
        )
        assertEquals(first - leading, withAdjacent.firstEpochDay)
        assertEquals(last + normalTrailing, withAdjacent.lastEpochDay)
        assertEquals((data.days.size + leading + normalTrailing).toLong(), withAdjacent.dayCount)

        val previousOnly = calendarVisibleDateWindow(data, showPreviousMonthDays = true)
        assertEquals(first - leading, previousOnly.firstEpochDay)
        assertEquals(last, previousOnly.lastEpochDay)

        val nextOnly = calendarVisibleDateWindow(data, showNextMonthDays = true)
        assertEquals(first, nextOnly.firstEpochDay)
        assertEquals(last + normalTrailing, nextOnly.lastEpochDay)

        assertEquals(
            CalendarVisibleDateWindow(first, last),
            calendarVisibleDateWindow(data, fixedSixRows = true),
        )
        val fixedWithNext = calendarVisibleDateWindow(
            data,
            showNextMonthDays = true,
            fixedSixRows = true,
        )
        assertEquals(last + fixedTrailing, fixedWithNext.lastEpochDay)
        // Blank padding never invents a date even when six rows add extra trailing cells.
        assertEquals(fixedTrailing > normalTrailing, fixedWithNext.lastEpochDay > nextOnly.lastEpochDay)
    }

    @Test
    fun visibleWindowUnionsMultiplePanelsAndPagingReportsRequestedIndices() {
        val current = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY)
        val previous = month(
            BookingCalendar.Gregorian,
            bookingMoveMonth(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, -1),
        )
        val next = month(
            BookingCalendar.Gregorian,
            bookingMoveMonth(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 1),
        )
        val months = listOf(previous, current, next)

        val onlyCurrent = calendarVisibleDateWindow(months, listOf(1))
        assertEquals(
            calendarVisibleDateWindow(current),
            onlyCurrent,
        )
        val twoVisible = calendarVisibleDateWindow(months, listOf(0, 1))
        assertEquals(
            CalendarVisibleDateWindow(
                previous.days.first().epochDay,
                current.days.last().epochDay,
            ),
            twoVisible,
        )
        val allVisible = calendarVisibleDateWindow(months, listOf(0, 1, 2))
        assertEquals(
            CalendarVisibleDateWindow(
                previous.days.first().epochDay,
                next.days.last().epochDay,
            ),
            allVisible,
        )
        // Out-of-range and duplicate indices are ignored.
        assertEquals(
            onlyCurrent,
            calendarVisibleDateWindow(months, listOf(1, 99, -1, 1)),
        )
        assertNull(calendarVisibleDateWindow(months, listOf(99, -1)))
        assertNull(calendarVisibleDateWindow(months, emptyList()))
    }

    @Test
    fun windowControllerDeduplicatesRecompositionAndIgnoresLateResponses() {
        val controller = BookingWindowController()
        val marchData = month(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY)
        val aprilAnchor = bookingMoveMonth(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            1,
        )
        val aprilData = month(BookingCalendar.Gregorian, aprilAnchor)
        val march = calendarVisibleDateWindow(marchData)
        val april = calendarVisibleDateWindow(aprilData)
        val config = "Gregorian|en"

        val marchRequest = controller.request(march, config)
        assertNotNull(marchRequest)
        assertNull(controller.request(march, config))
        assertEquals(1, controller.requestCount)

        val marchResponse = BookingWindowResponse(
            request = marchRequest!!,
            reasons = fakeBookingAvailability(marchRequest.window, english),
        )
        assertTrue(controller.deliver(marchResponse))
        assertTrue(controller.loadedResponseFor(march, config) == marchResponse)
        assertEquals("Sold out", marchResponse.reasons[BookingFixture.UNAVAILABLE_EPOCH_DAY])
        // A matching id with a different window or configuration must also be rejected.
        assertFalse(
            controller.deliver(
                BookingWindowResponse(
                    request = marchRequest.copy(window = april),
                    reasons = marchResponse.reasons,
                ),
            ),
        )
        assertFalse(
            controller.deliver(
                BookingWindowResponse(
                    request = marchRequest.copy(configurationKey = "Gregorian|fa"),
                    reasons = marchResponse.reasons,
                ),
            ),
        )
        assertEquals(marchResponse, controller.loadedResponseFor(march, config))

        val aprilRequest = controller.request(april, config)
        assertNotNull(aprilRequest)
        assertEquals(2, controller.requestCount)
        // The old March response is now late and must not replace the current window.
        assertFalse(controller.deliver(marchResponse))
        assertNull(controller.loadedResponseFor(april, config))
        val aprilResponse = BookingWindowResponse(
            request = aprilRequest!!,
            reasons = fakeBookingAvailability(aprilRequest.window, english),
        )
        assertTrue(controller.deliver(aprilResponse))
        assertEquals(aprilResponse, controller.loadedResponseFor(april, config))
        // Out-of-order: delivering the stale March response after April is ignored again.
        assertFalse(controller.deliver(marchResponse))
        assertEquals(aprilResponse, controller.loadedResponseFor(april, config))
        assertTrue(aprilResponse.reasons.isEmpty())

        // Configuration/locale changes request a fresh response for the same window.
        val persianRequest = controller.request(march, "Gregorian|fa")
        assertNotNull(persianRequest)
        assertEquals(3, controller.requestCount)
        assertFalse(controller.deliver(aprilResponse))
        val persianResponse = BookingWindowResponse(
            request = persianRequest!!,
            reasons = fakeBookingAvailability(persianRequest.window, persian),
        )
        assertTrue(controller.deliver(persianResponse))
        assertEquals("فروش رفته", persianResponse.reasons[BookingFixture.UNAVAILABLE_EPOCH_DAY])
    }
}
