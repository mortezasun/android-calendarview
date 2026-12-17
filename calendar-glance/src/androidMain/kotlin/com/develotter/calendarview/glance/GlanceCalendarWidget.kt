package com.develotter.calendarview.glance

import android.appwidget.AppWidgetManager
import android.content.Context
import android.util.Log
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent

/**
 * Base [GlanceAppWidget] for rendering calendar month grids and activity heatmaps
 * on the Android Home Screen.
 *
 * Wraps [Content] in [GlanceTheme] so Material You and day/night widget colors resolve
 * automatically, and provides a zero-bitmap [onCompositionError] fallback.
 *
 * Subclasses implement [Content] to supply the calendar Glance UI.
 */
abstract class GlanceCalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                Content(context = context, glanceId = id)
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        Log.e("GlanceCalendarWidget", "Widget composition failed", throwable)
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, compositionErrorMessage(context))
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    /** Text rendered in the zero-bitmap fallback view if widget composition fails. */
    protected open fun compositionErrorMessage(context: Context): CharSequence =
        context.getString(R.string.glance_calendar_unavailable)

    /**
     * Glance composable content for the widget.
     */
    @Composable
    abstract fun Content(context: Context, glanceId: GlanceId)
}
