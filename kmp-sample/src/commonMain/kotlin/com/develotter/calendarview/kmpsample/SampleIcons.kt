package com.develotter.calendarview.kmpsample

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Outline icon set of the sample shell, built from SVG path data on a 24x24 viewport. The icons
 * are vectors, so they stay sharp on every target including desktop and the browser canvas.
 */
internal object SampleIcons {
    val Menu: ImageVector = strokeIcon("Menu", "M4 7h16M4 12h16M4 17h16")

    val Home: ImageVector = strokeIcon(
        "Home",
        "M4 10.8 12 4l8 6.8V20H14.6v-5.8H9.4V20H4z",
    )

    val Booking: ImageVector = strokeIcon(
        "Booking",
        "M5 6h14v14H5zM8 3.5V7M16 3.5V7M5 10.5h14M9 15.2l2.1 2.1 4.2-4.2",
    )

    val Calendar: ImageVector = strokeIcon(
        "Calendar",
        "M5 6h14v14H5zM8 3.5V7M16 3.5V7M5 10.5h14" +
            "M8.4 14h1.4M11.3 14h1.4M14.2 14h1.4M8.4 17.2h1.4M11.3 17.2h1.4M14.2 17.2h1.4",
    )

    val Playground: ImageVector = strokeIcon(
        "Playground",
        Circle85 + "M10 8.5l5.8 3.5-5.8 3.5z",
    )

    val Heatmaps: ImageVector = strokeIcon(
        "Heatmaps",
        "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z",
    )

    val Settings: ImageVector = strokeIcon(
        "Settings",
        "M4 7h7M15.5 7H20M11.5 4.6v4.8M4 12h3M10.5 12H20M8.5 9.6v4.8M4 17h8M16.5 17H20M14 14.6v4.8",
    )

    val Sun: ImageVector = strokeIcon(
        "Sun",
        Circle4 +
            "M12 2.5V5M12 19v2.5M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8" +
            "M2.5 12H5M19 12h2.5M4.9 19.1l1.8-1.8M17.3 6.7l1.8-1.8",
    )

    val Moon: ImageVector = strokeIcon(
        "Moon",
        "M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 " +
            "5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z",
    )

    val Sparkle: ImageVector = strokeIcon(
        "Sparkle",
        "M12 3.5l2.1 6.4 6.4 2.1-6.4 2.1-2.1 6.4-2.1-6.4L3.5 12l6.4-2.1z",
    )

    val YinYang: ImageVector = strokeIcon(
        "YinYang",
        Circle85 + "M12 3.5a4.25 4.25 0 0 1 0 8.5 4.25 4.25 0 0 0 0 8.5",
    )

    val Globe: ImageVector = strokeIcon(
        "Globe",
        Circle85 +
            "M3.5 12h17M12 3.5c2.4 2.3 3.7 5.2 3.7 8.5s-1.3 6.2-3.7 8.5c-2.4-2.3-3.7-5.2-3.7-8.5s1.3-6.2 3.7-8.5z",
    )

    val ChevronRight: ImageVector = strokeIcon(
        name = "ChevronRight",
        pathData = "M9.5 5.5 15.5 12l-6 6.5",
        autoMirror = true,
    )

    val ArrowRight: ImageVector = strokeIcon(
        name = "ArrowRight",
        pathData = "M4.5 12h15M13.5 6l6 6-6 6",
        autoMirror = true,
    )

    fun page(page: DemoPage): ImageVector = when (page) {
        DemoPage.Home -> Home
        DemoPage.Booking -> Booking
        DemoPage.Calendars -> Calendar
        DemoPage.Playground -> Playground
        DemoPage.Heatmaps -> Heatmaps
        DemoPage.Settings -> Settings
    }

    fun calendar(calendar: DemoCalendar): ImageVector = when (calendar) {
        DemoCalendar.Gregorian -> Calendar
        DemoCalendar.Hijri -> Moon
        DemoCalendar.SolarHijri -> Sun
        DemoCalendar.SolarHijriNative -> Sparkle
        DemoCalendar.Chinese -> YinYang
    }
}

private fun strokeIcon(
    name: String,
    pathData: String,
    autoMirror: Boolean = false,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).addPath(
        pathData = addPathNodes(pathData),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

/** Full circle of radius 8.5 around (12, 12) as two SVG half arcs. */
private const val Circle85 = "M12 3.5a8.5 8.5 0 1 0 0 17a8.5 8.5 0 1 0 0-17z"

/** Full circle of radius 4 around (12, 12) as two SVG half arcs. */
private const val Circle4 = "M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8z"
