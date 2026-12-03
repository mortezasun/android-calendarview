package com.develotter.calendarviewsample

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.enums.TypeSelectDay
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

internal val SampleFirstDayOptions: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6, 7)

internal fun sampleFirstDayLabel(isoDay: Int): String = if (isoDay in 1..7) {
    DayOfWeek.of(isoDay).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
} else {
    "Default"
}

/**
 * Unified configuration controls for the Calendars tab: primary & secondary calendar, first day
 * of week, selection mode & policies, locale/RTL, grid/display toggles, adaptive column cap, and
 * engine-specific options.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CalendarSampleControls(state: CalendarSampleState) {
    val calendar = state.calendar
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Primary calendar",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SampleCalendar.entries.forEach { item ->
                FilterChip(
                    selected = calendar == item,
                    onClick = { state.selectCalendar(item) },
                    label = { Text(item.name) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Secondary label calendar",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val swappableTarget = state.secondaryCalendar.toSampleCalendarOrNull()
            if (swappableTarget != null && swappableTarget != calendar) {
                IconButton(
                    onClick = {
                        val previousPrimary = calendar.toSecondaryCalendar()
                        state.selectCalendar(swappableTarget)
                        state.secondaryCalendarName = previousPrimary.name
                    },
                ) {
                    Icon(
                        SampleIcons.SwapCalendar,
                        contentDescription = "Swap primary and secondary calendars",
                    )
                }
            }
        }
        SecondaryCalendarSelector(
            selected = state.secondaryCalendar,
            onSelect = { state.secondaryCalendarName = it.name },
            showTitle = false,
        )

        Text(
            "First day of week",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SampleFirstDayOptions.forEach { isoDay ->
                FilterChip(
                    selected = state.firstDayOfWeek == isoDay,
                    onClick = { state.firstDayOfWeek = isoDay },
                    label = { Text(sampleFirstDayLabel(isoDay)) },
                )
            }
        }

        Text(
            "Selection & policy",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TypeSelectDay.entries.forEach { mode ->
                FilterChip(
                    selected = mode.name == state.modeName,
                    onClick = { state.modeName = mode.name },
                    label = { Text(mode.name) },
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Range 2–14 days")
            Switch(checked = state.limitRange, onCheckedChange = { state.limitRange = it })
            Text("±30d window")
            Switch(checked = state.limitDateWindow, onCheckedChange = { state.limitDateWindow = it })
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            SampleLanguageTags.forEach { tag ->
                FilterChip(
                    selected = state.localeTag == tag,
                    onClick = { state.localeTag = tag },
                    label = { Text(tag) },
                )
            }
            Text("RTL")
            Switch(checked = state.rtl, onCheckedChange = { state.rtl = it })
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Previous month days")
            Switch(checked = state.previousDays, onCheckedChange = { state.previousDays = it })
            Text("Next month days")
            Switch(checked = state.nextDays, onCheckedChange = { state.nextDays = it })
            Text("Fixed 6 rows")
            Switch(checked = state.fixedSixRows, onCheckedChange = { state.fixedSixRows = it })
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Week numbers")
            Switch(checked = state.showWeekNumbers, onCheckedChange = { state.showWeekNumbers = it })
            Text("ISO week #")
            Switch(checked = state.useIsoWeekNumber, onCheckedChange = { state.useIsoWeekNumber = it })
            Text("Custom style")
            Switch(checked = state.customStyle, onCheckedChange = { state.customStyle = it })
            Text("Weekend styling")
            Switch(checked = state.weekendStyling, onCheckedChange = { state.weekendStyling = it })
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Library month header")
            Switch(checked = state.useHeaderApi, onCheckedChange = { state.useHeaderApi = it })
            Text("Keyboard nav")
            Switch(checked = state.keyboardNavigation, onCheckedChange = { state.keyboardNavigation = it })
            Text("Inline week")
            Switch(checked = state.showWeek, onCheckedChange = { state.showWeek = it })
            Text("Inline agenda")
            Switch(checked = state.showAgenda, onCheckedChange = { state.showAgenda = it })
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Max columns", style = MaterialTheme.typography.labelMedium)
            listOf(0 to "Auto", 1 to "1 col", 2 to "2 cols", 3 to "3 cols").forEach { (cap, label) ->
                FilterChip(
                    selected = state.maxColumns == cap,
                    onClick = { state.maxColumns = cap },
                    label = { Text(label) },
                )
            }
        }

        when (calendar) {
            SampleCalendar.Chinese -> {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Chinese labels")
                    ChineseTextStyle.entries.forEach { style ->
                        FilterChip(
                            selected = state.chineseStyle == style,
                            onClick = { state.chineseStyleName = style.name },
                            label = { Text(chineseStyleChipLabel(style)) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(onClick = state::showChineseDemo) {
                        Text("2023 Leap 2nd Month")
                    }
                    Text("Gregorian grid + Chinese labels")
                    Switch(
                        checked = state.chineseGregorianGrid,
                        onCheckedChange = { state.chineseGregorianGrid = it },
                    )
                    Text("Details")
                    Switch(
                        checked = state.showChineseDetails,
                        onCheckedChange = { state.showChineseDetails = it },
                    )
                }
            }
            SampleCalendar.Hijri -> {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Hijri method")
                    listOf(-1, 0, 1).forEach { offset ->
                        FilterChip(
                            selected = state.hijriOffset == offset,
                            onClick = { state.hijriOffset = offset },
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
            SampleCalendar.SolarHijriNative -> {
                val solarDate = runCatching { SolarHijriDate.fromEpochDay(state.anchor) }.getOrNull()
                if (solarDate != null) {
                    val leapLabel = if (solarDate.isLeapYear()) {
                        "Leap year (${solarDate.year} SH · Esfand has 30 days)"
                    } else {
                        "Common year (${solarDate.year} SH · Esfand has 29 days)"
                    }
                    Text(
                        text = "Borkowski Astronomical Engine: $leapLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            SampleCalendar.SolarHijri, SampleCalendar.Gregorian -> Unit
        }
    }
}

/** Shared wrapping picker to attach any alternative calendar module as secondary day labels. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SecondaryCalendarSelector(
    selected: SampleSecondaryCalendar,
    onSelect: (SampleSecondaryCalendar) -> Unit,
    showTitle: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showTitle) {
            Text(
                "Secondary label calendar",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SampleSecondaryCalendar.entries.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text("2nd: ${option.label}") },
                )
            }
        }
    }
}

internal fun chineseStyleChipLabel(style: ChineseTextStyle): String = when (style) {
    ChineseTextStyle.English -> "EN"
    ChineseTextStyle.SimplifiedChinese -> "简体"
    ChineseTextStyle.TraditionalChinese -> "繁體"
    ChineseTextStyle.Numeric -> "1/2"
}

internal fun SampleSecondaryCalendar.toSampleCalendarOrNull(): SampleCalendar? = when (this) {
    SampleSecondaryCalendar.None -> null
    SampleSecondaryCalendar.Gregorian -> SampleCalendar.Gregorian
    SampleSecondaryCalendar.Hijri -> SampleCalendar.Hijri
    SampleSecondaryCalendar.SolarHijri -> SampleCalendar.SolarHijri
    SampleSecondaryCalendar.SolarHijriNative -> SampleCalendar.SolarHijriNative
    SampleSecondaryCalendar.Chinese -> SampleCalendar.Chinese
}

internal fun SampleCalendar.toSecondaryCalendar(): SampleSecondaryCalendar = when (this) {
    SampleCalendar.Gregorian -> SampleSecondaryCalendar.Gregorian
    SampleCalendar.Hijri -> SampleSecondaryCalendar.Hijri
    SampleCalendar.SolarHijri -> SampleSecondaryCalendar.SolarHijri
    SampleCalendar.SolarHijriNative -> SampleSecondaryCalendar.SolarHijriNative
    SampleCalendar.Chinese -> SampleSecondaryCalendar.Chinese
}
