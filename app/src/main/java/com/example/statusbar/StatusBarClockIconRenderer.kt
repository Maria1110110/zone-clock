package com.example.statusbar

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.util.Locale

/**
 * Renders the selected timezone's current hour & minute as a crisp, high-contrast monochrome
 * white-on-transparent 96x96 Bitmap suitable for Android's top Status Bar notification icon.
 * Uses a bold 2-line stacked horology layout (HH over mm) so digits remain super legible inside
 * the 24dp x 24dp status bar icon slot on Android 14 and all screen densities.
 */
object StatusBarClockIconRenderer {

    fun renderTimeBitmap(hour: Int, minute: Int): Bitmap {
        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val hourText = String.format(Locale.US, "%02d", hour)
        val minuteText = String.format(Locale.US, "%02d", minute)

        val boldTypeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        val hourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = boldTypeface
            textSize = 48f
            textAlign = Paint.Align.CENTER
            letterSpacing = -0.04f
        }

        val minutePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = boldTypeface
            textSize = 48f
            textAlign = Paint.Align.CENTER
            letterSpacing = -0.04f
        }

        val centerX = size / 2f

        // Draw crisp top hour digits
        val hourBounds = android.graphics.Rect()
        hourPaint.getTextBounds(hourText, 0, hourText.length, hourBounds)
        val topBaseline = 24f - hourBounds.exactCenterY()
        canvas.drawText(hourText, centerX, topBaseline, hourPaint)

        // Subtle thin horizontal divider hairline between hours and minutes
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 255, 255, 255)
            strokeWidth = 2.5f
        }
        canvas.drawLine(centerX - 18f, 48f, centerX + 18f, 48f, dividerPaint)

        // Draw crisp bottom minute digits
        val minuteBounds = android.graphics.Rect()
        minutePaint.getTextBounds(minuteText, 0, minuteText.length, minuteBounds)
        val bottomBaseline = 73f - minuteBounds.exactCenterY()
        canvas.drawText(minuteText, centerX, bottomBaseline, minutePaint)

        return bitmap
    }
}
