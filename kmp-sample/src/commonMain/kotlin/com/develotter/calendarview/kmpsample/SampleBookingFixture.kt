package com.develotter.calendarview.kmpsample

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.calendars.solarHijriNative.compose.solarHijriNativeMonthData
import com.develotter.calendarview.compose.CalendarDayCell
import com.develotter.calendarview.compose.CalendarMonthData
import com.develotter.calendarview.compose.CalendarVisibleDateWindow
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.selection.CalendarRangePolicy

/** Primary calendar choices in the deterministic booking reference. */
internal enum class BookingCalendar { Gregorian, SolarHijriNative }

/** View choices in the deterministic booking reference. */
internal enum class BookingViewMode { Month, Agenda }

/** Deterministic local fixtures for the WP02 booking journey. */
internal object BookingFixture {
    const val TODAY_EPOCH_DAY = 20_530L // 2026-03-18
    const val INITIAL_ANCHOR_EPOCH_DAY = TODAY_EPOCH_DAY
    const val RANGE_START_EPOCH_DAY = 20_533L // 2026-03-21
    const val RANGE_END_EPOCH_DAY = 20_535L // 2026-03-23
    const val UNAVAILABLE_EPOCH_DAY = 20_536L // 2026-03-24
    const val AGENDA_EPOCH_DAY = 20_533L // 2026-03-21

    val rangePolicy: CalendarRangePolicy =
        CalendarRangePolicy(minRangeLength = 3, maxRangeLength = 14)
}

/** Localized caller-owned reason for an unavailable day, or null when the day is bookable. */
internal fun bookingDayReason(epochDay: Long, language: CalendarLocale): String? =
    if (epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY) {
        SampleStrings.bookingSoldOut(language)
    } else {
        null
    }

/** Availability predicate for the reference fixture; the range policy stays separate. */
internal fun bookingIsDateEnabled(epochDay: Long): Boolean =
    epochDay != BookingFixture.UNAVAILABLE_EPOCH_DAY

private data class BookingMonthData(
    override val title: String,
    override val weekdayLabels: List<String>,
    override val firstDayOffset: Int,
    override val days: List<CalendarDayCell>,
) : CalendarMonthData

/**
 * Builds the deterministic month snapshot from the selected engine and appends the localized
 * day-level reason to the unavailable cell's accessibility description. No reason appears on
 * enabled days.
 */
internal fun bookingMonthData(
    calendar: BookingCalendar,
    anchorEpochDay: Long,
    language: CalendarLocale,
): CalendarMonthData {
    val source = when (calendar) {
        BookingCalendar.Gregorian -> gregorianMonthData(
            month = GregorianYearMonth.fromEpochDay(anchorEpochDay),
            todayEpochDay = BookingFixture.TODAY_EPOCH_DAY,
            locale = language,
            isDateEnabled = ::bookingIsDateEnabled,
        )

        BookingCalendar.SolarHijriNative -> solarHijriNativeMonthData(
            month = SolarHijriDate.fromEpochDay(anchorEpochDay),
            todayEpochDay = BookingFixture.TODAY_EPOCH_DAY,
            locale = language,
            isDateEnabled = ::bookingIsDateEnabled,
        )
    }
    val reason = bookingDayReason(BookingFixture.UNAVAILABLE_EPOCH_DAY, language)
    val days = source.days.map { cell ->
        if (cell.epochDay == BookingFixture.UNAVAILABLE_EPOCH_DAY && reason != null) {
            cell.copy(
                enabled = false,
                accessibilityLabel = buildString {
                    append(cell.accessibilityLabel)
                    if (isNotEmpty()) append(", ")
                    append(reason)
                },
            )
        } else {
            cell
        }
    }
    return BookingMonthData(
        title = source.title,
        weekdayLabels = source.weekdayLabels,
        firstDayOffset = source.firstDayOffset,
        days = days,
    )
}

/** First epoch day of the month [monthOffset] calendar months away from [anchorEpochDay]. */
internal fun bookingMoveMonth(
    calendar: BookingCalendar,
    anchorEpochDay: Long,
    monthOffset: Int,
): Long = when (calendar) {
    BookingCalendar.Gregorian ->
        GregorianYearMonth.fromEpochDay(anchorEpochDay).plusMonths(monthOffset).atDay(1)

    BookingCalendar.SolarHijriNative ->
        SolarHijriDate.fromEpochDay(anchorEpochDay)
            .withDayOfMonth(1)
            .plusMonths(monthOffset.toLong())
            .toEpochDay()
}

/**
 * The single fixture agenda entry, returned only when the target month contains epoch day 20533.
 * Opening it moves the host anchor to that day without changing the shared selection.
 */
