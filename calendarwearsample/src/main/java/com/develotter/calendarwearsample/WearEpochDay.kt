package com.develotter.calendarwearsample

/**
 * Epoch days accepted by the Gregorian month grid on [CalendarWearActivity].
 *
 * The grid title uses `YearMonth.of` and day accessibility labels use `LocalDate.ofEpochDay`,
 * whose supported range is year `-999999999..999999999`, epoch day `-365243219162..365241780471`.
 * `GregorianYearMonth.fromEpochDay` round-trips both endpoints without Long overflow; values
 * outside this range fail date formatting or overflow when the year is converted to Int.
 */
internal const val MIN_SUPPORTED_WEAR_EPOCH_DAY = -365_243_219_162L
internal const val MAX_SUPPORTED_WEAR_EPOCH_DAY = 365_241_780_471L

/**
 * Returns [rawExtra] when it is a [Long] inside the supported month-rendering range, otherwise
 * [todayEpochDay]. Epoch day `0` and negative days are valid dates, not sentinel values.
 */
internal fun normalizeWearEpochDay(rawExtra: Any?, todayEpochDay: Long): Long {
    val explicitEpochDay = rawExtra as? Long ?: return todayEpochDay
    return if (explicitEpochDay in MIN_SUPPORTED_WEAR_EPOCH_DAY..MAX_SUPPORTED_WEAR_EPOCH_DAY) {
        explicitEpochDay
    } else {
        todayEpochDay
    }
}
