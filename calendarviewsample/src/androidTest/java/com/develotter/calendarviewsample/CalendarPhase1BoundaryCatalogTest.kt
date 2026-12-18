package com.develotter.calendarviewsample

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.hijri.HijriDateProvider
import com.develotter.calendarview.calendars.hijri.TabularHijriDateProvider
import com.develotter.calendarview.calendars.hijri.UmmAlQuraHijriDateProvider
import com.develotter.calendarview.calendars.hijri.compose.hijriAccessibilityLabel
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.locale.asCalendarLocale
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.Locale

/**
 * Phase 1 visible boundary-catalog tests (WP03-WP07) using the real sample composables.
 * These compile-checked device tests use the deterministic 2026-03-21 anchor (epoch day 20533).
 */
@RunWith(AndroidJUnit4::class)
class CalendarPhase1BoundaryCatalogTest {
    @get:Rule
    val compose = createComposeRule()

    private val locale = Locale.ENGLISH
    private val fixedToday = LocalDate.of(2026, 3, 18).toEpochDay()
    private val anchor = LocalDate.of(2026, 3, 21).toEpochDay()
    private val rangeEnd = LocalDate.of(2026, 3, 23).toEpochDay()

    private lateinit var ui: CalendarSampleState
    private lateinit var selection: CalendarSelectionState

    private fun setHarness() {
        compose.setContent {
            MaterialTheme {
                val sampleUi = rememberCalendarSampleState()
                val selectionState = rememberCalendarSelectionState(TypeSelectDay.Range)
                SideEffect {
                    ui = sampleUi
                    selection = selectionState
                }
                Phase1Harness(ui = sampleUi, selection = selectionState)
            }
        }
        compose.waitForIdle()
    }

    private fun selectFixtureRange() {
        compose.runOnIdle {
            ui.showMonth(anchor)
            selection.onDayClick(anchor)
            selection.onDayClick(rangeEnd)
        }
        compose.waitForIdle()
    }

    private fun assertContext(anchorValue: Long, selected: String, calendar: String) {
        compose.onNodeWithText("anchor:$anchorValue").assertExists()
        compose.onNodeWithText("selected:$selected").assertExists()
        compose.onNodeWithText("calendar:$calendar").assertExists()
    }

    private fun monthDayLabel(calendar: SampleCalendar, monthAnchor: Long, epochDay: Long): String =
        sampleMonthData(
            calendar = calendar,
            anchorEpochDay = monthAnchor,
            locale = locale,
            today = LocalDate.ofEpochDay(fixedToday),
        ).days.first { it.epochDay == epochDay }.accessibilityLabel

    @Test
    fun monthWeekAgendaMonthPreserveAnchorRangeAndRecomposition() {
        setHarness()
        selectFixtureRange()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithText("March 2026").assertExists()

        val monthLabel = monthDayLabel(SampleCalendar.Gregorian, anchor, anchor)
        compose.onNodeWithContentDescription(monthLabel, substring = true).assertIsSelected()

        compose.onNodeWithTag("mode-Week").performClick()
        compose.waitForIdle()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        val weekLabel = monthDayLabel(SampleCalendar.Gregorian, anchor, anchor)
        compose.onNodeWithContentDescription(weekLabel, substring = true).assertIsSelected()

        compose.onNodeWithTag("mode-Agenda").performClick()
        compose.waitForIdle()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithText("Agenda: March 2026").assertExists()

        compose.onNodeWithTag("mode-Month").performClick()
        compose.waitForIdle()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithText("March 2026").assertExists()

        compose.onNodeWithTag("recompose").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("tick:1").assertExists()
        compose.onNodeWithText("contentTick:1").assertExists()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithText("March 2026").assertExists()
        compose.onNodeWithContentDescription(monthLabel, substring = true).assertIsSelected()
    }

    @Test
    fun primaryCalendarSwitchResolvesContainingMonthAndSecondaryChangeKeepsContext() {
        setHarness()
        selectFixtureRange()
        compose.runOnIdle { ui.selectCalendar(SampleCalendar.SolarHijriNative) }
        compose.waitForIdle()

        assertContext(
            anchorValue = anchor,
            selected = "$anchor,$rangeEnd",
            calendar = "SolarHijriNative",
        )
        val solarTitle = sampleMonthData(
            SampleCalendar.SolarHijriNative,
            anchor,
            locale,
            today = LocalDate.ofEpochDay(fixedToday),
        ).title
        assertTrue(solarTitle.contains("1405"))
        compose.onNodeWithText(solarTitle).assertExists()
        val solarLabel = monthDayLabel(SampleCalendar.SolarHijriNative, anchor, anchor)
        compose.onNodeWithContentDescription(solarLabel, substring = true).assertIsSelected()

        compose.runOnIdle { ui.secondaryCalendarName = SampleSecondaryCalendar.Hijri.name }
        compose.waitForIdle()
        assertContext(
            anchorValue = anchor,
            selected = "$anchor,$rangeEnd",
            calendar = "SolarHijriNative",
        )
        compose.onNodeWithText("secondary:Hijri").assertExists()
        compose.onNodeWithText(solarTitle).assertExists()
        compose.onNodeWithContentDescription(solarLabel, substring = true).assertIsSelected()
        val secondaryDescription = sampleSecondaryAccessibilityProvider(
            secondary = SampleSecondaryCalendar.Hijri,
            locale = locale,
        )?.invoke(anchor).orEmpty()
        assertTrue(secondaryDescription.isNotBlank())
        compose.onNodeWithContentDescription(secondaryDescription, substring = true).assertExists()

        compose.runOnIdle { ui.selectCalendar(SampleCalendar.Gregorian) }
        compose.waitForIdle()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithText("March 2026").assertExists()
    }

