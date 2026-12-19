package com.develotter.calendarviewsample

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.chineseCompose.ChineseCalendarMonth
import com.develotter.calendarview.calendars.chineseCompose.GregorianChineseCalendarMonth
import com.develotter.calendarview.calendars.chineseCompose.chineseWeekData
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseFormat
import com.develotter.calendarview.calendars.chineseNative.ChineseMonth
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.GregorianCalendarMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianWeekData
import com.develotter.calendarview.calendars.hijri.HijriDate
import com.develotter.calendarview.calendars.hijri.HijriDateProvider
import com.develotter.calendarview.calendars.hijri.OffsetHijriDateProvider
import com.develotter.calendarview.calendars.hijri.compose.HijriCalendarMonth
import com.develotter.calendarview.calendars.hijri.compose.hijriWeekData
import com.develotter.calendarview.calendars.solarHijri.compose.SolarHijriCalendarMonth
import com.develotter.calendarview.calendars.solarHijri.compose.solarHijriWeekData
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.calendars.solarHijriNative.compose.SolarHijriNativeCalendarMonth
import com.develotter.calendarview.calendars.solarHijriNative.compose.solarHijriNativeWeekData
import com.develotter.calendarview.compose.CalendarAgenda
import com.develotter.calendarview.compose.CalendarDayAppearance
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarDayEvent
import com.develotter.calendarview.compose.CalendarDayMarker
import com.develotter.calendarview.compose.CalendarDayView
import com.develotter.calendarview.compose.CalendarSelectionState
import com.develotter.calendarview.compose.CalendarStyle
import com.develotter.calendarview.compose.CalendarWeekData
import com.develotter.calendarview.compose.CalendarWeekGrid
import com.develotter.calendarview.compose.LocalCalendarStyle
import com.develotter.calendarview.compose.calendarDayContent
import com.develotter.calendarview.compose.calendarWeekendAppearance
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.locale.asCalendarLocale
import com.develotter.calendarview.selection.CalendarRangePolicy
import com.develotter.calendarview.selection.CalendarSelection
import com.develotter.calendarview.selection.isoWeekNumber
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Root Compose demo shell with Material 3 NavigationBar / NavigationRail:
 * Home overview, unified Calendars explorer & workbench, and integrated Heatmaps tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarSample(onHeatmap: () -> Unit) {
    val ui = rememberCalendarSampleState()
    val hijriProvider: HijriDateProvider = remember(ui.hijriOffset) { OffsetHijriDateProvider(ui.hijriOffset) }
    val hijriToday = remember(ui.hijriOffset) {
        hijriProvider.dateForEpochDay(LocalDate.now().toEpochDay())
    }
    val rangePolicy = remember(ui.limitRange) {
        if (ui.limitRange) CalendarRangePolicy(minRangeLength = 2, maxRangeLength = 14) else CalendarRangePolicy()
    }
    val state = rememberCalendarSelectionState(
        mode = ui.mode,
        rangePolicy = rangePolicy,
    )
    val calendarStyle = if (ui.customStyle) {
        CalendarStyle(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            todayBorderColor = MaterialTheme.colorScheme.tertiary,
            markerSize = 8.dp,
        )
    } else {
        CalendarStyle()
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (ui.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalCalendarStyle provides calendarStyle,
    ) {
        Surface(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val useRail = maxWidth >= SampleExpandedPaneMinWidth
                val appBarTitle = when (ui.destination) {
                    SampleDestination.Home -> "CalendarView Showcase"
                    SampleDestination.Booking -> "Booking Reference"
                    SampleDestination.Calendars -> "Calendar Explorer"
                    SampleDestination.Heatmaps -> "Contribution Heatmaps"
                }
                Row(Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(Modifier.fillMaxHeight()) {
                            SampleDestination.entries.forEach { destination ->
                                NavigationRailItem(
                                    selected = ui.destination == destination,
                                    onClick = { ui.navigateTo(destination) },
                                    icon = { Icon(destinationIcon(destination), contentDescription = null) },
                                    label = { Text(destination.label) },
                                )
                            }
                        }
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(
                                            text = appBarTitle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "KMP 3.1.1 · All calendar modules",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                },
                                actions = {
                                    SampleLanguageSwitch(
                                        localeTag = ui.localeTag,
                                        onLocaleTagChange = { ui.localeTag = it },
                                    )
                                },
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar {
                                    SampleDestination.entries.forEach { destination ->
                                        NavigationBarItem(
                                            selected = ui.destination == destination,
                                            onClick = { ui.navigateTo(destination) },
                                            icon = { Icon(destinationIcon(destination), contentDescription = null) },
                                            label = { Text(destination.label) },
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            when (ui.destination) {
                                SampleDestination.Home -> SampleHomeScreen(ui = ui)
                                SampleDestination.Booking -> CalendarBookingScreen(ui = ui)
                                SampleDestination.Calendars -> SampleCalendarsScreen(
                                    ui = ui,
                                    state = state,
                                    hijriProvider = hijriProvider,
                                    hijriToday = hijriToday,
                                    onHeatmap = onHeatmap,
                                )
                                SampleDestination.Heatmaps -> HeatmapSample(applySafeDrawing = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Global language switch in the top bar. The chips scroll horizontally inside a width cap, so a
 * 320 dp app bar keeps room for its title instead of clipping chips.
 */
@Composable
internal fun SampleLanguageSwitch(
    localeTag: String,
    onLocaleTagChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .widthIn(max = 224.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SampleLanguageTags.forEach { tag ->
            FilterChip(
                selected = localeTag == tag,
                onClick = { onLocaleTagChange(tag) },
                label = { Text(tag.uppercase(), style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("language-$tag"),
            )
        }
    }
}

private fun destinationIcon(destination: SampleDestination) = when (destination) {
    SampleDestination.Home -> SampleIcons.Home
    SampleDestination.Booking -> SampleIcons.Tune
    SampleDestination.Calendars -> SampleIcons.CalendarMonth
    SampleDestination.Heatmaps -> SampleIcons.GridView
}

internal fun sampleEffectiveFirstDayOfWeek(
    calendar: SampleCalendar,
    locale: Locale,
    overrideFirstDay: Int?,
): Int = overrideFirstDay ?: when (calendar) {
    SampleCalendar.Hijri,
    SampleCalendar.SolarHijri,
    SampleCalendar.SolarHijriNative,
    -> DayOfWeek.SATURDAY.value
    SampleCalendar.Gregorian, SampleCalendar.Chinese -> WeekFields.of(locale).firstDayOfWeek.value
}

@Composable
internal fun SampleMonth(
    calendar: SampleCalendar,
    anchor: Long,
    locale: Locale,
    state: CalendarSelectionState,
    previousDays: Boolean,
    nextDays: Boolean,
    fixedSixRows: Boolean,
    hijriProvider: HijriDateProvider,
    hijriToday: HijriDate,
    showHeader: Boolean = true,
    showWeekNumbers: Boolean = false,
    useIsoWeekNumber: Boolean = false,
    firstDayOfWeek: Int? = null,
    isDateEnabled: (Long) -> Boolean = { true },
    keyboardNavigation: Boolean = false,
    onMonthStep: ((Int) -> Unit)? = null,
    weekendStyling: Boolean = false,
    chineseStyle: ChineseTextStyle = ChineseTextStyle.English,
    chineseGregorianGrid: Boolean = false,
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
) {
    val date = LocalDate.ofEpochDay(anchor)
    val calendarLocale = locale.asCalendarLocale()
    val todayDescription = sampleTodayDescription(locale)
    val effectiveFirstDay = sampleEffectiveFirstDayOfWeek(calendar, locale, firstDayOfWeek)
    val weekNumberProvider: ((Long) -> String?)? = if (showWeekNumbers) {
        { epochDay ->
            if (useIsoWeekNumber) isoWeekNumber(epochDay).toString() else sampleWeekNumber(epochDay, locale)
        }
    } else {
        null
    }
    val weekendContainer = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
    val weekendContent = MaterialTheme.colorScheme.onTertiaryContainer
    val dayContent: @Composable (CalendarDayCell, Boolean, Boolean) -> Unit = if (weekendStyling) {
        remember(weekendContainer, weekendContent) {
            calendarDayContent(
                calendarWeekendAppearance(
                    CalendarDayAppearance(
                        containerColor = weekendContainer,
                        contentColor = weekendContent,
                        bold = true,
                    ),
                ),
            )
        }
    } else {
        { day, _, _ -> Text(day.label) }
    }

    when (calendar) {
        SampleCalendar.Gregorian -> GregorianCalendarMonth(
            month = GregorianYearMonth.fromEpochDay(anchor), selection = state.selection,
            onDateClick = { state.onDayClick(it) }, modifier = Modifier.fillMaxWidth(),
            firstDayOfWeek = effectiveFirstDay,
            showPreviousMonthDays = previousDays, showNextMonthDays = nextDays, fixedSixRows = fixedSixRows,
            todayDescription = todayDescription, markers = sampleMarkers(date),
            showHeader = showHeader, weekNumber = weekNumberProvider, isDateEnabled = isDateEnabled,
            locale = calendarLocale, keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
            secondaryLabel = secondaryLabel, secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            dayContent = dayContent,
        )
        SampleCalendar.Hijri -> HijriCalendarMonth(
            month = hijriProvider.dateForEpochDay(anchor), selection = state.selection,
            onDateClick = { state.onDayClick(it) },
            modifier = Modifier.fillMaxWidth(),
            firstDayOfWeek = effectiveFirstDay,
            showPreviousMonthDays = previousDays, showNextMonthDays = nextDays, fixedSixRows = fixedSixRows,
            todayEpochDay = hijriProvider.epochDayFor(hijriToday),
            todayDescription = todayDescription, markers = sampleMarkers(date),
            showHeader = showHeader, weekNumber = weekNumberProvider, dateProvider = hijriProvider,
            isDateEnabled = isDateEnabled, locale = calendarLocale,
            keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
            secondaryLabel = secondaryLabel, secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            dayContent = dayContent,
        )
        SampleCalendar.SolarHijri -> SolarHijriCalendarMonth(
            month = SolarHijriDate.fromEpochDay(anchor), selection = state.selection,
            onDateClick = { state.onDayClick(it) }, modifier = Modifier.fillMaxWidth(),
            firstDayOfWeek = effectiveFirstDay,
            showPreviousMonthDays = previousDays, showNextMonthDays = nextDays, fixedSixRows = fixedSixRows,
            todayDescription = todayDescription, markers = sampleMarkers(date),
            showHeader = showHeader, weekNumber = weekNumberProvider, isDateEnabled = isDateEnabled,
            locale = calendarLocale, keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
            secondaryLabel = secondaryLabel, secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            dayContent = dayContent,
        )
        SampleCalendar.SolarHijriNative -> SolarHijriNativeCalendarMonth(
            month = SolarHijriDate.fromEpochDay(anchor), selection = state.selection,
            onDateClick = { state.onDayClick(it) }, modifier = Modifier.fillMaxWidth(),
            firstDayOfWeek = effectiveFirstDay,
            showPreviousMonthDays = previousDays, showNextMonthDays = nextDays, fixedSixRows = fixedSixRows,
            todayDescription = todayDescription, markers = sampleMarkers(date),
            showHeader = showHeader, weekNumber = weekNumberProvider, isDateEnabled = isDateEnabled,
            locale = calendarLocale, keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
            secondaryLabel = secondaryLabel, secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            dayContent = dayContent,
        )
        SampleCalendar.Chinese -> if (chineseGregorianGrid) {
            GregorianChineseCalendarMonth(
                month = GregorianYearMonth.fromEpochDay(anchor), selection = state.selection,
                onDateClick = { state.onDayClick(it) }, modifier = Modifier.fillMaxWidth(),
                style = chineseStyle, firstDayOfWeek = effectiveFirstDay,
                showPreviousMonthDays = previousDays, showNextMonthDays = nextDays,
                fixedSixRows = fixedSixRows, todayDescription = todayDescription, markers = sampleMarkers(date),
                showHeader = showHeader, locale = calendarLocale, weekNumber = weekNumberProvider,
                keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
            )
        } else {
            ChineseCalendarMonth(
                month = ChineseMonth.fromEpochDay(anchor), selection = state.selection,
                onDateClick = state::onDayClick, modifier = Modifier.fillMaxWidth(),
                style = chineseStyle, firstDayOfWeek = effectiveFirstDay,
                showPreviousMonthDays = previousDays, showNextMonthDays = nextDays,
                fixedSixRows = fixedSixRows, todayDescription = todayDescription, markers = sampleMarkers(date),
                showHeader = showHeader, weekNumber = weekNumberProvider, isDateEnabled = isDateEnabled,
                keyboardNavigation = keyboardNavigation, onMonthStep = onMonthStep,
                secondaryLabel = secondaryLabel, secondaryAccessibilityLabel = secondaryAccessibilityLabel,
                dayContent = dayContent,
            )
        }
    }
}

/** Demo-only weekly view sharing the month selection, first weekday, ISO week toggle, and event markers. */
@Composable
internal fun SampleWeek(
    calendar: SampleCalendar,
    anchor: Long,
    locale: Locale,
    state: CalendarSelectionState,
    hijriProvider: HijriDateProvider,
    hijriToday: HijriDate,
    showWeekNumbers: Boolean,
    useIsoWeekNumber: Boolean = false,
    firstDayOfWeek: Int? = null,
    isDateEnabled: (Long) -> Boolean = { true },
    chineseStyle: ChineseTextStyle = ChineseTextStyle.English,
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
) {
    val date = LocalDate.ofEpochDay(anchor)
    val calendarLocale = locale.asCalendarLocale()
    val effectiveFirstDay = sampleEffectiveFirstDayOfWeek(calendar, locale, firstDayOfWeek)
    val week: CalendarWeekData? = runCatching { when (calendar) {
        SampleCalendar.Gregorian -> gregorianWeekData(
            dateEpochDay = anchor,
            firstDayOfWeek = effectiveFirstDay,
            locale = calendarLocale,
            useIsoWeekNumber = useIsoWeekNumber,
            isDateEnabled = isDateEnabled,
        )
        SampleCalendar.Hijri -> hijriWeekData(
            dateEpochDay = anchor,
            firstDayOfWeek = effectiveFirstDay,
            todayEpochDay = hijriProvider.epochDayFor(hijriToday),
            dateProvider = hijriProvider,
            locale = calendarLocale,
            useIsoWeekNumber = useIsoWeekNumber,
            isDateEnabled = isDateEnabled,
        )
        SampleCalendar.SolarHijri -> solarHijriWeekData(
            dateEpochDay = anchor,
            firstDayOfWeek = effectiveFirstDay,
            locale = calendarLocale,
            useIsoWeekNumber = useIsoWeekNumber,
            isDateEnabled = isDateEnabled,
        )
        SampleCalendar.SolarHijriNative -> solarHijriNativeWeekData(
            dateEpochDay = anchor,
            firstDayOfWeek = effectiveFirstDay,
            locale = calendarLocale,
            useIsoWeekNumber = useIsoWeekNumber,
            isDateEnabled = isDateEnabled,
        )
        SampleCalendar.Chinese -> chineseWeekData(
            epochDay = anchor,
            style = chineseStyle,
            firstDayOfWeek = effectiveFirstDay,
            todayEpochDay = LocalDate.now().toEpochDay(),
            useIsoWeekNumber = useIsoWeekNumber,
            isDateEnabled = isDateEnabled,
        )
    } }.getOrNull()
    if (week == null) {
        Text("Week outside supported range", color = MaterialTheme.colorScheme.error)
        return
    }
    val weekNumber = if (showWeekNumbers) {
        week.weekNumber ?: if (useIsoWeekNumber) {
            isoWeekNumber(week.days.first().epochDay).toString()
        } else {
            sampleWeekNumber(week.days.first().epochDay, locale)
        }
    } else {
        null
    }
    CalendarWeekGrid(
        title = week.title, weekdayLabels = week.weekdayLabels, days = week.days,
        selection = state.selection, onDayClick = { state.onDayClick(it) },
        weekNumber = weekNumber, todayDescription = sampleTodayDescription(locale),
        markers = sampleMarkers(date),
        secondaryLabel = secondaryLabel,
        secondaryAccessibilityLabel = secondaryAccessibilityLabel,
    )
}

/** Demo-only agenda for the current month, built from the shared CalendarMonthData contract. */
@Composable
internal fun SampleAgenda(
    calendar: SampleCalendar,
    anchor: Long,
    locale: Locale,
    state: CalendarSelectionState,
    hijriProvider: HijriDateProvider,
    firstDayOfWeek: Int? = null,
    isDateEnabled: (Long) -> Boolean = { true },
    chineseStyle: ChineseTextStyle = ChineseTextStyle.English,
    secondaryLabel: ((Long) -> String?)? = null,
    secondaryAccessibilityLabel: ((Long) -> String?)? = null,
) {
    val date = LocalDate.ofEpochDay(anchor)
    val data = remember(calendar, anchor, locale, hijriProvider, chineseStyle, firstDayOfWeek, isDateEnabled) {
        runCatching {
            sampleMonthData(
                calendar = calendar,
                anchorEpochDay = anchor,
                locale = locale,
                hijriDateProvider = hijriProvider,
                chineseStyle = chineseStyle,
                firstDayOfWeek = firstDayOfWeek,
                isDateEnabled = isDateEnabled,
            )
        }
    }
    Text("Agenda: ${data.getOrNull()?.title ?: "current month"}")
    data.fold(
        onSuccess = { monthData ->
            CalendarAgenda(
                days = monthData.days,
                selection = state.selection,
                onDayClick = { state.onDayClick(it) },
                modifier = Modifier.fillMaxWidth().height(
                    sampleBoundedViewportHeight(280.dp, LocalSamplePaneHeight.current),
                ),
                markers = sampleMarkers(date),
                todayDescription = sampleTodayDescription(locale),
                secondaryLabel = secondaryLabel,
                secondaryAccessibilityLabel = secondaryAccessibilityLabel,
            )
        },
        onFailure = { exception ->
            Text(
                exception.message ?: "Unsupported agenda month",
                color = MaterialTheme.colorScheme.error,
            )
        },
    )
}

/** Demo-only hour timeline exercising [CalendarDayView] with overlapping events and a "now" line. */
@Composable
internal fun SampleDayView(
    anchorEpochDay: Long,
) {
    val primary = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiaryContainer
    val events = remember(anchorEpochDay, primary, secondary, tertiary) {
        listOf(
            CalendarDayEvent("standup", 9 * 60, 9 * 60 + 45, "Team standup", primary),
            CalendarDayEvent("design", 10 * 60, 11 * 60 + 30, "Design review", secondary),
            CalendarDayEvent("pairing", 10 * 60 + 30, 12 * 60, "Calendar pairing", tertiary),
            CalendarDayEvent("lunch", 13 * 60, 14 * 60, "Lunch break", primary),
            CalendarDayEvent("demo", 15 * 60, 16 * 60 + 15, "Release demo", secondary),
        )
    }
    var lastClicked by rememberSaveable { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Day timeline: ${LocalDate.ofEpochDay(anchorEpochDay)}",
            style = MaterialTheme.typography.titleSmall,
        )
        lastClicked?.let { title ->
            Text(
                text = "Selected event: $title",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        CalendarDayView(
            events = events,
            hourLabel = { hour -> "%02d:00".format(hour) },
            modifier = Modifier
                .fillMaxWidth()
                .height(sampleBoundedViewportHeight(360.dp, LocalSamplePaneHeight.current)),
            firstHour = 8,
            lastHour = 19,
            nowMinute = 11 * 60 + 15,
            onEventClick = { event -> lastClicked = event.title },
        )
    }
}

/** Demo-only marker every week; the library leaves event semantics to the host. */
@Composable
private fun sampleMarkers(date: LocalDate): Map<Long, List<CalendarDayMarker>> {
    val color = MaterialTheme.colorScheme.secondary
    return remember(date.toEpochDay(), color) {
        val first = date.withDayOfMonth(1)
        (0 until date.lengthOfMonth() step 7).associate { offset ->
            first.plusDays(offset.toLong()).toEpochDay() to
                listOf(CalendarDayMarker(color, "Sample event"))
        }
    }
}

/** Demo-only localized "today" description; the library deliberately ships no UI strings. */
internal fun sampleTodayDescription(locale: Locale): String = when (locale.language) {
    "de" -> "Heute"
    "fa" -> "امروز"
    "ar" -> "اليوم"
    "fr" -> "Aujourd'hui"
    "es" -> "Hoy"
    "zh" -> "今天"
    else -> "Today"
}

/**
 * Demo detail panel for the selected day (or the visible month anchor): shared epoch identity,
 * Gregorian date, formatted Chinese date and explicit leap-month status.
 */
@Composable
internal fun ChineseDetails(
    anchor: Long,
    selection: CalendarSelection,
    style: ChineseTextStyle,
) {
    val epochDay = selection.selectedDays.firstOrNull() ?: anchor
    val gregorian = LocalDate.ofEpochDay(epochDay)
    Text("Details", style = MaterialTheme.typography.titleSmall)
    Text("Epoch day: $epochDay")
    Text("Gregorian: $gregorian")
    val date = runCatching { ChineseDate.fromEpochDay(epochDay) }.getOrNull()
    if (date == null) {
        Text(
            "Chinese: outside supported range",
            color = MaterialTheme.colorScheme.error,
        )
    } else {
        Text("Chinese: ${ChineseFormat.dateLabel(date, style)}")
        Text("Chinese year: ${date.year}, month ${date.monthNumber}, day ${date.dayOfMonth}")
        Text("Leap month: ${if (date.isLeapMonth) "yes (month ${date.monthNumber})" else "no"}")
    }
}

/** All languages supported by the library's pure Kotlin label tables. */
internal val SampleLanguageTags: List<String> = CalendarLocale.supportedLanguages
