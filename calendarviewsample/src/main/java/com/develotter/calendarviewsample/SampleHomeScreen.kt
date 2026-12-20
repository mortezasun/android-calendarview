package com.develotter.calendarviewsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate

private data class SampleFeatureItem(
    val title: String,
    val module: String,
    val description: String,
)

private val SampleLibraryFeatures: List<SampleFeatureItem> = listOf(
    SampleFeatureItem(
        title = "Dynamic Secondary Calendar Labels & 7 Locales",
        module = ":library + all 5 engines",
        description = "Overlay any calendar engine as a second label and screen-reader description across Month, Week, and Agenda views, with caller-selected CalendarLocale (en, de, fa, ar, fr, es, zh) and configurable first day of week.",
    ),
    SampleFeatureItem(
        title = "Saveable Selection, Presets, Window & Range Drag",
        module = ":library",
        description = "Single, Multiple, and Range selections keyed by epoch day with rememberSaveable, CalendarRangePolicy, CalendarDateWindow, CalendarSelection.presets, and CalendarRangeDrag.",
    ),
    SampleFeatureItem(
        title = "Scalable Month Containers, Picker & Dialogs",
        module = ":library",
        description = "Vertical/horizontal CalendarMonthList, CalendarMonthPager, CalendarMonthColumns (with maxColumns cap), CalendarMonthHeader, CalendarMonthPicker, and dialog previews.",
    ),
    SampleFeatureItem(
        title = "Week Grid, Agenda, Day Timeline & Styling",
        module = ":library",
        description = "CalendarWeekGrid (with opt-in ISO week numbers), CalendarAgenda, CalendarDayView with overlap layout, CalendarDayMarker dots, keyboard navigation, and calendarDayContent weekend styling.",
    ),
    SampleFeatureItem(
        title = "Contribution Heatmaps, Buckets & Legend",
        module = ":library + engines",
        description = "CalendarYearHeatmap with WeeksAsColumns or WeeksAsRows orientation, HeatmapStyle geometry, stepped HeatmapBuckets + HeatmapLegend, and dialog mode.",
    ),
    SampleFeatureItem(
        title = "Adaptive Layout, Foldables & Accessibility",
        module = "Sample + :library",
        description = "Material 3 navigation rail/bar adaptation, physical hinge awareness via WindowInfoTracker, full RTL layout support, and merged semantics.",
    ),
    SampleFeatureItem(
        title = "Booking Reference & Calendar Switch",
        module = "Sample + :library",
        description = "Deterministic March 2026 fixture with a two-night range, unavailable-day reason, adaptive agenda pane, calendar switching and visible date-window reporting.",
    ),
)

/**
 * Landing showcase listing the project's capabilities, live multi-calendar date conversions for
 * today, and direct entry cards for each published calendar module.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SampleHomeScreen(
    ui: CalendarSampleState,
    modifier: Modifier = Modifier,
) {
    val todayEpochDay = remember { LocalDate.now().toEpochDay() }
    val todayConversions = remember(todayEpochDay, ui.chineseStyleName, ui.hijriOffset, ui.localeTag) {
        sampleAllCalendarConversions(
            epochDay = todayEpochDay,
            chineseStyle = ui.chineseStyle,
            locale = ui.locale,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = "KMP 3.2.0 · Compose Multiplatform",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "Multi-Calendar Compose Toolkit",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Stateless, epoch-day driven calendars for Gregorian, Hijri, Solar Hijri, and Chinese Lunar systems with dynamic cross-calendar secondary labels.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(onClick = { ui.navigateTo(SampleDestination.Calendars) }) {
                        Icon(SampleIcons.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explore Calendars")
                    }
                    OutlinedButton(onClick = { ui.navigateTo(SampleDestination.Booking) }) {
                        Icon(SampleIcons.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Booking Reference")
                    }
                    OutlinedButton(onClick = { ui.navigateTo(SampleDestination.Heatmaps) }) {
                        Icon(SampleIcons.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View Heatmaps")
                    }
                }
                Text(
                    text = "Booking journey: select March 21–23, open the Check-in agenda entry, switch to Solar Hijri and return to Month.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Today Across All Calendars",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Epoch $todayEpochDay",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider()
                todayConversions.forEach { conversion ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = conversion.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = conversion.formattedDate,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        conversion.detail?.let { detail ->
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssistChip(
                        onClick = {
                            ui.openCalendar(SampleCalendar.Gregorian, SampleSecondaryCalendar.Hijri)
                        },
                        label = { Text("Try Gregorian + Hijri") },
                    )
                    AssistChip(
                        onClick = {
                            ui.openCalendar(SampleCalendar.Gregorian, SampleSecondaryCalendar.Chinese)
                        },
                        label = { Text("Try Gregorian + Chinese") },
                    )
                    AssistChip(
                        onClick = {
                            ui.openCalendar(SampleCalendar.SolarHijriNative, SampleSecondaryCalendar.Gregorian)
                        },
                        label = { Text("Try SolarHijri + Gregorian") },
                    )
                }
            }
        }

        Text(
            text = "Calendar Modules",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        SampleCalendarCatalog.forEach { info ->
            val suggestedSecondary = when (info.calendar) {
                SampleCalendar.Gregorian -> SampleSecondaryCalendar.Hijri
                else -> SampleSecondaryCalendar.Gregorian
            }
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = info.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = info.artifact,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = info.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    info.highlights.forEach { bullet ->
                        Text(
                            text = "• $bullet",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(onClick = { ui.openCalendar(info.calendar) }) {
                            Text("Explore ${info.calendar.name}")
                            Spacer(Modifier.width(6.dp))
                            Icon(SampleIcons.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        OutlinedButton(
                            onClick = { ui.openCalendar(info.calendar, suggestedSecondary) },
                        ) {
                            Text("+ ${suggestedSecondary.label}")
                        }
                    }
                }
            }
        }

        Text(
            text = "Library Capabilities",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        SampleLibraryFeatures.forEach { feature ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = feature.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = feature.module,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = feature.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
