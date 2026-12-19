package com.develotter.calendarviewsample

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData
import com.develotter.calendarview.compose.CalendarVisibleDateWindow
import java.time.LocalDate
import java.util.Locale

/**
 * Deterministic WP08 booking fixture. All values are absolute epoch days so every calendar engine
 * displays the same fixture without a backend or platform clock.
 */
internal object BookingFixture {
    const val FIXED_TODAY_EPOCH_DAY: Long = 20_530L // 2026-03-18
    const val INITIAL_ANCHOR_EPOCH_DAY: Long = FIXED_TODAY_EPOCH_DAY
    const val RANGE_START_EPOCH_DAY: Long = 20_533L // 2026-03-21
    const val RANGE_END_EPOCH_DAY: Long = 20_535L // 2026-03-23
    const val UNAVAILABLE_EPOCH_DAY: Long = 20_536L // 2026-03-24
    const val AGENDA_EPOCH_DAY: Long = RANGE_START_EPOCH_DAY
    const val MIN_RANGE_LENGTH_DAYS: Int = 3 // 2026-03-21..23 = two nights
    const val MAX_RANGE_LENGTH_DAYS: Int = 14
}

internal enum class BookingCalendar {
    Gregorian,
    SolarHijriNative,
}

internal enum class BookingViewMode {
    Month,
    Agenda,
}

/** Localized copy and caller-supplied reasons for the deterministic English/Persian fixture. */
internal data class BookingStrings(
    val title: String,
    val previous: String,
    val next: String,
    val today: String,
    val monthView: String,
    val agendaView: String,
    val primaryCalendar: String,
    val localeLabel: String,
    val rtl: String,
    val referenceDate: String,
    val selected: String,
    val anchor: String,
    val visibleWindow: String,
    val prefetched: String,
    val loading: String,
    val rangeRuleLabel: String,
    val rangeRule: String,
    val soldOut: String,
    val checkIn: String,
    val noAgendaEntry: String,
    val agendaHeading: String,
    val gregorian: String,
    val solarHijri: String,
    val none: String,
)

internal fun bookingStrings(locale: Locale): BookingStrings =
    if (locale.language == "fa") {
        BookingStrings(
            title = "مرجع رزرو",
            previous = "قبلی",
            next = "بعدی",
            today = "امروز",
            monthView = "ماه",
            agendaView = "برنامه",
            primaryCalendar = "تقویم اصلی",
            localeLabel = "زبان",
            rtl = "راست‌به‌چپ",
            referenceDate = "تاریخ مرجع",
            selected = "انتخاب‌شده",
            anchor = "لنگر",
            visibleWindow = "بازه نمایان",
            prefetched = "پیش‌بارگذاری",
            loading = "در حال بارگذاری",
            rangeRuleLabel = "قاعده بازه",
            rangeRule = "حداقل اقامت: دو شب.",
            soldOut = "فروش رفته",
            checkIn = "ورود",
            noAgendaEntry = "برای این ماه موردی نیست.",
            agendaHeading = "برنامه برای",
            gregorian = "میلادی",
            solarHijri = "هجری شمسی",
            none = "هیچ‌کدام",
        )
    } else {
        BookingStrings(
            title = "Booking reference",
            previous = "Previous",
            next = "Next",
            today = "Today",
            monthView = "Month",
            agendaView = "Agenda",
            primaryCalendar = "Primary calendar",
            localeLabel = "Locale",
            rtl = "RTL",
            referenceDate = "Reference date",
            selected = "Selected",
            anchor = "Anchor",
            visibleWindow = "Visible window",
            prefetched = "Prefetched",
            loading = "Loading",
            rangeRuleLabel = "Range rule",
            rangeRule = "Minimum stay: two nights.",
            soldOut = "Sold out",
            checkIn = "Check-in",
            noAgendaEntry = "No agenda entries for this month.",
            agendaHeading = "Agenda for",
            gregorian = "Gregorian",
            solarHijri = "Solar Hijri",
            none = "None",
        )
    }

internal fun bookingIsDateEnabled(epochDay: Long): Boolean =
    epochDay != BookingFixture.UNAVAILABLE_EPOCH_DAY

internal fun bookingDayReason(epochDay: Long, locale: Locale): String? =
    if (epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY) bookingStrings(locale).soldOut else null

internal fun BookingCalendar.toSampleCalendar(): SampleCalendar = when (this) {
    BookingCalendar.Gregorian -> SampleCalendar.Gregorian
    BookingCalendar.SolarHijriNative -> SampleCalendar.SolarHijriNative
}

internal fun BookingCalendar.displayName(locale: Locale): String = when (this) {
    BookingCalendar.Gregorian -> bookingStrings(locale).gregorian
    BookingCalendar.SolarHijriNative -> bookingStrings(locale).solarHijri
}

internal fun BookingViewMode.displayName(locale: Locale): String = when (this) {
    BookingViewMode.Month -> bookingStrings(locale).monthView
    BookingViewMode.Agenda -> bookingStrings(locale).agendaView
}

