package com.develotter.calendarviewsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.compose.CalendarAgenda
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarDayMarker
import com.develotter.calendarview.compose.CalendarMonthData
import com.develotter.calendarview.compose.CalendarScaffold
import com.develotter.calendarview.compose.calendarVisibleDateWindow
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.selection.CalendarRangePolicy
import com.develotter.calendarview.selection.CalendarSelection
import java.time.LocalDate
import java.util.Locale

/**
 * WP08 reference booking screen. All data is deterministic and local; the host owns the visible
 * anchor, selection, view mode and locale/RTL state. No backend or persistence layer is involved.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CalendarBookingScreen(
    ui: CalendarSampleState,
    modifier: Modifier = Modifier,
    windowController: BookingWindowController? = null,
) {
    val locale = ui.locale
    val strings = remember(ui.localeTag) { bookingStrings(locale) }
    var anchor by rememberSaveable { mutableLongStateOf(BookingFixture.INITIAL_ANCHOR_EPOCH_DAY) }
    var calendarName by rememberSaveable { mutableStateOf(BookingCalendar.Gregorian.name) }
    var viewModeName by rememberSaveable { mutableStateOf(BookingViewMode.Month.name) }
    val calendar = BookingCalendar.valueOf(calendarName)
    val viewMode = BookingViewMode.valueOf(viewModeName)
    val rangePolicy = remember {
        CalendarRangePolicy(
            minRangeLength = BookingFixture.MIN_RANGE_LENGTH_DAYS,
            maxRangeLength = BookingFixture.MAX_RANGE_LENGTH_DAYS,
        )
    }
    val selectionState = rememberCalendarSelectionState(
        mode = TypeSelectDay.Range,
        rangePolicy = rangePolicy,
    )
    val controller = windowController ?: remember { BookingWindowController() }

    val monthData = remember(calendar, anchor, ui.localeTag) {
        bookingMonthData(calendar, anchor, locale)
    }
    val agendaEntry = remember(calendar, anchor, ui.localeTag) {
        bookingAgendaEntry(calendar, anchor, locale)
    }
    val markerColor = MaterialTheme.colorScheme.primary
    val markers = remember(agendaEntry, markerColor) {
        agendaEntry?.let { entry ->
            mapOf(
                entry.epochDay to listOf(
                    CalendarDayMarker(markerColor, entry.title),
                ),
            )
        } ?: emptyMap()
    }
    // Seed the first frame (and Agenda-only mode) from the public helper; the grid callback below
    // becomes the rendered-window source whenever the scaffold is composed.
    var visibleWindow by remember(monthData) {
        mutableStateOf(calendarVisibleDateWindow(monthData))
    }
    val configurationKey = remember(calendarName, ui.localeTag) {
        "calendar=$calendarName;locale=${ui.localeTag};adjacent=false;fixedRows=false"
    }
    LaunchedEffect(visibleWindow, configurationKey) {
        val request = controller.request(visibleWindow, configurationKey)
        if (request != null) {
            controller.deliver(
                BookingWindowResponse(
                    request = request,
                    reasons = fakeBookingAvailability(request.window, locale),
                ),
            )
        }
    }
    val loadedResponse = controller.loadedResponseFor(visibleWindow, configurationKey)

    CompositionLocalProvider(
        LocalLayoutDirection provides if (ui.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${strings.referenceDate}: 2026-03-18 (#${BookingFixture.FIXED_TODAY_EPOCH_DAY})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = strings.primaryCalendar,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BookingCalendar.entries.forEach { option ->
                    FilterChip(
                        selected = calendar == option,
                        onClick = { calendarName = option.name },
                        label = { Text(option.displayName(locale)) },
                        modifier = Modifier.testTag("booking-calendar-${option.name}"),
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BookingViewMode.entries.forEach { option ->
                    FilterChip(
                        selected = viewMode == option,
                        onClick = { viewModeName = option.name },
                        label = { Text(option.displayName(locale)) },
                        modifier = Modifier.testTag("booking-view-${option.name}"),
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.localeLabel}:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                listOf("en", "fa").forEach { tag ->
                    FilterChip(
                        selected = ui.localeTag == tag,
                        onClick = { ui.localeTag = tag },
                        label = { Text(tag.uppercase()) },
                        modifier = Modifier.testTag("booking-locale-$tag"),
                    )
                }
                Text(strings.rtl, style = MaterialTheme.typography.labelMedium)
                Switch(
                    checked = ui.rtl,
                    onCheckedChange = { ui.rtl = it },
                    modifier = Modifier.testTag("booking-rtl"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { anchor = bookingMoveMonth(calendar, anchor, -1) },
                    modifier = Modifier.testTag("booking-previous"),
                ) { Text(strings.previous) }
                TextButton(
                    onClick = { anchor = BookingFixture.FIXED_TODAY_EPOCH_DAY },
                    modifier = Modifier.testTag("booking-today"),
                ) { Text(strings.today) }
                TextButton(
                    onClick = { anchor = bookingMoveMonth(calendar, anchor, 1) },
                    modifier = Modifier.testTag("booking-next"),
                ) { Text(strings.next) }
            }

            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formatSelection(selectionState.selection, strings),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("booking-selection"),
                    )
                    Text(
                        text = "${strings.anchor}: ${LocalDate.ofEpochDay(anchor)} (#$anchor)",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-anchor"),
                    )
                    Text(
                        text = "${strings.visibleWindow}: ${visibleWindow.firstEpochDay}–${visibleWindow.lastEpochDay}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-visible-window"),
                    )
                    Text(
                        text = buildString {
                            append(strings.prefetched)
                            append(": ")
                            if (loadedResponse != null) {
                                append(loadedResponse.request.window.firstEpochDay)
                                append("–")
                                append(loadedResponse.request.window.lastEpochDay)
                                loadedResponse.reasons[BookingFixture.UNAVAILABLE_EPOCH_DAY]?.let { reason ->
                                    append(" · ")
                                    append(reason)
                                }
                            } else {
                                append(strings.loading)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-prefetched"),
                    )
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "${strings.rangeRuleLabel}: ${strings.rangeRule}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("booking-range-rule"),
                    )
                }
            }

            val onDayClick: (Long) -> Unit = { epochDay ->
                if (bookingIsDateEnabled(epochDay)) {
                    selectionState.onDayClick(epochDay)
                }
            }
            val onMonthStep: (Int) -> Unit = { offset ->
                anchor = bookingMoveMonth(calendar, anchor, offset)
            }
            val agendaContent: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("booking-agenda-pane"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BookingAgendaContent(
                        data = monthData,
                        entry = agendaEntry,
                        selection = selectionState.selection,
                        locale = locale,
                        strings = strings,
                        markers = markers,
                        onSelect = { epochDay ->
                            if (bookingIsDateEnabled(epochDay)) anchor = epochDay
                        },
                    )
                }
            }
            if (viewMode == BookingViewMode.Agenda) {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("booking-agenda-pane"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = monthData.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("booking-agenda-month-title"),
                    )
                    BookingAgendaContent(
                        data = monthData,
                        entry = agendaEntry,
                        selection = selectionState.selection,
                        locale = locale,
                        strings = strings,
                        markers = markers,
                        onSelect = { epochDay ->
                            if (bookingIsDateEnabled(epochDay)) anchor = epochDay
                        },
                    )
                }
            } else {
                CalendarScaffold(
                    data = monthData,
                    selection = selectionState.selection,
                    onDayClick = onDayClick,
                    modifier = Modifier.fillMaxWidth(),
                    monthModifier = Modifier.testTag("booking-month-grid"),
                    agendaContent = agendaContent,
                    onMonthStep = onMonthStep,
                    onVisibleWindowChange = { window -> visibleWindow = window },
                    expandedMinWidth = 720.dp,
                    calendarWeight = 0.55f,
                    todayDescription = strings.today,
                    markers = markers,
                    keyboardNavigation = true,
                    dayContent = { day, _, _ ->
                        BookingDayContent(day = day, locale = locale)
                    },
                )
            }
        }
    }
}

@Composable
private fun BookingDayContent(
    day: CalendarDayCell,
    locale: Locale,
) {
    val reason = bookingDayReason(day.epochDay, locale)
    val dayColor = if (day.enabled) {
        LocalContentColor.current
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = day.label,
            color = dayColor,
            textAlign = TextAlign.Center,
        )
        if (reason != null) {
            Text(
                text = reason,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

@Composable
private fun BookingAgendaContent(
    data: CalendarMonthData,
    entry: BookingAgendaEntry?,
    selection: CalendarSelection,
    locale: Locale,
    strings: BookingStrings,
    markers: Map<Long, List<CalendarDayMarker>>,
    onSelect: (Long) -> Unit,
) {
    Text(
        text = "${strings.agendaHeading} ${data.title}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
    if (entry == null) {
        Text(
            text = strings.noAgendaEntry,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        CalendarAgenda(
            days = listOf(entry.day),
            selection = selection,
            onDayClick = onSelect,
            modifier = Modifier.fillMaxWidth().height(128.dp),
            markers = markers,
            todayDescription = strings.today,
            dayContent = { day, _, _ ->
                Column {
                    Text(day.accessibilityLabel)
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = LocalContentColor.current,
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                }
            },
        )
    }
}

private fun formatSelection(selection: CalendarSelection, strings: BookingStrings): String {
    val days = selection.selectedDays
    if (days.isEmpty()) return "${strings.selected}: ${strings.none}"
    return "${strings.selected}: " + days.joinToString(", ") { epochDay ->
        "${LocalDate.ofEpochDay(epochDay)} (#$epochDay)"
    }
}
