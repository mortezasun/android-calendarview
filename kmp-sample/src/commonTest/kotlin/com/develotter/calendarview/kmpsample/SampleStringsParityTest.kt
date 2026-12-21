package com.develotter.calendarview.kmpsample

import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SampleStringsParityTest {
    /** Languages the samples translate; the library supports more. */
    private val sampleLanguages = listOf("en", "de", "fa", "ar")

    private val english = CalendarLocale.English

    /** Every shell string for [language], keyed by a stable name. */
    private fun allStrings(language: CalendarLocale): Map<String, String> = buildMap {
        put("appTitle", SampleStrings.appTitle(language))
        put("menu", SampleStrings.menu(language))
        put("close", SampleStrings.close(language))
        put("jumpToMonth", SampleStrings.jumpToMonth(language))
        put("previousYear", SampleStrings.previousYear(language))
        put("nextYear", SampleStrings.nextYear(language))
        put("previousMonth", SampleStrings.previousMonth(language))
        put("nextMonth", SampleStrings.nextMonth(language))
        put("heatmapLevel", SampleStrings.heatmapLevel(language, 2))
        put("todayAcrossCalendars", SampleStrings.todayAcrossCalendars(language))
        put("exploreLibrary", SampleStrings.exploreLibrary(language))
        put("exploreLibraryBody", SampleStrings.exploreLibraryBody(language))
        put("homeTagline", SampleStrings.homeTagline(language))
        put("calendarLabel", SampleStrings.calendarLabel(language))
        put("primaryCalendar", SampleStrings.primaryCalendar(language))
        put("secondaryCalendar", SampleStrings.secondaryCalendar(language))
        put("none", SampleStrings.none(language))
        put("view", SampleStrings.view(language))
        put("firstDay", SampleStrings.firstDay(language))
        put("firstDayHint", SampleStrings.firstDayHint(language))
        put("hijriDayOffset", SampleStrings.hijriDayOffset(language))
        put("chineseScript", SampleStrings.chineseScript(language))
        put("showLeapMonth", SampleStrings.showLeapMonth(language))
        put("selectedDate", SampleStrings.selectedDate(language))
        put("outOfRange", SampleStrings.outOfRange(language))
        put("layout", SampleStrings.layout(language))
        put("selection", SampleStrings.selection(language))
        put("rtl", SampleStrings.rtl(language))
        put("markers", SampleStrings.markers(language))
        put("customStyle", SampleStrings.customStyle(language))
        put("restrictDates", SampleStrings.restrictDates(language))
        put("previewDialog", SampleStrings.previewDialog(language))
        put("calendarPreview", SampleStrings.calendarPreview(language))
        put("dataset", SampleStrings.dataset(language))
        put("orientation", SampleStrings.orientation(language))
        put("palette", SampleStrings.palette(language))
        put("cells", SampleStrings.cells(language))
        put("selectCellHint", SampleStrings.selectCellHint(language))
        put("reminder", SampleStrings.reminder(language))
        put("activity", SampleStrings.activityDetails("X", 25, language))
        put("unsupportedMonth", SampleStrings.unsupportedMonth("X", language))
        put("weekOutOfRange", SampleStrings.weekOutOfRange("X", language))
        put("monthOutOfRange", SampleStrings.monthOutOfRange("X", language))
        put("yearOutOfRange", SampleStrings.yearOutOfRange("X", language))
        put("bookingTitle", SampleStrings.bookingTitle(language))
        put("bookingOpen", SampleStrings.bookingOpen(language))
        put("bookingHomeBody", SampleStrings.bookingHomeBody(language))
        put("bookingReferenceDate", SampleStrings.bookingReferenceDate(language))
        put("bookingToday", SampleStrings.bookingToday(language))
        put("bookingSelected", SampleStrings.bookingSelected(language))
        put("bookingAnchor", SampleStrings.bookingAnchor(language))
        put("bookingVisibleWindow", SampleStrings.bookingVisibleWindow(language))
        put("bookingPrefetched", SampleStrings.bookingPrefetched(language))
        put("bookingLoading", SampleStrings.bookingLoading(language))
        put("bookingRangeRuleLabel", SampleStrings.bookingRangeRuleLabel(language))
        put("bookingRangeRule", SampleStrings.bookingRangeRule(language))
        put("bookingSoldOut", SampleStrings.bookingSoldOut(language))
        put("bookingCheckIn", SampleStrings.bookingCheckIn(language))
        put("bookingNoAgenda", SampleStrings.bookingNoAgenda(language))
        put("languageLabel", SampleStrings.languageLabel(language))
        put("themeLabel", SampleStrings.themeLabel(language))
        put("paletteLabel", SampleStrings.paletteLabel(language))
        DemoPage.entries.forEach { put("page.${it.name}", SampleStrings.pageTitle(it, language)) }
        DemoCalendar.entries.forEach { put("calendar.${it.name}", SampleStrings.calendarName(it, language)) }
        DemoCalendarView.entries.forEach { put("viewMode.${it.name}", SampleStrings.calendarViewName(it, language)) }
        DemoChineseScript.entries.forEach { put("script.${it.name}", SampleStrings.chineseScriptName(it, language)) }
        DemoFirstDayOfWeek.entries.forEach { put("firstDay.${it.name}", SampleStrings.firstDayName(it, language)) }
        DemoMonthLayout.entries.forEach { put("monthLayout.${it.name}", SampleStrings.monthLayoutName(it, language)) }
        TypeSelectDay.entries.forEach {
            put("selectionMode.${it.name}", SampleStrings.selectionModeName(it, language))
        }
        DemoHeatmapOrientation.entries.forEach {
            put("heatmapOrientation.${it.name}", SampleStrings.heatmapOrientationName(it, language))
        }
        DemoHeatmapCells.entries.forEach {
            put("heatmapCells.${it.name}", SampleStrings.heatmapCellName(it, language))
        }
        AppThemeMode.entries.forEach { put("mode.${it.name}", SampleStrings.themeModeName(it, language)) }
        AppThemePalette.entries.forEach { put("palette.${it.name}", SampleStrings.paletteName(it, language)) }
        sampleLanguages.forEach {
            put("languageName.$it", SampleStrings.languageName(CalendarLocale(it)))
        }
    }

    @Test
    fun everySupportedLanguageHasTheSameNonBlankKeys() {
        val reference = allStrings(english).keys
        for (tag in sampleLanguages) {
            val strings = allStrings(CalendarLocale(tag))
            assertEquals(reference, strings.keys, "keys for $tag")
            strings.forEach { (key, value) ->
                assertTrue(value.isNotBlank(), "blank string $key for $tag")
            }
        }
    }

    @Test
    fun nonEnglishLanguagesTranslateTheShellCopy() {
        // The app title is the product name, which stays untranslated in every language.
        val brandNames = setOf("appTitle")
        // German spells these words exactly like English; they are translated, not forgotten.
        val sameInGerman = setOf("page.Heatmaps", "mode.System")
        val englishStrings = allStrings(english)
        for (tag in listOf("de", "fa", "ar")) {
            allStrings(CalendarLocale(tag)).forEach { (key, value) ->
                if (key.startsWith("languageName.")) return@forEach
                if (key in brandNames) return@forEach
                if (tag == "de" && key in sameInGerman) return@forEach
                assertNotEquals(englishStrings.getValue(key), value, "$key is untranslated for $tag")
            }
        }
    }
}
