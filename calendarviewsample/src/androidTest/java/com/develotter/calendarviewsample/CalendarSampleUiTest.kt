package com.develotter.calendarviewsample

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.click as touchClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.develotter.calendarview.calendars.chineseCompose.chineseAccessibilityLabel
import com.develotter.calendarview.calendars.chineseCompose.chineseMonthData
import com.develotter.calendarview.calendars.chineseNative.ChineseMonth
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.calendars.hijri.UmmAlQuraHijriDateProvider
import com.develotter.calendarview.calendars.hijri.compose.hijriAccessibilityLabel
import com.develotter.calendarview.calendars.hijri.compose.hijriMonthData
import com.develotter.calendarview.calendars.solarHijri.compose.solarHijriMonthData
import com.develotter.calendarview.calendars.solarHijriNative.SolarHijriDate
import com.develotter.calendarview.calendars.solarHijriNative.compose.solarHijriNativeMonthData
import com.develotter.calendarview.locale.CalendarLocale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Exercises the real launcher and its production callbacks, not a replacement fixture. */
@RunWith(AndroidJUnit4::class)
class CalendarSampleUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<LauncherActivity>()

    private fun click(label: String) {
        val node = compose.onNode(hasText(label) and hasClickAction())
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // Node is outside any scrollable container (e.g. navigation bar / dialog action bar)
        }
        node.performClick()
        compose.waitForIdle()
    }

    private fun openCalendars() {
        click("Calendars")
    }

    private fun clickDialog(label: String) {
        compose.onNode(hasText(label) and hasAnyAncestor(isDialog())).performClick()
        compose.waitForIdle()
    }

    private fun monthOf(date: LocalDate): GregorianYearMonth =
        GregorianYearMonth(date.year, date.monthValue)

    // The sample drives every calendar from its language selection, which defaults to "en"; the
    // expectations below must use the same label locale instead of the platform formatter.
    private fun caption(month: GregorianYearMonth): String =
        gregorianMonthData(month, locale = CalendarLocale.English).title

    private fun showViewport() {
        compose.onNode(hasText("Window month ", substring = true)).performScrollTo()
        compose.waitForIdle()
    }

    private fun assertMonth(month: GregorianYearMonth) {
        showViewport()
        assertDisplayedInMainViewport(compose.onNodeWithText(caption(month)))
    }

    private fun clickIndexed(label: String, index: Int) {
        val node = compose.onAllNodes(hasText(label) and hasClickAction())[index]
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // Node is outside any scrollable container
        }
        node.performClick()
        compose.waitForIdle()
    }

    private fun selectSingleGregorian() {
        click("Gregorian")
        // "Single" appears once for the selection mode and once for the display mode.
        clickIndexed("Single", 0)
        clickIndexed("Single", 1)
    }

    private fun scrollMainViewportUp() {
        val page = compose.onNode(
            hasScrollAction() and hasAnyDescendant(hasText("Window month ", substring = true)),
        )
        // Position the outer page so the month label sits at its top and the calendar viewport
        // below it is on screen. A short fixed swipe leaves lower day rows clipped, while a full
        // screen swipe can push the caption above the viewport.
        val label = compose.onNode(hasText("Window month ", substring = true))
        val pageTop = page.fetchSemanticsNode().boundsInRoot.top
        val labelBounds = label.fetchSemanticsNode().boundsInRoot
        val delta = labelBounds.top - pageTop - labelBounds.height
        if (delta > 0f) {
            page.performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
                scrollBy.invoke(0f, delta)
            }
            compose.waitForIdle()
        }
    }

    private fun assertDisplayed(node: SemanticsNodeInteraction, label: String) {
        try {
            node.assertIsDisplayed()
        } catch (error: AssertionError) {
            val bounds = node.fetchSemanticsNode().boundsInRoot
            throw AssertionError("$label is not displayed; boundsInRoot=$bounds", error)
        }
    }

    private fun assertDisplayedInMainViewport(node: SemanticsNodeInteraction) {
        try {
            node.assertIsDisplayed()
            return
        } catch (_: AssertionError) {
            scrollMainViewportUp()
        }
        try {
            node.performScrollTo()
        } catch (_: AssertionError) {
            // Node is already scrolled into view inside the outer viewport container.
        }
        compose.waitForIdle()
        assertDisplayed(node, "Main calendar day")
    }

    private fun visibleMainDay(description: String, selected: Boolean): SemanticsNodeInteraction {
        compose.onAllNodes(isDialog()).assertCountEquals(0)
        showViewport()
        val day = compose.onNodeWithContentDescription(description, substring = true)
        assertDisplayedInMainViewport(day)
        day.assertHasClickAction()
        if (selected) day.assertIsSelected() else day.assertIsNotSelected()
        compose.onAllNodes(isDialog()).assertCountEquals(0)
        return day
    }

    private fun englishDescription(date: LocalDate): String =
        gregorianMonthData(monthOf(date), locale = CalendarLocale.English)
            .days.first { it.epochDay == date.toEpochDay() }.accessibilityLabel

    @Test
    fun homeShowcaseDisplaysAllCalendarModulesAndNavigatesToExplorer() {
        compose.onNodeWithText("Multi-Calendar Compose Toolkit").assertIsDisplayed()
        compose.onNodeWithText("Today Across All Calendars").assertExists()
        compose.onNodeWithText("Playground").assertDoesNotExist()
        for (info in SampleCalendarCatalog) {
            val artifact = compose.onNodeWithText(info.artifact)
            artifact.performScrollTo()
            artifact.assertIsDisplayed()
        }
        click("Explore Hijri")
        compose.onNodeWithText("Hijri Module").assertIsDisplayed()
    }

    @Test
    fun calendarsExplorerSupportsDynamicSecondaryLabelsAndViewModes() {
        val todayEpochDay = LocalDate.now().toEpochDay()
        openCalendars()
        compose.onNodeWithText("Gregorian Module").assertIsDisplayed()

        click("2nd: Hijri")
        showViewport()
        val hijriSecondaryA11y = requireNotNull(
            hijriAccessibilityLabel(todayEpochDay, locale = CalendarLocale.English),
        )
        assertDisplayedInMainViewport(compose.onNodeWithContentDescription(hijriSecondaryA11y, substring = true))

        click("Week")
        compose.onNodeWithContentDescription(hijriSecondaryA11y, substring = true).assertExists()

        click("Agenda")
        compose.onNode(hasText("Agenda:", substring = true)).assertExists()

        click("Day")
        compose.onNode(hasText("Day timeline:", substring = true)).assertExists()
        compose.onNodeWithText("Team standup").assertExists()

        click("Month")
        click("SolarHijriNative")
        compose.onNodeWithText("Solar Hijri (Native) Module").assertExists()
        click("2nd: Chinese")
        showViewport()
        val chineseSecondaryA11y = requireNotNull(chineseAccessibilityLabel(todayEpochDay))
        assertDisplayedInMainViewport(compose.onNodeWithContentDescription(chineseSecondaryA11y, substring = true))
    }

    @Test
    fun calendarsTabSupportsFirstDayOfWeekAndMonthPickerDialog() {
        openCalendars()
        click("Mon")
        click("Sun")
        click("Pick month")
        compose.onNode(hasText("Pick month") and hasAnyAncestor(isDialog())).assertIsDisplayed()
        clickDialog("Close")
    }

    @Test
    fun heatmapsTabRendersIntegratedHeatmapViewAndDialog() {
        click("Heatmaps")
        compose.onNode(hasText("Gregorian heatmap:", substring = true)).assertIsDisplayed()
        click("Open heatmap dialog")
        compose.onNode(hasText("Gregorian heatmap (", substring = true) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        clickDialog("Close")
    }

    @Test
    fun swipeThenNextDialogAndModeSwitchUseTheReachedMonth() {
        openCalendars()
        val initial = monthOf(LocalDate.now())
        click("HorizontalPager")
        assertMonth(initial)
        compose.onNodeWithText(caption(initial)).performTouchInput { swipeLeft() }
        compose.waitForIdle()
        assertMonth(initial.plusMonths(1))
        click("Next")
        assertMonth(initial.plusMonths(2))
        click("Open dialog")
        compose.onNode(hasText(caption(initial.plusMonths(2))) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        clickDialog("Close")
        click("VerticalList")
        assertMonth(initial.plusMonths(2))
        click("Previous")
        assertMonth(initial.plusMonths(1))
    }

    @Test
    fun everyListAndPagerModeAcceptsProgrammaticNavigation() {
        openCalendars()
        val initial = monthOf(LocalDate.now())
        assertMonth(initial)
        for (mode in listOf("VerticalList", "HorizontalList", "HorizontalPager", "VerticalPager")) {
            click(mode)
            assertMonth(initial)
            click("Next")
            assertMonth(initial.plusMonths(1))
            click("Previous")
            assertMonth(initial)
        }
    }

    @Test
    fun selectingVisibleDayInMainViewportUpdatesSelection() {
        openCalendars()
        val selected = LocalDate.ofEpochDay(monthOf(LocalDate.now()).atDay(1))
        val description = englishDescription(selected)
        selectSingleGregorian()
        showViewport()
        val day = visibleMainDay(description, selected = false)
        day.performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(description, substring = true).assertIsSelected()
        compose.onNodeWithText(selected.toString()).assertExists()
    }

    @Test
    fun touchingVisibleDayInMainViewportUpdatesSelection() {
        openCalendars()
        val selected = LocalDate.ofEpochDay(monthOf(LocalDate.now()).atDay(1))
        val description = englishDescription(selected)
        selectSingleGregorian()
        showViewport()
        val day = visibleMainDay(description, selected = false)
        day.performTouchInput { touchClick() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription(description, substring = true).assertIsSelected()
        compose.onNodeWithText(selected.toString()).assertExists()
    }

    @Test
    fun selectedDateAndVisibleMonthSurviveActualActivityRecreation() {
        openCalendars()
        val initial = monthOf(LocalDate.now())
        val selected = LocalDate.ofEpochDay(initial.atDay(1))
        val description = englishDescription(selected)
        showViewport()
        // This checks dialog selection and restoration; main-viewport selection is
        // covered separately by the two tests above.
        click("Open dialog")
        compose.onNode(
            hasContentDescription(description, substring = true) and hasAnyAncestor(isDialog()),
        ).performClick()
        clickDialog("Close")
        compose.onNodeWithText(selected.toString()).assertExists()
        visibleMainDay(description, selected = true)
        click("Next")
        assertMonth(initial.plusMonths(1))
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        assertMonth(initial.plusMonths(1))
        compose.onNodeWithText(selected.toString()).assertExists()
        click("Previous")
        assertMonth(initial)
        visibleMainDay(description, selected = true)
    }

    @Test
    fun selectingInDialogUpdatesTheMainSelectionSummary() {
        openCalendars()
        val selected = LocalDate.ofEpochDay(monthOf(LocalDate.now()).atDay(1))
        val description = englishDescription(selected)
        click("Open dialog")
        compose.onNode(hasContentDescription(description, substring = true) and hasAnyAncestor(isDialog())).performClick()
        clickDialog("Close")
        compose.onNodeWithText(selected.toString()).assertExists()
        click("Clear selection")
        compose.onNodeWithText(selected.toString()).assertDoesNotExist()
    }

    @Test
    fun dialogPagerSwipesToAdjacentMonth() {
        openCalendars()
        val initial = monthOf(LocalDate.now())
        click("Open dialog")
        compose.onNode(hasText(caption(initial)) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        compose.onNode(hasText(caption(initial)) and hasAnyAncestor(isDialog()))
            .performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNode(hasText(caption(initial.plusMonths(1))) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        clickDialog("Close")
    }

    @Test
    fun everyCalendarAndLocaleRendersTheExpectedCaptionContent() {
        openCalendars()
        val today = LocalDate.now()
        for (tag in listOf("en", "de", "fa", "ar")) {
            val locale = CalendarLocale(tag)
            click(tag)
            for (calendar in SampleCalendar.entries) {
                click(calendar.name)
                showViewport()
                val title = when (calendar) {
                    SampleCalendar.Gregorian ->
                        gregorianMonthData(monthOf(today), locale = locale).title
                    SampleCalendar.Hijri -> hijriMonthData(
                        UmmAlQuraHijriDateProvider.dateForEpochDay(today.toEpochDay()),
                        locale = locale,
                    ).title
                    SampleCalendar.SolarHijri ->
                        solarHijriMonthData(SolarHijriDate.fromEpochDay(today.toEpochDay()), locale = locale).title
                    SampleCalendar.SolarHijriNative ->
                        solarHijriNativeMonthData(SolarHijriDate.fromEpochDay(today.toEpochDay()), locale = locale).title
                    SampleCalendar.Chinese ->
                        chineseMonthData(ChineseMonth.fromEpochDay(today.toEpochDay())).title
                }
                compose.onNodeWithText(title).assertExists()
            }
        }
    }

    private fun selectHeaderLanguage(tag: String) {
        compose.onNodeWithTag("language-$tag").performClick()
        compose.waitForIdle()
    }

    private fun firstDayDescription(month: GregorianYearMonth, locale: CalendarLocale): String =
        gregorianMonthData(month, locale = locale).days.first().accessibilityLabel

    @Test
    fun headerLanguageSwitchOnHomeLocalizesTheCalendarsExplorerTitle() {
        val month = monthOf(LocalDate.now())
        selectHeaderLanguage("de")
        click("Calendars")
        val germanTitle = gregorianMonthData(month, locale = CalendarLocale.German).title
        compose.onAllNodesWithText(germanTitle)[0].assertExists()
    }

    @Test
    fun headerLanguageSwitchLocalizesTitleAndDayDescriptions() {
        val month = monthOf(LocalDate.now())
        openCalendars()
        for (tag in listOf("fa", "de", "ar")) {
            val locale = CalendarLocale(tag)
            selectHeaderLanguage(tag)
            showViewport()
            // Expectations come from the library tables, never from the platform formatter.
            val title = gregorianMonthData(month, locale = locale).title
            assertDisplayedInMainViewport(compose.onNodeWithText(title))
            val firstDay = firstDayDescription(month, locale)
            compose.onNodeWithContentDescription(firstDay, substring = true).assertExists()
            when (tag) {
                "fa" -> {
                    assertTrue(title.any { it in '\u06F0'..'\u06F9' })
                    assertTrue(firstDay.any { it in '\u06F0'..'\u06F9' })
                }
                "ar" -> assertTrue(firstDay.any { it in '\u0660'..'\u0669' })
                "de" -> assertTrue(firstDay.contains("1. "))
            }
        }
    }

    @Test
    fun gregorianCaptionIsDisplayedInSingleMainViewport() {
        openCalendars()
        val today = LocalDate.now()
        click("en")
        click("Gregorian")
        clickIndexed("Single", 1)
        val title = caption(monthOf(today))
        showViewport()
        assertDisplayedInMainViewport(compose.onNodeWithText(title))
    }
}
