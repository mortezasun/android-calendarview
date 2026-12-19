package com.develotter.calendarviewsample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseMonth
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle
import com.develotter.calendarview.enums.TypeSelectDay
import java.time.LocalDate
import java.util.Locale

/** Top-level destinations in the native Material 3 sample navigation shell. */
internal enum class SampleDestination(val label: String) {
    Home("Home"),
    Booking("Booking"),
    Calendars("Calendars"),
    Heatmaps("Heatmaps"),
}

/** Focused view modes inside the unified Calendars tab. */
internal enum class SampleCalendarViewMode(val label: String) {
    Month("Month"),
    Week("Week"),
    Agenda("Agenda"),
    Day("Day"),
}

/**
 * Demo-only UI configuration. Every value is backed by `rememberSaveable`, so it survives
 * rotation, folding and window resizing. Selection itself stays in
 * `rememberCalendarSelectionState`; this class never owns it.
 */
@Stable
internal class CalendarSampleState(
    private val calendarNameState: MutableState<String>,
    private val modeNameState: MutableState<String>,
    private val localeTagState: MutableState<String>,
    private val rtlState: MutableState<Boolean>,
    private val previousDaysState: MutableState<Boolean>,
    private val nextDaysState: MutableState<Boolean>,
    private val fixedSixRowsState: MutableState<Boolean>,
    private val showWeekState: MutableState<Boolean>,
    private val showAgendaState: MutableState<Boolean>,
    private val showWeekNumbersState: MutableState<Boolean>,
    private val customStyleState: MutableState<Boolean>,
    private val useHeaderApiState: MutableState<Boolean>,
    private val limitRangeState: MutableState<Boolean>,
    private val hijriOffsetState: MutableIntState,
    private val anchorState: MutableState<Long>,
    private val showDialogState: MutableState<Boolean>,
    private val errorState: MutableState<String?>,
    private val chineseStyleNameState: MutableState<String> = mutableStateOf(ChineseTextStyle.English.name),
    private val showChineseDetailsState: MutableState<Boolean> = mutableStateOf(false),
    private val chineseGregorianGridState: MutableState<Boolean> = mutableStateOf(false),
    private val secondaryCalendarNameState: MutableState<String> = mutableStateOf(SampleSecondaryCalendar.None.name),
    private val destinationNameState: MutableState<String> = mutableStateOf(SampleDestination.Home.name),
    private val calendarViewModeNameState: MutableState<String> = mutableStateOf(SampleCalendarViewMode.Month.name),
    private val firstDayOfWeekState: MutableIntState = mutableIntStateOf(0),
    private val useIsoWeekNumberState: MutableState<Boolean> = mutableStateOf(false),
    private val limitDateWindowState: MutableState<Boolean> = mutableStateOf(false),
    private val weekendStylingState: MutableState<Boolean> = mutableStateOf(false),
    private val keyboardNavigationState: MutableState<Boolean> = mutableStateOf(false),
    private val maxColumnsState: MutableIntState = mutableIntStateOf(0),
    private val showMonthPickerState: MutableState<Boolean> = mutableStateOf(false),
) {
    var calendarName: String by calendarNameState
    var modeName: String by modeNameState
    var localeTag: String by localeTagState
    var rtl: Boolean by rtlState
    var previousDays: Boolean by previousDaysState
    var nextDays: Boolean by nextDaysState
    var fixedSixRows: Boolean by fixedSixRowsState
    var showWeek: Boolean by showWeekState
    var showAgenda: Boolean by showAgendaState
    var showWeekNumbers: Boolean by showWeekNumbersState
    var customStyle: Boolean by customStyleState
    var useHeaderApi: Boolean by useHeaderApiState
    var limitRange: Boolean by limitRangeState
    var hijriOffset: Int by hijriOffsetState
    var anchor: Long by anchorState
    var showDialog: Boolean by showDialogState
    var error: String? by errorState
    var chineseStyleName: String by chineseStyleNameState
    var showChineseDetails: Boolean by showChineseDetailsState
    var secondaryCalendarName: String by secondaryCalendarNameState
    var destinationName: String by destinationNameState
    var calendarViewModeName: String by calendarViewModeNameState
    /** `0` uses the active calendar's default first weekday; `1..7` forces ISO Monday..Sunday. */
    var firstDayOfWeek: Int by firstDayOfWeekState
    var useIsoWeekNumber: Boolean by useIsoWeekNumberState
    var limitDateWindow: Boolean by limitDateWindowState
    var weekendStyling: Boolean by weekendStylingState
    var keyboardNavigation: Boolean by keyboardNavigationState
    /** `0` means unbounded (`Int.MAX_VALUE`); `1..3` caps `CalendarMonthColumns`. */
    var maxColumns: Int by maxColumnsState
    var showMonthPicker: Boolean by showMonthPickerState

    /**
     * Gregorian overlay toggle. Turning it off returns to the Chinese month grid; an anchor that
     * left the supported epoch range while the overlay was active is clamped to the nearest
     * supported month start. Selection belongs to the caller and is intentionally untouched.
     */
    var chineseGregorianGrid: Boolean
        get() = chineseGregorianGridState.value
        set(value) {
            val wasEnabled = chineseGregorianGridState.value
            chineseGregorianGridState.value = value
            if (wasEnabled && !value) clampChineseAnchorIfUnsupported()
        }

    val calendar: SampleCalendar get() = SampleCalendar.valueOf(calendarName)
    val mode: TypeSelectDay get() = TypeSelectDay.valueOf(modeName)
    val locale: Locale get() = Locale.forLanguageTag(localeTag)
    val chineseStyle: ChineseTextStyle get() = ChineseTextStyle.valueOf(chineseStyleName)
    val secondaryCalendar: SampleSecondaryCalendar get() = SampleSecondaryCalendar.valueOf(secondaryCalendarName)
    val destination: SampleDestination get() = SampleDestination.valueOf(destinationName)
    val calendarViewMode: SampleCalendarViewMode get() = SampleCalendarViewMode.valueOf(calendarViewModeName)
    val firstDayOfWeekOrNull: Int? get() = firstDayOfWeek.takeIf { it in 1..7 }
    val maxColumnsCap: Int get() = if (maxColumns in 1..3) maxColumns else Int.MAX_VALUE

    /** Switches destination in the Material 3 navigation shell. */
    fun navigateTo(target: SampleDestination) {
        destinationName = target.name
    }

    /** Opens a specific calendar module page inside [SampleDestination.Calendars]. */
    fun openCalendar(
        item: SampleCalendar,
        secondary: SampleSecondaryCalendar = secondaryCalendar,
    ) {
        secondaryCalendarName = secondary.name
        selectCalendar(item)
        navigateTo(SampleDestination.Calendars)
    }

    /** Switches the calendar engine and clears a stale navigation error. */
    fun selectCalendar(item: SampleCalendar) {
        calendarName = item.name
        if (item == SampleCalendar.Chinese && !ChineseCalendarEngine.isSupported(anchor)) {
            anchor = anchor.coerceIn(
                ChineseCalendarEngine.MIN_EPOCH_DAY,
                ChineseCalendarEngine.MAX_EPOCH_DAY,
            )
            error = chineseRangeMessage(anchor)
        } else {
            error = null
        }
    }

    /** Clamps an out-of-range Chinese anchor to the nearest supported month boundary. */
    private fun clampChineseAnchorIfUnsupported() {
        if (calendar != SampleCalendar.Chinese || ChineseCalendarEngine.isSupported(anchor)) return
        anchor = if (anchor < ChineseCalendarEngine.MIN_EPOCH_DAY) {
            ChineseMonth.fromEpochDay(ChineseCalendarEngine.MIN_EPOCH_DAY).startEpochDay()
        } else {
            ChineseMonth.fromEpochDay(ChineseCalendarEngine.MAX_EPOCH_DAY).startEpochDay()
        }
        error = chineseRangeMessage(anchor)
    }

    private fun chineseRangeMessage(epochDay: Long): String =
        "Chinese calendar supports 1901-02-19..2100-02-08; showing ${LocalDate.ofEpochDay(epochDay)}"

    /**
     * Opens a deterministic Chinese leap-month showcase: a real leap month rendered by the native
     * engine through [com.develotter.calendarview.calendars.chineseCompose.GregorianChineseCalendarMonth]
     * or its Chinese month facade, with the conversion details visible.
     */
    fun showChineseDemo() {
        anchor = ChineseDate(2023, 2, true, 1).toEpochDay()
        chineseGregorianGrid = false
        chineseStyleName = ChineseTextStyle.English.name
        showChineseDetails = true
        selectCalendar(SampleCalendar.Chinese)
    }

    /** Sets the anchor from a settled visible month and clears a stale navigation error. */
    fun showMonth(epochDay: Long) {
        anchor = epochDay
        error = null
    }

    fun goToToday() = showMonth(LocalDate.now().toEpochDay())

    /** Moves the anchor by whole months; unsupported dates are reported in [error]. */
    fun move(offset: Int) {
        if (calendar == SampleCalendar.Chinese && !chineseGregorianGrid) {
            clampChineseAnchorIfUnsupported()
        }
        try {
            anchor = moveSampleMonth(sampleMonthNavigationCalendar(calendar, chineseGregorianGrid), anchor, offset)
            error = null
        } catch (exception: RuntimeException) {
            error = exception.message ?: "Date outside the supported calendar range"
        }
    }
}

