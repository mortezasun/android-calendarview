package com.develotter.calendarview.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.selection.CalendarSelection

private val WeekNumberWidth = 40.dp

/**
 * Binary-compatible overload for callers compiled against 2.0.1. It keeps the old JVM
 * signature, including the non-null today color, and delegates to the current overload.
 */
@Deprecated(
    message = "Binary compatibility overload for callers compiled against 2.0.1.",
    level = DeprecationLevel.HIDDEN,
)
@Composable
fun CalendarMonthGrid(
    title: String,
    weekdayLabels: List<String>,
    firstDayOffset: Int,
    days: List<CalendarDayCell>,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (String) -> Unit = { Text(it, style = MaterialTheme.typography.titleMedium) },
    weekdayContent: @Composable (String) -> Unit = { Text(it) },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ -> Text(day.label) },
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    fixedSixRows: Boolean = false,
    todayBorderColor: Color = MaterialTheme.colorScheme.tertiary,
) {
    CalendarMonthGrid(
        title = title,
        weekdayLabels = weekdayLabels,
        firstDayOffset = firstDayOffset,
        days = days,
        selection = selection,
        onDayClick = onDayClick,
        modifier = modifier,
        header = header,
        weekdayContent = weekdayContent,
        dayContent = dayContent,
        showPreviousMonthDays = showPreviousMonthDays,
        showNextMonthDays = showNextMonthDays,
        adjacentDayProvider = adjacentDayProvider,
        showHeader = showHeader,
        showWeekdayLabels = showWeekdayLabels,
        fixedSixRows = fixedSixRows,
        todayBorderColor = todayBorderColor,
        todayDescription = null,
        markers = emptyMap(),
        weekNumber = null,
        secondaryLabel = null,
        secondaryAccessibilityLabel = null,
    )
}

/**
 * Binary-compatible overload for callers compiled against 3.0.0.
 */
@Deprecated(
    message = "Binary compatibility overload for callers compiled against 3.0.0.",
    level = DeprecationLevel.HIDDEN,
)
@Composable
fun CalendarMonthGrid(
    title: String,
    weekdayLabels: List<String>,
    firstDayOffset: Int,
    days: List<CalendarDayCell>,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (String) -> Unit = { Text(it, style = MaterialTheme.typography.titleMedium) },
    weekdayContent: @Composable (String) -> Unit = { Text(it) },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ -> Text(day.label) },
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    fixedSixRows: Boolean = false,
    todayBorderColor: Color? = null,
    todayDescription: String? = null,
    markers: Map<Long, List<CalendarDayMarker>> = emptyMap(),
    weekNumber: ((Long) -> String?)? = null,
    weekNumberContent: @Composable (String) -> Unit = { Text(it) },
) {
    CalendarMonthGrid(
        title = title,
        weekdayLabels = weekdayLabels,
        firstDayOffset = firstDayOffset,
        days = days,
        selection = selection,
        onDayClick = onDayClick,
        modifier = modifier,
        header = header,
        weekdayContent = weekdayContent,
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
        weekNumber = weekNumber,
        weekNumberContent = weekNumberContent,
        secondaryLabel = null,
        secondaryAccessibilityLabel = null,
    )
}

/**
 * Binary-compatible overload for callers compiled against 3.1.1.
 */
@Deprecated(
    message = "Binary compatibility overload for callers compiled against 3.1.1.",
    level = DeprecationLevel.HIDDEN,
)
@Composable
fun CalendarMonthGrid(
    data: CalendarMonthData,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (String) -> Unit = { Text(it, style = MaterialTheme.typography.titleMedium) },
    weekdayContent: @Composable (String) -> Unit = { Text(it) },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ -> Text(day.label) },
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    fixedSixRows: Boolean = false,
    todayBorderColor: Color? = null,
    todayDescription: String? = null,
    markers: Map<Long, List<CalendarDayMarker>> = emptyMap(),
    weekNumber: ((Long) -> String?)? = null,
    weekNumberContent: @Composable (String) -> Unit = { Text(it) },
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
    keyboardNavigation: Boolean = false,
    onMonthStep: ((Int) -> Unit)? = null,
) {
    CalendarMonthGrid(
        data = data,
        selection = selection,
        onDayClick = onDayClick,
        modifier = modifier,
        header = header,
        weekdayContent = weekdayContent,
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
        weekNumber = weekNumber,
        weekNumberContent = weekNumberContent,
        secondaryLabel = secondaryLabel,
        secondaryAccessibilityLabel = secondaryAccessibilityLabel,
        keyboardNavigation = keyboardNavigation,
        onMonthStep = onMonthStep,
        onVisibleWindowChange = null,
    )
}

