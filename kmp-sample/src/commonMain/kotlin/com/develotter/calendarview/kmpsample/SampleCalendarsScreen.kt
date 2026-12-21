package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.CalendarLocale

internal enum class DemoCalendarView { Month, Week, Agenda }
internal enum class DemoChineseScript { Simplified, Traditional, Pinyin, Numeric }

internal data class CalendarExplorerOptions(
    val calendar: DemoCalendar,
    val secondaryCalendar: DemoCalendar?,
    val view: DemoCalendarView,
    val selectedEpochDay: Long?,
    val hijriOffset: Int,
    val chineseScript: DemoChineseScript,
    val chineseLeapMonthRequest: Int,
    val locale: CalendarLocale? = null,
    val firstDayOfWeek: Int? = null,
)

@Composable
internal fun SampleCalendarsScreen(
    calendar: DemoCalendar,
    onCalendarChange: (DemoCalendar) -> Unit,
    dateDetails: (Long) -> List<String>,
    locale: CalendarLocale? = null,
    modifier: Modifier = Modifier,
    renderCalendar: @Composable (CalendarExplorerOptions, (Long) -> Unit) -> Unit,
) {
    val language = locale ?: CalendarLocale.English
    var secondaryName by rememberSaveable { mutableStateOf<String?>(null) }
    var viewName by rememberSaveable { mutableStateOf(DemoCalendarView.Month.name) }
    var firstDayName by rememberSaveable { mutableStateOf(DemoFirstDayOfWeek.CalendarDefault.name) }
    var selectedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var hijriOffset by rememberSaveable { mutableStateOf(0) }
    var scriptName by rememberSaveable { mutableStateOf(DemoChineseScript.Simplified.name) }
    var leapMonthRequest by rememberSaveable { mutableStateOf(0) }

    val secondary = secondaryName?.let(DemoCalendar::valueOf)?.takeUnless { it == calendar }
    val firstDay = DemoFirstDayOfWeek.valueOf(firstDayName)
    val options = CalendarExplorerOptions(
        calendar = calendar,
        secondaryCalendar = secondary,
        view = DemoCalendarView.valueOf(viewName),
        selectedEpochDay = selectedDay,
        hijriOffset = hijriOffset,
        chineseScript = DemoChineseScript.valueOf(scriptName),
        chineseLeapMonthRequest = leapMonthRequest,
        locale = locale,
        firstDayOfWeek = firstDay.iso,
    )

    val controls: @Composable () -> Unit = {
        DemoChoices(
            title = SampleStrings.primaryCalendar(language),
            items = DemoCalendar.entries,
            selected = calendar,
            label = { SampleStrings.calendarName(it, language) },
            onSelect = onCalendarChange,
        )
        DemoChoices(
            title = SampleStrings.secondaryCalendar(language),
            items = listOf(null) + DemoCalendar.entries.filterNot { it == calendar },
            selected = secondary,
            label = { it?.let { selected -> SampleStrings.calendarName(selected, language) } ?: SampleStrings.none(language) },
            onSelect = { secondaryName = it?.name },
        )
        DemoChoices(
            title = SampleStrings.view(language),
            items = DemoCalendarView.entries,
            selected = options.view,
            label = { SampleStrings.calendarViewName(it, language) },
        ) { viewName = it.name }
        DemoChoices(
            title = SampleStrings.firstDay(language),
            items = DemoFirstDayOfWeek.entries,
            selected = firstDay,
            label = { SampleStrings.firstDayName(it, language) },
        ) {
            firstDayName = it.name
        }
        Text(
            text = sampleWeekdayOrderPreview(firstDay.iso, locale)
                ?: SampleStrings.firstDayHint(language),
            style = MaterialTheme.typography.bodySmall,
        )

        if (calendar == DemoCalendar.Hijri) {
            DemoChoices(
                title = SampleStrings.hijriDayOffset(language),
                items = listOf(-1, 0, 1),
                selected = hijriOffset,
                label = Int::toString,
            ) {
                hijriOffset = it
            }
        }
        if (calendar == DemoCalendar.Chinese) {
            DemoChoices(
                title = SampleStrings.chineseScript(language),
                items = DemoChineseScript.entries,
                selected = options.chineseScript,
                label = { SampleStrings.chineseScriptName(it, language) },
            ) {
                scriptName = it.name
            }
            OutlinedButton(onClick = { leapMonthRequest++ }) {
                Text(SampleStrings.showLeapMonth(language))
            }
        }
    }

    // Kept out of the scrollable controls so a picked day is always visible on compact windows.
    val selectedInfo: @Composable () -> Unit = {
        selectedDay?.let { day ->
            Text(SampleStrings.selectedDate(language), style = MaterialTheme.typography.titleSmall)
            dateDetails(day).forEach { Text(it) }
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // Wide windows keep the controls beside the preview instead of stacking them above it.
        if (maxWidth >= 900.dp) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    controls()
                    selectedInfo()
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxSize(),
                        ) {
                            renderCalendar(options) { selectedDay = it }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Cap the controls at half the height so the preview keeps its space on short
                // windows, and let the controls scroll when they need more room.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    controls()
                }
                selectedInfo()
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    renderCalendar(options) { selectedDay = it }
                }
            }
        }
    }
}

@Composable
internal fun <T> DemoChoices(
    title: String,
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
    DemoChoiceChips(items = items, selected = selected, label = label, onSelect = onSelect)
}

/** Chip row without its own heading, for callers that already render a section title. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> DemoChoiceChips(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            FilterChip(
                selected = item == selected,
                onClick = { onSelect(item) },
                label = { Text(label(item)) },
            )
        }
    }
}
