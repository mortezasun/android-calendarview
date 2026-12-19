package consumer.android

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.calendars.solarHijriNative.compose.solarHijriNativeMonthData
import com.develotter.calendarview.compose.CalendarAgenda
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarDayMarker
import com.develotter.calendarview.compose.CalendarMonthData
import com.develotter.calendarview.compose.CalendarScaffold
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.compose.calendarVisibleDateWindow
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.selection.CalendarRangePolicy

/**
 * WP18 complete booking reference built only from published artifacts. The host owns the anchor,
 * selection, view/calendar choices and locale/RTL direction; availability and copy are local
 * fixture data. The visible date window comes from the public library API via the scaffold
 * callback.
 */
private const val TODAY = 20_530L // 2026-03-18
private const val RANGE_START = 20_533L // 2026-03-21
private const val RANGE_END = 20_535L // 2026-03-23
private const val UNAVAILABLE = 20_536L // 2026-03-24
private const val AGENDA_DAY = RANGE_START

private enum class PrimaryCalendar { Gregorian, SolarHijriNative }

private data class Copy(
    val soldOut: String,
    val checkIn: String,
    val rangeRule: String,
    val noAgenda: String,
    val selected: String,
    val none: String,
    val visibleWindow: String,
    val previous: String,
    val next: String,
    val today: String,
    val rtl: String,
)

private fun copyFor(locale: CalendarLocale): Copy =
    if (locale == CalendarLocale.Persian) {
        Copy(
            soldOut = "فروش رفته",
            checkIn = "ورود",
            rangeRule = "حداقل اقامت: دو شب.",
            noAgenda = "برای این ماه موردی در برنامه نیست.",
            selected = "انتخاب‌شده",
            none = "هیچ‌کدام",
            visibleWindow = "بازه نمایان",
            previous = "قبلی",
            next = "بعدی",
            today = "امروز",
            rtl = "راست‌به‌چپ",
        )
    } else {
        Copy(
            soldOut = "Sold out",
            checkIn = "Check-in",
            rangeRule = "Minimum stay: two nights.",
            noAgenda = "No agenda entries for this month.",
            selected = "Selected",
            none = "None",
            visibleWindow = "Visible window",
            previous = "Previous",
            next = "Next",
            today = "Today",
            rtl = "RTL",
        )
    }

private fun enabled(epochDay: Long): Boolean = epochDay != UNAVAILABLE

private fun monthData(
    calendar: PrimaryCalendar,
    anchorEpochDay: Long,
    locale: CalendarLocale,
    copy: Copy,
): CalendarMonthData {
    val base = when (calendar) {
        PrimaryCalendar.Gregorian -> gregorianMonthData(
            month = GregorianYearMonth.fromEpochDay(anchorEpochDay),
            todayEpochDay = TODAY,
            locale = locale,
            isDateEnabled = ::enabled,
        )

        PrimaryCalendar.SolarHijriNative -> solarHijriNativeMonthData(
            month = SolarHijriDate.fromEpochDay(anchorEpochDay),
            todayEpochDay = TODAY,
            locale = locale,
            isDateEnabled = ::enabled,
        )
    }
    val days = base.days.map { day ->
        if (day.epochDay == UNAVAILABLE) {
            day.copy(
                enabled = false,
                accessibilityLabel = listOf(day.accessibilityLabel, copy.soldOut)
                    .filter { it.isNotBlank() }
                    .joinToString(", "),
            )
        } else {
            day
        }
    }
    return object : CalendarMonthData {
        override val title: String = base.title
        override val weekdayLabels: List<String> = base.weekdayLabels
        override val firstDayOffset: Int = base.firstDayOffset
        override val days: List<CalendarDayCell> = days
    }
}

private fun moveMonth(calendar: PrimaryCalendar, anchorEpochDay: Long, offset: Int): Long =
    when (calendar) {
        PrimaryCalendar.Gregorian -> GregorianYearMonth.fromEpochDay(anchorEpochDay)
            .plusMonths(offset)
            .atDay(1)

        PrimaryCalendar.SolarHijriNative -> SolarHijriDate.fromEpochDay(anchorEpochDay)
            .withDayOfMonth(1)
            .plusMonths(offset.toLong())
            .toEpochDay()
    }

