package com.develotter.calendarviewsample

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import java.time.LocalDate

/** Native Compose demo host using ComponentActivity, edge-to-edge and Material 3 dynamic theme. */
class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showEpochDay(intent)
        setContent {
            SampleTheme {
                CalendarSample(
                    onHeatmap = { startActivity(Intent(this@LauncherActivity, HeatMapViewActivity::class.java)) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        showEpochDay(intent)
    }

    private fun showEpochDay(intent: Intent) {
        val epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, Long.MIN_VALUE)
        if (epochDay != Long.MIN_VALUE) {
            Toast.makeText(this, LocalDate.ofEpochDay(epochDay).toString(), Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_EPOCH_DAY = "com.develotter.calendarviewsample.EXTRA_EPOCH_DAY"
    }
}
