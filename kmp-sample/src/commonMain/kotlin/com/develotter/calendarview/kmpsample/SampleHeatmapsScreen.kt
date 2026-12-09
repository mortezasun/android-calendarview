package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.CalendarLocale

internal enum class DemoHeatmapOrientation { WeeksAsColumns, WeeksAsRows }
internal enum class DemoHeatmapCells { Square, Rounded }

internal data class HeatmapOptions(
    val calendar: DemoCalendar,
    val orientation: DemoHeatmapOrientation,
    val palette: AppThemePalette,
    val cells: DemoHeatmapCells,
    val locale: CalendarLocale? = null,
    val firstDayOfWeek: Int? = null,
)

@Composable
internal fun SampleHeatmapsScreen(
    locale: CalendarLocale? = null,
    modifier: Modifier = Modifier,
    renderHeatmap: @Composable (HeatmapOptions, (String) -> Unit) -> Unit,
) {
    val language = locale ?: CalendarLocale.English
    val datasets = listOf(
        DemoCalendar.Gregorian,
        DemoCalendar.Hijri,
        DemoCalendar.SolarHijri,
        DemoCalendar.Chinese,
    )
    var calendarName by rememberSaveable { mutableStateOf(DemoCalendar.Gregorian.name) }
    var orientationName by rememberSaveable { mutableStateOf(DemoHeatmapOrientation.WeeksAsColumns.name) }
    var paletteName by rememberSaveable { mutableStateOf(AppThemePalette.Green.name) }
    var cellsName by rememberSaveable { mutableStateOf(DemoHeatmapCells.Rounded.name) }
    var firstDayName by rememberSaveable { mutableStateOf(DemoFirstDayOfWeek.CalendarDefault.name) }
    var details by rememberSaveable(calendarName) { mutableStateOf<String?>(null) }

    val firstDay = DemoFirstDayOfWeek.valueOf(firstDayName)
    val options = HeatmapOptions(
        calendar = DemoCalendar.valueOf(calendarName),
        orientation = DemoHeatmapOrientation.valueOf(orientationName),
        palette = AppThemePalette.valueOf(paletteName),
        cells = DemoHeatmapCells.valueOf(cellsName),
        locale = locale,
        firstDayOfWeek = firstDay.iso,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DemoChoices(
            title = SampleStrings.dataset(language),
            items = datasets,
            selected = options.calendar,
            label = { SampleStrings.calendarName(it, language) },
        ) {
            calendarName = it.name
        }
        DemoChoices(
            title = SampleStrings.orientation(language),
            items = DemoHeatmapOrientation.entries,
            selected = options.orientation,
            label = { SampleStrings.heatmapOrientationName(it, language) },
        ) {
            orientationName = it.name
        }
        DemoChoices(
            title = SampleStrings.palette(language),
            items = AppThemePalette.entries,
            selected = options.palette,
            label = { SampleStrings.paletteName(it, language) },
        ) {
            paletteName = it.name
        }
        DemoChoices(
            title = SampleStrings.cells(language),
            items = DemoHeatmapCells.entries,
            selected = options.cells,
            label = { SampleStrings.heatmapCellName(it, language) },
        ) {
            cellsName = it.name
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

        renderHeatmap(options) { details = it }
        Text(details ?: SampleStrings.selectCellHint(language))
    }
}