@Composable
internal fun rememberCalendarSampleState(): CalendarSampleState {
    val calendarName = rememberSaveable { mutableStateOf(SampleCalendar.Gregorian.name) }
    val modeName = rememberSaveable { mutableStateOf(TypeSelectDay.Single.name) }
    val localeTag = rememberSaveable { mutableStateOf("en") }
    val rtl = rememberSaveable { mutableStateOf(false) }
    val previousDays = rememberSaveable { mutableStateOf(false) }
    val nextDays = rememberSaveable { mutableStateOf(false) }
    val fixedSixRows = rememberSaveable { mutableStateOf(false) }
    val showWeek = rememberSaveable { mutableStateOf(false) }
    val showAgenda = rememberSaveable { mutableStateOf(false) }
    val showWeekNumbers = rememberSaveable { mutableStateOf(false) }
    val customStyle = rememberSaveable { mutableStateOf(false) }
    val useHeaderApi = rememberSaveable { mutableStateOf(false) }
    val limitRange = rememberSaveable { mutableStateOf(false) }
    val hijriOffset = rememberSaveable { mutableIntStateOf(0) }
    val anchor = rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    val showDialog = rememberSaveable { mutableStateOf(false) }
    val error = rememberSaveable { mutableStateOf<String?>(null) }
    val chineseStyleName = rememberSaveable { mutableStateOf(ChineseTextStyle.English.name) }
    val showChineseDetails = rememberSaveable { mutableStateOf(false) }
    val chineseGregorianGrid = rememberSaveable { mutableStateOf(false) }
    val secondaryCalendarName = rememberSaveable { mutableStateOf(SampleSecondaryCalendar.None.name) }
    val destinationName = rememberSaveable { mutableStateOf(SampleDestination.Home.name) }
    val calendarViewModeName = rememberSaveable { mutableStateOf(SampleCalendarViewMode.Month.name) }
    val firstDayOfWeek = rememberSaveable { mutableIntStateOf(0) }
    val useIsoWeekNumber = rememberSaveable { mutableStateOf(false) }
    val limitDateWindow = rememberSaveable { mutableStateOf(false) }
    val weekendStyling = rememberSaveable { mutableStateOf(false) }
    val keyboardNavigation = rememberSaveable { mutableStateOf(false) }
    val maxColumns = rememberSaveable { mutableIntStateOf(0) }
    val showMonthPicker = rememberSaveable { mutableStateOf(false) }
    return CalendarSampleState(
        calendarName, modeName, localeTag, rtl, previousDays, nextDays, fixedSixRows, showWeek,
        showAgenda, showWeekNumbers, customStyle, useHeaderApi, limitRange, hijriOffset, anchor,
        showDialog, error, chineseStyleName, showChineseDetails, chineseGregorianGrid,
        secondaryCalendarName, destinationName, calendarViewModeName, firstDayOfWeek,
        useIsoWeekNumber, limitDateWindow, weekendStyling, keyboardNavigation, maxColumns,
        showMonthPicker,
    )
}