internal fun bookingAgendaEntry(data: CalendarMonthData): CalendarDayCell? =
    data.days.firstOrNull { it.epochDay == BookingFixture.AGENDA_EPOCH_DAY }

internal fun bookingAgendaEntry(
    calendar: BookingCalendar,
    anchorEpochDay: Long,
    language: CalendarLocale,
): CalendarDayCell? = bookingAgendaEntry(bookingMonthData(calendar, anchorEpochDay, language))

/** ISO Gregorian text for deterministic fixture summaries; conversion stays in the sample. */
internal fun bookingIsoDate(epochDay: Long): String {
    val month = GregorianYearMonth.fromEpochDay(epochDay)
    val day = (epochDay - month.atDay(1)).toInt() + 1
    return buildString {
        append(month.year.toString().padStart(4, '0'))
        append('-')
        append(month.month.toString().padStart(2, '0'))
        append('-')
        append(day.toString().padStart(2, '0'))
    }
}

/** Cache/config identity for a visible-window request; locale and calendar are explicit keys. */
internal data class BookingWindowConfiguration(
    val calendar: BookingCalendar,
    val languageTag: String,
) {
    val language: CalendarLocale get() = CalendarLocale(languageTag)
}

internal data class BookingWindowRequest(
    val id: Long,
    val window: CalendarVisibleDateWindow,
    val configuration: BookingWindowConfiguration,
)

internal data class BookingWindowResponse(
    val requestId: Long,
    val window: CalendarVisibleDateWindow,
    val configuration: BookingWindowConfiguration,
    val reasons: Map<Long, String>,
)

/** Deterministic fake provider: returns the localized reason only for windows that contain it. */
internal fun fakeBookingWindowResponse(request: BookingWindowRequest): BookingWindowResponse {
    val reason = bookingDayReason(BookingFixture.UNAVAILABLE_EPOCH_DAY, request.configuration.language)
    val reasons = if (reason != null && BookingFixture.UNAVAILABLE_EPOCH_DAY in request.window) {
        mapOf(BookingFixture.UNAVAILABLE_EPOCH_DAY to reason)
    } else {
        emptyMap()
    }
    return BookingWindowResponse(
        requestId = request.id,
        window = request.window,
        configuration = request.configuration,
        reasons = reasons,
    )
}

/**
 * Sample-only request tracker for the demo provider. A repeated recomposition with the same window
 * and configuration returns null, and [deliver] accepts only the latest request id with matching
 * window and configuration, so a late or mismatched response never replaces the current window's
 * data. Cancellation, caching, loading and retry policy stay outside the library.
 */
@Stable
internal class BookingWindowController {
    var latestRequest by mutableStateOf<BookingWindowRequest?>(null)
        private set

    var loadedResponse by mutableStateOf<BookingWindowResponse?>(null)
        private set

    val loadedWindow: CalendarVisibleDateWindow?
        get() = loadedResponse?.window

    val loadedReasons: Map<Long, String>
        get() = loadedResponse?.reasons.orEmpty()

    var rejectedResponses by mutableStateOf(0)
        private set

    /** Number of accepted requests; retained instead of an unbounded request history. */
    var requestCount: Int = 0
        private set

    fun request(
        window: CalendarVisibleDateWindow,
        configuration: BookingWindowConfiguration,
    ): BookingWindowRequest? {
        val current = latestRequest
        if (current != null &&
            current.window == window &&
            current.configuration == configuration
        ) {
            return null
        }
        val request = BookingWindowRequest(
            id = (current?.id ?: 0L) + 1L,
            window = window,
            configuration = configuration,
        )
        latestRequest = request
        requestCount += 1
        return request
    }

    fun deliver(response: BookingWindowResponse): Boolean {
        val current = latestRequest ?: return false
        val accepted = response.requestId == current.id &&
            response.window == current.window &&
            response.configuration == current.configuration
        if (!accepted) {
            rejectedResponses += 1
            return false
        }
        loadedResponse = response
        return true
    }

    /**
     * Returns the loaded response only when it still matches the latest request and the caller's
     * current window and configuration. A page change therefore never renders the previous
     * window's data while the new response is pending.
     */
    fun loadedResponseFor(
        window: CalendarVisibleDateWindow,
        configuration: BookingWindowConfiguration,
    ): BookingWindowResponse? {
        val current = latestRequest ?: return null
        val loaded = loadedResponse ?: return null
        return loaded.takeIf {
            current.id == it.requestId &&
                current.window == window &&
                current.configuration == configuration &&
                loaded.window == window &&
                loaded.configuration == configuration
        }
    }
}
