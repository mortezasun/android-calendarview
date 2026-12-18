package com.develotter.calendarviewsample

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.develotter.calendarview.calendars.chineseCompose.chineseWeekData
import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianWeekData
import com.develotter.calendarview.calendars.hijri.TabularHijriDateProvider
import com.develotter.calendarview.calendars.hijri.UmmAlQuraHijriDateProvider
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriEngine
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.asCalendarLocale
import com.develotter.calendarview.selection.CalendarDateWindow
import com.develotter.calendarview.selection.CalendarRangeDrag
import com.develotter.calendarview.selection.CalendarRangePolicy
import com.develotter.calendarview.selection.CalendarSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/**
 * Phase 1 (WP03-WP07) shared regression coverage using the deterministic 2026-03-18 fixture.
 * These tests exercise the sample's real state, navigation and data builders without a device.
 */
class CalendarPhase1RegressionTest {
    private val locale = Locale.ENGLISH
    private val march18 = LocalDate.of(2026, 3, 18).toEpochDay()
    private val march21 = LocalDate.of(2026, 3, 21).toEpochDay()
    private val march22 = LocalDate.of(2026, 3, 22).toEpochDay()
    private val march23 = LocalDate.of(2026, 3, 23).toEpochDay()
    private val march24 = LocalDate.of(2026, 3, 24).toEpochDay()
    private val march25 = LocalDate.of(2026, 3, 25).toEpochDay()

    @Test
    fun wp03_todayIsIndependentOfSelectionAndNavigationAnchor() {
        val baseline = sampleMonthData(
            SampleCalendar.Gregorian,
            march21,
            locale,
            today = LocalDate.ofEpochDay(march18),
        )
        val laterToday = sampleMonthData(
            SampleCalendar.Gregorian,
            march21,
            locale,
            today = LocalDate.ofEpochDay(march21),
        )

        assertEquals(baseline.days.map { it.epochDay }, laterToday.days.map { it.epochDay })
        assertEquals(baseline.days.map { it.accessibilityLabel }, laterToday.days.map { it.accessibilityLabel })
        assertEquals(
            listOf(march18),
            baseline.days.filter { it.isToday }.map { it.epochDay },
        )
        assertEquals(
            listOf(march21),
            laterToday.days.filter { it.isToday }.map { it.epochDay },
        )

        val selection = rangeState(march21, march23)
        val selected = selection.selection.selectedDays
        assertFalse(march18 in selection.selection)

        val ui = sampleState(anchor = march18)
        ui.showMonth(march21)
        assertEquals(march21, ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)

        val targetMonth = moveSampleMonth(SampleCalendar.Gregorian, march21, 0)
        assertEquals(GregorianYearMonth(2026, 3).atDay(1), targetMonth)
        val month = sampleMonthData(
            SampleCalendar.Gregorian,
            targetMonth,
            locale,
            today = LocalDate.ofEpochDay(march18),
        )
        assertTrue(month.days.any { it.epochDay == march21 })
        assertEquals(selected, selection.selection.selectedDays)
    }

    @Test
    fun wp03_navigationAndSelectionChangeIndependently() {
        val ui = sampleState(anchor = march18)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)

        ui.move(1)
        assertEquals(GregorianYearMonth(2026, 4).atDay(1), ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)

        selection.clear()
        assertTrue(selection.selection.selectedDays.isEmpty())
        assertEquals(GregorianYearMonth(2026, 4).atDay(1), ui.anchor)

