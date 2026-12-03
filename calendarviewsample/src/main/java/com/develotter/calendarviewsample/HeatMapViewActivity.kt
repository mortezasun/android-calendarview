package com.develotter.calendarviewsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.hijri.OffsetHijriDateProvider
import com.develotter.calendarview.compose.CalendarYearHeatmap
import com.develotter.calendarview.compose.HeatmapBuckets
import com.develotter.calendarview.compose.HeatmapLegend
import com.develotter.calendarview.compose.HeatmapOrientation
import com.develotter.calendarview.compose.HeatmapStyle
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Heatmap demo rendered entirely in Compose using ComponentActivity and direct setContent. */
class HeatMapViewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SampleTheme {
                HeatmapSample()
            }
        }
    }
}

/** Demo color scales for [CalendarYearHeatmap]'s colorForIntensity. */
private enum class SampleHeatmapPalette { RedGreen, Green, Theme }

/** Demo cell geometries for [HeatmapStyle]. */
private enum class SampleHeatmapCells { Default, Compact, Rounded }

/** Demo today-border colors, mirroring todayBorderColor of the month views. */
private enum class SampleTodayColor { Theme, Blue, Magenta }

private val firstDayOptions = listOf<DayOfWeek?>(
    null,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
)

private val sampleHeatmapBuckets = HeatmapBuckets(listOf(0.25f, 0.5f, 0.75f))

/**
 * Deterministic synthetic intensities; no user activity or persistence is implied.
 * Offers the same configuration as the month demo (locale, RTL, first weekday, disabled
 * dates, selection modes) plus heatmap-specific orientation, palette, cell style, stepped buckets
 * + legend, and dialog mode.
 */
