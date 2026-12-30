package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class DemoCalendar { Gregorian, Hijri, SolarHijri, SolarHijriNative, Chinese }

internal enum class DemoPage { Home, Booking, Calendars, Playground, Heatmaps, Settings }

/** Widest content column of the sample shell; wider windows keep the content centered. */
internal val SampleContentMaxWidth = 1120.dp

/** Centers page content and caps its width so wide browser windows stay readable. */
@Composable
internal fun SampleContentFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = SampleContentMaxWidth)
                .fillMaxSize(),
        ) {
            content()
        }
    }
}

/** Section caption used by the sample pages. */
@Composable
internal fun SampleSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

/**
 * Lays out [itemCount] items in [columns] equal-width columns. The last row keeps the column
 * width of full rows so cards do not stretch when a row is incomplete.
 */
@Composable
internal fun SampleAdaptiveGrid(
    itemCount: Int,
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 12.dp,
    verticalSpacing: Dp = 12.dp,
    content: @Composable (index: Int) -> Unit,
) {
    val columnCount = columns.coerceAtLeast(1)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        for (row in sampleGridRows(itemCount, columnCount)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            ) {
                for (index in row) {
                    Box(Modifier.weight(1f)) {
                        content(index)
                    }
                }
                repeat(columnCount - row.count()) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Splits [itemCount] item indices into rows of at most [columns] items. Non-positive [columns]
 * behave like one column and a non-positive [itemCount] yields no rows.
 */
internal fun sampleGridRows(itemCount: Int, columns: Int): List<IntRange> {
    val columnCount = columns.coerceAtLeast(1)
    return (0 until itemCount step columnCount).map { start ->
        start until minOf(start + columnCount, itemCount)
    }
}

/** Rounded tinted tile that carries an icon next to a card title. */
@Composable
internal fun SampleIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, RoundedCornerShape(size * 0.32f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = contentColor,
        )
    }
}

/** Brand accent of each calendar on the Home overview cards. */
internal fun DemoCalendar.accentColor(): Color = when (this) {
    DemoCalendar.Gregorian -> Color(0xFF3B82F6)
    DemoCalendar.Hijri -> Color(0xFF10B981)
    DemoCalendar.SolarHijri -> Color(0xFFF59E0B)
    DemoCalendar.SolarHijriNative -> Color(0xFF8B5CF6)
    DemoCalendar.Chinese -> Color(0xFFEF4444)
}
