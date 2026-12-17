package com.develotter.calendarview.glance

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.develotter.calendarview.compose.HeatmapDayData
import com.develotter.calendarview.compose.HeatmapMonthData

/**
 * A Glance-based activity heatmap renderer for Android Home Screen AppWidgets.
 *
 * Renders activity intensities as a 7-column grid of Glance squares with customizable
 * intensity color mapping. Click handling and accessibility semantics live on each cell's
 * full-width outer slot rather than the visual square so small squares remain easy to tap.
 *
 * The default colors read [GlanceTheme.colors]; call this composable inside [GlanceTheme]
 * (the [GlanceCalendarWidget] base class does this).
 *
 * @param heatmapData The heatmap month data snapshot to render.
 * @param colorForIntensity Maps normalized intensity (`0.0f..1.0f`) to cell fill color.
 * @param modifier Glance modifier to apply to the root container.
 * @param titleColor Color provider for the heatmap title.
 * @param headerColor Color provider for weekday header labels.
 * @param emptyColor Fill color for zero-intensity enabled heatmap cells.
 * @param disabledColor Fill color for disabled heatmap cells.
 * @param todayBorderColor Highlight ring color drawn around today's cell.
 * @param cellSize Drawn visual size of each heatmap square.
 * @param cellSlotHeight Minimum interactive row slot height for each cell. Defaults to 48dp to
 *   meet the minimum touch target; pass a smaller value only when the widget cannot fit it.
 * @param onCellClick Action triggered when an enabled heatmap cell is tapped.
 */
@Composable
fun GlanceCalendarHeatmap(
    heatmapData: HeatmapMonthData,
    colorForIntensity: (Float) -> Color,
    modifier: GlanceModifier = GlanceModifier,
    titleColor: ColorProvider = GlanceTheme.colors.onSurface,
    headerColor: ColorProvider = GlanceTheme.colors.onSurfaceVariant,
    emptyColor: ColorProvider = GlanceTheme.colors.surfaceVariant,
    disabledColor: ColorProvider = GlanceTheme.colors.outline,
    todayBorderColor: ColorProvider = GlanceTheme.colors.primary,
    cellSize: Dp = 16.dp,
    cellSlotHeight: Dp = 48.dp,
    onCellClick: ((epochDay: Long) -> Action)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (heatmapData.title.isNotEmpty()) {
            Text(
                text = heatmapData.title,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = titleColor,
                ),
                modifier = GlanceModifier.padding(bottom = 6.dp),
            )
        }

        if (heatmapData.weekdayLabels.size == 7) {
            Row(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp)) {
                heatmapData.weekdayLabels.forEach { label ->
                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                color = headerColor,
                            ),
                        )
                    }
                }
            }
        }

        heatmapData.weeks.forEach { week ->
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (col in 0 until 7) {
                    val dayData = week.getOrNull(col)
                    GlanceHeatmapCell(
                        dayData = dayData,
                        title = heatmapData.title,
                        modifier = GlanceModifier.defaultWeight(),
                        colorForIntensity = colorForIntensity,
                        emptyColor = emptyColor,
                        disabledColor = disabledColor,
                        todayBorderColor = todayBorderColor,
                        cellSize = cellSize,
                        cellSlotHeight = cellSlotHeight,
                        onCellClick = onCellClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun GlanceHeatmapCell(
    dayData: HeatmapDayData?,
    title: String,
    modifier: GlanceModifier = GlanceModifier,
    colorForIntensity: (Float) -> Color,
    emptyColor: ColorProvider,
    disabledColor: ColorProvider,
    todayBorderColor: ColorProvider,
    cellSize: Dp,
    cellSlotHeight: Dp,
    onCellClick: ((epochDay: Long) -> Action)? = null,
) {
    if (dayData == null) {
        Box(modifier = modifier.height(cellSlotHeight)) {}
        return
    }

    val description = if (title.isNotEmpty()) "$title, ${dayData.label}" else dayData.label
    var slotModifier = modifier
        .height(cellSlotHeight)
        .semantics {
            contentDescription = description
        }

    if (dayData.enabled && (onCellClick != null)) {
        slotModifier = slotModifier.clickable(onCellClick(dayData.epochDay))
    }

    val squareBaseModifier = GlanceModifier
        .size(cellSize)
        .cornerRadius(4.dp)

    val squareModifier = when {
        !dayData.enabled -> squareBaseModifier.background(disabledColor)
        dayData.intensity > 0f -> squareBaseModifier.background(colorForIntensity(dayData.intensity))
        else -> squareBaseModifier.background(emptyColor)
    }

    Box(
        modifier = slotModifier,
        contentAlignment = Alignment.Center,
    ) {
        if (dayData.isToday && dayData.enabled) {
            Box(
                modifier = GlanceModifier
                    .size(cellSize + 4.dp)
                    .cornerRadius(6.dp)
                    .background(todayBorderColor),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = squareModifier) {}
            }
        } else {
            Box(modifier = squareModifier) {}
        }
    }
}
