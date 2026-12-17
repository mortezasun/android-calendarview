package com.develotter.calendarview.glance

import android.graphics.Bitmap
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlanceCalendarHelpersTest {

    private data class TestMonthData(
        override val title: String = "December 2026",
        override val weekdayLabels: List<String> = listOf("M", "T", "W", "T", "F", "S", "S"),
        override val firstDayOffset: Int = 1,
        override val days: List<CalendarDayCell> = (1..31).map { day ->
            CalendarDayCell(
                epochDay = 20_787L + day,
                label = day.toString(),
                accessibilityLabel = "December $day, 2026",
                isToday = day == 10,
            )
        },
    ) : CalendarMonthData

    @Test
    fun buildGlanceMonthRows_padsLeadingAndTrailingCellsToFullWeeks() {
        val rows = buildGlanceMonthRows(TestMonthData(firstDayOffset = 1))
        assertEquals(5, rows.size)
        assertTrue(rows.all { it.size == 7 })
        assertNull(rows.first()[0])
        assertEquals("1", rows.first()[1]?.label)
        assertEquals("31", rows.last()[3]?.label)
        assertNull(rows.last()[4])
        assertNull(rows.last()[6])
    }

    @Test
    fun buildGlanceMonthRows_fixedSixRowsPadsToSixRows() {
        val rows = buildGlanceMonthRows(TestMonthData(firstDayOffset = 1), fixedSixRows = true)
        assertEquals(6, rows.size)
        assertTrue(rows.all { it.size == 7 })
        assertTrue(rows.last().all { it == null })
    }

    @Test(expected = IllegalArgumentException::class)
    fun buildGlanceMonthRows_rejectsWrongWeekdayCount() {
        buildGlanceMonthRows(TestMonthData(weekdayLabels = listOf("M", "T", "W")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun buildGlanceMonthRows_rejectsInvalidFirstDayOffset() {
        buildGlanceMonthRows(TestMonthData(firstDayOffset = 7))
    }

    @Test
    fun bytesPerPixelFor_mapsKnownBitmapConfigs() {
        assertEquals(1L, WidgetBitmapUtils.bytesPerPixelFor(Bitmap.Config.ALPHA_8))
        assertEquals(2L, WidgetBitmapUtils.bytesPerPixelFor(Bitmap.Config.RGB_565))
        assertEquals(4L, WidgetBitmapUtils.bytesPerPixelFor(Bitmap.Config.ARGB_8888))
        assertEquals(8L, WidgetBitmapUtils.bytesPerPixelFor(Bitmap.Config.RGBA_F16))
        assertEquals(4L, WidgetBitmapUtils.bytesPerPixelFor(null))
    }

    @Test
    fun computeSampleSize_downsamplesLargeImagesAndEnforcesMemoryCap() {
        val dimensionSample = WidgetBitmapUtils.computeSampleSize(
            sourceWidth = 2000,
            sourceHeight = 1000,
            targetWidthPx = 500,
            targetHeightPx = 250,
            bytesPerPixel = 2L,
            perImageCapBytes = 10_000_000L,
        )
        assertEquals(4, dimensionSample)

        val capSample = WidgetBitmapUtils.computeSampleSize(
            sourceWidth = 2000,
            sourceHeight = 2000,
            targetWidthPx = 2000,
            targetHeightPx = 2000,
            bytesPerPixel = 4L,
            perImageCapBytes = 1_000_000L,
        )
        assertEquals(4, capSample)
        assertTrue((2000L / capSample) * (2000L / capSample) * 4L <= 1_000_000L)
    }

    @Test
    fun computeSampleSize_downsamplesWideBannerExceedingTwiceTargetWidth() {
        val sample = WidgetBitmapUtils.computeSampleSize(
            sourceWidth = 2400,
            sourceHeight = 200,
            targetWidthPx = 400,
            targetHeightPx = 200,
            bytesPerPixel = 2L,
            perImageCapBytes = 10_000_000L,
        )
        assertEquals(4, sample)
    }
}