@Composable
internal fun HeatmapSample(applySafeDrawing: Boolean = true) {
    var calendarName by rememberSaveable { mutableStateOf(SampleCalendar.Gregorian.name) }
    val calendar = SampleCalendar.valueOf(calendarName)
    var hijriOffset by rememberSaveable { mutableIntStateOf(0) }
    val hijriProvider = remember(hijriOffset) { OffsetHijriDateProvider(hijriOffset) }
    var year by rememberSaveable(calendarName, hijriOffset) {
        mutableIntStateOf(sampleHeatmapCurrentYear(calendar, hijriDateProvider = hijriProvider))
    }
    var labels by rememberSaveable { mutableStateOf(true) }
    var header by rememberSaveable { mutableStateOf(true) }
    var localeTag by rememberSaveable { mutableStateOf("en") }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var firstDayIndex by rememberSaveable { mutableIntStateOf(0) }
    var disableFuture by rememberSaveable { mutableStateOf(false) }
    var useBuckets by rememberSaveable { mutableStateOf(false) }
    var showHeatmapDialog by rememberSaveable { mutableStateOf(false) }
    var orientationName by rememberSaveable { mutableStateOf(HeatmapOrientation.WeeksAsColumns.name) }
    var paletteName by rememberSaveable { mutableStateOf(SampleHeatmapPalette.RedGreen.name) }
    var cellsName by rememberSaveable { mutableStateOf(SampleHeatmapCells.Default.name) }
    var todayColorName by rememberSaveable { mutableStateOf(SampleTodayColor.Theme.name) }
    var modeName by rememberSaveable { mutableStateOf(TypeSelectDay.None.name) }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    val mode = TypeSelectDay.valueOf(modeName)
    val state = rememberCalendarSelectionState(mode)
    val locale = Locale.forLanguageTag(localeTag)
    val firstDay = firstDayOptions[firstDayIndex]
    val yearRange = remember(calendar) { sampleHeatmapYearRange(calendar) }
    val months = remember(calendar, year, localeTag, firstDay, disableFuture, hijriOffset) {
        val today = LocalDate.now()
        runCatching {
            sampleHeatmapYear(
                calendar, year, locale, today = today, firstDayOfWeek = firstDay,
                hijriDateProvider = hijriProvider,
                isDateEnabled = { !disableFuture || !it.isAfter(today) },
            )
        }
    }
    val scheme = MaterialTheme.colorScheme
    val colorForIntensity: (Float) -> Color = when (SampleHeatmapPalette.valueOf(paletteName)) {
        SampleHeatmapPalette.RedGreen -> { value -> lerp(Color.Red, Color.Green, value) }
        SampleHeatmapPalette.Green -> { value -> lerp(Color(0xFFEBEDF0), Color(0xFF216E39), value) }
        SampleHeatmapPalette.Theme -> { value -> lerp(scheme.surfaceVariant, scheme.primary, value) }
    }
    val style = when (SampleHeatmapCells.valueOf(cellsName)) {
        SampleHeatmapCells.Default -> HeatmapStyle()
        SampleHeatmapCells.Compact -> HeatmapStyle(cellSize = 28.dp, cellSpacing = 2.dp, weekdayLabelWidth = 40.dp)
        SampleHeatmapCells.Rounded -> HeatmapStyle(
            cellSize = 40.dp, cellSpacing = 4.dp, cellShape = RoundedCornerShape(8.dp), weekdayLabelWidth = 48.dp,
        )
    }
    val todayBorderColor = when (SampleTodayColor.valueOf(todayColorName)) {
        SampleTodayColor.Theme -> scheme.tertiary
        SampleTodayColor.Blue -> Color(0xFF1565C0)
        SampleTodayColor.Magenta -> Color(0xFFC2185B)
    }
    val activeBuckets = if (useBuckets) sampleHeatmapBuckets else null

    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Surface(Modifier.fillMaxSize()) {
            CalendarSampleAdaptiveLayout(
                applySafeDrawing = applySafeDrawing,
                header = {
                    Text("${calendar.name} heatmap: $year", style = MaterialTheme.typography.headlineSmall)
                    val orientation = HeatmapOrientation.valueOf(orientationName)
                    Text(
                        if (orientation == HeatmapOrientation.WeeksAsColumns) {
                            "Synthetic demo data. Swipe each month horizontally to see all weeks."
                        } else {
                            "Synthetic demo data. Each row is one week."
                        },
                    )
                    ChipRow {
                        SampleCalendar.entries.forEach { item ->
                            FilterChip(
                                selected = calendar == item,
                                onClick = { calendarName = item.name; selected = null },
                                label = { Text(item.name) },
                            )
                        }
                    }
                    if (calendar == SampleCalendar.Hijri) {
                        ChipRow {
                            Text("Hijri method")
                            listOf(-1, 0, 1).forEach { offset ->
                                FilterChip(
                                    selected = hijriOffset == offset,
                                    onClick = { hijriOffset = offset; selected = null },
                                    label = {
                                        Text(
                                            when (offset) {
                                                -1 -> "−1 day"
                                                0 -> "Umm al-Qura"
                                                else -> "+1 day"
                                            },
                                        )
                                    },
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = year > yearRange.first,
                            onClick = { year--; selected = null },
                        ) { Text("Previous") }
                        Button(
                            enabled = year < yearRange.last,
                            onClick = { year++; selected = null },
                        ) { Text("Next") }
                    }
                    ChipRow {
                        TypeSelectDay.entries.forEach { item ->
                            FilterChip(selected = mode == item, onClick = { modeName = item.name }, label = { Text(item.name) })
                        }
                    }
                    ChipRow {
                        SampleLanguageTags.forEach { tag ->
                            FilterChip(selected = localeTag == tag, onClick = { localeTag = tag }, label = { Text(tag) })
                        }
                        Text("RTL")
                        Switch(checked = rtl, onCheckedChange = { rtl = it })
                    }
                    ChipRow {
                        Text("First day")
                        firstDayOptions.forEachIndexed { index, day ->
                            FilterChip(
                                selected = firstDayIndex == index,
                                onClick = { firstDayIndex = index },
                                label = { Text(day?.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) ?: "Default") },
                            )
                        }
                    }
                    ChipRow {
                        HeatmapOrientation.entries.forEach { item ->
                            FilterChip(
                                selected = orientationName == item.name,
                                onClick = { orientationName = item.name },
                                label = { Text(if (item == HeatmapOrientation.WeeksAsColumns) "Weeks as columns" else "Weeks as rows") },
                            )
                        }
                    }
                    ChipRow {
                        Text("Colors")
                        SampleHeatmapPalette.entries.forEach { item ->
                            FilterChip(selected = paletteName == item.name, onClick = { paletteName = item.name }, label = { Text(item.name) })
                        }
                    }
                    ChipRow {
                        Text("Cells")
                        SampleHeatmapCells.entries.forEach { item ->
                            FilterChip(selected = cellsName == item.name, onClick = { cellsName = item.name }, label = { Text(item.name) })
                        }
                    }
                    ChipRow {
                        Text("Today border")
                        SampleTodayColor.entries.forEach { item ->
                            FilterChip(selected = todayColorName == item.name, onClick = { todayColorName = item.name }, label = { Text(item.name) })
                        }
                    }
                    ChipRow {
                        Text("Header")
                        Switch(checked = header, onCheckedChange = { header = it })
                        Text("Weekday labels")
                        Switch(checked = labels, onCheckedChange = { labels = it })
                        Text("Disable future days")
                        Switch(checked = disableFuture, onCheckedChange = { disableFuture = it })
                        Text("Stepped buckets")
                        Switch(checked = useBuckets, onCheckedChange = { useBuckets = it })
                    }
                },
                content = {
                    val orientation = HeatmapOrientation.valueOf(orientationName)
                    if (activeBuckets != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Bucket legend", style = MaterialTheme.typography.labelMedium)
                            HeatmapLegend(
                                buckets = activeBuckets,
                                style = style,
                                colorForIntensity = colorForIntensity,
                                label = { bucket ->
                                    Text(
                                        text = when (bucket) {
                                            0 -> "0%"
                                            1 -> "25%"
                                            2 -> "50%"
                                            else -> "75%+"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                contentDescription = { bucket -> "Intensity bucket ${bucket + 1}" },
                            )
                        }
                    }
                    months.fold(
                        onSuccess = { monthData ->
                            CalendarYearHeatmap(
                                months = monthData,
                                onDayClick = { day ->
                                    if (mode == TypeSelectDay.None) selected = day.epochDay else state.onDayClick(day.epochDay)
                                },
                                showWeekdayLabels = labels,
                                showHeader = header,
                                orientation = orientation,
                                style = style,
                                selection = if (mode == TypeSelectDay.None) null else state.selection,
                                todayBorderColor = todayBorderColor,
                                header = { Text(it, style = MaterialTheme.typography.titleMedium) },
                                weekdayContent = { Text(it, style = MaterialTheme.typography.labelSmall) },
                                buckets = activeBuckets,
                                colorForIntensity = colorForIntensity,
                            )
                        },
                        onFailure = { error ->
                            Text(
                                error.message ?: "Unsupported calendar year",
                                color = MaterialTheme.colorScheme.error,
                            )
                        },
                    )
                },
                actions = {
                    if (mode != TypeSelectDay.None) {
                        Text("Selected dates / range endpoints (ISO):")
                        Text(state.selection.selectedDays.joinToString { LocalDate.ofEpochDay(it).toString() }.ifEmpty { "None" })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (mode != TypeSelectDay.None) {
                            TextButton(onClick = state::clear) { Text("Clear selection") }
                        }
                        TextButton(onClick = { showHeatmapDialog = true }) { Text("Open heatmap dialog") }
                    }
                },
            )
        }
    }
    if (showHeatmapDialog) {
        val orientation = HeatmapOrientation.valueOf(orientationName)
        AlertDialog(
            onDismissRequest = { showHeatmapDialog = false },
            confirmButton = { TextButton(onClick = { showHeatmapDialog = false }) { Text("Close") } },
            title = { Text("${calendar.name} heatmap ($year)") },
            text = {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val dialogHeight = sampleDialogViewportHeight(maxHeight)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dialogHeight)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        months.fold(
                            onSuccess = { monthData ->
                                CalendarYearHeatmap(
                                    months = monthData.take(3),
                                    onDayClick = { day ->
                                        if (mode == TypeSelectDay.None) {
                                            selected = day.epochDay
                                        } else {
                                            state.onDayClick(day.epochDay)
                                        }
                                    },
                                    showWeekdayLabels = labels,
                                    showHeader = header,
                                    orientation = orientation,
                                    style = style,
                                    selection = if (mode == TypeSelectDay.None) null else state.selection,
                                    todayBorderColor = todayBorderColor,
                                    header = { Text(it, style = MaterialTheme.typography.titleMedium) },
                                    weekdayContent = { Text(it, style = MaterialTheme.typography.labelSmall) },
                                    buckets = activeBuckets,
                                    colorForIntensity = colorForIntensity,
                                )
                            },
                            onFailure = { error ->
                                Text(
                                    error.message ?: "Unsupported calendar year",
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                        )
                    }
                }
            },
        )
    }
    selected?.let { epochDay ->
        val day = months.getOrNull()
            ?.asSequence()
            ?.flatMap { month -> month.weeks.asSequence().flatten() }
            ?.filterNotNull()
            ?.firstOrNull { it.epochDay == epochDay }
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(day?.label ?: "") },
            text = { Text("Demo intensity: ${day?.intensity ?: 0f}") },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}
