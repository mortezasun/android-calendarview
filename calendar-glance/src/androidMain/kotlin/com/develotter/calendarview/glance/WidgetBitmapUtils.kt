package com.develotter.calendarview.glance

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.view.WindowManager
import kotlin.math.max

/**
 * Bitmap memory and downsampling helpers for AppWidgets on Android 17 (API 37).
 *
 * Prevents [android.widget.RemoteViews] memory limit crashes (`IllegalArgumentException:
 * RemoteViews for widget update exceeds maximum bitmap memory usage`) by downsampling
 * images to the widget's bounds and estimating the 6 * W * H memory cap.
 */
object WidgetBitmapUtils {

    /**
     * Estimates the RemoteViews bitmap memory cap (6 * width * height bytes) from current window metrics.
     */
    fun calculateWidgetMemoryCapBytes(context: Context): Long {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowManager = context.getSystemService(WindowManager::class.java)
            val bounds = windowManager?.currentWindowMetrics?.bounds
            if ((bounds != null) && (bounds.width() > 0) && (bounds.height() > 0)) {
                return 6L * bounds.width().toLong() * bounds.height().toLong()
            }
        }
        val dm = context.resources.displayMetrics
        return 6L * dm.widthPixels.toLong() * dm.heightPixels.toLong()
    }

    /**
     * Decodes and downsamples a bitmap to fit the specified dimensions and memory cap.
     *
     * Returns `null` when [data] is empty, cannot be probed as an image, or when
     * [maxWidthDp] / [maxHeightDp] are not positive.
     */
    fun decodeDownsampledWidgetBitmap(
        context: Context,
        data: ByteArray,
        maxWidthDp: Int,
        maxHeightDp: Int,
        distinctImageCount: Int = 1,
        config: Bitmap.Config = Bitmap.Config.RGB_565,
    ): Bitmap? {
        if (data.isEmpty() || (maxWidthDp <= 0) || (maxHeightDp <= 0)) {
            return null
        }

        val density = context.resources.displayMetrics.density
        val targetWidthPx = max(1, (maxWidthDp * density).toInt())
        val targetHeightPx = max(1, (maxHeightDp * density).toInt())

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
            inPreferredConfig = config
        }
        BitmapFactory.decodeByteArray(data, 0, data.size, options)
        if ((options.outWidth <= 0) || (options.outHeight <= 0)) {
            return null
        }

        val effectiveConfig = if ((options.outConfig != null) && (options.outConfig != config)) {
            options.outConfig
        } else {
            config
        }
        val bytesPerPixel = bytesPerPixelFor(effectiveConfig)
        val perImageCap = calculateWidgetMemoryCapBytes(context) / max(1, distinctImageCount)
        val sampleSize = computeSampleSize(
            sourceWidth = options.outWidth,
            sourceHeight = options.outHeight,
            targetWidthPx = targetWidthPx,
            targetHeightPx = targetHeightPx,
            bytesPerPixel = bytesPerPixel,
            perImageCapBytes = perImageCap,
        )

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = effectiveConfig
        }
        return BitmapFactory.decodeByteArray(data, 0, data.size, decodeOptions)
    }

    internal fun bytesPerPixelFor(config: Bitmap.Config?): Long = when (config) {
        Bitmap.Config.ALPHA_8 -> 1L
        Bitmap.Config.RGB_565 -> 2L
        Bitmap.Config.RGBA_F16 -> 8L
        else -> 4L
    }

    internal fun computeSampleSize(
        sourceWidth: Int,
        sourceHeight: Int,
        targetWidthPx: Int,
        targetHeightPx: Int,
        bytesPerPixel: Long,
        perImageCapBytes: Long,
    ): Int {
        var sampleSize = 1
        while (
            ((sourceWidth / (sampleSize * 2) >= targetWidthPx) &&
                (sourceHeight / (sampleSize * 2) >= targetHeightPx)) ||
            (sourceWidth / sampleSize > targetWidthPx * 2) ||
            (sourceHeight / sampleSize > targetHeightPx * 2)
        ) {
            sampleSize *= 2
        }

        val capBytes = max(1L, perImageCapBytes)
        while (
            (max(1, sourceWidth / sampleSize).toLong() *
                max(1, sourceHeight / sampleSize).toLong() *
                bytesPerPixel) > capBytes
        ) {
            sampleSize *= 2
        }
        return sampleSize
    }
}
