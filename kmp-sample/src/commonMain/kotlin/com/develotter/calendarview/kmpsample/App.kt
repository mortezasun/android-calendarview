package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.locale.CalendarLocale
import kotlinx.coroutines.launch

/**
 * Composition root shared by the Android, desktop and Wasm entry points. [todayEpochDay] is owned
 * by the platform so every target decides which day counts as today; the rest of the sample,
 * including the localized demo data, is wired here once.
 */
@Composable
internal fun App(todayEpochDay: Long) {
    var pageName by rememberSaveable { mutableStateOf(DemoPage.Home.name) }
    var calendarName by rememberSaveable { mutableStateOf(DemoCalendar.Gregorian.name) }

    var languageTag by rememberSaveable { mutableStateOf(CalendarLocale.English.languageTag) }
    var themeModeName by rememberSaveable { mutableStateOf(AppThemeMode.System.name) }
    var paletteName by rememberSaveable { mutableStateOf(AppThemePalette.Blue.name) }

    val settings = AppSettings(
        language = CalendarLocale(languageTag),
        themeMode = AppThemeMode.valueOf(themeModeName),
        palette = AppThemePalette.valueOf(paletteName),
    )

    val onSettingsChange: (AppSettings) -> Unit = { newSettings ->
        languageTag = newSettings.language.languageTag
        themeModeName = newSettings.themeMode.name
        paletteName = newSettings.palette.name
    }

    val todayLabels = remember(todayEpochDay, settings.language) {
        sampleTodayLabels(todayEpochDay, settings.language)
    }
    val dateDetails: (Long) -> List<String> = { epochDay ->
        sampleDateDetails(epochDay, settings.language)
    }
    val rangePolicyAccepts: (Long) -> Boolean = { epochDay ->
        sampleRangePolicyAccepts(epochDay, todayEpochDay)
    }

    val page = DemoPage.valueOf(pageName)
    val calendar = DemoCalendar.valueOf(calendarName)

    SampleTheme(settings = settings) {
        Surface(Modifier.fillMaxSize()) {
            SampleShell(
                page = page,
                calendar = calendar,
                settings = settings,
                todayLabels = todayLabels,
                dateDetails = dateDetails,
                rangePolicyAccepts = rangePolicyAccepts,
                todayEpochDay = todayEpochDay,
                onNavigate = { pageName = it.name },
                onCalendarChange = { calendarName = it.name },
                onSettingsChange = onSettingsChange,
            )
        }
    }
}

/**
 * Adaptive shell: a permanent navigation panel and a top app bar from 840 dp, a modal drawer on
 * narrower windows. The scaffold owns the system-bar insets, so the content stays clear of the
 * status and navigation bars on an edge-to-edge Android window.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SampleShell(
    page: DemoPage,
    calendar: DemoCalendar,
    settings: AppSettings,
    todayLabels: Map<DemoCalendar, String>,
    dateDetails: (Long) -> List<String>,
    rangePolicyAccepts: (Long) -> Boolean,
    todayEpochDay: Long,
    onNavigate: (DemoPage) -> Unit,
    onCalendarChange: (DemoCalendar) -> Unit,
    onSettingsChange: (AppSettings) -> Unit,
) {
    val screenStateHolder = rememberSaveableStateHolder()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navigate: (DemoPage) -> Unit = { destination ->
        onNavigate(destination)
        scope.launch { drawerState.close() }
    }

    val pageContent: @Composable (PaddingValues) -> Unit = { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            screenStateHolder.SaveableStateProvider(page.name) {
                when (page) {
                    DemoPage.Home -> SampleHomeScreen(
                        todayLabels = todayLabels,
                        language = settings.language,
                        onOpenCalendar = { selected ->
                            onCalendarChange(selected)
                            navigate(DemoPage.Calendars)
                        },
                        onNavigate = navigate,
                    )

                    DemoPage.Booking -> SampleBookingScreen(
                        language = settings.language,
                        modifier = Modifier.fillMaxSize(),
                        onLanguageChange = { selected ->
                            onSettingsChange(settings.copy(language = selected))
                        },
                    )

                    DemoPage.Calendars -> SampleCalendarsScreen(
                        calendar = calendar,
                        onCalendarChange = onCalendarChange,
                        dateDetails = dateDetails,
                        locale = settings.language,
                        renderCalendar = { options, onSelect ->
                            SampleCalendarExplorer(options, onSelect, todayEpochDay)
                        },
                    )

                    DemoPage.Playground -> SamplePlaygroundScreen(
                        locale = settings.language,
                        renderViewport = { options, onDayClick, isSelected ->
                            SamplePlaygroundViewport(options, onDayClick, isSelected, todayEpochDay)
                        },
                        renderDialogMonth = { selected ->
                            SampleDialogMonth(selected, todayEpochDay, settings.language)
                        },
                        rangePolicyAccepts = rangePolicyAccepts,
                    )

                    DemoPage.Heatmaps -> SampleHeatmapsScreen(
                        locale = settings.language,
                        renderHeatmap = { options, onDetails ->
                            SampleHeatmap(options, onDetails, todayEpochDay)
                        },
                    )

                    DemoPage.Settings -> SampleSettingsScreen(
                        settings = settings,
                        onSettingsChange = onSettingsChange,
                    )
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp

        if (wide) {
            Row(Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(240.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    SampleNavigation(
                        currentPage = page,
                        onNavigate = navigate,
                        language = settings.language,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    )
                }
                SampleScaffold(
                    page = page,
                    language = settings.language,
                    modifier = Modifier.weight(1f),
                    onMenu = null,
                    content = pageContent,
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        SampleNavigation(
                            currentPage = page,
                            onNavigate = navigate,
                            language = settings.language,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
            ) {
                SampleScaffold(
                    page = page,
                    language = settings.language,
                    onMenu = { scope.launch { drawerState.open() } },
                    content = pageContent,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SampleScaffold(
    page: DemoPage,
    language: CalendarLocale,
    modifier: Modifier = Modifier,
    onMenu: (() -> Unit)?,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(SampleStrings.pageTitle(page, language)) },
                navigationIcon = {
                    if (onMenu != null) {
                        TextButton(onClick = onMenu) {
                            Text(SampleStrings.menu(language))
                        }
                    }
                },
            )
        },
        content = content,
    )
}

@Composable
private fun SampleNavigation(
    currentPage: DemoPage,
    onNavigate: (DemoPage) -> Unit,
    language: CalendarLocale,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = SampleStrings.appTitle(language),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )

        HorizontalDivider()

        DemoPage.entries.forEach { page ->
            NavigationDrawerItem(
                label = { Text(SampleStrings.pageTitle(page, language)) },
                selected = currentPage == page,
                onClick = { onNavigate(page) },
            )
        }
    }
}
