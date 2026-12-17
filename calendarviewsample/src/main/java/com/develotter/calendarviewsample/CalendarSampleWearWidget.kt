package com.develotter.calendarviewsample

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.remote.creation.compose.action.RemoteAction
import androidx.compose.remote.creation.compose.action.rememberPendingIntentAction
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteArrangement
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteColumn
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.layout.RemoteRow
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.fillMaxWidth
import androidx.compose.remote.creation.compose.modifier.padding
import androidx.compose.remote.creation.compose.modifier.size
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.remote.creation.compose.state.rdp
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.wear.AssociateWithGlanceWearWidget
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.GlanceWearWidgetService
import androidx.glance.wear.WearWidgetBrush
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.color
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.wear.compose.remote.material3.RemoteText
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData
import java.time.LocalDate

private val WearSurfaceColor = Color(0xFF1C1B1F)
private val WearTitleColor = Color(0xFFE6E1E5)
private val WearWeekdayColor = Color(0xFFCAC4D0)
private val WearDayColor = Color(0xFFE6E1E5)
private val WearTodayContainerColor = Color(0xFFD0BCFF)
private val WearTodayContentColor = Color(0xFF381E72)

/**
 * Wear OS Glance Widget Service for [CalendarSampleWearWidget].
 */
@AssociateWithGlanceWearWidget(CalendarSampleWearWidget::class)
class CalendarSampleWearWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = CalendarSampleWearWidget()
}

/**
 * Wear OS Glance Widget showing the current Gregorian calendar week (`SMALL`)
 * or multi-week calendar grid (`LARGE`) rendered via Remote Compose.
 *
 * The Wear host refreshes the widget when it is shown; the date is computed from
 * [LocalDate.now] on each request.
 */
class CalendarSampleWearWidget : GlanceWearWidget() {

    override suspend fun provideWidgetData(
        context: Context,
        params: WearWidgetParams,
    ): WearWidgetData {
        val todayEpochDay = LocalDate.now().toEpochDay()
        val currentMonth = GregorianYearMonth.fromEpochDay(todayEpochDay)
        val monthData = gregorianMonthData(
            month = currentMonth,
            todayEpochDay = todayEpochDay,
        )
        val isLarge = params.containerType == ContainerInfo.CONTAINER_TYPE_LARGE

        return WearWidgetDocument(
            background = WearWidgetBrush.color(WearSurfaceColor.rc),
        ) {
            val openAppAction = rememberPendingIntentAction { ctx ->
                val intent = Intent(ctx, LauncherActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(LauncherActivity.EXTRA_EPOCH_DAY, todayEpochDay)
                }
                PendingIntent.getActivity(
                    ctx,
                    200,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            }
            WearCalendarWidgetContent(
                monthData = monthData,
                todayEpochDay = todayEpochDay,
                isLarge = isLarge,
                onOpenApp = openAppAction,
            )
        }
    }
}

@RemoteComposable
@Composable
internal fun WearCalendarWidgetContent(
    monthData: CalendarMonthData,
    todayEpochDay: Long,
    isLarge: Boolean,
    onOpenApp: RemoteAction,
) {
    val visibleWeeks = selectVisibleWearWeeks(
        monthData = monthData,
        todayEpochDay = todayEpochDay,
        maxWeeks = if (isLarge) 3 else 1,
    )

    RemoteColumn(
        modifier = RemoteModifier
            .fillMaxSize()
            .clickable(onOpenApp)
            .padding(horizontal = if (isLarge) 10.rdp else 8.rdp, vertical = if (isLarge) 8.rdp else 4.rdp),
        verticalArrangement = RemoteArrangement.Center,
        horizontalAlignment = RemoteAlignment.CenterHorizontally,
    ) {
        RemoteText(
            text = monthData.title.rs,
            color = WearTitleColor.rc,
            modifier = RemoteModifier.padding(bottom = if (isLarge) 6.rdp else 4.rdp),
        )

        RemoteRow(
            modifier = RemoteModifier
                .fillMaxWidth()
                .padding(bottom = 2.rdp),
            horizontalArrangement = RemoteArrangement.SpaceEvenly,
            verticalAlignment = RemoteAlignment.CenterVertically,
        ) {
            for (label in monthData.weekdayLabels) {
                RemoteBox(
                    modifier = RemoteModifier.size(width = 24.rdp, height = 16.rdp),
                    contentAlignment = RemoteAlignment.Center,
                ) {
                    RemoteText(
                        text = label.take(1).rs,
                        color = WearWeekdayColor.rc,
                    )
                }
            }
        }

        for (week in visibleWeeks) {
            RemoteRow(
                modifier = RemoteModifier
                    .fillMaxWidth()
                    .padding(vertical = 1.rdp),
                horizontalArrangement = RemoteArrangement.SpaceEvenly,
                verticalAlignment = RemoteAlignment.CenterVertically,
            ) {
                for (day in week) {
                    val cellBg = if (day?.isToday == true) WearTodayContainerColor else Color.Transparent
                    val textColor = if (day?.isToday == true) WearTodayContentColor else WearDayColor
                    RemoteBox(
                        modifier = RemoteModifier
                            .size(width = 24.rdp, height = if (isLarge) 22.rdp else 20.rdp)
                            .background(cellBg.rc),
                        contentAlignment = RemoteAlignment.Center,
                    ) {
                        if (day != null) {
                            RemoteText(
                                text = day.label.rs,
                                color = textColor.rc,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Selects up to [maxWeeks] full 7-day rows centered around the week containing [todayEpochDay].
 */
internal fun selectVisibleWearWeeks(
    monthData: CalendarMonthData,
    todayEpochDay: Long,
    maxWeeks: Int,
): List<List<CalendarDayCell?>> {
    require(maxWeeks > 0) { "maxWeeks must be positive" }
    val allCells = buildList<CalendarDayCell?> {
        repeat(monthData.firstDayOffset) { add(null) }
        addAll(monthData.days)
        while (size % 7 != 0) add(null)
    }
    val weeks = allCells.chunked(7)
    if (weeks.size <= maxWeeks) return weeks

    val todayWeekIndex = weeks.indexOfFirst { row ->
        row.any { cell -> cell?.epochDay == todayEpochDay || cell?.isToday == true }
    }.coerceAtLeast(0)

    val half = maxWeeks / 2
    val start = (todayWeekIndex - half).coerceIn(0, weeks.size - maxWeeks)
    return weeks.subList(start, start + maxWeeks)
}
