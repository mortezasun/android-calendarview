package com.develotter.calendarview.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.selection.CalendarSelection

/**
 * Controlled composition of one month grid and an optional agenda pane.
 *
 * The scaffold removes the repeated adaptive pane layout from booking-style screens. It owns no
 * selection, navigation anchor, calendar choice or data: the caller passes the engine-built
 * [CalendarMonthData], the current [selection], the click policy in [onDayClick] and the month
 * policy in [onMonthStep]. Marker, reason, content and locale policy stay caller-owned through
 * the existing [CalendarMonthGrid] slots. The agenda pane is a caller slot, so
 * [CalendarAgenda] (or any other bounded agenda content) remains independently usable.
 *
 * When [agendaContent] is null the month grid fills the available width. With agenda content,
 * the panes stack vertically below [expandedMinWidth] and sit side by side at or above it.
 * [calendarWeight] is the calendar pane's share of the row width; the agenda pane gets the rest.
 * The threshold follows available width, not a device class, and the host keeps state across
 * resizes. Pane placement uses the ambient layout direction, including right-to-left layouts.
 *
 * [onVisibleWindowChange] is forwarded to [CalendarMonthGrid], which reports
 * [CalendarVisibleDateWindow] once when the rendered interval changes. Repeated recomposition
 * with the same window does not emit again, and the callback never writes scroll or month state
 * back into the UI. Prefetch and response guarding remain caller concerns; the
 * [calendarVisibleDateWindow] helpers cover paged and multi-month layouts.
 *
 * For week numbers, custom weekday cells or a separate month-header layout, use
 * [CalendarMonthGrid] directly; the scaffold does not replace the low-level primitives.
 */
@Composable
fun CalendarScaffold(
    data: CalendarMonthData,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    monthModifier: Modifier = Modifier,
    agendaContent: (@Composable () -> Unit)? = null,
    onMonthStep: ((Int) -> Unit)? = null,
    onVisibleWindowChange: ((CalendarVisibleDateWindow) -> Unit)? = null,
    expandedMinWidth: Dp = 720.dp,
    calendarWeight: Float = 0.55f,
    paneSpacing: Dp = 12.dp,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    fixedSixRows: Boolean = false,
    todayDescription: String? = null,
    todayBorderColor: Color? = null,
    markers: Map<Long, List<CalendarDayMarker>> = emptyMap(),
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
    keyboardNavigation: Boolean = false,
    header: @Composable (String) -> Unit = {
        Text(it, style = MaterialTheme.typography.titleMedium)
    },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ ->
        Text(day.label)
    },
) {
    require(expandedMinWidth.value.isFinite() && expandedMinWidth.value > 0f) {
        "expandedMinWidth must be finite and positive"
    }
    require(calendarWeight.isFinite() && calendarWeight > 0f && calendarWeight < 1f) {
        "calendarWeight must be between 0 and 1"
    }
    require(paneSpacing.value.isFinite() && paneSpacing.value >= 0f) {
        "paneSpacing must be finite and non-negative"
    }
    val monthGrid: @Composable () -> Unit = {
        CalendarMonthGrid(
            data = data,
            selection = selection,
            onDayClick = onDayClick,
            modifier = Modifier.fillMaxWidth().then(monthModifier),
            header = header,
            dayContent = dayContent,
            showPreviousMonthDays = showPreviousMonthDays,
            showNextMonthDays = showNextMonthDays,
            adjacentDayProvider = adjacentDayProvider,
            showHeader = showHeader,
            showWeekdayLabels = showWeekdayLabels,
            fixedSixRows = fixedSixRows,
            todayBorderColor = todayBorderColor,
            todayDescription = todayDescription,
            markers = markers,
            secondaryLabel = secondaryLabel,
            secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            keyboardNavigation = keyboardNavigation,
            onMonthStep = onMonthStep,
            onVisibleWindowChange = onVisibleWindowChange,
        )
    }
    BoxWithConstraints(modifier) {
        when {
            agendaContent == null -> monthGrid()
            maxWidth >= expandedMinWidth -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(paneSpacing),
            ) {
                Box(Modifier.weight(calendarWeight)) { monthGrid() }
                Box(Modifier.weight(1f - calendarWeight)) { agendaContent() }
            }

            else -> Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(paneSpacing),
            ) {
                monthGrid()
                agendaContent()
            }
        }
    }
}
