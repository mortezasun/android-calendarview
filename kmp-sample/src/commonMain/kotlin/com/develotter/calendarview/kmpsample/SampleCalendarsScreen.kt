package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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

        selectedDay?.let { day ->
            Text(SampleStrings.selectedDate(language), style = MaterialTheme.typography.titleSmall)
            dateDetails(day).forEach { Text(it) }
        }

        Box(Modifier.weight(1f)) {
            renderCalendar(options) { selectedDay = it }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> DemoChoices(
    title: String,
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Text(title, style = MaterialTheme.typography.labelLarge)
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