@Composable
fun BookingExampleScreen() {
    var locale by rememberSaveable { mutableStateOf(CalendarLocale.English.languageTag) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var anchor by rememberSaveable { mutableLongStateOf(TODAY) }
    var calendarName by rememberSaveable { mutableStateOf(PrimaryCalendar.Gregorian.name) }
    val calendar = PrimaryCalendar.valueOf(calendarName)
    val activeLocale = CalendarLocale(locale)
    val strings = remember(locale) { copyFor(activeLocale) }
    val rangePolicy = remember {
        CalendarRangePolicy(minRangeLength = 3, maxRangeLength = 14)
    }
    val selectionState: CalendarSelectionState = rememberCalendarSelectionState(
        mode = TypeSelectDay.Range,
        rangePolicy = rangePolicy,
    )
    val data = remember(calendar, anchor, locale) {
        monthData(calendar, anchor, activeLocale, strings)
    }
    val agendaDay = remember(data) { data.days.firstOrNull { it.epochDay == AGENDA_DAY } }
    val markers = remember(agendaDay) {
        if (agendaDay == null) {
            emptyMap()
        } else {
            mapOf(
                AGENDA_DAY to listOf(
                    CalendarDayMarker(
                        color = androidx.compose.ui.graphics.Color(0xFF3F51B5),
                        contentDescription = strings.checkIn,
                    ),
                ),
            )
        }
    }
    var window by remember { mutableStateOf(calendarVisibleDateWindow(data)) }
    val onDayClick: (Long) -> Unit = { epochDay ->
        if (enabled(epochDay)) selectionState.onDayClick(epochDay)
    }
    val onMonthStep: (Int) -> Unit = { step -> anchor = moveMonth(calendar, anchor, step) }
    val selected = selectionState.selection.selectedDays

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Booking example", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryCalendar.entries.forEach { option ->
                    FilterChip(
                        selected = calendar == option,
                        onClick = { calendarName = option.name },
                        label = { Text(option.name) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeLocale == CalendarLocale.English,
                    onClick = { locale = CalendarLocale.English.languageTag },
                    label = { Text("EN") },
                )
                FilterChip(
                    selected = activeLocale == CalendarLocale.Persian,
                    onClick = { locale = CalendarLocale.Persian.languageTag },
                    label = { Text("FA") },
                )
                FilterChip(
                    selected = rtl,
                    onClick = { rtl = !rtl },
                    label = { Text(strings.rtl) },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { anchor = moveMonth(calendar, anchor, -1) }) {
                    Text(strings.previous)
                }
                TextButton(onClick = { anchor = TODAY }) { Text(strings.today) }
                TextButton(onClick = { anchor = moveMonth(calendar, anchor, 1) }) {
                    Text(strings.next)
                }
            }
            Text(
                "${strings.selected}: " +
                    selected.joinToString(", ").ifEmpty { strings.none },
            )
            Text("${strings.visibleWindow}: ${window.firstEpochDay}–${window.lastEpochDay}")
            Text(strings.rangeRule, color = MaterialTheme.colorScheme.primary)

            CalendarScaffold(
                data = data,
                selection = selectionState.selection,
                onDayClick = onDayClick,
                modifier = Modifier.fillMaxWidth(),
                agendaContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(data.title, style = MaterialTheme.typography.titleMedium)
                        if (agendaDay == null) {
                            Text(strings.noAgenda, style = MaterialTheme.typography.bodySmall)
                        } else {
                            CalendarAgenda(
                                days = listOf(agendaDay),
                                selection = selectionState.selection,
                                onDayClick = { epochDay ->
                                    if (enabled(epochDay)) anchor = epochDay
                                },
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                markers = markers,
                                todayDescription = strings.today,
                                dayContent = { day, _, _ ->
                                    Column {
                                        Text(day.accessibilityLabel)
                                        Text(
                                            text = strings.checkIn,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.clearAndSetSemantics {},
                                        )
                                    }
                                },
                            )
                        }
                    }
                },
                onMonthStep = onMonthStep,
                onVisibleWindowChange = { reported -> window = reported },
                expandedMinWidth = 720.dp,
                calendarWeight = 0.55f,
                todayDescription = strings.today,
                markers = markers,
                keyboardNavigation = true,
                dayContent = { day, _, _ ->
                    Column {
                        Text(day.label)
                        if (day.epochDay == UNAVAILABLE) {
                            Text(
                                text = strings.soldOut,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                    }
                },
            )
        }
    }
}
