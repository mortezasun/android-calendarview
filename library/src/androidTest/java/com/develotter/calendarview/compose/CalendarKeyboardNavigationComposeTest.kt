package com.develotter.calendarview.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isNotFocusable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.LayoutDirection
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.selection.CalendarSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Phase 1 keyboard and focus regression tests for opt-in grid navigation.
 * Focus is view-local state; selection stays in the caller's immutable value.
 */
class CalendarKeyboardNavigationComposeTest {
    @get:Rule
    val compose = createComposeRule(ComposeUiTestConfig(inputMode = InputMode.Keyboard))

    private val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    private fun cells(vararg disabled: Int): List<CalendarDayCell> = (1..7).map { day ->
        CalendarDayCell(
            epochDay = 100L + day - 1,
            label = "$day",
            accessibilityLabel = "Day $day",
            enabled = day !in disabled,
        )
    }

    @Test
    fun arrowEnterAndSpaceReportFocusedDaysWithoutOwningSelection() {
        val clicks = mutableListOf<Long>()
        val steps = mutableListOf<Int>()
        val selection = CalendarSelection.empty(TypeSelectDay.Single)
        compose.setContent {
            KeyboardGrid(
                days = cells(),
                selection = selection,
                onClick = { clicks += it },
                onMonthStep = { steps += it },
            )
        }

        val day1 = compose.onNodeWithContentDescription("Day 1")
        day1.requestFocus()
        compose.waitForIdle()
        day1.assertIsFocused()
        day1.performKeyInput { pressKey(Key.DirectionRight) }
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Day 2").assertIsFocused()
        compose.onNodeWithContentDescription("Day 2").assertIsNotSelected()
        compose.runOnIdle {
            assertEquals(listOf(101L), clicks)
            assertTrue(steps.isEmpty())
        }

        compose.onNodeWithContentDescription("Day 2").performKeyInput { pressKey(Key.Enter) }
        compose.onNodeWithContentDescription("Day 2").performKeyInput { pressKey(Key.Spacebar) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 2").assertIsNotSelected()
        compose.runOnIdle {
            assertEquals(listOf(101L, 101L, 101L), clicks)
            assertTrue(steps.isEmpty())
        }
    }

    @Test
    fun ordinaryRecompositionKeepsFocusedDayAndCallerSelection() {
        val clicks = mutableListOf<Long>()
        var tick by mutableStateOf(0)
        compose.setContent {
            KeyboardGrid(
                days = cells(),
                selection = CalendarSelection.empty(TypeSelectDay.Single),
                onClick = { clicks += it },
                onMonthStep = {},
                tick = tick,
            )
        }

        compose.onNodeWithContentDescription("Day 1").requestFocus()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 1").performKeyInput { pressKey(Key.DirectionRight) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 2").assertIsFocused()

        compose.runOnIdle { tick += 1 }
        compose.waitForIdle()
        compose.onNodeWithText("tick:1").assertExists()
        compose.onNodeWithContentDescription("Day 2").assertIsFocused()

        compose.onNodeWithContentDescription("Day 2").performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(listOf(101L, 101L), clicks) }
    }

    @Test
    fun disabledDayRejectsTouchAndBlocksArrowFocus() {
        val clicks = mutableListOf<Long>()
        val steps = mutableListOf<Int>()
        compose.setContent {
            KeyboardGrid(
                days = cells(2),
                selection = CalendarSelection.empty(TypeSelectDay.Single),
                onClick = { clicks += it },
                onMonthStep = { steps += it },
            )
        }

        compose.onNodeWithContentDescription("Day 2").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Day 2").performTouchInput { click() }
        compose.waitForIdle()
        compose.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertTrue(steps.isEmpty())
        }

        compose.onNodeWithContentDescription("Day 1").requestFocus()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 1").performKeyInput { pressKey(Key.DirectionRight) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 1").assertIsFocused()
        compose.onNodeWithContentDescription("Day 2").assert(isNotFocusable())
        compose.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertTrue(steps.isEmpty())
        }

        compose.onNodeWithContentDescription("Day 3").requestFocus()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 3").performKeyInput { pressKey(Key.DirectionLeft) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 3").assertIsFocused()
        compose.runOnIdle { assertTrue(clicks.isEmpty()) }

        compose.onNodeWithContentDescription("Day 3").performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(listOf(102L), clicks) }
    }

    @Test
    fun edgeArrowsAndPageKeysRequestMonthStepsWithoutSelecting() {
        val clicks = mutableListOf<Long>()
        val steps = mutableListOf<Int>()
        compose.setContent {
            KeyboardGrid(
                days = cells(),
                selection = CalendarSelection.empty(TypeSelectDay.Single),
                onClick = { clicks += it },
                onMonthStep = { steps += it },
            )
        }

        val day7 = compose.onNodeWithContentDescription("Day 7")
        day7.requestFocus()
        compose.waitForIdle()
        day7.performKeyInput { pressKey(Key.DirectionRight) }
        day7.performKeyInput { pressKey(Key.PageUp) }
        day7.performKeyInput { pressKey(Key.PageDown) }
        compose.waitForIdle()

        day7.assertIsFocused()
        compose.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertEquals(listOf(1, -1, 1), steps)
        }

        day7.performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(listOf(106L), clicks) }
    }

    @Test
    fun rtlHorizontalArrowsFollowVisualOrder() {
        val clicks = mutableListOf<Long>()
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KeyboardGrid(
                    days = cells(),
                    selection = CalendarSelection.empty(TypeSelectDay.Single),
                    onClick = { clicks += it },
                    onMonthStep = {},
                )
            }
        }

        val day2 = compose.onNodeWithContentDescription("Day 2")
        day2.requestFocus()
        compose.waitForIdle()
        day2.performKeyInput { pressKey(Key.DirectionLeft) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 3").assertIsFocused()

        compose.onNodeWithContentDescription("Day 3").performKeyInput { pressKey(Key.DirectionRight) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Day 2").assertIsFocused()
        compose.runOnIdle { assertEquals(listOf(102L, 101L), clicks) }
    }

    @Composable
    private fun KeyboardGrid(
        days: List<CalendarDayCell>,
        selection: CalendarSelection,
        onClick: (Long) -> Unit,
        onMonthStep: (Int) -> Unit,
        tick: Int = 0,
    ) {
        MaterialTheme {
            Column {
                Text("tick:$tick")
                CalendarMonthGrid(
                    title = "Keyboard test",
                    weekdayLabels = weekdays,
                    firstDayOffset = 0,
                    days = days,
                    selection = selection,
                    onDayClick = onClick,
                    keyboardNavigation = true,
                    onMonthStep = onMonthStep,
                )
            }
        }
    }
}