/**
 * Convenience overload rendering a shared [CalendarMonthData] snapshot directly.
 *
 * When [onVisibleWindowChange] is non-null, it receives the inclusive rendered epoch-day
 * window ([calendarVisibleDateWindow]) once on composition and again only when that window
 * changes. Repeated recomposition with the same rendered window does not emit again, and the
 * callback never writes navigation or scroll state. For paged or multi-month layouts, use the
 * [calendarVisibleDateWindow] overload that accepts visible panel indices.
 */
@Composable
fun CalendarMonthGrid(
    data: CalendarMonthData,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (String) -> Unit = { Text(it, style = MaterialTheme.typography.titleMedium) },
    weekdayContent: @Composable (String) -> Unit = { Text(it) },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ -> Text(day.label) },
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    fixedSixRows: Boolean = false,
    todayBorderColor: Color? = null,
    todayDescription: String? = null,
    markers: Map<Long, List<CalendarDayMarker>> = emptyMap(),
    weekNumber: ((Long) -> String?)? = null,
    weekNumberContent: @Composable (String) -> Unit = { Text(it) },
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
    keyboardNavigation: Boolean = false,
    onMonthStep: ((Int) -> Unit)? = null,
    onVisibleWindowChange: ((CalendarVisibleDateWindow) -> Unit)? = null,
) {
    val visibleWindow = remember(data, showPreviousMonthDays, showNextMonthDays, fixedSixRows) {
        calendarVisibleDateWindow(
            data = data,
            showPreviousMonthDays = showPreviousMonthDays,
            showNextMonthDays = showNextMonthDays,
            fixedSixRows = fixedSixRows,
        )
    }
    val currentVisibleWindowChange by rememberUpdatedState(onVisibleWindowChange)
    val reportVisibleWindow = onVisibleWindowChange != null
    LaunchedEffect(visibleWindow, reportVisibleWindow) {
        if (reportVisibleWindow) currentVisibleWindowChange?.invoke(visibleWindow)
    }
    CalendarMonthGrid(
        title = data.title,
        weekdayLabels = data.weekdayLabels,
        firstDayOffset = data.firstDayOffset,
        days = data.days,
        selection = selection,
        onDayClick = onDayClick,
        modifier = modifier,
        header = header,
        weekdayContent = weekdayContent,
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
        weekNumber = weekNumber,
        weekNumberContent = weekNumberContent,
        secondaryLabel = secondaryLabel,
        secondaryAccessibilityLabel = secondaryAccessibilityLabel,
        keyboardNavigation = keyboardNavigation,
        onMonthStep = onMonthStep,
    )
}

/**
 * Native stateless calendar grid with optional independently visible adjacent-month days.
 * Supply chronological current-month cells, ordered weekday labels and a matching offset.
 * Adjacent formatting/availability comes from the caller's calendar-specific provider.
 * All dates share selection and click handling; clicks do not automatically navigate.
 * Slots receive cells with isCurrentMonth plus selection/endpoint flags. Do not install
 * competing click handlers in slots. Layout follows ambient direction, including RTL.
 * Today indicator uses [todayBorderColor] (defaults to tertiary) so it never clashes
 * with the primary selection highlight. Pass a localized [todayDescription] to append it to
 * the accessibility description of today's cell; the default null keeps the date-only label.
 * The header is exposed as a heading, the week container owns one collection description and
 * every day and optional week-number cell carries its collection position.
 *
 * [markers] are keyed by epoch day and render up to four dots below the day content. Their
 * localized descriptions are appended to the day's accessibility label. [weekNumber] adds a
 * leading, caller-formatted week column when non-null; it receives the first day of the week.
 * [secondaryLabel] renders an optional compact second line (for example a second calendar
 * system's day or month name) beneath [dayContent] without coupling `:library` to any calendar
 * engine; [secondaryAccessibilityLabel] appends that secondary date description for screen readers.
 * [LocalCalendarStyle] supplies optional colors; null colors fall back to MaterialTheme.
 *
 * [keyboardNavigation] is opt-in and off by default, so focus and accessibility behaviour of
 * earlier versions stays unchanged. When enabled, arrow keys move focus by one day or one week
 * (the horizontal direction follows the ambient layout direction) and report the new day through
 * [onDayClick], so selection can follow focus as in a single-select grid; an arrow that leaves the
 * rendered cells calls [onMonthStep] instead. Page Up and Page Down call [onMonthStep] because the
 * grid does not know the month identity, Enter or Space report the focused day through
 * [onDayClick], and a focus border marks the focused cell only while the grid holds focus. The
 * grid still only renders and reports; it keeps no selection of its own.
 */
