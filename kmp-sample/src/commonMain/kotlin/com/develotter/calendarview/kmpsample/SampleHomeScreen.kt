package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.CalendarLocale

internal enum class DemoCalendar { Gregorian, Hijri, SolarHijri, SolarHijriNative, Chinese }

internal enum class DemoPage { Home, Booking, Calendars, Playground, Heatmaps, Settings }

@Composable
internal fun SampleHomeScreen(
    todayLabels: Map<DemoCalendar, String>,
    language: CalendarLocale,
    onOpenCalendar: (DemoCalendar) -> Unit,
    onNavigate: (DemoPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(SampleStrings.appTitle(language), style = MaterialTheme.typography.headlineMedium)

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = SampleStrings.bookingTitle(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = SampleStrings.bookingHomeBody(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(onClick = { onNavigate(DemoPage.Booking) }) {
                    Text(SampleStrings.bookingOpen(language))
                }
            }
        }

        Text(SampleStrings.todayAcrossCalendars(language), style = MaterialTheme.typography.titleLarge)

        DemoCalendar.entries.forEach { calendar ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onOpenCalendar(calendar) },
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = SampleStrings.calendarName(calendar, language),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = todayLabels.getValue(calendar),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = SampleStrings.exploreLibrary(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(SampleStrings.exploreLibraryBody(language))
                DemoPage.entries.filterNot { it == DemoPage.Home }.forEach { page ->
                    FilledTonalButton(onClick = { onNavigate(page) }) {
                        Text(SampleStrings.pageTitle(page, language))
                    }
                }
            }
        }
    }
}