internal fun bookingMoveMonth(calendar: BookingCalendar, anchorEpochDay: Long, offset: Int): Long =
    moveSampleMonth(calendar.toSampleCalendar(), anchorEpochDay, offset)

private class BookingMonthData(
    override val title: String,
    override val weekdayLabels: List<String>,
    override val firstDayOffset: Int,
    override val days: List<CalendarDayCell>,
) : CalendarMonthData

/**
 * Builds the real engine snapshot for [calendar] and replaces the unavailable day's cell with a
 * disabled cell whose accessibility label carries the caller-supplied localized reason.
 */
internal fun bookingMonthData(
    calendar: BookingCalendar,
    anchorEpochDay: Long,
    locale: Locale,
    todayEpochDay: Long = BookingFixture.FIXED_TODAY_EPOCH_DAY,
): CalendarMonthData {
    val base = sampleMonthData(
        calendar = calendar.toSampleCalendar(),
        anchorEpochDay = anchorEpochDay,
        locale = locale,
        today = LocalDate.ofEpochDay(todayEpochDay),
        isDateEnabled = ::bookingIsDateEnabled,
    )
    val reason = bookingDayReason(BookingFixture.UNAVAILABLE_EPOCH_DAY, locale) ?: return base
    val days = base.days.map { day ->
        if (day.epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY) {
            day.copy(
                enabled = false,
                accessibilityLabel = listOf(day.accessibilityLabel, reason)
                    .filter { it.isNotBlank() }
                    .joinToString(", "),
            )
        } else {
            day
        }
    }
    return BookingMonthData(
        title = base.title,
        weekdayLabels = base.weekdayLabels,
        firstDayOffset = base.firstDayOffset,
        days = days,
    )
}

internal data class BookingAgendaEntry(
    val epochDay: Long,
    val day: CalendarDayCell,
    val title: String,
)

/**
 * Returns the single fixture entry for [BookingFixture.AGENDA_EPOCH_DAY] only when the target
 * month for [anchorEpochDay] contains that epoch day.
 */
internal fun bookingAgendaEntry(
    calendar: BookingCalendar,
    anchorEpochDay: Long,
    locale: Locale,
): BookingAgendaEntry? {
    val data = bookingMonthData(calendar, anchorEpochDay, locale)
    val day = data.days.firstOrNull { it.epochDay == BookingFixture.AGENDA_EPOCH_DAY } ?: return null
    return BookingAgendaEntry(
        epochDay = BookingFixture.AGENDA_EPOCH_DAY,
        day = day,
        title = bookingStrings(locale).checkIn,
    )
}

internal data class BookingWindowRequest(
    val id: Long,
    val window: CalendarVisibleDateWindow,
    val configurationKey: String,
)

internal data class BookingWindowResponse(
    val request: BookingWindowRequest,
    val reasons: Map<Long, String>,
)

/**
 * Sample-side visible-window request tracker. It deduplicates repeated recompositions by
 * `(window, configurationKey)` and accepts only the latest request id, so a late response for a
 * previous page can never be shown as the current window's data.
 */
@Stable
internal class BookingWindowController {
    var latestRequest: BookingWindowRequest? by mutableStateOf(null)
        private set

    var loadedResponse: BookingWindowResponse? by mutableStateOf(null)
        private set

    private var nextId: Long = 0L

    /** Number of accepted requests; retained instead of an unbounded request history. */
    var requestCount: Int = 0
        private set

    fun request(window: CalendarVisibleDateWindow, configurationKey: String): BookingWindowRequest? {
        val current = latestRequest
        if (current != null &&
            current.window == window &&
            current.configurationKey == configurationKey
        ) {
            return null
        }
        val request = BookingWindowRequest(
            id = ++nextId,
            window = window,
            configurationKey = configurationKey,
        )
        latestRequest = request
        requestCount += 1
        return request
    }

    fun deliver(response: BookingWindowResponse): Boolean {
        val latest = latestRequest ?: return false
        val delivered = response.request
        val accepted = delivered.id == latest.id &&
            delivered.window == latest.window &&
            delivered.configurationKey == latest.configurationKey
        if (!accepted) return false
        loadedResponse = response
        return true
    }

    fun loadedResponseFor(window: CalendarVisibleDateWindow, configurationKey: String): BookingWindowResponse? {
        val latest = latestRequest ?: return null
        val loaded = loadedResponse ?: return null
        return loaded.takeIf {
            latest.window == window &&
                latest.configurationKey == configurationKey &&
                loaded.request.id == latest.id &&
                loaded.request.window == window &&
                loaded.request.configurationKey == configurationKey
        }
    }
}

/** Deterministic fake provider: availability data is local fixture data, never a network call. */
internal fun fakeBookingAvailability(
    window: CalendarVisibleDateWindow,
    locale: Locale,
): Map<Long, String> = buildMap {
    if (BookingFixture.UNAVAILABLE_EPOCH_DAY in window) {
        put(BookingFixture.UNAVAILABLE_EPOCH_DAY, bookingStrings(locale).soldOut)
    }
}