    @Test
    fun chineseLeapMonthRendersAndKeepsRangeAcrossViewModes() {
        val leapStart = ChineseDate(2023, 2, true, 1).toEpochDay()
        val leapAnchor = leapStart + 2
        val leapRangeEnd = leapAnchor + 2
        setHarness()
        compose.runOnIdle {
            ui.showMonth(leapAnchor)
            ui.selectCalendar(SampleCalendar.Chinese)
            selection.onDayClick(leapAnchor)
            selection.onDayClick(leapRangeEnd)
        }
        compose.waitForIdle()

        assertContext(
            anchorValue = leapAnchor,
            selected = "$leapAnchor,$leapRangeEnd",
            calendar = "Chinese",
        )
        compose.onNodeWithText("error:none").assertExists()
        compose.onNodeWithText("2023 Leap 2nd Month").assertExists()
        val leapLabel = monthDayLabel(SampleCalendar.Chinese, leapStart, leapAnchor)
        compose.onNodeWithContentDescription(leapLabel, substring = true).assertIsSelected()

        compose.onNodeWithTag("mode-Agenda").performClick()
        compose.waitForIdle()
        assertContext(
            anchorValue = leapAnchor,
            selected = "$leapAnchor,$leapRangeEnd",
            calendar = "Chinese",
        )
        compose.onNodeWithText("Agenda: 2023 Leap 2nd Month").assertExists()

        compose.onNodeWithTag("mode-Month").performClick()
        compose.waitForIdle()
        assertContext(
            anchorValue = leapAnchor,
            selected = "$leapAnchor,$leapRangeEnd",
            calendar = "Chinese",
        )
        compose.onNodeWithText("2023 Leap 2nd Month").assertExists()
    }

