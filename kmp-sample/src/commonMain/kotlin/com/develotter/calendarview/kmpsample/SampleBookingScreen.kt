package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.compose.CalendarAgenda
import com.develotter.calendarview.compose.CalendarDayMarker
import com.develotter.calendarview.compose.CalendarScaffold
import com.develotter.calendarview.compose.calendarVisibleDateWindow
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale

/**
 * WP08 deterministic booking reference shared by the Android, desktop and Wasm entries.
 *
 * The host owns the navigation anchor, selection and availability fixture. The agenda entry
 * moves the anchor to stamp day 20533; switching the primary calendar keeps the epoch-day anchor
 * and selection verbatim. WP14's visible-window tracker runs beside the calendar and never writes
 * scroll or month state back into the UI.
 *
 * [windowController] can be supplied by tests to inspect request deduplication.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SampleBookingScreen(
    language: CalendarLocale,
    modifier: Modifier = Modifier,
    onLanguageChange: ((CalendarLocale) -> Unit)? = null,
    windowController: BookingWindowController? = null,
) {
    var anchor by rememberSaveable { mutableLongStateOf(BookingFixture.INITIAL_ANCHOR_EPOCH_DAY) }
    var calendarName by rememberSaveable { mutableStateOf(BookingCalendar.Gregorian.name) }
    var viewModeName by rememberSaveable { mutableStateOf(BookingViewMode.Month.name) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    val calendar = BookingCalendar.valueOf(calendarName)
    val viewMode = BookingViewMode.valueOf(viewModeName)
    val selection = rememberCalendarSelectionState(
        mode = TypeSelectDay.Range,
        rangePolicy = BookingFixture.rangePolicy,
    )
    val controller = windowController ?: remember { BookingWindowController() }
    val data = remember(calendar, anchor, language.languageTag) {
        bookingMonthData(calendar, anchor, language)
    }
    val agendaEntry = remember(data) { bookingAgendaEntry(data) }
    val eventLabel = SampleStrings.bookingCheckIn(language)
    val markerColor = MaterialTheme.colorScheme.secondary
    val agendaMarkers = remember(agendaEntry, eventLabel, markerColor) {
        if (agendaEntry == null) {
            emptyMap()
        } else {
            mapOf(
                BookingFixture.AGENDA_EPOCH_DAY to listOf(
                    CalendarDayMarker(
                        color = markerColor,
                        contentDescription = eventLabel,
                    ),
                ),
            )
        }
    }
    // Seed the first frame (and Agenda-only mode) from the public helper; the grid callback below
    // becomes the rendered-window source whenever the scaffold is composed.
    var visibleWindow by remember(data) {
        mutableStateOf(calendarVisibleDateWindow(data))
    }
    val configuration = remember(calendar, language.languageTag) {
        BookingWindowConfiguration(calendar, language.languageTag)
    }
    LaunchedEffect(visibleWindow, configuration, controller) {
        controller.request(visibleWindow, configuration)?.let { request ->
            controller.deliver(fakeBookingWindowResponse(request))
        }
    }
    val selected = selection.selection.selectedDays
    val selectedSummary = if (selected.isEmpty()) {
        SampleStrings.none(language)
    } else {
        selected.joinToString(", ") { epochDay ->
            "${bookingIsoDate(epochDay)} (#$epochDay)"
        }
    }
    val loadedResponse = controller.loadedResponseFor(visibleWindow, configuration)
    val prefetchedSummary = loadedResponse?.let { response ->
        val window = response.window
        val reason = response.reasons[BookingFixture.UNAVAILABLE_EPOCH_DAY]
        buildString {
            append("${window.firstEpochDay}–${window.lastEpochDay} (#${window.dayCount})")
            if (reason != null) {
                append(" · ")
                append(reason)
            }
        }
    } ?: SampleStrings.bookingLoading(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = SampleStrings.bookingTitle(language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${SampleStrings.bookingReferenceDate(language)}: " +
                    "${bookingIsoDate(BookingFixture.TODAY_EPOCH_DAY)} " +
                    "(#${BookingFixture.TODAY_EPOCH_DAY})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BookingCalendar.entries.forEach { item ->
                    FilterChip(
                        selected = calendar == item,
                        onClick = { calendarName = item.name },
                        label = { Text(SampleStrings.calendarName(item.demoCalendar(), language)) },
                        modifier = Modifier.testTag("booking-calendar-${item.name}"),
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BookingViewMode.entries.forEach { item ->
                    FilterChip(
                        selected = viewMode == item,
                        onClick = { viewModeName = item.name },
                        label = { Text(SampleStrings.calendarViewName(item.demoView(), language)) },
                        modifier = Modifier.testTag("booking-view-${item.name}"),
                    )
                }
                FilterChip(
                    selected = rtl,
                    onClick = { rtl = !rtl },
                    label = { Text(SampleStrings.rtl(language)) },
                    modifier = Modifier.testTag("booking-rtl"),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SampleLanguages.forEach { option ->
                    FilterChip(
                        selected = language.languageTag == option.languageTag,
                        onClick = { onLanguageChange?.invoke(option) },
                        enabled = onLanguageChange != null,
                        label = { Text(SampleStrings.languageName(option)) },
                        modifier = Modifier.testTag("booking-language-${option.languageTag}"),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { anchor = bookingMoveMonth(calendar, anchor, -1) },
                    modifier = Modifier.testTag("booking-previous"),
                ) {
                    Text(SampleStrings.previousMonth(language))
                }
                TextButton(
                    onClick = { anchor = BookingFixture.TODAY_EPOCH_DAY },
                    modifier = Modifier.testTag("booking-today"),
                ) {
                    Text(SampleStrings.bookingToday(language))
                }
                OutlinedButton(
                    onClick = { anchor = bookingMoveMonth(calendar, anchor, 1) },
                    modifier = Modifier.testTag("booking-next"),
                ) {
                    Text(SampleStrings.nextMonth(language))
                }
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${SampleStrings.bookingSelected(language)}: $selectedSummary",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("booking-selection"),
                    )
                    Text(
                        text = "${SampleStrings.bookingAnchor(language)}: " +
                            "${bookingIsoDate(anchor)} (#$anchor)",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-anchor"),
                    )
                    Text(
                        text = "${SampleStrings.bookingVisibleWindow(language)}: " +
                            "${visibleWindow.firstEpochDay}–${visibleWindow.lastEpochDay}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-visible-window"),
                    )
                    Text(
                        text = "${SampleStrings.bookingPrefetched(language)}: $prefetchedSummary",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("booking-prefetched"),
                    )
                    Text(
                        text = "${SampleStrings.bookingRangeRuleLabel(language)}: " +
                            SampleStrings.bookingRangeRule(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("booking-range-rule"),
                    )
                }
            }

            val agendaPane: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("booking-agenda-pane"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("booking-agenda-title"),
                    )
                    Text(
                        text = SampleStrings.calendarViewName(DemoCalendarView.Agenda, language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (agendaEntry == null) {
                        Text(
                            text = SampleStrings.bookingNoAgenda(language),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("booking-agenda-empty"),
                        )
                    } else {
                        CalendarAgenda(
                            days = listOf(agendaEntry),
                            selection = selection.selection,
                            onDayClick = { epochDay ->
                                if (epochDay == BookingFixture.AGENDA_EPOCH_DAY) {
                                    anchor = epochDay
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 96.dp, max = 160.dp)
                                .testTag("booking-agenda"),
                            markers = agendaMarkers,
                            todayDescription = SampleStrings.bookingToday(language),
                            dayContent = { day, _, _ ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(day.accessibilityLabel)
                                    Text(
                                        text = eventLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            if (viewMode == BookingViewMode.Agenda) {
                agendaPane()
            } else {
                CalendarScaffold(
                    data = data,
                    selection = selection.selection,
                    onDayClick = { epochDay ->
                        if (bookingIsDateEnabled(epochDay)) selection.onDayClick(epochDay)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    monthModifier = Modifier.testTag("booking-month-grid"),
                    agendaContent = agendaPane,
                    onMonthStep = { step ->
                        anchor = bookingMoveMonth(calendar, anchor, step)
                    },
                    onVisibleWindowChange = { window -> visibleWindow = window },
                    expandedMinWidth = 720.dp,
                    calendarWeight = 0.56f,
                    todayDescription = SampleStrings.bookingToday(language),
                    keyboardNavigation = true,
                    header = { title ->
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.testTag("booking-month-title"),
                        )
                    },
                    dayContent = { day, _, _ ->
                        BookingDayContent(day = day, language = language)
                    },
                )
            }
        }
    }
}

@Composable
private fun BookingDayContent(
    day: com.develotter.calendarview.compose.CalendarDayCell,
    language: CalendarLocale,
) {
    val reason = bookingDayReason(day.epochDay, language)
    Column(
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            text = day.label,
            color = if (day.enabled) LocalContentColor.current else Color.Gray,
        )
        if (!day.enabled && reason != null) {
            Text(
                text = reason,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

private fun BookingCalendar.demoCalendar(): DemoCalendar = when (this) {
    BookingCalendar.Gregorian -> DemoCalendar.Gregorian
    BookingCalendar.SolarHijriNative -> DemoCalendar.SolarHijriNative
}

private fun BookingViewMode.demoView(): DemoCalendarView = when (this) {
    BookingViewMode.Month -> DemoCalendarView.Month
    BookingViewMode.Agenda -> DemoCalendarView.Agenda
}
