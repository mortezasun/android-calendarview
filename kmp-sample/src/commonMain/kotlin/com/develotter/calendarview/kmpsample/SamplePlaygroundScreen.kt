package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale

internal enum class DemoMonthLayout {
    Single, VerticalList, HorizontalList, HorizontalPager, VerticalPager, AdaptiveColumns,
}

internal data class PlaygroundOptions(
    val calendar: DemoCalendar,
    val layout: DemoMonthLayout,
    val selectionMode: TypeSelectDay,
    val showMarkers: Boolean,
    val customStyle: Boolean,
    val limitRange: Boolean,
    val locale: CalendarLocale? = null,
    val firstDayOfWeek: Int? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SamplePlaygroundScreen(
    locale: CalendarLocale? = null,
    modifier: Modifier = Modifier,
    renderViewport: @Composable (PlaygroundOptions, (Long) -> Unit, (Long) -> Boolean) -> Unit,
    renderDialogMonth: @Composable (DemoCalendar) -> Unit,
    rangePolicyAccepts: (Long) -> Boolean,
) {
    val language = locale ?: CalendarLocale.English
    var calendarName by rememberSaveable { mutableStateOf(DemoCalendar.Gregorian.name) }
    var layoutName by rememberSaveable { mutableStateOf(DemoMonthLayout.Single.name) }
    var modeName by rememberSaveable { mutableStateOf(TypeSelectDay.Range.name) }
    var firstDayName by rememberSaveable { mutableStateOf(DemoFirstDayOfWeek.CalendarDefault.name) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var markers by rememberSaveable { mutableStateOf(true) }
    var customStyle by rememberSaveable { mutableStateOf(false) }
    var limitRange by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    val firstDay = DemoFirstDayOfWeek.valueOf(firstDayName)
    val options = PlaygroundOptions(
        calendar = DemoCalendar.valueOf(calendarName),
        layout = DemoMonthLayout.valueOf(layoutName),
        selectionMode = TypeSelectDay.valueOf(modeName),
        showMarkers = markers,
        customStyle = customStyle,
        limitRange = limitRange,
        locale = locale,
        firstDayOfWeek = firstDay.iso,
    )
    val selection = key(options.selectionMode, limitRange) {
        rememberCalendarSelectionState(mode = options.selectionMode)
    }
    val onDayClick: (Long) -> Unit = { day ->
        if (!limitRange || rangePolicyAccepts(day)) {
            selection.onDayClick(day)
        }
    }

    val controls: @Composable () -> Unit = {
        DemoChoices(
            title = SampleStrings.calendarLabel(language),
            items = DemoCalendar.entries,
            selected = options.calendar,
            label = { SampleStrings.calendarName(it, language) },
        ) {
            calendarName = it.name
        }
        DemoChoices(
            title = SampleStrings.layout(language),
            items = DemoMonthLayout.entries,
            selected = options.layout,
            label = { SampleStrings.monthLayoutName(it, language) },
        ) {
            layoutName = it.name
        }
        DemoChoices(
            title = SampleStrings.selection(language),
            items = TypeSelectDay.entries,
            selected = options.selectionMode,
            label = { SampleStrings.selectionModeName(it, language) },
        ) {
            modeName = it.name
        }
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

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(rtl, { rtl = !rtl }, { Text(SampleStrings.rtl(language)) })
            FilterChip(markers, { markers = !markers }, { Text(SampleStrings.markers(language)) })
            FilterChip(
                customStyle,
                { customStyle = !customStyle },
                { Text(SampleStrings.customStyle(language)) },
            )
            FilterChip(
                limitRange,
                { limitRange = !limitRange },
                { Text(SampleStrings.restrictDates(language)) },
            )
            OutlinedButton(onClick = { showDialog = true }) {
                Text(SampleStrings.previewDialog(language))
            }
        }
    }

    val preview: @Composable () -> Unit = {
        renderViewport(
            options,
            onDayClick,
            { day -> day in selection.selection },
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        BoxWithConstraints(modifier.fillMaxSize()) {
            // A phone-width or short window scrolls the whole page and gives the preview 520 dp;
            // a wide, tall window keeps the split view with the preview on the remaining height.
            val scrollPage = maxWidth < 840.dp || maxHeight < 720.dp
            if (scrollPage) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    controls()
                    Box(Modifier.fillMaxWidth().height(520.dp)) {
                        preview()
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    controls()
                    Box(Modifier.weight(1f)) {
                        preview()
                    }
                }
            }
        }
        if (showDialog) {
            CompositionLocalProvider(LocalPlaygroundFirstDayOfWeek provides firstDay.iso) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text(SampleStrings.calendarPreview(language)) },
                    text = { renderDialogMonth(options.calendar) },
                    confirmButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text(SampleStrings.close(language))
                        }
                    },
                )
            }
        }
    }
}
