package consumer.android

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.GregorianCalendarMonth
import com.develotter.calendarview.calendars.gregorian.compose.rememberGregorianMonthState
import com.develotter.calendarview.compose.CalendarMonthHeader
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale
import com.develotter.calendarview.selection.CalendarRangePolicy

/**
 * WP18 minimal copyable month view using the published engine composable with a caller-owned
 * month state and selection state. The fixed epoch day keeps the example deterministic.
 */
@Composable
fun MinimalMonthScreen(todayEpochDay: Long = 20_530L) {
    val monthState = rememberGregorianMonthState(
        initialMonth = GregorianYearMonth.fromEpochDay(todayEpochDay),
    )
    val selection = rememberCalendarSelectionState(
        mode = TypeSelectDay.Range,
        rangePolicy = CalendarRangePolicy(minRangeLength = 2, maxRangeLength = 14),
    )
    val unavailableEpochDay = 20_536L
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        CalendarMonthHeader(
            title = monthState.title(locale = CalendarLocale.English),
            state = monthState,
            previousMonthContentDescription = "Previous month",
            nextMonthContentDescription = "Next month",
            todayLabel = "Today",
        )
        Text("Selected: ${selection.selection.selectedDays.joinToString()} (#epoch days)")
        GregorianCalendarMonth(
            month = monthState.month,
            selection = selection.selection,
            onDateClick = { epochDay ->
                if (epochDay != unavailableEpochDay) selection.onDayClick(epochDay)
            },
            modifier = Modifier.fillMaxWidth(),
            todayEpochDay = todayEpochDay,
            todayDescription = "Today",
            isDateEnabled = { epochDay -> epochDay != unavailableEpochDay },
            locale = CalendarLocale.English,
            keyboardNavigation = true,
            onMonthStep = { step ->
                if (step > 0) monthState.next() else monthState.previous()
            },
        )
    }
}
