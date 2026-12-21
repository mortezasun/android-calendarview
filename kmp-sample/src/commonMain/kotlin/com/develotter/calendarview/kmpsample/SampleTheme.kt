package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.ProvideCalendarLocaleLayoutDirection

/**
 * Applies the selected palette and light/dark mode around the sample shell. The selected language
 * also decides the reading direction, so Persian and Arabic flip the whole sample; the Playground's
 * own RTL switch stays a narrower, inner override.
 */
@Composable
internal fun SampleTheme(
    settings: AppSettings,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (settings.themeMode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val primary = settings.palette.primaryColor()
    ProvideCalendarLocaleLayoutDirection(settings.language) {
        MaterialTheme(
            colorScheme = if (darkTheme) sampleDarkColorScheme(primary) else sampleLightColorScheme(primary),
            shapes = SampleShapes,
            content = content,
        )
    }
}

private val BlueAccent = Color(0xFF1F6FEB)

/** Accent color shared by the heatmap palette; both offer the same three choices. */
internal fun AppThemePalette.accentColor(): Color = when (this) {
    AppThemePalette.Blue -> BlueAccent
    AppThemePalette.Green -> Color(0xFF2E7D32)
    AppThemePalette.Amber -> Color(0xFFB26A00)
}

/** Slightly deeper light-theme primary so white button labels keep a clear contrast. */
private fun AppThemePalette.primaryColor(): Color = when (this) {
    AppThemePalette.Blue -> BlueAccent
    AppThemePalette.Green -> Color(0xFF1E6B43)
    AppThemePalette.Amber -> Color(0xFF925600)
}

private val SampleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private fun sampleLightColorScheme(accent: Color): ColorScheme = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = lerp(accent, Color.White, 0.86f),
    onPrimaryContainer = lerp(accent, Color.Black, 0.32f),
    inversePrimary = lerp(accent, Color.White, 0.35f),
    secondary = Color(0xFF4A5A70),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4ECF7),
    onSecondaryContainer = Color(0xFF16263A),
    tertiary = Color(0xFF0E766E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5F0EB),
    onTertiaryContainer = Color(0xFF083B36),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF14181E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14181E),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF536070),
    surfaceTint = accent,
    inverseSurface = Color(0xFF2A3038),
    inverseOnSurface = Color(0xFFEEF2F7),
    outline = Color(0xFF7F8A98),
    outlineVariant = Color(0xFFD8DFE8),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF9FBFC),
    surfaceContainer = Color(0xFFF1F4F8),
    surfaceContainerHigh = Color(0xFFEAEEF4),
    surfaceContainerHighest = Color(0xFFE3E8EF),
    surfaceDim = Color(0xFFDCE1E8),
)

private fun sampleDarkColorScheme(accent: Color): ColorScheme = darkColorScheme(
    primary = lerp(accent, Color.White, 0.42f),
    onPrimary = Color(0xFF0A1320),
    primaryContainer = lerp(accent, Color(0xFF10151D), 0.58f),
    onPrimaryContainer = lerp(accent, Color.White, 0.84f),
    inversePrimary = accent,
    secondary = Color(0xFFA9BDD8),
    onSecondary = Color(0xFF122033),
    secondaryContainer = Color(0xFF1E2C3E),
    onSecondaryContainer = Color(0xFFD8E5F7),
    tertiary = Color(0xFF63CBBE),
    onTertiary = Color(0xFF062E2A),
    tertiaryContainer = Color(0xFF123B37),
    onTertiaryContainer = Color(0xFFBCEFE7),
    background = Color(0xFF0C1016),
    onBackground = Color(0xFFE5EAF1),
    surface = Color(0xFF111720),
    onSurface = Color(0xFFE5EAF1),
    surfaceVariant = Color(0xFF1B2431),
    onSurfaceVariant = Color(0xFFA6B2C1),
    surfaceTint = lerp(accent, Color.White, 0.42f),
    inverseSurface = Color(0xFFE1E6EE),
    inverseOnSurface = Color(0xFF1B222C),
    outline = Color(0xFF6F7C8D),
    outlineVariant = Color(0xFF2B3645),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A3443),
    surfaceContainerLowest = Color(0xFF0A0E13),
    surfaceContainerLow = Color(0xFF121923),
    surfaceContainer = Color(0xFF151D28),
    surfaceContainerHigh = Color(0xFF1A2330),
    surfaceContainerHighest = Color(0xFF202A39),
    surfaceDim = Color(0xFF0C1016),
)
