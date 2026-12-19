package com.develotter.calendarview.compose

import androidx.compose.runtime.Immutable

/**
 * Inclusive, ordered epoch-day interval covered by the rendered calendar panels.
 *
 * Both bounds are inclusive, so [dayCount] is `lastEpochDay - firstEpochDay + 1`. The inclusive
 * span must be representable as a `Long` day count; construction rejects a wider range. The value
 * describes what the calendar renders, not which days are enabled or selectable. Prefetch,
 * cancellation, caching, loading and retry policy stay with the caller.
 */
@Immutable
data class CalendarVisibleDateWindow(
    val firstEpochDay: Long,
    val lastEpochDay: Long,
) {
    init {
        require(firstEpochDay <= lastEpochDay) {
            "firstEpochDay must not be after lastEpochDay"
        }
        val span = lastEpochDay.toULong() - firstEpochDay.toULong()
        require(span <= (Long.MAX_VALUE - 1L).toULong()) {
            "day count must fit in Long"
        }
    }

    /** Number of inclusive days in this window. */
    val dayCount: Long get() = lastEpochDay - firstEpochDay + 1L

    /** Whether [epochDay] lies inside this window (both bounds inclusive). */
    operator fun contains(epochDay: Long): Boolean =
        epochDay in firstEpochDay..lastEpochDay
}

/**
 * Visible epoch-day interval of one rendered month panel.
 *
 * The boundary rules match the cells rendered by [CalendarMonthGrid] for [data] and the same
 * options:
 *
 * - A normal month grid starts at its first current-month day and ends at its last
 *   current-month day when adjacent days are hidden. Blank leading/trailing cells never add
 *   dates.
 * - Leading cells extend [CalendarVisibleDateWindow.firstEpochDay] by `firstDayOffset` only
 *   when [showPreviousMonthDays] is true; trailing cells extend
 *   [CalendarVisibleDateWindow.lastEpochDay] by the real trailing cell count only when
 *   [showNextMonthDays] is true. A partial first or last week contributes only its rendered
 *   dates.
 * - [fixedSixRows] uses 42 cells, so extra trailing cells extend the window only when
 *   [showNextMonthDays] is true; blank cells still add no date when it is false.
 *
 * Paged callers pass only the settled page index to the
 * [calendarVisibleDateWindow] overload that accepts [visibleIndices]; list or multi-column
 * callers pass every visible panel index. Callers that show adjacent-month cells must supply an
 * `adjacentDayProvider` to [CalendarMonthGrid] as well.
 */
fun calendarVisibleDateWindow(
    data: CalendarMonthData,
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    fixedSixRows: Boolean = false,
): CalendarVisibleDateWindow {
    val days = data.days
    validateCalendarMonthDays(days, data.firstDayOffset)
    val cellCount = calendarMonthCellCount(days.size, data.firstDayOffset, fixedSixRows)
    val leadingCells = data.firstDayOffset
    val trailingCells = cellCount - leadingCells - days.size
    val firstEpochDay = if (showPreviousMonthDays && leadingCells > 0) {
        addExactEpochDay(days.first().epochDay, -leadingCells.toLong())
    } else {
        days.first().epochDay
    }
    val lastEpochDay = if (showNextMonthDays && trailingCells > 0) {
        addExactEpochDay(days.last().epochDay, trailingCells.toLong())
    } else {
        days.last().epochDay
    }
    return CalendarVisibleDateWindow(firstEpochDay, lastEpochDay)
}

/**
 * Union of the visible windows of the month panels at [visibleIndices].
 *
 * The result spans the minimum first day and maximum last day across the valid, distinct
 * indices, so partially visible or multi-column panels contribute their rendered dates.
 * Out-of-range indices are ignored. An empty set, or a set with no valid index, returns `null`.
 * For a pager pass only the settled page index; for a list or multi-column grid pass every
 * visible panel index in reading order.
 */
fun calendarVisibleDateWindow(
    months: List<CalendarMonthData>,
    visibleIndices: Collection<Int>,
    showPreviousMonthDays: Boolean = false,
    showNextMonthDays: Boolean = false,
    fixedSixRows: Boolean = false,
): CalendarVisibleDateWindow? {
    val windows = visibleIndices
        .filter { index -> index in months.indices }
        .distinct()
        .map { index ->
            calendarVisibleDateWindow(
                data = months[index],
                showPreviousMonthDays = showPreviousMonthDays,
                showNextMonthDays = showNextMonthDays,
                fixedSixRows = fixedSixRows,
            )
        }
    if (windows.isEmpty()) return null
    return CalendarVisibleDateWindow(
        firstEpochDay = windows.minOf { it.firstEpochDay },
        lastEpochDay = windows.maxOf { it.lastEpochDay },
    )
}
