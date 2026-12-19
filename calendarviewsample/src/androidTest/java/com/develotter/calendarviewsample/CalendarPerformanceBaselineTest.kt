package com.develotter.calendarviewsample

import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.compose.CalendarDayMarker
import com.develotter.calendarview.compose.CalendarMonthGrid
import com.develotter.calendarview.compose.CalendarMonthPager
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

/**
 * WP16 Android UI baseline. This is an instrumented recording harness, not a CI threshold gate:
 * it measures the fixed 2026-03 fixture in a warm app process with a fresh Activity for the
 * first-month workload, writes raw per-run results under the target app's files directory, and
 * logs them with the `CalendarUiBaseline` tag. Workloads:
 *
 * - first visible month: composition, layout and first idle frame of a 42-cell Gregorian grid
 *   with 15 marked days (30 markers) from a fresh [ComponentActivity];
 * - rapid paging: 12 consecutive programmatic page changes in [CalendarMonthPager] over 24
 *   months (2026-03..2028-02), each page using the same realistic marker set;
 * - secondary-calendar switch: 12 consecutive switches across Gregorian, Hijri, Solar Hijri
 *   native and Chinese labels on the fixed March 2026 grid.
 *
 * Timing thresholds are deliberately not asserted. The harness records raw results only.
 */
@RunWith(AndroidJUnit4::class)
class CalendarPerformanceBaselineTest {
    @get:Rule
    val compose = createEmptyComposeRule(ComposeUiTestConfig())

    private val locale = Locale.ENGLISH
    private val today = LocalDate.ofEpochDay(BookingFixture.FIXED_TODAY_EPOCH_DAY)
    private val firstMonth = GregorianYearMonth(2026, 3)

    private val secondarySequence = listOf(
        SampleSecondaryCalendar.None,
        SampleSecondaryCalendar.Gregorian,
        SampleSecondaryCalendar.Hijri,
        SampleSecondaryCalendar.SolarHijriNative,
        SampleSecondaryCalendar.Chinese,
        SampleSecondaryCalendar.None,
    )

    private fun baselineMarkers(month: GregorianYearMonth): Map<Long, List<CalendarDayMarker>> =
        buildMap {
            val firstEpochDay = month.atDay(1)
            for (day in 2..month.lengthOfMonth() step 2) {
                val markerCount = when {
                    day % 6 == 0 -> 3
                    day % 4 == 0 -> 2
                    else -> 1
                }
                val descriptions = listOf("Standup", "Review", "Dinner")
                put(
                    firstEpochDay + day - 1L,
                    List(markerCount) { index ->
                        CalendarDayMarker(
                            color = Color(0xFF3F51B5),
                            contentDescription = descriptions[index],
                        )
                    },
                )
            }
        }

    private fun monthData(month: GregorianYearMonth) = sampleMonthData(
        calendar = SampleCalendar.Gregorian,
        anchorEpochDay = month.atDay(1),
        locale = locale,
        today = today,
    )

    private fun secondaryLabels(secondary: SampleSecondaryCalendar): ((Long) -> String?)? =
        sampleSecondaryLabelProvider(secondary, locale = locale)

    private fun secondaryAccessibility(secondary: SampleSecondaryCalendar): ((Long) -> String?)? =
        sampleSecondaryAccessibilityProvider(secondary, locale = locale)

