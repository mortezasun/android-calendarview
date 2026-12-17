package com.develotter.calendarview.glance

import androidx.compose.runtime.Composable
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
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData

/**
 * A Glance-based 7-column calendar month grid layout for Android Home Screen AppWidgets.
 *
 * Renders the month title, weekday header row, and 7-column day cell grid using
 * Jetpack Glance primitives ([Column], [Row], [Text], [Box]).
 *
 * The default colors read [GlanceTheme.colors]; call this composable inside [GlanceTheme]
 * (the [GlanceCalendarWidget] base class does this). Today is drawn as a filled primary pill;
 * the Compose grid uses a border instead.
 *
 * @param monthData The calendar month data snapshot to render.
 * @param modifier Glance modifier to apply to the root container.
 * @param titleColor Color provider for the month title text.
 * @param headerColor Color provider for the weekday header labels.
 * @param dayColor Color provider for enabled day numbers.
 * @param disabledDayColor Color provider for disabled day numbers.
 * @param todayColor Color provider for the current day number text.
 * @param todayBackgroundColor Background highlight for the current day cell.
 * @param fixedSixRows When true, always renders six week rows with the same cell slot height so
 *   the widget height stays stable.
 * @param todayDescription Localized "Today" label appended to today's accessibility description.
 * @param cellSlotHeight Height of every day cell slot, including empty padding cells. The default
 *   48dp meets the project touch-target rule.
 * @param onDayClick Builds the action for an enabled day cell. The lambda runs during composition;
 *   the returned action is triggered on tap.
 */
@Composable
fun GlanceCalendarMonthGrid(
    monthData: CalendarMonthData,
    modifier: GlanceModifier = GlanceModifier,
    titleColor: ColorProvider = GlanceTheme.colors.onSurface,
    headerColor: ColorProvider = GlanceTheme.colors.onSurfaceVariant,
    dayColor: ColorProvider = GlanceTheme.colors.onSurface,
    disabledDayColor: ColorProvider = GlanceTheme.colors.outline,
    todayColor: ColorProvider = GlanceTheme.colors.onPrimary,
    todayBackgroundColor: ColorProvider = GlanceTheme.colors.primary,
    fixedSixRows: Boolean = false,
    todayDescription: String? = null,
    cellSlotHeight: Dp = 48.dp,
    onDayClick: ((epochDay: Long) -> Action)? = null,
) {
    val rows = buildGlanceMonthRows(monthData, fixedSixRows)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (monthData.title.isNotEmpty()) {
            Text(
                text = monthData.title,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = titleColor,
                ),
                modifier = GlanceModifier.padding(bottom = 8.dp),
            )
        }

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            monthData.weekdayLabels.forEach { label ->
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = headerColor,
                        ),
                    )
                }
            }
        }

        rows.forEach { weekCells ->
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (col in 0 until 7) {
                    val cell = weekCells.getOrNull(col)
                    GlanceDayCell(
                        cell = cell,
                        modifier = GlanceModifier.defaultWeight(),
                        cellSlotHeight = cellSlotHeight,
                        dayColor = dayColor,
                        disabledDayColor = disabledDayColor,
                        todayColor = todayColor,
                        todayBackgroundColor = todayBackgroundColor,
                        todayDescription = todayDescription,
                        onDayClick = onDayClick,
                    )
                }
            }
        }
    }
}

/** Builds full seven-column rows and optionally pads to six rows. */
internal fun buildGlanceMonthRows(
    monthData: CalendarMonthData,
    fixedSixRows: Boolean = false,
): List<List<CalendarDayCell?>> {
    require(monthData.weekdayLabels.size == 7) { "Exactly seven weekday labels are required" }
    require(monthData.firstDayOffset in 0..6) { "firstDayOffset must be in 0..6" }
    require(monthData.days.size in 1..31) { "A month must contain 1..31 days" }
    require(
        monthData.days.zipWithNext().all { (a, b) ->
            a.epochDay != Long.MAX_VALUE && b.epochDay == a.epochDay + 1
        },
    ) {
        "Current-month days must have consecutive chronological identities"
    }
    val allCells = buildList<CalendarDayCell?> {
        repeat(monthData.firstDayOffset) { add(null) }
        addAll(monthData.days)
        while (size % 7 != 0) add(null)
    }
    val rows = allCells.chunked(7).toMutableList()
    if (fixedSixRows) {
        while (rows.size < 6) rows.add(List(7) { null })
    }
    return rows
}

@Composable
private fun GlanceDayCell(
    cell: CalendarDayCell?,
    modifier: GlanceModifier = GlanceModifier,
    cellSlotHeight: Dp,
    dayColor: ColorProvider,
    disabledDayColor: ColorProvider,
    todayColor: ColorProvider,
    todayBackgroundColor: ColorProvider,
    todayDescription: String?,
    onDayClick: ((epochDay: Long) -> Action)? = null,
) {
    if (cell == null) {
        Box(modifier = modifier.height(cellSlotHeight)) {}
        return
    }

    val description = buildString {
        append(cell.accessibilityLabel)
        if (cell.isToday && todayDescription != null) {
            if (isNotEmpty()) append(", ")
            append(todayDescription)
        }
    }

    var cellModifier = modifier
        .height(cellSlotHeight)
        .semantics {
            contentDescription = description
        }
    if (cell.enabled && (onDayClick != null)) {
        cellModifier = cellModifier.clickable(onDayClick(cell.epochDay))
    }

    val textColor = when {
        !cell.enabled -> disabledDayColor
        cell.isToday -> todayColor
        else -> dayColor
    }

    Box(
        modifier = cellModifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = if (cell.isToday && cell.enabled) {
                GlanceModifier
                    .cornerRadius(8.dp)
                    .background(todayBackgroundColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            } else {
                GlanceModifier.padding(horizontal = 8.dp, vertical = 4.dp)
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = cell.label,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = if (cell.isToday && cell.enabled) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = textColor,
                ),
            )
        }
    }
}
