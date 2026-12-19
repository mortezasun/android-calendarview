package com.develotter.calendarviewsample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click as touchClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotFocusable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/**
 * WP08-WP11 booking reference UI checks. These run the real sample composables with the fixed
 * 2026-03-18 fixture; no fixture replacement screen is used for the acceptance flow.
 */
@RunWith(AndroidJUnit4::class)
class CalendarBookingUiTest {
    @get:Rule
    val compose = createComposeRule(ComposeUiTestConfig(inputMode = InputMode.Keyboard))

    private val english = Locale.ENGLISH
    private val persian = Locale.forLanguageTag("fa")

    private fun clickText(label: String) {
        val node = compose.onNode(hasText(label) and hasClickAction())
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // Navigation items and app-bar controls are outside scrollable content.
        }
        node.performClick()
        compose.waitForIdle()
    }

    private fun clickTag(tag: String) {
        val node = compose.onNodeWithTag(tag)
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // The node may already be outside a scrollable container.
        }
        node.performClick()
        compose.waitForIdle()
    }

    private fun openFullSample() {
        compose.setContent {
            SampleTheme {
                CalendarSample(onHeatmap = {})
            }
        }
        compose.waitForIdle()
        clickText("Booking")
        compose.onNodeWithText("Booking reference").assertExists()
    }

    private fun openBookingScreen() {
        compose.setContent {
            SampleTheme {
                val ui = rememberCalendarSampleState()
                CalendarBookingScreen(ui = ui)
            }
        }
        compose.waitForIdle()
    }

    private fun dayLabel(
        calendar: BookingCalendar,
        anchor: Long,
        epochDay: Long,
        locale: Locale = english,
    ): String = bookingMonthData(calendar, anchor, locale)
        .days
        .first { it.epochDay == epochDay }
        .accessibilityLabel

    private fun monthDayNode(
        label: String,
    ) = compose.onNode(
        hasContentDescription(label, substring = true) and
            hasAnyAncestor(hasTestTag("booking-month-grid")),
    )

    private fun clickMonthDay(
        calendar: BookingCalendar,
        anchor: Long,
        epochDay: Long,
        locale: Locale = english,
        viaTouch: Boolean = false,
    ) {
        val node = monthDayNode(dayLabel(calendar, anchor, epochDay, locale))
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // The cell may already be inside the scroll viewport.
        }
        if (viaTouch) {
            node.performTouchInput { touchClick() }
        } else {
            node.performClick()
        }
        compose.waitForIdle()
    }

    private fun clickAgendaEntry(title: String = "Check-in") {
        val node = compose.onNode(
            hasContentDescription(title, substring = true) and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("booking-agenda-pane")),
        )
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // The single entry is already inside the bounded agenda list.
        }
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun bookingReferenceFlowPreservesAnchorAndSelectionAcrossAgendaAndSolarSwitch() {
        openFullSample()
        val strings = bookingStrings(english)

        // Explicit February -> March navigation from the fixed March launch month.
        compose.onNodeWithText("March 2026").assertExists()
        compose.onNodeWithTag("booking-visible-window")
            .assertTextEquals("${strings.visibleWindow}: 20513–20543")
        clickTag("booking-previous")
        compose.onNodeWithText("February 2026").assertExists()
        compose.onNodeWithTag("booking-visible-window")
            .assertTextEquals("${strings.visibleWindow}: 20485–20512")
        clickTag("booking-next")
        compose.onNodeWithText("March 2026").assertExists()
        compose.onNodeWithTag("booking-visible-window")
            .assertTextEquals("${strings.visibleWindow}: 20513–20543")

        compose.onNodeWithTag("booking-selection").assertTextEquals("Selected: None")
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_533L)
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533)")
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_535L)
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")
        // Month stepping resolves to the first day of the target month; selection never moves the
        // anchor. The agenda entry below then moves it explicitly to March 21.
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-01 (#20513)")

        // Opening the single agenda entry moves the navigation anchor to March 21.
        clickTag("booking-view-Agenda")
        compose.onNodeWithTag("booking-agenda-month-title").assertTextEquals("March 2026")
        clickAgendaEntry()
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-21 (#20533)")
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")

        // Switching primary calendar keeps the anchor and the shared range.
        clickTag("booking-calendar-SolarHijriNative")
        val solar = bookingMonthData(
            BookingCalendar.SolarHijriNative,
            BookingFixture.AGENDA_EPOCH_DAY,
            english,
        )
        assertTrue(solar.title.contains("1405"))
        compose.onNodeWithTag("booking-agenda-month-title").assertTextEquals(solar.title)
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-21 (#20533)")
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")
        compose.onNodeWithTag("booking-visible-window")
            .assertTextEquals("${strings.visibleWindow}: 20533–20563")
        compose.onNode(
            hasContentDescription("Check-in", substring = true) and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("booking-agenda-pane")),
        ).assertExists()

        // Returning to Month shows the target month and keeps the selected days.
        clickTag("booking-view-Month")
        compose.onNodeWithText(solar.title).assertExists()
        compose.onNodeWithTag("booking-visible-window")
            .assertTextEquals("${strings.visibleWindow}: 20533–20563")
        monthDayNode(dayLabel(BookingCalendar.SolarHijriNative, 20_533L, 20_533L))
            .assertIsSelected()
        monthDayNode(dayLabel(BookingCalendar.SolarHijriNative, 20_533L, 20_535L))
            .assertIsSelected()
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-21 (#20533)")
    }

    @Test
    fun unavailableDayIsDisabledAnnouncesReasonAndRejectsTouchSelection() {
        openBookingScreen()

        val unavailable = monthDayNode(
            dayLabel(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_536L),
        )
        try {
            unavailable.performScrollTo()
        } catch (_: AssertionError) {
            // Already visible.
        }
        unavailable.assertIsNotEnabled()
        assertTrue(
            dayLabel(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_536L)
                .contains("Sold out"),
        )
        unavailable.performTouchInput { touchClick() }
        compose.waitForIdle()
        compose.onNodeWithTag("booking-selection").assertTextEquals("Selected: None")

        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_533L)
        monthDayNode(dayLabel(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_536L))
            .performTouchInput { touchClick() }
        compose.waitForIdle()
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533)")

        compose.onNodeWithTag("booking-range-rule")
            .assertTextEquals("Range rule: Minimum stay: two nights.")
    }

    @Test
    fun persianRtlKeepsContextAndLocalizesUnavailableAndRangeReasons() {
        openBookingScreen()
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_533L)
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_535L)

        clickTag("booking-locale-fa")
        clickTag("booking-rtl")

        val persianStrings = bookingStrings(persian)
        val persianMonth = bookingMonthData(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            persian,
        )
        compose.onNodeWithText(persianMonth.title).assertExists()
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("${persianStrings.anchor}: 2026-03-18 (#20530)")
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals(
                "${persianStrings.selected}: 2026-03-21 (#20533), 2026-03-23 (#20535)",
            )
        compose.onNodeWithTag("booking-range-rule")
            .assertTextEquals("${persianStrings.rangeRuleLabel}: ${persianStrings.rangeRule}")

        val unavailableLabel = dayLabel(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            20_536L,
            persian,
        )
        assertTrue(unavailableLabel.contains("فروش رفته"))
        val unavailable = monthDayNode(unavailableLabel)
        try {
            unavailable.performScrollTo()
        } catch (_: AssertionError) {
            // Already visible.
        }
        unavailable.assertIsNotEnabled()

        val todayLabel = dayLabel(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            20_530L,
            persian,
        )
        monthDayNode(todayLabel).assertExists()

        clickTag("booking-view-Agenda")
        compose.onNode(
            hasContentDescription("ورود", substring = true) and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("booking-agenda-pane")),
        ).assertExists()
        clickAgendaEntry("ورود")
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("${persianStrings.anchor}: 2026-03-21 (#20533)")
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals(
                "${persianStrings.selected}: 2026-03-21 (#20533), 2026-03-23 (#20535)",
            )
    }

    @Test
    fun keyboardFocusActivatesEnabledDayRejectsUnavailableAndFollowsRtlDirection() {
        openBookingScreen()

        val gregorianData = bookingMonthData(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            english,
        )
        val day21 = gregorianData.days.first { it.epochDay == 20_533L }.accessibilityLabel
        val day24 = gregorianData.days.first { it.epochDay == 20_536L }.accessibilityLabel
        val day23 = gregorianData.days.first { it.epochDay == 20_535L }.accessibilityLabel

        val day21Node = monthDayNode(day21)
        day21Node.requestFocus()
        compose.waitForIdle()
        day21Node.assertIsFocused()
        day21Node.performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533)")

        val day23Node = monthDayNode(day23)
        day23Node.requestFocus()
        compose.waitForIdle()
        day23Node.assertIsFocused()
        // Moving right from March 23 reaches disabled March 24: the key is consumed and focus stays.
        day23Node.performKeyInput { pressKey(Key.DirectionRight) }
        compose.waitForIdle()
        day23Node.assertIsFocused()
        monthDayNode(day24).assertIsNotEnabled().assert(isNotFocusable())
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533)")

        // Enter on the enabled March 23 completes the allowed three-day range.
        day23Node.performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")

        clickTag("booking-locale-fa")
        clickTag("booking-rtl")
        val persianData = bookingMonthData(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            persian,
        )
        val persianDay21 = persianData.days.first { it.epochDay == 20_533L }.accessibilityLabel
        val persianDay22 = persianData.days.first { it.epochDay == 20_534L }.accessibilityLabel

        monthDayNode(persianDay21).requestFocus()
        compose.waitForIdle()
        monthDayNode(persianDay21).assertIsFocused()
        // In RTL, Left moves forward in the visual reading order (+1 epoch day).
        monthDayNode(persianDay21).performKeyInput { pressKey(Key.DirectionLeft) }
        compose.waitForIdle()
        monthDayNode(persianDay22).assertIsFocused()
    }

    @Test
    fun adaptiveLayoutPlacesAgendaBelowOnCompactAndBesideOnWideWhileKeepingRange() {
        var width by mutableStateOf(360.dp)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f)) {
                SampleTheme {
                    Box(Modifier.requiredSize(width, 800.dp)) {
                        val ui = rememberCalendarSampleState()
                        CalendarBookingScreen(ui = ui)
                    }
                }
            }
        }
        compose.waitForIdle()

        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_533L)
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_535L)

        compose.runOnIdle { width = 1000.dp }
        compose.waitForIdle()
        val wideCalendar = compose.onNodeWithTag("booking-month-grid").getUnclippedBoundsInRoot()
        val wideAgenda = compose.onNodeWithTag("booking-agenda-pane").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected agenda beside calendar at 1000dp: calendar=$wideCalendar agenda=$wideAgenda",
            wideCalendar.right <= wideAgenda.left,
        )
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-18 (#20530)")

        compose.runOnIdle { width = 360.dp }
        compose.waitForIdle()
        val narrowCalendar = compose.onNodeWithTag("booking-month-grid").getUnclippedBoundsInRoot()
        val narrowAgenda = compose.onNodeWithTag("booking-agenda-pane").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected agenda below calendar at 360dp: calendar=$narrowCalendar agenda=$narrowAgenda",
            narrowAgenda.top >= narrowCalendar.bottom,
        )
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-18 (#20530)")
    }

    @Test
    fun largeFontScaleKeepsBookingStateAndUnavailableReasonReachable() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                SampleTheme {
                    val ui = rememberCalendarSampleState()
                    CalendarBookingScreen(ui = ui)
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText("Booking reference").assertExists()
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_533L)
        clickMonthDay(BookingCalendar.Gregorian, BookingFixture.INITIAL_ANCHOR_EPOCH_DAY, 20_535L)
        compose.onNodeWithTag("booking-selection")
            .assertTextEquals("Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)")
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-18 (#20530)")

        compose.onNodeWithTag("booking-range-rule").performScrollTo().assertIsDisplayed()
        val unavailableLabel = dayLabel(
            BookingCalendar.Gregorian,
            BookingFixture.INITIAL_ANCHOR_EPOCH_DAY,
            20_536L,
        )
        val unavailable = monthDayNode(unavailableLabel)
        unavailable.performScrollTo()
        unavailable.assertIsNotEnabled()
        assertTrue(unavailableLabel.contains("Sold out"))

        clickTag("booking-view-Agenda")
        compose.onNodeWithTag("booking-agenda-month-title").assertTextEquals("March 2026")
        compose.onNodeWithTag("booking-anchor")
            .assertTextEquals("Anchor: 2026-03-18 (#20530)")
    }
}
