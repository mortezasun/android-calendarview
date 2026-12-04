package com.develotter.calendarview.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Device/emulator tests for [CalendarDayView] rendering, overlap layout, clipping, and clicks. */
class CalendarDayViewComposeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rendersHoursOverlappingEventsAndDispatchesClicks() {
        val events = listOf(
            CalendarDayEvent("early", 7 * 60, 7 * 60 + 30, "Hidden early"),
            CalendarDayEvent("a", 9 * 60, 10 * 60 + 30, "Design review"),
            CalendarDayEvent("b", 9 * 60 + 30, 11 * 60, "Pairing session"),
            CalendarDayEvent("late", 20 * 60, 21 * 60, "Hidden late"),
        )
        var clickedId: String? = null

        compose.setContent {
            MaterialTheme {
                CalendarDayView(
                    events = events,
                    hourLabel = { hour -> "%02d:00".format(hour) },
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                    firstHour = 8,
                    lastHour = 18,
                    nowMinute = 10 * 60,
                    onEventClick = { clickedId = it.id },
                )
            }
        }

        compose.onNodeWithText("08:00").assertIsDisplayed()
        compose.onNodeWithText("Design review").assertIsDisplayed()
        compose.onNodeWithText("Pairing session").assertIsDisplayed()
        compose.onNodeWithText("Hidden early").assertDoesNotExist()
        compose.onNodeWithText("Hidden late").assertDoesNotExist()

        compose.onNodeWithText("Pairing session").performClick()
        compose.runOnIdle {
            assertEquals("b", clickedId)
        }
    }
}
