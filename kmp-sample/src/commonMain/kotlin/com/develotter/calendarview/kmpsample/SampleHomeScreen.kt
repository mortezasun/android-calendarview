package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.CalendarLocale

@Composable
internal fun SampleHomeScreen(
    todayLabels: Map<DemoCalendar, String>,
    language: CalendarLocale,
    onOpenCalendar: (DemoCalendar) -> Unit,
    onNavigate: (DemoPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val gridColumns = when {
            maxWidth >= 960.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }
        val sideBySide = maxWidth >= 860.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            HomeHero(
                todayLabel = todayLabels.getValue(DemoCalendar.Gregorian),
                language = language,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SampleSectionTitle(SampleStrings.todayAcrossCalendars(language))
                SampleAdaptiveGrid(
                    itemCount = DemoCalendar.entries.size,
                    columns = gridColumns,
                ) { index ->
                    val calendar = DemoCalendar.entries[index]
                    CalendarSummaryCard(
                        calendar = calendar,
                        dateLabel = todayLabels.getValue(calendar),
                        language = language,
                        onClick = { onOpenCalendar(calendar) },
                    )
                }
            }

            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    BookingPromoCard(
                        language = language,
                        modifier = Modifier.weight(1f),
                        onOpen = { onNavigate(DemoPage.Booking) },
                    )
                    ExploreCard(
                        language = language,
                        modifier = Modifier.weight(1f),
                        onNavigate = onNavigate,
                    )
                }
            } else {
                BookingPromoCard(
                    language = language,
                    modifier = Modifier.fillMaxWidth(),
                    onOpen = { onNavigate(DemoPage.Booking) },
                )
                ExploreCard(
                    language = language,
                    modifier = Modifier.fillMaxWidth(),
                    onNavigate = onNavigate,
                )
            }
        }
    }
}

@Composable
private fun HomeHero(
    todayLabel: String,
    language: CalendarLocale,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SampleIconBadge(
                icon = SampleIcons.Calendar,
                contentDescription = null,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                size = 56.dp,
                iconSize = 26.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = SampleStrings.appTitle(language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = SampleStrings.homeTagline(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = SampleIcons.Sun,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${SampleStrings.bookingToday(language)} · $todayLabel",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarSummaryCard(
    calendar: DemoCalendar,
    dateLabel: String,
    language: CalendarLocale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (badgeColor, badgeContent) = calendarBadgeColors(calendar)
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pointerHoverIcon(PointerIcon.Hand),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SampleIconBadge(
                icon = SampleIcons.calendar(calendar),
                contentDescription = null,
                containerColor = badgeColor,
                contentColor = badgeContent,
                size = 44.dp,
                iconSize = 22.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = SampleStrings.calendarName(calendar, language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = SampleIcons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BookingPromoCard(
    language: CalendarLocale,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SampleIconBadge(
                    icon = SampleIcons.Booking,
                    contentDescription = null,
                    containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Text(
                    text = SampleStrings.bookingTitle(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = SampleStrings.bookingHomeBody(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f),
            )
            Button(
                onClick = onOpen,
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(SampleStrings.bookingOpen(language))
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = SampleIcons.ArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ExploreCard(
    language: CalendarLocale,
    modifier: Modifier = Modifier,
    onNavigate: (DemoPage) -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = SampleStrings.exploreLibrary(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = SampleStrings.exploreLibraryBody(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            DemoPage.entries
                .filterNot { it == DemoPage.Home || it == DemoPage.Booking }
                .forEach { item ->
                    val shape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(role = Role.Button) { onNavigate(item) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = SampleIcons.page(item),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = SampleStrings.pageTitle(item, language),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = SampleIcons.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
        }
    }
}

@Composable
private fun calendarBadgeColors(calendar: DemoCalendar): Pair<Color, Color> {
    val accent = calendar.accentColor()
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val content = if (dark) lerp(accent, Color.White, 0.25f) else lerp(accent, Color.Black, 0.3f)
    val container = accent
        .copy(alpha = if (dark) 0.22f else 0.14f)
        .compositeOver(MaterialTheme.colorScheme.surfaceContainerLow)
    return container to content
}