        selection.onDayClick(march21)
        selection.onDayClick(march23)
        assertEquals(selected, selection.selection.selectedDays)
        assertEquals(GregorianYearMonth(2026, 4).atDay(1), ui.anchor)
    }

    @Test
    fun wp04_monthWeekAgendaMonthKeepAnchorAndRangeContext() {
        val ui = sampleState(anchor = march21)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)

        for (mode in listOf(
            SampleCalendarViewMode.Month,
            SampleCalendarViewMode.Week,
            SampleCalendarViewMode.Agenda,
            SampleCalendarViewMode.Month,
        )) {
            ui.calendarViewModeName = mode.name
            assertEquals(mode, ui.calendarViewMode)
            assertEquals(march21, ui.anchor)
            assertEquals(selected, selection.selection.selectedDays)
            assertTrue(march21 in selection.selection)
            assertTrue(march22 in selection.selection)
            assertTrue(march23 in selection.selection)
        }

        val month = sampleMonthData(
            SampleCalendar.Gregorian,
            ui.anchor,
            locale,
            today = LocalDate.ofEpochDay(march18),
        )
        assertEquals("March 2026", month.title)
        assertTrue(month.days.any { it.epochDay == march21 })
        assertTrue(month.days.any { it.epochDay == march23 })
        assertEquals(
            listOf(march21, march22, march23),
            month.days.filter { it.epochDay in selection.selection }.map { it.epochDay },
        )

        val week = gregorianWeekData(
            dateEpochDay = ui.anchor,
            firstDayOfWeek = sampleEffectiveFirstDayOfWeek(SampleCalendar.Gregorian, locale, null),
            todayEpochDay = march18,
            locale = locale.asCalendarLocale(),
        )
        assertTrue(week.days.any { it.epochDay == march21 })
        assertEquals(selected, selection.selection.selectedDays)

        // Rebuilding the same snapshot (as a recomposition does) keeps the same day identity.
        assertEquals(
            month.days.map { it.epochDay },
            sampleMonthData(
                SampleCalendar.Gregorian,
                ui.anchor,
                locale,
                today = LocalDate.ofEpochDay(march18),
            ).days.map { it.epochDay },
        )

        ui.move(1)
        assertEquals(GregorianYearMonth(2026, 4).atDay(1), ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)
    }

    @Test
    fun wp05_switchingPrimaryCalendarResolvesMonthContainingAnchorAndKeepsRange() {
        val ui = sampleState(anchor = march21)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)

        for (calendar in SampleCalendar.entries) {
            ui.showMonth(march21)
            ui.selectCalendar(calendar)
            assertEquals(calendar, ui.calendar)
            assertNull(ui.error)
            assertEquals(march21, ui.anchor)
            assertEquals(selected, selection.selection.selectedDays)

            val monthStart = moveSampleMonth(calendar, ui.anchor, 0)
            assertTrue(monthStart <= ui.anchor)
            val data = sampleMonthData(
                calendar,
                ui.anchor,
                locale,
                today = LocalDate.ofEpochDay(march18),
            )
            assertEquals(monthStart, data.days.first().epochDay)
            assertTrue(data.days.any { it.epochDay == march21 })
            assertEquals(
                listOf(march21, march22, march23),
                data.days.filter { it.epochDay in selection.selection }.map { it.epochDay },
            )
        }

        ui.showMonth(march21)
        ui.selectCalendar(SampleCalendar.SolarHijriNative)
        val solar = sampleMonthData(
            SampleCalendar.SolarHijriNative,
            ui.anchor,
            locale,
            today = LocalDate.ofEpochDay(march18),
        )
        assertTrue(solar.title.contains("1405"))
        assertTrue(solar.days.any { it.epochDay == march21 })
        assertEquals(selected, selection.selection.selectedDays)
    }

    @Test
    fun wp05_chineseBoundaryClampKeepsCrossingRangeSelectionAndReportsError() {
        val lowerSelection = rangeState(
            ChineseCalendarEngine.MIN_EPOCH_DAY - 1,
            ChineseCalendarEngine.MIN_EPOCH_DAY + 2,
        )
        val lower = sampleState(anchor = ChineseCalendarEngine.MIN_EPOCH_DAY - 1)
        lower.selectCalendar(SampleCalendar.Chinese)
        assertEquals(SampleCalendar.Chinese, lower.calendar)
        assertEquals(ChineseCalendarEngine.MIN_EPOCH_DAY, lower.anchor)
        assertNotNull(lower.error)
        assertTrue(lower.error!!.contains("1901-02-19"))
        assertEquals(
            listOf(ChineseCalendarEngine.MIN_EPOCH_DAY - 1, ChineseCalendarEngine.MIN_EPOCH_DAY + 2),
            lowerSelection.selection.selectedDays,
        )
        val lowerMonth = sampleMonthData(SampleCalendar.Chinese, lower.anchor, locale)
        assertTrue(lowerMonth.days.any { it.epochDay == lower.anchor })

        val upperSelection = rangeState(
            ChineseCalendarEngine.MAX_EPOCH_DAY - 1,
            ChineseCalendarEngine.MAX_EPOCH_DAY + 5,
        )
        val upper = sampleState(anchor = ChineseCalendarEngine.MAX_EPOCH_DAY + 5)
        upper.selectCalendar(SampleCalendar.Chinese)
        assertEquals(SampleCalendar.Chinese, upper.calendar)
        assertEquals(ChineseCalendarEngine.MAX_EPOCH_DAY, upper.anchor)
        assertNotNull(upper.error)
        assertTrue(upper.error!!.contains("2100-02-08"))
        assertEquals(
            listOf(ChineseCalendarEngine.MAX_EPOCH_DAY - 1, ChineseCalendarEngine.MAX_EPOCH_DAY + 5),
            upperSelection.selection.selectedDays,
        )
        val upperMonth = sampleMonthData(SampleCalendar.Chinese, upper.anchor, locale)
        assertTrue(upperMonth.days.any { it.epochDay == upper.anchor })

        val atMinimum = sampleState(anchor = ChineseCalendarEngine.MIN_EPOCH_DAY)
        atMinimum.selectCalendar(SampleCalendar.Chinese)
        assertEquals(ChineseCalendarEngine.MIN_EPOCH_DAY, atMinimum.anchor)
        assertNull(atMinimum.error)

        val atMaximum = sampleState(anchor = ChineseCalendarEngine.MAX_EPOCH_DAY)
        atMaximum.selectCalendar(SampleCalendar.Chinese)
        assertEquals(ChineseCalendarEngine.MAX_EPOCH_DAY, atMaximum.anchor)
        assertNull(atMaximum.error)

        upper.selectCalendar(SampleCalendar.Gregorian)
        assertNull(upper.error)
        assertEquals(ChineseCalendarEngine.MAX_EPOCH_DAY, upper.anchor)
        assertEquals(
            listOf(ChineseCalendarEngine.MAX_EPOCH_DAY - 1, ChineseCalendarEngine.MAX_EPOCH_DAY + 5),
            upperSelection.selection.selectedDays,
        )
    }

    @Test
    fun wp05_nonChineseOutOfRangeSwitchKeepsAnchorAndSelectionAndFailsMonthResolution() {
        val unsupportedAnchor = SolarHijriEngine.MIN_EPOCH_DAY - 1
        val ui = sampleState(anchor = unsupportedAnchor)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)
        ui.selectCalendar(SampleCalendar.SolarHijriNative)

        assertEquals(SampleCalendar.SolarHijriNative, ui.calendar)
        assertNull(ui.error)
        assertEquals(unsupportedAnchor, ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)
        assertTrue(
            runCatching {
                moveSampleMonth(SampleCalendar.SolarHijriNative, ui.anchor, 0)
            }.isFailure,
        )
        assertTrue(
            runCatching {
                sampleMonthData(SampleCalendar.SolarHijriNative, ui.anchor, locale)
            }.isFailure,
        )
        assertEquals(unsupportedAnchor, ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)
    }

    @Test
    fun wp05_secondaryCalendarSelectionDoesNotMoveAnchorOrChangeSelection() {
        val ui = sampleState(anchor = march21)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)

        for (secondary in SampleSecondaryCalendar.entries) {
            ui.secondaryCalendarName = secondary.name
            assertEquals(secondary, ui.secondaryCalendar)
            assertEquals(SampleCalendar.Gregorian, ui.calendar)
            assertEquals(march21, ui.anchor)
            assertEquals(selected, selection.selection.selectedDays)
            val label = sampleSecondaryLabelProvider(secondary, locale = locale)?.invoke(march21)
            if (secondary == SampleSecondaryCalendar.None) {
                assertNull(label)
            } else {
                assertFalse(label.isNullOrBlank())
            }
        }
    }

    @Test
    fun wp06_windowAndPolicyRejectUnavailableEndpointWithoutChangingSelection() {
        val window = CalendarDateWindow(minEpochDay = march18, maxEpochDay = march23)
        val data = sampleMonthData(
            SampleCalendar.Gregorian,
            march21,
            locale,
            today = LocalDate.ofEpochDay(march18),
            isDateEnabled = window.isDateEnabled,
        )
        assertTrue(data.days.first { it.epochDay == march21 }.enabled)
        assertTrue(data.days.first { it.epochDay == march23 }.enabled)
        assertFalse(data.days.first { it.epochDay == march24 }.enabled)

        val state = CalendarSelectionState(
            CalendarSelection.empty(TypeSelectDay.Range),
            CalendarRangePolicy(minRangeLength = 2, maxRangeLength = 3),
        )
        state.onDayClick(march21)
        state.onDayClick(march23)
        val selected = listOf(march21, march23)
        assertEquals(selected, state.selection.selectedDays)

        val blocked = CalendarRangeDrag(march21).moveTo(march24, window.isDateEnabled)
        assertEquals(march21, blocked.currentEpochDay)
        assertFalse(blocked.isAllowed(state.rangePolicy, window))
        assertFalse(state.selectRange(blocked, window))
        assertEquals(selected, state.selection.selectedDays)

        val tooLong = CalendarRangeDrag(march18).moveTo(march21)
        assertTrue(tooLong.isAllowed(window = window))
        assertFalse(tooLong.isAllowed(state.rangePolicy, window))
        assertFalse(state.selectRange(tooLong, window))
        assertEquals(selected, state.selection.selectedDays)

        assertTrue(state.selectRange(CalendarRangeDrag(march21).moveTo(march23), window))
        assertEquals(selected, state.selection.selectedDays)
    }

    @Test
    fun wp06_disabledInteriorDayIsAllowedInsideCompleteRangeByDefault() {
        val data = sampleMonthData(
            SampleCalendar.Gregorian,
            march21,
            locale,
            today = LocalDate.ofEpochDay(march18),
            isDateEnabled = { it != march24 },
        )
        assertFalse(data.days.first { it.epochDay == march24 }.enabled)
        assertTrue(data.days.first { it.epochDay == march23 }.enabled)
        assertTrue(data.days.first { it.epochDay == march25 }.enabled)

        val disabled = { day: Long -> day != march24 }
        val blockedEndpoint = CalendarRangeDrag(march23).moveTo(march24, disabled)
        assertEquals(march23, blockedEndpoint.currentEpochDay)

        val drag = CalendarRangeDrag(march23).moveTo(march25, disabled)
        assertTrue(drag.isAllowed())
        assertTrue(march24 in drag)
        val state = CalendarSelectionState(CalendarSelection.empty(TypeSelectDay.Range))
        assertTrue(state.selectRange(drag))
        assertEquals(listOf(march23, march25), state.selection.selectedDays)
        assertTrue(march24 in state.selection)
        assertFalse(data.days.first { it.epochDay == march24 }.enabled)
    }

    @Test
    fun wp07_chineseLeapMonthKeepsIdentityAndRangeWhileNavigating() {
        val leapStart = ChineseDate(2023, 2, true, 1).toEpochDay()
        val nextMonthStart = ChineseDate(2023, 3, false, 1).toEpochDay()
        val previousRegularSecondStart = ChineseDate(2023, 2, false, 1).toEpochDay()
        val anchor = leapStart + 2
        val selection = rangeState(leapStart, leapStart + 4)
        val selected = listOf(leapStart, leapStart + 4)

        val ui = sampleState(anchor = anchor, calendar = SampleCalendar.Chinese)
        assertNull(ui.error)
        assertEquals(leapStart, moveSampleMonth(SampleCalendar.Chinese, ui.anchor, 0))

        val data = sampleMonthData(
            SampleCalendar.Chinese,
            leapStart,
            locale,
            today = LocalDate.ofEpochDay(march18),
        )
        assertEquals("2023 Leap 2nd Month", data.title)
        assertTrue(data.days.any { it.epochDay == leapStart })
        assertTrue(data.days.any { it.epochDay == leapStart + 4 })
        assertEquals(
            listOf(leapStart, leapStart + 1, leapStart + 2, leapStart + 3, leapStart + 4),
            data.days.filter { it.epochDay in selection.selection }.map { it.epochDay },
        )

        val week = chineseWeekData(
            epochDay = ui.anchor,
            style = ChineseTextStyle.English,
            firstDayOfWeek = 1,
            todayEpochDay = march18,
        )
        assertTrue(week.days.any { it.epochDay == ui.anchor })

        ui.move(1)
        assertEquals(nextMonthStart, ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)
        ui.move(-1)
        assertEquals(leapStart, ui.anchor)
        assertEquals(selected, selection.selection.selectedDays)
        assertEquals(previousRegularSecondStart, moveSampleMonth(SampleCalendar.Chinese, leapStart, -1))
        assertTrue(ChineseCalendarEngine.isSupported(ui.anchor))
    }

    @Test
    fun wp07_distinctHijriProvidersKeepSameEpochSelectionAndChangeLabels() {
        val epochDay = 19_913L
        val ummAlQura = UmmAlQuraHijriDateProvider
        val tabular = TabularHijriDateProvider
        val ummDate = ummAlQura.dateForEpochDay(epochDay)
        val tabularDate = tabular.dateForEpochDay(epochDay)
        assertNotEquals(ummDate, tabularDate)
        assertEquals(epochDay, ummAlQura.epochDayFor(ummDate))
        assertEquals(epochDay, tabular.epochDayFor(tabularDate))

        val selection = CalendarSelectionState(
            CalendarSelection.from(TypeSelectDay.Single, listOf(epochDay)),
        )
        assertEquals(listOf(epochDay), selection.selection.selectedDays)
        assertTrue(epochDay in selection.selection)

        val ummData = sampleMonthData(
            SampleCalendar.Hijri,
            epochDay,
            locale,
            today = LocalDate.ofEpochDay(epochDay),
            hijriDateProvider = ummAlQura,
        )
        val tabularData = sampleMonthData(
            SampleCalendar.Hijri,
            epochDay,
            locale,
            today = LocalDate.ofEpochDay(epochDay),
            hijriDateProvider = tabular,
        )
        val ummCell = ummData.days.first { it.epochDay == epochDay }
        val tabularCell = tabularData.days.first { it.epochDay == epochDay }
        assertNotEquals(ummCell.label, tabularCell.label)
        assertNotEquals(ummCell.accessibilityLabel, tabularCell.accessibilityLabel)
        assertEquals(listOf(epochDay), selection.selection.selectedDays)
        assertTrue(epochDay in selection.selection)
    }

    @Test
    fun wp07_firstDayOfWeekChangeKeepsRangeAndAnchor() {
        val ui = sampleState(anchor = march21)
        val selection = rangeState(march21, march23)
        val selected = listOf(march21, march23)
        val titles = mutableSetOf<String>()
        val firstWeekdayLabels = mutableSetOf<String>()

        for (firstDay in 1..7) {
            ui.firstDayOfWeek = firstDay
            assertEquals(firstDay, ui.firstDayOfWeekOrNull)
            assertEquals(march21, ui.anchor)
            assertEquals(selected, selection.selection.selectedDays)

            val data = sampleMonthData(
                SampleCalendar.Gregorian,
                ui.anchor,
                locale,
                today = LocalDate.ofEpochDay(march18),
                firstDayOfWeek = firstDay,
            )
            titles += data.title
            firstWeekdayLabels += data.weekdayLabels.first()
            assertEquals("March 2026", data.title)
            assertTrue(data.days.any { it.epochDay == march21 })
            assertTrue(data.days.any { it.epochDay == march23 })
            assertTrue(march22 in selection.selection)
            assertTrue(data.days.first { it.epochDay == march21 }.enabled)
        }

        assertEquals(setOf("March 2026"), titles)
        assertTrue(firstWeekdayLabels.size >= 2)

        val mondayWeek = gregorianWeekData(
            dateEpochDay = march21,
            firstDayOfWeek = 1,
            todayEpochDay = march18,
            locale = locale.asCalendarLocale(),
        )
        val sundayWeek = gregorianWeekData(
            dateEpochDay = march21,
            firstDayOfWeek = 7,
            todayEpochDay = march18,
            locale = locale.asCalendarLocale(),
        )
        assertNotEquals(mondayWeek.days.first().epochDay, sundayWeek.days.first().epochDay)
        assertTrue(mondayWeek.days.any { it.epochDay == march21 })
        assertTrue(sundayWeek.days.any { it.epochDay == march21 })
        assertEquals(selected, selection.selection.selectedDays)
    }

    private fun rangeState(start: Long, end: Long): CalendarSelectionState =
        CalendarSelectionState(CalendarSelection.empty(TypeSelectDay.Range)).apply {
            onDayClick(start)
            onDayClick(end)
        }

    private fun sampleState(
        anchor: Long,
        calendar: SampleCalendar = SampleCalendar.Gregorian,
        chineseGregorianGrid: Boolean = false,
    ): CalendarSampleState = CalendarSampleState(
        calendarNameState = mutableStateOf(calendar.name),
        modeNameState = mutableStateOf(TypeSelectDay.Range.name),
        localeTagState = mutableStateOf("en"),
        rtlState = mutableStateOf(false),
        previousDaysState = mutableStateOf(false),
        nextDaysState = mutableStateOf(false),
        fixedSixRowsState = mutableStateOf(false),
        showWeekState = mutableStateOf(false),
        showAgendaState = mutableStateOf(false),
        showWeekNumbersState = mutableStateOf(false),
        customStyleState = mutableStateOf(false),
        useHeaderApiState = mutableStateOf(false),
        limitRangeState = mutableStateOf(false),
        hijriOffsetState = mutableIntStateOf(0),
        anchorState = mutableStateOf(anchor),
        showDialogState = mutableStateOf(false),
        errorState = mutableStateOf(null),
        chineseGregorianGridState = mutableStateOf(chineseGregorianGrid),
    )
}
