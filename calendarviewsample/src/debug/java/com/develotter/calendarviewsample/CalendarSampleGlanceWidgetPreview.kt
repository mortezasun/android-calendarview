package com.develotter.calendarviewsample

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.layout.width
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.glance.GlanceCalendarMonthGrid
import java.time.LocalDate

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview
@Composable
private fun CalendarSampleGlanceWidgetPreview() {
    val todayEpochDay = LocalDate.now().toEpochDay()
    GlanceTheme {
        GlanceCalendarMonthGrid(
            monthData = gregorianMonthData(
                month = GregorianYearMonth.fromEpochDay(todayEpochDay),
                todayEpochDay = todayEpochDay,
            ),
            modifier = GlanceModifier.width(336.dp),
            fixedSixRows = true,
            todayDescription = "Today",
        )
    }
}
