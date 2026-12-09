package com.develotter.calendarview.kmpsample

import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.develotter.calendarview.calendars.gregorian.GregorianYearMonth
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.body!!) {
        val todayEpochDay = remember { GregorianYearMonth.now().atDay(1) }
        App(todayEpochDay)
    }
}