    @Test
    fun distinctHijriProvidersRenderDifferentLabelsWithoutChangingEpochSelection() {
        val epochDay = 19_913L
        val provider = mutableStateOf<HijriDateProvider>(UmmAlQuraHijriDateProvider)
        val ummLabel = hijriAccessibilityLabel(
            epochDay,
            UmmAlQuraHijriDateProvider,
            CalendarLocale.English,
        ).orEmpty()
        val tabularLabel = hijriAccessibilityLabel(
            epochDay,
            TabularHijriDateProvider,
            CalendarLocale.English,
        ).orEmpty()
        assertTrue(ummLabel.isNotBlank())
        assertTrue(tabularLabel.isNotBlank())
        assertNotEquals(ummLabel, tabularLabel)

        lateinit var state: CalendarSelectionState
        compose.setContent {
            MaterialTheme {
                val selectionState = rememberCalendarSelectionState(TypeSelectDay.Single)
                SideEffect { state = selectionState }
                val activeProvider = provider.value
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Text("selected:${selectionState.selection.selectedDays.joinToString(",")}")
                    TextButton(onClick = { provider.value = TabularHijriDateProvider }) {
                        Text("tabular")
                    }
                    TextButton(onClick = { provider.value = UmmAlQuraHijriDateProvider }) {
                        Text("umm")
                    }
                    SampleMonth(
                        calendar = SampleCalendar.Hijri,
                        anchor = epochDay,
                        locale = locale,
                        state = selectionState,
                        previousDays = false,
                        nextDays = false,
                        fixedSixRows = false,
                        hijriProvider = activeProvider,
                        hijriToday = activeProvider.dateForEpochDay(fixedToday),
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { state.onDayClick(epochDay) }
        compose.waitForIdle()
        compose.onNodeWithText("selected:$epochDay").assertExists()
        compose.onNodeWithContentDescription(ummLabel, substring = true).assertIsSelected()

        compose.onNodeWithText("tabular").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("selected:$epochDay").assertExists()
        compose.onNodeWithContentDescription(tabularLabel, substring = true).assertIsSelected()
        compose.onNodeWithContentDescription(ummLabel, substring = true).assertDoesNotExist()

        compose.onNodeWithText("umm").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("selected:$epochDay").assertExists()
        compose.onNodeWithContentDescription(ummLabel, substring = true).assertIsSelected()
    }

    @Test
    fun firstDayOfWeekChangeKeepsRangeSelectionAndAnchor() {
        setHarness()
        selectFixtureRange()
        val label = monthDayLabel(SampleCalendar.Gregorian, anchor, anchor)
        compose.onNodeWithContentDescription(label, substring = true).assertIsSelected()

        val monday = sampleMonthData(
            calendar = SampleCalendar.Gregorian,
            anchorEpochDay = anchor,
            locale = locale,
            today = LocalDate.ofEpochDay(fixedToday),
            firstDayOfWeek = 1,
        )
        val sunday = sampleMonthData(
            calendar = SampleCalendar.Gregorian,
            anchorEpochDay = anchor,
            locale = locale,
            today = LocalDate.ofEpochDay(fixedToday),
            firstDayOfWeek = 7,
        )
        assertNotEquals(monday.weekdayLabels, sunday.weekdayLabels)
        assertNotEquals(monday.firstDayOffset, sunday.firstDayOffset)

        for (firstDay in listOf(1, 7)) {
            compose.runOnIdle { ui.firstDayOfWeek = firstDay }
            compose.waitForIdle()
            assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
            compose.onNodeWithText("March 2026").assertExists()
            compose.onNodeWithContentDescription(label, substring = true).assertIsSelected()
        }

        compose.onNodeWithTag("mode-Week").performClick()
        compose.waitForIdle()
        assertContext(anchorValue = anchor, selected = "$anchor,$rangeEnd", calendar = "Gregorian")
        compose.onNodeWithContentDescription(label, substring = true).assertIsSelected()
    }

    @Composable
    private fun Phase1Harness(ui: CalendarSampleState, selection: CalendarSelectionState) {
        val hijriProvider = UmmAlQuraHijriDateProvider
        val hijriToday = hijriProvider.dateForEpochDay(fixedToday)
        val secondaryLabel = remember(ui.secondaryCalendarName) {
            sampleSecondaryLabelProvider(
                secondary = ui.secondaryCalendar,
                hijriDateProvider = hijriProvider,
                chineseStyle = ui.chineseStyle,
                locale = locale,
            )
        }
        val secondaryAccessibility = remember(ui.secondaryCalendarName) {
            sampleSecondaryAccessibilityProvider(
                secondary = ui.secondaryCalendar,
                hijriDateProvider = hijriProvider,
                chineseStyle = ui.chineseStyle,
                locale = locale,
            )
        }
        var tick by remember { mutableIntStateOf(0) }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row {
                SampleCalendarViewMode.entries.forEach { mode ->
                    TextButton(
                        onClick = { ui.calendarViewModeName = mode.name },
                        modifier = Modifier.testTag("mode-${mode.name}"),
                    ) {
                        Text(mode.label)
                    }
                }
            }
            TextButton(
                onClick = { tick++ },
                modifier = Modifier.testTag("recompose"),
            ) {
                Text("Recompose")
            }
            Text("tick:$tick")
            Text("anchor:${ui.anchor}")
            Text("selected:${selection.selection.selectedDays.joinToString(",")}")
            Text("calendar:${ui.calendarName}")
            Text("secondary:${ui.secondaryCalendarName}")
            Text("error:${ui.error ?: "none"}")

            when (ui.calendarViewMode) {
                SampleCalendarViewMode.Month -> CalendarSampleViewport(
                    calendar = ui.calendar,
                    anchor = ui.anchor,
                    monthCalendar = sampleMonthNavigationCalendar(ui.calendar, ui.chineseGregorianGrid),
                    onVisibleMonthChanged = { ui.showMonth(it) },
                    showModeSelector = false,
                    showWindowLabel = false,
                    forcedMode = SampleDisplayMode.Single,
                    viewportHeight = 320.dp,
                ) { monthAnchor ->
                    Column {
                        SampleMonth(
                            calendar = ui.calendar,
                            anchor = monthAnchor,
                            locale = locale,
                            state = selection,
                            previousDays = false,
                            nextDays = false,
                            fixedSixRows = false,
                            hijriProvider = hijriProvider,
                            hijriToday = hijriToday,
                            firstDayOfWeek = ui.firstDayOfWeekOrNull,
                            chineseStyle = ui.chineseStyle,
                            chineseGregorianGrid = ui.chineseGregorianGrid,
                            secondaryLabel = secondaryLabel,
                            secondaryAccessibilityLabel = secondaryAccessibility,
                        )
                        // Reading tick inside the viewport lambda forces ordinary recomposition.
                        Text("contentTick:$tick")
                    }
                }
                SampleCalendarViewMode.Week -> SampleWeek(
                    calendar = ui.calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = selection,
                    hijriProvider = hijriProvider,
                    hijriToday = hijriToday,
                    showWeekNumbers = false,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabel,
                    secondaryAccessibilityLabel = secondaryAccessibility,
                )
                SampleCalendarViewMode.Agenda -> SampleAgenda(
                    calendar = ui.calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = selection,
                    hijriProvider = hijriProvider,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabel,
                    secondaryAccessibilityLabel = secondaryAccessibility,
                )
                SampleCalendarViewMode.Day -> SampleDayView(
                    anchorEpochDay = selection.selection.selectedDays.firstOrNull() ?: ui.anchor,
                )
            }
        }
    }
}
