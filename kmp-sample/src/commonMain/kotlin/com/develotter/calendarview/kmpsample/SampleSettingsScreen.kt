package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Controlled settings page; the caller owns [settings] and persists every change. */
@Composable
internal fun SampleSettingsScreen(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val language = settings.language
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SettingsCard(
            title = SampleStrings.languageLabel(language),
            icon = SampleIcons.Globe,
        ) {
            DemoChoiceChips(
                items = SampleLanguages,
                selected = settings.language,
                label = { SampleStrings.languageName(it) },
            ) { selected -> onSettingsChange(settings.copy(language = selected)) }
        }

        SettingsCard(
            title = SampleStrings.themeLabel(language),
            icon = SampleIcons.Sun,
        ) {
            DemoChoiceChips(
                items = AppThemeMode.entries,
                selected = settings.themeMode,
                label = { SampleStrings.themeModeName(it, language) },
            ) { selected -> onSettingsChange(settings.copy(themeMode = selected)) }
        }

        SettingsCard(
            title = SampleStrings.paletteLabel(language),
            icon = SampleIcons.Sparkle,
        ) {
            DemoChoiceChips(
                items = AppThemePalette.entries,
                selected = settings.palette,
                label = { SampleStrings.paletteName(it, language) },
            ) { selected -> onSettingsChange(settings.copy(palette = selected)) }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            content()
        }
    }
}
