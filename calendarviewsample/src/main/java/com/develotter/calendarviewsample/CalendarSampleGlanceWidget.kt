package com.develotter.calendarviewsample

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.glance.GlanceCalendarMonthGrid
import com.develotter.calendarview.glance.GlanceCalendarWidget
import java.time.LocalDate

/**
 * Sample Glance Home Screen Widget showing a live Gregorian calendar month grid.
 *
 * The widget refreshes every 30 minutes; the date is computed from [LocalDate.now] on each update.
 */
class CalendarSampleGlanceWidget : GlanceCalendarWidget() {

    @Composable
    override fun Content(context: Context, glanceId: GlanceId) {
        val todayEpochDay = LocalDate.now().toEpochDay()
        val currentMonth = GregorianYearMonth.fromEpochDay(todayEpochDay)
        val monthData = gregorianMonthData(
            month = currentMonth,
            todayEpochDay = todayEpochDay,
        )

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(16.dp)
                .background(GlanceTheme.colors.widgetBackground)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlanceCalendarMonthGrid(
                monthData = monthData,
                fixedSixRows = true,
                todayDescription = context.getString(R.string.calendar_widget_today),
                onDayClick = { epochDay ->
                    actionStartActivity(
                        Intent(context, LauncherActivity::class.java).apply {
                            putExtra(LauncherActivity.EXTRA_EPOCH_DAY, epochDay)
                        },
                    )
                },
            )
        }
    }
}

class CalendarSampleGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceCalendarWidget = CalendarSampleGlanceWidget()
}
