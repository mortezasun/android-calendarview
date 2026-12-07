package com.develotter.calendarviewsample

import androidx.compose.ui.unit.Dp
import com.develotter.calendarview.compose.calendarMonthMinWidth

/**
 * Target minimum month width honoring 48 dp per day cell:
 * - Without week numbers: 7 × 48 dp = 336 dp.
 * - With week numbers (40 dp column): 336 dp + 40 dp = 376 dp.
 * The library helper owns the arithmetic; the sample keeps its policy explicit and documented in
 * docs/ADAPTIVE_LAYOUT.md.
 *
 * The underlying library defaults remain 320 dp.
 */
internal fun sampleTargetMonthWidth(showWeekNumbers: Boolean): Dp =
    calendarMonthMinWidth(showWeekNumbers = showWeekNumbers)
