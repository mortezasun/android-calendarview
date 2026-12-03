package com.develotter.calendarviewsample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.calendars.hijri.HijriDate
import com.develotter.calendarview.calendars.hijri.HijriDateProvider
import com.develotter.calendarview.compose.CalendarMonthHeader
import com.develotter.calendarview.compose.CalendarMonthPicker
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.asCalendarLocale
import com.develotter.calendarview.selection.CalendarDateWindow
import com.develotter.calendarview.selection.CalendarRangeDrag
import com.develotter.calendarview.selection.presets
import java.time.LocalDate

/**
 * Unified Calendar Explorer & Workbench (2nd tab). Integrates all calendar engines, secondary
 * overlays, containers (`Single`, `VerticalList`, `HorizontalList`, `HorizontalPager`,
 * `VerticalPager`, `AdaptiveColumns` with `maxColumns`), Month / Week / Agenda / Day modes,
 * first-day-of-week selector, selection presets, date window, range drag, weekend styling,
 * keyboard navigation, `CalendarMonthPicker` dialog, calendar dialog mode, and date inspector.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SampleCalendarsScreen(
    ui: CalendarSampleState,
    state: CalendarSelectionState,
    hijriProvider: HijriDateProvider,
    hijriToday: HijriDate,
    onHeatmap: () -> Unit,
) {
    val calendar = ui.calendar
    val locale = ui.locale
    val catalogInfo = remember(calendar) {
        SampleCalendarCatalog.first { it.calendar == calendar }
    }
    val secondaryCalendar = if (calendar == SampleCalendar.Chinese && ui.chineseGregorianGrid) {
        SampleSecondaryCalendar.Chinese
    } else {
        ui.secondaryCalendar
    }
    val secondaryLabelProvider = remember(secondaryCalendar, hijriProvider, ui.chineseStyleName, ui.localeTag) {
        sampleSecondaryLabelProvider(
            secondary = secondaryCalendar,
            hijriDateProvider = hijriProvider,
            chineseStyle = ui.chineseStyle,
            locale = ui.locale,
        )
    }
    val secondaryAccessibilityProvider = remember(secondaryCalendar, hijriProvider, ui.chineseStyleName, ui.localeTag) {
        sampleSecondaryAccessibilityProvider(
            secondary = secondaryCalendar,
            hijriDateProvider = hijriProvider,
            chineseStyle = ui.chineseStyle,
            locale = ui.locale,
        )
    }
    val todayEpochDay = remember { LocalDate.now().toEpochDay() }
    val dateWindow = remember(ui.limitDateWindow, todayEpochDay) {
        if (ui.limitDateWindow) {
            CalendarDateWindow(
                minEpochDay = todayEpochDay - 30,
                maxEpochDay = todayEpochDay + 30,
            )
        } else {
            CalendarDateWindow()
        }
    }
    val isDateEnabled = dateWindow.isDateEnabled
    val effectiveFirstDay = sampleEffectiveFirstDayOfWeek(calendar, locale, ui.firstDayOfWeekOrNull)
    val inspectedEpochDay = state.selection.selectedDays.firstOrNull() ?: ui.anchor
    val conversions = remember(inspectedEpochDay, hijriProvider, ui.chineseStyleName, ui.localeTag) {
        sampleAllCalendarConversions(
            epochDay = inspectedEpochDay,
            hijriDateProvider = hijriProvider,
            chineseStyle = ui.chineseStyle,
            locale = ui.locale,
        )
    }

    CalendarSampleAdaptiveLayout(
        applySafeDrawing = false,
        header = {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${catalogInfo.title} Module",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${catalogInfo.artifact} · ${catalogInfo.summary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = ui::showChineseDemo)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        "CN Leap",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            CalendarSampleControls(ui)
        },
        content = {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = SampleCalendarViewMode.entries
                modes.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = ui.calendarViewMode == mode,
                        onClick = { ui.calendarViewModeName = mode.name },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        label = { Text(mode.label) },
                    )
                }
            }
            if (ui.useHeaderApi) {
                val navigation = rememberSampleMonthNavigation(
                    calendar = calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    hijriDateProvider = hijriProvider,
                    chineseStyle = ui.chineseStyle,
                    chineseGregorianGrid = ui.chineseGregorianGrid,
                ) { visible -> ui.showMonth(visible) }
                CalendarMonthHeader(
                    title = navigation.title,
                    state = navigation.state,
                    previousMonthContentDescription = "Previous month",
                    nextMonthContentDescription = "Next month",
                    todayLabel = sampleTodayDescription(locale),
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { ui.move(-1) }) { Text("Previous") }
                    Button(onClick = { ui.goToToday() }) { Text("Today") }
                    Button(onClick = { ui.move(1) }) { Text("Next") }
                }
            }
            ui.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            when (ui.calendarViewMode) {
                SampleCalendarViewMode.Month -> CalendarSampleViewport(
                    calendar = calendar,
                    anchor = ui.anchor,
                    monthCalendar = sampleMonthNavigationCalendar(calendar, ui.chineseGregorianGrid),
                    onVisibleMonthChanged = { ui.showMonth(it) },
                    minMonthWidth = sampleTargetMonthWidth(ui.showWeekNumbers),
                    maxColumns = ui.maxColumnsCap,
                ) { monthAnchor ->
                    SampleMonth(
                        calendar = calendar,
                        anchor = monthAnchor,
                        locale = locale,
                        state = state,
                        previousDays = ui.previousDays,
                        nextDays = ui.nextDays,
                        fixedSixRows = ui.fixedSixRows,
                        hijriProvider = hijriProvider,
                        hijriToday = hijriToday,
                        showHeader = !ui.useHeaderApi,
                        showWeekNumbers = ui.showWeekNumbers,
                        useIsoWeekNumber = ui.useIsoWeekNumber,
                        firstDayOfWeek = ui.firstDayOfWeekOrNull,
                        isDateEnabled = isDateEnabled,
                        keyboardNavigation = ui.keyboardNavigation,
                        onMonthStep = { ui.move(it) },
                        weekendStyling = ui.weekendStyling,
                        chineseStyle = ui.chineseStyle,
                        chineseGregorianGrid = ui.chineseGregorianGrid,
                        secondaryLabel = secondaryLabelProvider,
                        secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                    )
                }
                SampleCalendarViewMode.Week -> SampleWeek(
                    calendar = calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = state,
                    hijriProvider = hijriProvider,
                    hijriToday = hijriToday,
                    showWeekNumbers = ui.showWeekNumbers,
                    useIsoWeekNumber = ui.useIsoWeekNumber,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    isDateEnabled = isDateEnabled,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabelProvider,
                    secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                )
                SampleCalendarViewMode.Agenda -> SampleAgenda(
                    calendar = calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = state,
                    hijriProvider = hijriProvider,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    isDateEnabled = isDateEnabled,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabelProvider,
                    secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                )
                SampleCalendarViewMode.Day -> SampleDayView(anchorEpochDay = inspectedEpochDay)
            }
            if (ui.showWeek && ui.calendarViewMode != SampleCalendarViewMode.Week) {
                SampleWeek(
                    calendar = calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = state,
                    hijriProvider = hijriProvider,
                    hijriToday = hijriToday,
                    showWeekNumbers = ui.showWeekNumbers,
                    useIsoWeekNumber = ui.useIsoWeekNumber,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    isDateEnabled = isDateEnabled,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabelProvider,
                    secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                )
            }
            if (ui.showAgenda && ui.calendarViewMode != SampleCalendarViewMode.Agenda) {
                SampleAgenda(
                    calendar = calendar,
                    anchor = ui.anchor,
                    locale = locale,
                    state = state,
                    hijriProvider = hijriProvider,
                    firstDayOfWeek = ui.firstDayOfWeekOrNull,
                    isDateEnabled = isDateEnabled,
                    chineseStyle = ui.chineseStyle,
                    secondaryLabel = secondaryLabelProvider,
                    secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                )
            }
            if (ui.showChineseDetails && calendar == SampleCalendar.Chinese) {
                ChineseDetails(
                    anchor = ui.anchor,
                    selection = state.selection,
                    style = ui.chineseStyle,
                )
            }
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (state.selection.selectedDays.isNotEmpty()) {
                                "Selected Date Inspector"
                            } else {
                                "Month Anchor Date Inspector"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${LocalDate.ofEpochDay(inspectedEpochDay)} (#$inspectedEpochDay)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider()
                    conversions.forEach { conversion ->
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = conversion.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = conversion.formattedDate,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            conversion.detail?.let { detail ->
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        actions = {
            Text("Selected dates / range endpoints (ISO):")
            Text(state.selection.selectedDays.joinToString { LocalDate.ofEpochDay(it).toString() }.ifEmpty { "None" })
            val presets = remember(state.selection, effectiveFirstDay, todayEpochDay) {
                state.selection.presets(effectiveFirstDay, todayEpochDay)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AssistChip(
                    onClick = {
                        ui.modeName = TypeSelectDay.Single.name
                        state.onDayClick(todayEpochDay)
                    },
                    label = { Text("Preset: Today") },
                )
                AssistChip(
                    onClick = {
                        ui.modeName = TypeSelectDay.Range.name
                        val days = presets.thisWeek.selectedDays
                        if (days.size >= 2) state.selectRange(days.first(), days.last())
                    },
                    label = { Text("Preset: This week") },
                )
                AssistChip(
                    onClick = {
                        ui.modeName = TypeSelectDay.Range.name
                        val days = presets.thisMonth.selectedDays
                        if (days.size >= 2) state.selectRange(days.first(), days.last())
                    },
                    label = { Text("Preset: This month") },
                )
                AssistChip(
                    onClick = {
                        ui.modeName = TypeSelectDay.Range.name
                        val days = presets.lastSevenDays.selectedDays
                        if (days.size >= 2) state.selectRange(days.first(), days.last())
                    },
                    label = { Text("Preset: Last 7d") },
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(onClick = state::clear) { Text("Clear selection") }
                if (state.selection.mode == TypeSelectDay.Range) {
                    TextButton(
                        onClick = {
                            val drag = CalendarRangeDrag(ui.anchor, ui.anchor + 4)
                            state.selectRange(drag, dateWindow)
                        },
                    ) {
                        Text("Select 5-day range")
                    }
                }
                TextButton(onClick = { ui.showDialog = true }) { Text("Open dialog") }
                TextButton(onClick = { ui.showMonthPicker = true }) { Text("Pick month") }
                TextButton(onClick = onHeatmap) { Text("Compose heatmap demo") }
            }
        },
    )

    if (ui.showDialog) {
        AlertDialog(
            onDismissRequest = { ui.showDialog = false },
            confirmButton = { TextButton(onClick = { ui.showDialog = false }) { Text("Close") } },
            title = { Text("${calendar.name} calendar") },
            text = {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val dialogHeight = sampleDialogViewportHeight(maxHeight)
                    CalendarSampleViewport(
                        calendar = calendar,
                        anchor = ui.anchor,
                        monthCalendar = sampleMonthNavigationCalendar(calendar, ui.chineseGregorianGrid),
                        onVisibleMonthChanged = { ui.showMonth(it) },
                        showModeSelector = false,
                        showWindowLabel = false,
                        forcedMode = SampleDisplayMode.HorizontalPager,
                        viewportHeight = dialogHeight,
                        minMonthWidth = sampleTargetMonthWidth(ui.showWeekNumbers),
                    ) { monthAnchor ->
                        SampleMonth(
                            calendar = calendar,
                            anchor = monthAnchor,
                            locale = locale,
                            state = state,
                            previousDays = ui.previousDays,
                            nextDays = ui.nextDays,
                            fixedSixRows = ui.fixedSixRows,
                            hijriProvider = hijriProvider,
                            hijriToday = hijriToday,
                            showWeekNumbers = ui.showWeekNumbers,
                            useIsoWeekNumber = ui.useIsoWeekNumber,
                            firstDayOfWeek = ui.firstDayOfWeekOrNull,
                            isDateEnabled = isDateEnabled,
                            keyboardNavigation = ui.keyboardNavigation,
                            onMonthStep = { ui.move(it) },
                            weekendStyling = ui.weekendStyling,
                            chineseStyle = ui.chineseStyle,
                            chineseGregorianGrid = ui.chineseGregorianGrid,
                            secondaryLabel = secondaryLabelProvider,
                            secondaryAccessibilityLabel = secondaryAccessibilityProvider,
                        )
                    }
                }
            },
        )
    }

    if (ui.showMonthPicker) {
        val currentGregorian = GregorianYearMonth.fromEpochDay(ui.anchor)
        var pickerYear by rememberSaveable(ui.showMonthPicker) { mutableIntStateOf(currentGregorian.year) }
        val calendarLocale = locale.asCalendarLocale()
        AlertDialog(
            onDismissRequest = { ui.showMonthPicker = false },
            confirmButton = { TextButton(onClick = { ui.showMonthPicker = false }) { Text("Close") } },
            title = { Text("Pick month") },
            text = {
                CalendarMonthPicker(
                    yearRange = 1901..2099,
                    selectedYear = pickerYear.coerceIn(1901, 2099),
                    selectedMonth = currentGregorian.month,
                    onMonthSelected = { year, month ->
                        ui.showMonth(GregorianYearMonth(year, month).atDay(1))
                        ui.showMonthPicker = false
                    },
                    onYearChange = { pickerYear = it },
                    monthLabel = { month ->
                        val title = gregorianMonthData(
                            GregorianYearMonth(pickerYear.coerceIn(1901, 2099), month),
                            locale = calendarLocale,
                        ).title.substringBefore(' ')
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    previousYearContentDescription = "Previous year",
                    nextYearContentDescription = "Next year",
                )
            },
        )
    }
}
