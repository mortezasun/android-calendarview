package com.develotter.calendarview.calendars.hijri

/**
 * Maps absolute epoch days to Hijri dates and back.
 *
 * Implement this to model a local moon-sighting convention or another Hijri method. The
 * provider must round-trip its own dates: [dateForEpochDay] and [epochDayFor] must agree.
 * The provider owns its month lengths and year boundaries: [UmmAlQuraHijriDateProvider] and
 * [OffsetHijriDateProvider] use the platform chronology through [HijriPlatform], while
 * [TabularHijriDateProvider] uses its own arithmetic.
 */
interface HijriDateProvider {
    /** Returns the Hijri date displayed for [epochDay]. */
    fun dateForEpochDay(epochDay: Long): HijriDate

    /** Returns the absolute epoch day on which [date] starts. */
    fun epochDayFor(date: HijriDate): Long
}

/**
 * The platform Umm al-Qura chronology (Umm al-Qura on Android and iOS).
 *
 * This is the platform's astronomical Umm al-Qura calendar, not local moon sighting. Use
 * [OffsetHijriDateProvider] or a custom provider when the host community follows a different
 * method; use [TabularHijriDateProvider] when a deterministic arithmetic calendar is preferred.
 */
object UmmAlQuraHijriDateProvider : HijriDateProvider {
    override fun dateForEpochDay(epochDay: Long): HijriDate = HijriPlatform.fromEpochDay(epochDay)

    override fun epochDayFor(date: HijriDate): Long = HijriPlatform.toEpochDay(date)
}

/**
 * Shifts every displayed Hijri date by [offsetDays] relative to [UmmAlQuraHijriDateProvider].
 *
 * A positive offset means the local community is ahead of Umm al-Qura: epoch day `d` shows
 * the Umm al-Qura date for `d + offsetDays`. A negative offset means it is behind. The shift
 * is uniform, so it models a declared monthly adjustment, not astronomical moon sighting.
 */
class OffsetHijriDateProvider(val offsetDays: Int = 0) : HijriDateProvider {
    override fun dateForEpochDay(epochDay: Long): HijriDate =
        UmmAlQuraHijriDateProvider.dateForEpochDay(epochDay + offsetDays)

    override fun epochDayFor(date: HijriDate): Long =
        UmmAlQuraHijriDateProvider.epochDayFor(date) - offsetDays
}

/**
 * Deterministic arithmetic ("tabular") Islamic calendar using the 16-based 30-year cycle
 * associated with al-Fazari and al-Khwarizmi, the convention also used by CLDR's
 * `islamic-civil` calendar type.
 *
 * The epoch is 1 Muharram 1 AH = 19 July 622 in the proleptic Gregorian calendar (Julian
 * 16 July 622, JDN 1948440). Years 2, 5, 7, 10, 13, 16, 18, 21, 24, 26 and 29 of each 30-year
 * cycle have 355 days; the others have 354. Months alternate 30 and 29 days, and Dhu al-Hijjah
 * has 30 days in a leap year. See [isLeapYear] and [lengthOfMonth].
 *
 * This is a **convention, not moon sighting and not Umm al-Qura**. It can differ from the
 * platform calendar by one day: 1 Muharram 1446 falls on 2024-07-08 here, while Umm al-Qura
 * places it on 2024-07-07. Use [UmmAlQuraHijriDateProvider] for the platform chronology,
 * [OffsetHijriDateProvider] for a declared monthly shift, or implement [HijriDateProvider] for
 * a country/year sighting table.
 *
 * The arithmetic is self-written in Kotlin; no external calendar table or library is used.
 */
object TabularHijriDateProvider : HijriDateProvider {
    private const val ISLAMIC_EPOCH_DAY = -492_148L
    private const val UNIX_EPOCH_JDN = 2_440_588L
    private const val ISLAMIC_EPOCH_JDN = 1_948_440L

    override fun dateForEpochDay(epochDay: Long): HijriDate {
        val days = epochDay - ISLAMIC_EPOCH_DAY
        var year = floorDiv(days, 354L) + 1L
        while (daysBeforeYear(year + 1L) <= days) year++
        while (daysBeforeYear(year) > days) year--
        val dayOfYear = days - daysBeforeYear(year)
        var month = 1
        while (month < 12 && dayOfYear >= monthStart(month + 1)) month++
        val dayOfMonth = dayOfYear - monthStart(month) + 1L
        return HijriDate(year.toInt(), month, dayOfMonth.toInt())
    }

    override fun epochDayFor(date: HijriDate): Long {
        require(date.dayOfMonth <= lengthOfMonth(date.year, date.month)) {
            "Invalid tabular Hijri date: ${date.year}-${date.month}-${date.dayOfMonth}"
        }
        val jdn = ISLAMIC_EPOCH_JDN - 1L + date.dayOfMonth +
            monthStart(date.month) + daysBeforeYear(date.year.toLong())
        return jdn - UNIX_EPOCH_JDN
    }

    /** Whether [year] has 355 days in the 16-based 30-year cycle. */
    fun isLeapYear(year: Int): Boolean =
        positiveMod(14L + 11L * year.toLong(), 30L) < 11L

    /** Number of days in [month] (1..12) of [year], 29 or 30. */
    fun lengthOfMonth(year: Int, month: Int): Int {
        require(month in 1..12) { "month must be in 1..12, got $month" }
        return when {
            month == 12 && isLeapYear(year) -> 30
            month % 2 == 1 -> 30
            else -> 29
        }
    }

    /** Number of days from 1 Muharram 1 AH to 1 Muharram [year]. */
    private fun daysBeforeYear(year: Long): Long =
        354L * (year - 1L) + floorDiv(3L + 11L * year, 30L)

    /** Zero-based day on which [month] starts inside its year. */
    private fun monthStart(month: Int): Long =
        (59L * (month - 1L) + 1L) / 2L

    private fun floorDiv(dividend: Long, divisor: Long): Long {
        val quotient = dividend / divisor
        return if (dividend % divisor != 0L && (dividend < 0L) != (divisor < 0L)) {
            quotient - 1L
        } else {
            quotient
        }
    }

    private fun positiveMod(value: Long, modulus: Long): Long =
        ((value % modulus) + modulus) % modulus
}