@Composable
fun CalendarMonthGrid(
    title: String,
    weekdayLabels: List<String>,
    firstDayOffset: Int,
    days: List<CalendarDayCell>,
    selection: CalendarSelection,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable (String) -> Unit = { Text(it, style = MaterialTheme.typography.titleMedium) },
    weekdayContent: @Composable (String) -> Unit = { Text(it) },
    dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = { day, _, _ -> Text(day.label) },
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    adjacentDayProvider: ((Long) -> CalendarDayCell)? = null,
    showHeader: Boolean = true,
    showWeekdayLabels: Boolean = true,
    fixedSixRows: Boolean = false,
    todayBorderColor: Color? = null,
    todayDescription: String? = null,
    markers: Map<Long, List<CalendarDayMarker>> = emptyMap(),
    weekNumber: ((Long) -> String?)? = null,
    weekNumberContent: @Composable (String) -> Unit = { Text(it) },
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
    keyboardNavigation: Boolean = false,
    onMonthStep: ((Int) -> Unit)? = null,
) {
    require(weekdayLabels.size == 7) { "Exactly seven weekday labels are required" }
    val cells = buildCalendarMonthCells(
        days = days,
        firstDayOffset = firstDayOffset,
        showPreviousMonthDays = showPreviousMonthDays,
        showNextMonthDays = showNextMonthDays,
        fixedSixRows = fixedSixRows,
        adjacentDayProvider = adjacentDayProvider,
    )
    val style = LocalCalendarStyle.current
    val effectiveTodayBorderColor = todayBorderColor
        ?: style.todayBorderColor
        ?: MaterialTheme.colorScheme.tertiary
    val showWeekNumbers = weekNumber != null

    // Focus is view state, not selection: the caller still owns which day is selected. Every cell
    // remembers its own requester, so a move only changes this state value.
    var focusedEpochDay by remember { mutableStateOf<Long?>(null) }
    val layoutDirection = LocalLayoutDirection.current

    fun moveFocus(fromEpochDay: Long, dayDelta: Int): Boolean {
        val targetEpochDay = fromEpochDay + dayDelta
        val target = cells.firstOrNull { it?.epochDay == targetEpochDay }
        if (target == null) {
            // The neighbouring day is outside the rendered cells, so the caller decides the month.
            val monthStep = if (dayDelta > 0) 1 else -1
            return onMonthStep?.let { step -> step(monthStep); true } ?: false
        }
        // Keep focus on the current day: an unconsumed arrow key would let the system
        // move focus elsewhere when the neighbouring day is disabled.
        if (!target.enabled) return true
        focusedEpochDay = targetEpochDay
        onDayClick(targetEpochDay)
        return true
    }

    fun handleKey(epochDay: Long, key: Key): Boolean = when (key) {
        Key.DirectionLeft -> moveFocus(
            epochDay,
            if (layoutDirection == LayoutDirection.Rtl) 1 else -1,
        )
        Key.DirectionRight -> moveFocus(
            epochDay,
            if (layoutDirection == LayoutDirection.Rtl) -1 else 1,
        )
        Key.DirectionUp -> moveFocus(epochDay, -7)
        Key.DirectionDown -> moveFocus(epochDay, 7)
        Key.PageUp -> onMonthStep?.let { step -> step(-1); true } ?: false
        Key.PageDown -> onMonthStep?.let { step -> step(1); true } ?: false
        Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
            onDayClick(epochDay)
            true
        }
        else -> false
    }
    Column(modifier) {
        if (showHeader) {
            Box(Modifier.semantics(mergeDescendants = true) { heading() }) {
                header(title)
            }
        }
        if (showWeekdayLabels) {
            Row(Modifier.fillMaxWidth()) {
                if (showWeekNumbers) {
                    Spacer(Modifier.width(WeekNumberWidth))
                }
                weekdayLabels.forEach { label ->
                    Box(Modifier.weight(1f).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        weekdayContent(label)
                    }
                }
            }
        }
        val weeks = cells.chunked(7)
        val columnCount = if (showWeekNumbers) 8 else 7
        Column(
            Modifier.fillMaxWidth().semantics {
                collectionInfo = CollectionInfo(rowCount = weeks.size, columnCount = columnCount)
            },
        ) {
            weeks.forEachIndexed { rowIndex, week ->
                val weekNumberLabel = if (showWeekNumbers) {
                    week.firstNotNullOfOrNull { it }?.let { day -> weekNumber.invoke(day.epochDay) }
                } else {
                    null
                }
                Row(Modifier.fillMaxWidth()) {
                    if (showWeekNumbers) {
                        Box(
                            Modifier.width(WeekNumberWidth).heightIn(min = 48.dp).semantics {
                                collectionItemInfo = CollectionItemInfo(
                                    rowIndex = rowIndex,
                                    rowSpan = 1,
                                    columnIndex = 0,
                                    columnSpan = 1,
                                )
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (weekNumberLabel != null) weekNumberContent(weekNumberLabel)
                        }
                    }
                    week.forEachIndexed { columnIndex, day ->
                        val cellModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        if (day == null) {
                            Box(cellModifier)
                        } else {
                            val cellFocusRequester = remember(day.epochDay) { FocusRequester() }
                            if (keyboardNavigation) {
                                LaunchedEffect(focusedEpochDay, day.epochDay) {
                                    if (focusedEpochDay == day.epochDay) {
                                        cellFocusRequester.requestFocus()
                                    }
                                }
                            }
                            val keyboardModifier = if (keyboardNavigation) {
                                Modifier
                                    .focusRequester(cellFocusRequester)
                                    .onFocusChanged { state ->
                                        // Clearing only the cell that still owns the position means
                                        // moving focus between two cells converges in either event
                                        // order, while leaving the grid drops the focus border.
                                        if (state.isFocused) {
                                            focusedEpochDay = day.epochDay
                                        } else if (focusedEpochDay == day.epochDay) {
                                            focusedEpochDay = null
                                        }
                                    }
                                    .onKeyEvent { event ->
                                        event.type == KeyEventType.KeyDown &&
                                            handleKey(day.epochDay, event.key)
                                    }
                            } else {
                                Modifier
                            }
                            val selected = day.epochDay in selection
                            val dayMarkers = markers[day.epochDay].orEmpty()
                            val secondaryDescription = if (day.label.isNotEmpty()) {
                                secondaryAccessibilityLabel?.invoke(day.epochDay)?.takeIf { it.isNotBlank() }
                            } else {
                                null
                            }
                            val suffix = calendarMarkerDescription(dayMarkers, day.isToday, todayDescription)
                            val description = buildString {
                                append(day.accessibilityLabel)
                                if (secondaryDescription != null) {
                                    if (isNotEmpty()) append(", ")
                                    append(secondaryDescription)
                                }
                                if (suffix != null) {
                                    if (isNotEmpty()) append(", ")
                                    append(suffix)
                                }
                            }
                            Surface(
                                modifier = cellModifier
                                    .then(keyboardModifier)
                                    .semantics {
                                        contentDescription = description
                                        collectionItemInfo = CollectionItemInfo(
                                            rowIndex = rowIndex,
                                            rowSpan = 1,
                                            columnIndex = columnIndex + if (showWeekNumbers) 1 else 0,
                                            columnSpan = 1,
                                        )
                                    }
                                    .selectable(
                                        selected = selected, enabled = day.enabled, role = Role.Button,
                                        onClick = { onDayClick(day.epochDay) },
                                    ),
                                color = when {
                                    selected -> style.selectedContainerColor
                                        ?: MaterialTheme.colorScheme.primaryContainer
                                    else -> style.surfaceColor ?: MaterialTheme.colorScheme.surface
                                },
                                contentColor = when {
                                    selected -> style.selectedContentColor
                                        ?: MaterialTheme.colorScheme.onPrimaryContainer
                                    !day.isCurrentMonth -> style.adjacentContentColor
                                        ?: MaterialTheme.colorScheme.onSurfaceVariant
                                    else -> style.contentColor ?: MaterialTheme.colorScheme.onSurface
                                },
                                border = when {
                                    day.isToday -> BorderStroke(1.5.dp, effectiveTodayBorderColor)
                                    keyboardNavigation && focusedEpochDay == day.epochDay ->
                                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    else -> null
                                },
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                val extraLabel = if (day.label.isNotEmpty()) {
                                    secondaryLabel?.invoke(day.epochDay)?.takeIf { it.isNotBlank() }
                                } else {
                                    null
                                }
                                Column(
                                    Modifier.padding(
                                        horizontal = if (secondaryLabel != null) 4.dp else 8.dp,
                                        vertical = if (secondaryLabel != null) 6.dp else 8.dp,
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    dayContent(day, selected, selection.isRangeEndpoint(day.epochDay))
                                    if (extraLabel != null) {
                                        Text(
                                            text = extraLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                selected -> style.selectedContentColor
                                                    ?: MaterialTheme.colorScheme.onPrimaryContainer
                                                !day.isCurrentMonth -> style.adjacentContentColor
                                                    ?: MaterialTheme.colorScheme.onSurfaceVariant
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 1.dp),
                                        )
                                    }
                                    if (dayMarkers.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        CalendarMarkerRow(dayMarkers)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
