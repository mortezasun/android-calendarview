package com.develotter.calendarview.kmpsample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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

    val todayLabels = sampleTodayLabels(todayEpochDay, settings.language)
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

private val SampleSidebarWidth = 264.dp

/**
 * Adaptive shell: a permanent sidebar from 1000 dp, an icon rail from 640 dp and a modal drawer on
 * narrower windows. Page content is centered and capped so wide browser windows stay readable.
 * The sidebar and rail own their system-bar insets; the scaffold clears the top bar.
 */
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
            SampleContentFrame {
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
    }

    val shellScaffold: @Composable (Modifier, (() -> Unit)?, Dp) -> Unit = { modifier, onMenu, titleInset ->
        SampleScaffold(
            page = page,
            language = settings.language,
            modifier = modifier,
            onMenu = onMenu,
            titleInset = titleInset,
            content = pageContent,
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // TopAppBar indents its title by 16 dp; pages pad by 20 dp inside the centered frame.
        val wideTitleInset =
            ((maxWidth - SampleSidebarWidth - SampleContentMaxWidth) / 2).coerceAtLeast(0.dp) + 4.dp
        when {
            maxWidth >= 1000.dp -> Row(Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(SampleSidebarWidth)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    SampleSidebar(
                        currentPage = page,
                        onNavigate = navigate,
                        language = settings.language,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    )
                }
                shellScaffold(Modifier.weight(1f), null, wideTitleInset)
            }

            maxWidth >= 640.dp -> Row(Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Spacer(Modifier.height(8.dp))
                    DemoPage.entries.forEach { item ->
                        NavigationRailItem(
                            selected = item == page,
                            onClick = { onNavigate(item) },
                            icon = {
                                Icon(
                                    imageVector = SampleIcons.page(item),
                                    contentDescription = null,
                                )
                            },
                            label = {
                                Text(
                                    text = SampleStrings.pageTitle(item, settings.language),
                                    maxLines = 1,
                                )
                            },
                            alwaysShowLabel = true,
                        )
                    }
                }
                shellScaffold(Modifier.weight(1f), null, 4.dp)
            }

            else -> ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        SampleSidebar(
                            currentPage = page,
                            onNavigate = navigate,
                            language = settings.language,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
            ) {
                shellScaffold(Modifier, { scope.launch { drawerState.open() } }, 0.dp)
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
    titleInset: Dp = 0.dp,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = SampleStrings.pageTitle(page, language),
                        modifier = Modifier.padding(start = titleInset).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (onMenu != null) {
                        IconButton(onClick = onMenu) {
                            Icon(
                                imageVector = SampleIcons.Menu,
                                contentDescription = SampleStrings.menu(language),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        content = content,
    )
}

@Composable
private fun SampleSidebar(
    currentPage: DemoPage,
    onNavigate: (DemoPage) -> Unit,
    language: CalendarLocale,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SampleIconBadge(
                icon = SampleIcons.Calendar,
                contentDescription = null,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Text(
                text = SampleStrings.appTitle(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        DemoPage.entries.forEach { item ->
            NavigationDrawerItem(
                label = { Text(SampleStrings.pageTitle(item, language)) },
                icon = {
                    Icon(
                        imageVector = SampleIcons.page(item),
                        contentDescription = null,
                    )
                },
                selected = currentPage == item,
                onClick = { onNavigate(item) },
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}
