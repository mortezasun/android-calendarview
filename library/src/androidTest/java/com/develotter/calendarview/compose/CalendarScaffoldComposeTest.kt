package com.develotter.calendarview.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.selection.CalendarSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Device tests for the public controlled scaffold and visible-window callback. */
class CalendarScaffoldComposeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun syntheticMonth(startEpochDay: Long, title: String = "Month"): CalendarMonthData =
        object : CalendarMonthData {
            override val title: String = title
            override val weekdayLabels: List<String> =
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            override val firstDayOffset: Int = 0
            override val days: List<CalendarDayCell> = (0 until 30).map { index ->
                CalendarDayCell(
                    epochDay = startEpochDay + index,
                    label = "${index + 1}",
                    accessibilityLabel = "Day ${index + 1}",
                )
            }
        }

    private val monthData = syntheticMonth(20_000L)
    private val nextMonthData = syntheticMonth(20_030L, title = "Next month")

    @Test
    fun scaffoldPlacesAgendaBesideOnWideAndBelowOnCompactAndReportsClicks() {
        var width by mutableStateOf(1000.dp)
        val clicks = mutableListOf<Long>()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f)) {
                MaterialTheme {
                    Box(Modifier.requiredSize(width, 900.dp)) {
                        CalendarScaffold(
                            data = monthData,
                            selection = CalendarSelection.empty(TypeSelectDay.Single),
                            onDayClick = { epochDay -> clicks += epochDay },
                            modifier = Modifier.fillMaxSize(),
                            monthModifier = Modifier.testTag("scaffold-month"),
                            agendaContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(80.dp)
                                        .testTag("scaffold-agenda"),
                                ) {
                                    Text("Agenda content")
                                }
                            },
                        )
                    }
                }
            }
        }
        compose.waitForIdle()

        val wideMonth = compose.onNodeWithTag("scaffold-month").getUnclippedBoundsInRoot()
        val wideAgenda = compose.onNodeWithTag("scaffold-agenda").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected agenda beside calendar at 1000dp: month=$wideMonth agenda=$wideAgenda",
            wideMonth.right <= wideAgenda.left,
        )
        compose.onNodeWithContentDescription("Day 1").performClick()
        compose.runOnIdle { assertEquals(listOf(20_000L), clicks) }

        compose.runOnIdle { width = 360.dp }
        compose.waitForIdle()
        val narrowMonth = compose.onNodeWithTag("scaffold-month").getUnclippedBoundsInRoot()
        val narrowAgenda = compose.onNodeWithTag("scaffold-agenda").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected agenda below calendar at 360dp: month=$narrowMonth agenda=$narrowAgenda",
            narrowAgenda.top >= narrowMonth.bottom,
        )
        compose.onNodeWithText("Agenda content").assertExists()
    }

    @Test
    fun scaffoldReportsVisibleWindowOnceAndAgainOnlyWhenMonthChanges() {
        val windows = mutableListOf<CalendarVisibleDateWindow>()
        var tick by mutableStateOf(0)
        var data by mutableStateOf(monthData)
        compose.setContent {
            MaterialTheme {
                Column {
                    Text("tick:$tick")
                    CalendarScaffold(
                        data = data,
                        selection = CalendarSelection.empty(TypeSelectDay.Single),
                        onDayClick = {},
                        onVisibleWindowChange = { window -> windows += window },
                    )
                }
            }
        }
        compose.waitForIdle()
        assertEquals(listOf(CalendarVisibleDateWindow(20_000L, 20_029L)), windows)

        // Recomposition creates a fresh callback lambda but the rendered window is unchanged.
        compose.runOnIdle { tick += 1 }
        compose.waitForIdle()
        compose.onNodeWithText("tick:1").assertExists()
        assertEquals(1, windows.size)

        compose.runOnIdle { data = nextMonthData }
        compose.waitForIdle()
        assertEquals(2, windows.size)
        assertEquals(CalendarVisibleDateWindow(20_030L, 20_059L), windows.last())
    }

    @Test
    fun gridReportsAdjacentWindowAndStaysUsableWithoutScaffold() {
        val windows = mutableListOf<CalendarVisibleDateWindow>()
        var tick by mutableStateOf(0)
        compose.setContent {
            MaterialTheme {
                Column {
                    Text("tick:$tick")
                    CalendarMonthGrid(
                        data = monthData,
                        selection = CalendarSelection.empty(TypeSelectDay.Single),
                        onDayClick = {},
                        showNextMonthDays = true,
                        adjacentDayProvider = { epochDay ->
                            CalendarDayCell(
                                epochDay = epochDay,
                                label = "Next",
                                accessibilityLabel = "Next day $epochDay",
                            )
                        },
                        onVisibleWindowChange = { window -> windows += window },
                    )
                }
            }
        }
        compose.waitForIdle()
        // 30 days in five rows leave five trailing adjacent cells (epoch 20030..20034).
        assertEquals(listOf(CalendarVisibleDateWindow(20_000L, 20_034L)), windows)
        compose.runOnIdle { tick += 1 }
        compose.waitForIdle()
        assertEquals(1, windows.size)
        compose.onNodeWithContentDescription("Next day 20034").assertExists()
    }
}
