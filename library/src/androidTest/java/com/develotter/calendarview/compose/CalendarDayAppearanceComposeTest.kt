package com.develotter.calendarview.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.develotter.calendarview.enums.TypeSelectDay
import org.junit.Rule
import org.junit.Test

/** Device/emulator tests for [calendarDayContent] and [calendarWeekendAppearance]. */
class CalendarDayAppearanceComposeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun weekendAppearanceRendersLabelsAndPreservesSelectionOnClick() {
        // 2026-12-05 is Saturday (epochDay = 20792), 2026-12-06 is Sunday (20793), 2026-12-07 is Monday (20794).
        val days = listOf(
            CalendarDayCell(20792L, "5", "Saturday 5 December 2026"),
            CalendarDayCell(20793L, "6", "Sunday 6 December 2026"),
            CalendarDayCell(20794L, "7", "Monday 7 December 2026"),
        )
        compose.setContent {
            MaterialTheme {
                val state = rememberCalendarSelectionState(TypeSelectDay.Single)
                CalendarMonthGrid(
                    title = "December 2026",
                    weekdayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                    firstDayOffset = 5,
                    days = days,
                    selection = state.selection,
                    onDayClick = state::onDayClick,
                    dayContent = calendarDayContent(
                        calendarWeekendAppearance(
                            CalendarDayAppearance(
                                containerColor = Color(0xFFE0E0E0),
                                contentColor = Color(0xFF1A237E),
                                bold = true,
                            ),
                        ),
                    ),
                )
            }
        }

        compose.onNodeWithText("5").assertIsDisplayed()
        compose.onNodeWithText("6").assertIsDisplayed()
        compose.onNodeWithText("7").assertIsDisplayed()

        val saturday = compose.onNodeWithContentDescription("Saturday 5 December 2026")
        saturday.performClick()
        saturday.assertIsSelected()
    }
}
