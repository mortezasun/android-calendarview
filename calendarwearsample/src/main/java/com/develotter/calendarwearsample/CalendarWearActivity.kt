package com.develotter.calendarwearsample

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import com.develotter.calendarview.calendars.gregorian.compose.gregorianMonthData
import com.develotter.calendarview.compose.CalendarMonthGrid
import com.develotter.calendarview.compose.CalendarStyle
import com.develotter.calendarview.compose.LocalCalendarStyle
import com.develotter.calendarview.compose.rememberCalendarSelectionState
import com.develotter.calendarview.enums.TypeSelectDay
import java.time.LocalDate

private val WearCalendarStyle = CalendarStyle(
    selectedContainerColor = WearSamplePalette.accent,
    selectedContentColor = WearSamplePalette.onAccent,
    surfaceColor = WearSamplePalette.surface,
    contentColor = WearSamplePalette.content,
    adjacentContentColor = WearSamplePalette.content,
    todayBorderColor = WearSamplePalette.accent,
)

class CalendarWearActivity : ComponentActivity() {

    private val epochDayState = mutableLongStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        epochDayState.longValue = intent.normalizedEpochDay()
        setContent {
            CalendarWearApp(epochDay = epochDayState.longValue)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        epochDayState.longValue = intent.normalizedEpochDay()
    }

    private fun Intent.normalizedEpochDay(): Long {
        val todayEpochDay = LocalDate.now().toEpochDay()
        val rawExtra = extras?.getLong(EXTRA_EPOCH_DAY, todayEpochDay)
        return normalizeWearEpochDay(rawExtra, todayEpochDay)
    }

    companion object {
        const val EXTRA_EPOCH_DAY = "com.develotter.calendarwearsample.EXTRA_EPOCH_DAY"
    }
}

@Composable
fun CalendarWearApp(epochDay: Long) {
    val todayEpochDay = LocalDate.now().toEpochDay()
    val month = GregorianYearMonth.fromEpochDay(epochDay)
    val monthData = gregorianMonthData(month = month, todayEpochDay = todayEpochDay)
    val selectionState = key(epochDay) {
        rememberCalendarSelectionState(
            mode = TypeSelectDay.Single,
            initialEpochDays = listOf(epochDay),
        )
    }
    CompositionLocalProvider(
        LocalCalendarStyle provides WearCalendarStyle,
        LocalContentColor provides WearSamplePalette.content,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WearSamplePalette.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CalendarMonthGrid(
                title = monthData.title,
                weekdayLabels = monthData.weekdayLabels,
                firstDayOffset = monthData.firstDayOffset,
                days = monthData.days,
                selection = selectionState.selection,
                onDayClick = selectionState::onDayClick,
                modifier = Modifier.fillMaxWidth(),
                header = { title ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            color = WearSamplePalette.content,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                },
                weekdayContent = { label ->
                    Text(
                        text = label.take(1),
                        color = WearSamplePalette.weekday,
                        fontSize = 10.sp,
                        maxLines = 1,
                    )
                },
                dayContent = { day, _, _ ->
                    Text(
                        text = day.label,
                        fontSize = 10.sp,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                },
            )
        }
    }
}