    @Composable
    private fun BaselineTheme(content: @Composable () -> Unit) {
        SampleTheme {
            Surface(Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    content()
                }
            }
        }
    }

    @Composable
    private fun GridScreen(
        month: GregorianYearMonth,
        secondary: SampleSecondaryCalendar = SampleSecondaryCalendar.None,
    ) {
        val data = remember(month) { monthData(month) }
        val markers = remember(month) { baselineMarkers(month) }
        val secondaryLabel = remember(secondary) { secondaryLabels(secondary) }
        val secondaryAccessibility = remember(secondary) { secondaryAccessibility(secondary) }
        val selection = rememberCalendarSelectionState(
            mode = TypeSelectDay.Range,
            initialEpochDays = listOf(
                BookingFixture.RANGE_START_EPOCH_DAY,
                BookingFixture.RANGE_END_EPOCH_DAY,
            ),
        )
        CalendarMonthGrid(
            data = data,
            selection = selection.selection,
            onDayClick = {},
            modifier = Modifier.testTag("perf-grid"),
            todayDescription = "Today",
            markers = markers,
            secondaryLabel = secondaryLabel,
            secondaryAccessibilityLabel = secondaryAccessibility,
            dayContent = { day, _, _ ->
                Text(text = day.label, style = MaterialTheme.typography.bodyMedium)
            },
        )
    }

    @Composable
    private fun FirstMonthScreen() {
        BaselineTheme {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = "March 2026",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("perf-title"),
                )
                GridScreen(firstMonth)
            }
        }
    }

    private class PagingDriver {
        var scope: CoroutineScope? = null
        var pagerState: PagerState? = null

        @Volatile
        var completed = false

        @Volatile
        var reachedPage = -1

        fun startBurst(count: Int) {
            val state = pagerState ?: return
            val coroutineScope = scope ?: return
            completed = false
            reachedPage = -1
            coroutineScope.launch {
                repeat(count) {
                    state.scrollToPage((state.currentPage + 1).coerceAtMost(23))
                }
                reachedPage = state.currentPage
                completed = true
            }
        }

        fun resetToStart(onDone: () -> Unit) {
            val state = pagerState ?: return
            val coroutineScope = scope ?: return
            coroutineScope.launch {
                state.scrollToPage(0)
                onDone()
            }
        }
    }

    @Composable
    private fun PagingScreen(driver: PagingDriver) {
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { 24 })
        val coroutineScope = rememberCoroutineScope()
        val selectionState = rememberCalendarSelectionState(
            mode = TypeSelectDay.Range,
            initialEpochDays = listOf(
                BookingFixture.RANGE_START_EPOCH_DAY,
                BookingFixture.RANGE_END_EPOCH_DAY,
            ),
        )
        SideEffect {
            driver.scope = coroutineScope
            driver.pagerState = pagerState
        }
        BaselineTheme {
            CalendarMonthPager(
                monthCount = 24,
                state = pagerState,
                modifier = Modifier.fillMaxSize().testTag("perf-pager"),
                monthKey = { index -> firstMonth.plusMonths(index).atDay(1) },
                onMonthActive = {},
            ) { index ->
                val month = remember(index) { firstMonth.plusMonths(index) }
                val data = remember(month) { monthData(month) }
                val markers = remember(month) { baselineMarkers(month) }
                CalendarMonthGrid(
                    data = data,
                    selection = selectionState.selection,
                    onDayClick = {},
                    header = {},
                    todayDescription = "Today",
                    markers = markers,
                    dayContent = { day, _, _ ->
                        Text(text = day.label, style = MaterialTheme.typography.bodyMedium)
                    },
                    modifier = Modifier.fillMaxSize().testTag("perf-pager-grid-$index"),
                )
            }
        }
    }

    @Composable
    private fun SecondarySwitchScreen(secondary: MutableState<SampleSecondaryCalendar>) {
        val current = secondary.value
        val data = remember(firstMonth) { monthData(firstMonth) }
        val markers = remember(firstMonth) { baselineMarkers(firstMonth) }
        val secondaryLabel = remember(current) { secondaryLabels(current) }
        val secondaryAccessibility = remember(current) { secondaryAccessibility(current) }
        val selectionState = rememberCalendarSelectionState(
            mode = TypeSelectDay.Range,
            initialEpochDays = listOf(
                BookingFixture.RANGE_START_EPOCH_DAY,
                BookingFixture.RANGE_END_EPOCH_DAY,
            ),
        )
        BaselineTheme {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = current.name,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.testTag("perf-secondary-name"),
                )
                CalendarMonthGrid(
                    data = data,
                    selection = selectionState.selection,
                    onDayClick = {},
                    modifier = Modifier.testTag("perf-grid"),
                    todayDescription = "Today",
                    markers = markers,
                    secondaryLabel = secondaryLabel,
                    secondaryAccessibilityLabel = secondaryAccessibility,
                    dayContent = { day, _, _ ->
                        Text(text = day.label, style = MaterialTheme.typography.bodyMedium)
                    },
                )
            }
        }
    }

    private fun elapsedMillis(startNanos: Long): Double =
        (System.nanoTime() - startNanos) / 1_000_000.0

    /**
     * Diagnostic component costs for the secondary-switch workload. Each figure is the average
     * milliseconds per one month's 31 days across 200 warm iterations.
     */
    private fun logComponentCosts() {
        val month = firstMonth
        val epochDays = (0 until month.lengthOfMonth()).map { month.atDay(it + 1) }
        val iterations = 200
        repeat(iterations) { monthData(month) }
        var start = System.nanoTime()
        repeat(iterations) { monthData(month) }
        val monthDataMs = elapsedMillis(start) / iterations

        repeat(iterations) { baselineMarkers(month) }
        start = System.nanoTime()
        repeat(iterations) { baselineMarkers(month) }
        val markersMs = elapsedMillis(start) / iterations

        val perOption = buildString {
            for (option in listOf(
                SampleSecondaryCalendar.Gregorian,
                SampleSecondaryCalendar.Hijri,
                SampleSecondaryCalendar.SolarHijriNative,
                SampleSecondaryCalendar.Chinese,
            )) {
                val label = secondaryLabels(option)
                val accessibility = secondaryAccessibility(option)
                var sink = 0
                repeat(iterations) {
                    epochDays.forEach { day ->
                        sink += (label?.invoke(day)?.length ?: 0) +
                            (accessibility?.invoke(day)?.length ?: 0)
                    }
                }
                start = System.nanoTime()
                repeat(iterations) {
                    epochDays.forEach { day ->
                        sink += (label?.invoke(day)?.length ?: 0) +
                            (accessibility?.invoke(day)?.length ?: 0)
                    }
                }
                val optionMs = elapsedMillis(start) / iterations
                append("${option.name}=${String.format(Locale.US, "%.3f", optionMs)}ms ")
                if (sink == Int.MIN_VALUE) Log.i("CalendarUiBaseline", "unreachable")
            }
        }.trim()
        Log.i(
            "CalendarUiBaseline",
            "component-costs monthDataMs=${String.format(Locale.US, "%.3f", monthDataMs)} " +
                "markersMs=${String.format(Locale.US, "%.3f", markersMs)} " +
                "secondaryLabelsAndAccessibilityFor31Days: $perOption",
        )
    }

    private fun writeResults(workload: String, rows: List<Double>, summary: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.filesDir, "ui-baseline-$workload.csv")
        val metadata = "${Build.MANUFACTURER} ${Build.MODEL}, API ${Build.VERSION.SDK_INT}, " +
            "fingerprint=${Build.FINGERPRINT}, dataset=$summary"
        val content = buildString {
            appendLine("workload=$workload")
            appendLine("metadata=$metadata")
            rows.forEachIndexed { index, millis ->
                appendLine("run=${index + 1},elapsedMs=${String.format(Locale.US, "%.3f", millis)}")
            }
        }
        file.writeText(content)
        Log.i("CalendarUiBaseline", "$workload metadata=$metadata runsMs=${rows.map { it.roundToInt() }}")
    }

    @Test
    fun firstVisibleMonthRecordsFreshActivityMountTimes() {
        // One warm-up mount, then five measured fresh-Activity mounts in a warm app process.
        val runs = mutableListOf<Double>()
        repeat(6) { iteration ->
            ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
                val start = System.nanoTime()
                scenario.onActivity { activity ->
                    activity.setContent {
                        FirstMonthScreen()
                    }
                }
                compose.waitForIdle()
                val elapsed = elapsedMillis(start)
                compose.onNodeWithTag("perf-grid").assertExists()
                compose.onNodeWithTag("perf-title").assertExists()
                if (iteration > 0) runs += elapsed
            }
            compose.waitForIdle()
        }
        assertEquals(5, runs.size)
        assertTrue("All recorded mount times must be positive", runs.all { it > 0.0 })
        writeResults(
            workload = "first-visible-month",
            rows = runs,
            summary = "Gregorian March 2026, 42-cell grid, 15 marked days/30 markers, fresh ComponentActivity setContent to idle",
        )
    }

    @Test
    fun rapidPagingWithMarkersRecordsTwelvePageBursts() {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        val driver = PagingDriver()
        scenario.onActivity { activity ->
            activity.setContent {
                PagingScreen(driver = driver)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("perf-pager-grid-0").assertExists()

        // One warm-up burst and reset, then five measured 12-page bursts.
        compose.runOnUiThread { driver.startBurst(12) }
        compose.waitUntil(timeoutMillis = 15_000) { driver.completed }
        compose.waitForIdle()
        assertEquals(12, driver.reachedPage)
        compose.onNodeWithTag("perf-pager-grid-12").assertExists()

        fun resetPager() {
            var resetDone = false
            compose.runOnUiThread { driver.resetToStart { resetDone = true } }
            compose.waitUntil(timeoutMillis = 10_000) { resetDone }
            compose.waitForIdle()
        }
        resetPager()
        compose.onNodeWithTag("perf-pager-grid-0").assertExists()

        val runs = mutableListOf<Double>()
        repeat(5) {
            val start = System.nanoTime()
            compose.runOnUiThread { driver.startBurst(12) }
            compose.waitUntil(timeoutMillis = 15_000) { driver.completed }
            compose.waitForIdle()
            val elapsed = elapsedMillis(start)
            assertEquals("Burst must render all 12 page changes", 12, driver.reachedPage)
            compose.onNodeWithTag("perf-pager-grid-12").assertExists()
            runs += elapsed
            resetPager()
        }
        scenario.close()
        assertEquals(5, runs.size)
        assertTrue("All recorded paging bursts must be positive", runs.all { it > 0.0 })
        writeResults(
            workload = "rapid-paging",
            rows = runs,
            summary = "24 Gregorian months from 2026-03, 12 programmatic pager.scrollToPage changes per burst, 15 marked days/30 markers per month",
        )
    }

    @Test
    fun secondaryCalendarSwitchingRecordsTwelveSwitchRuns() {
        val secondary = androidx.compose.runtime.mutableStateOf(SampleSecondaryCalendar.None)
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setContent {
                SecondarySwitchScreen(secondary = secondary)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("perf-grid").assertExists()
        logComponentCosts()

        // One warm-up run, then five measured runs of 12 label switches. The sequence ends at None,
        // so every run starts from the same state.
        repeat(12) { step ->
            compose.runOnIdle {
                secondary.value = secondarySequence[step % secondarySequence.size]
            }
            compose.waitForIdle()
        }

        val runs = mutableListOf<Double>()
        repeat(5) {
            val start = System.nanoTime()
            repeat(12) { step ->
                compose.runOnIdle {
                    secondary.value = secondarySequence[step % secondarySequence.size]
                }
                compose.waitForIdle()
            }
            val elapsed = elapsedMillis(start)
            compose.onNodeWithTag("perf-secondary-name").assertExists()
            runs += elapsed
        }
        scenario.close()
        assertEquals(5, runs.size)
        assertTrue("All recorded switch runs must be positive", runs.all { it > 0.0 })
        writeResults(
            workload = "secondary-calendar-switch",
            rows = runs,
            summary = "March 2026 Gregorian grid, 12 secondary label switches cycling None/Gregorian/Hijri/SolarHijriNative/Chinese, 15 marked days/30 markers",
        )
    }
}
