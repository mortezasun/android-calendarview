package com.develotter.calendarview.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Device/emulator tests for [CalendarMonthPicker] and [HeatmapLegend]. */
class CalendarMonthPickerAndLegendComposeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun monthPickerStepsYearsAndReportsMonthSelection() {
        var displayedYear by mutableIntStateOf(2026)
        var pickedYear = -1
        var pickedMonth = -1

        compose.setContent {
            MaterialTheme {
                CalendarMonthPicker(
                    yearRange = 2020..2030,
                    selectedYear = displayedYear,
                    selectedMonth = 3,
                    onMonthSelected = { year, month ->
                        pickedYear = year
                        pickedMonth = month
                    },
                    onYearChange = { displayedYear = it },
                    monthLabel = { month -> Text("M$month") },
                    previousYearContentDescription = "Previous year",
                    nextYearContentDescription = "Next year",
                )
            }
        }

        compose.onNodeWithText("2026").assertIsDisplayed()
        compose.onNodeWithContentDescription("Next year").performClick()
        compose.onNodeWithText("2027").assertIsDisplayed()
        compose.onNodeWithText("M9").performClick()

        compose.runOnIdle {
            assertEquals(2027, pickedYear)
            assertEquals(9, pickedMonth)
        }
    }

    @Test
    fun heatmapLegendRendersAllBucketLabelsAndDescriptions() {
        val buckets = HeatmapBuckets(listOf(0.25f, 0.5f, 0.75f))
        compose.setContent {
            MaterialTheme {
                HeatmapLegend(
                    buckets = buckets,
                    label = { bucket -> Text("Bucket $bucket") },
                    contentDescription = { bucket -> "Level ${bucket + 1}" },
                )
            }
        }

        for (bucket in 0 until buckets.bucketCount) {
            compose.onNodeWithText("Bucket $bucket").assertIsDisplayed()
            compose.onNodeWithContentDescription("Level ${bucket + 1}").assertExists()
        }
    }
}
