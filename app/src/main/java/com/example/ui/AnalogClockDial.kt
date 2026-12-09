package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.DayPhase
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LunarIce
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TwilightCoral
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Horological Analog Watch Dial rendered via Compose Canvas.
 * Dynamically adapts its subtle celestial halo to the selected timezone's DayPhase.
 */
@Composable
fun AnalogClockDial(
    hour24: Int,
    minute: Int,
    second: Int,
    dayPhase: DayPhase,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = when (dayPhase) {
        DayPhase.MORNING, DayPhase.AFTERNOON -> SolarGold
        DayPhase.DAWN, DayPhase.EVENING -> TwilightCoral
        DayPhase.NIGHT -> LunarIce
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ambient celestial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.22f),
                    surfaceColor.copy(alpha = 0.92f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Watch dial face
        val dialRadius = radius * 0.90f
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF15213B),
                    Color(0xFF0A1020)
                )
            ),
            radius = dialRadius,
            center = center
        )

        // Metallic outer bezel ring
        drawCircle(
            color = accentColor.copy(alpha = 0.55f),
            radius = dialRadius,
            center = center,
            style = Stroke(width = radius * 0.022f)
        )

        // Inner observatory hairline meridian ring
        drawCircle(
            color = outlineColor.copy(alpha = 0.35f),
            radius = dialRadius * 0.62f,
            center = center,
            style = Stroke(width = radius * 0.01f)
        )

        // 60 minute chapter ticks & 12 hour indices
        for (i in 0 until 60) {
            val angleRad = ((i * 6.0) - 90.0) * PI / 180.0
            val isCardinal = i % 15 == 0
            val isHour = i % 5 == 0
            val outer = dialRadius * 0.90f
            val inner = when {
                isCardinal -> dialRadius * 0.72f
                isHour -> dialRadius * 0.78f
                else -> dialRadius * 0.85f
            }
            val strokeWidth = when {
                isCardinal -> radius * 0.030f
                isHour -> radius * 0.020f
                else -> radius * 0.008f
            }
            val tickColor = when {
                isCardinal -> accentColor
                isHour -> InkPrimary.copy(alpha = 0.85f)
                else -> InkSecondary.copy(alpha = 0.30f)
            }
            drawLine(
                color = tickColor,
                start = Offset(
                    center.x + (inner * cos(angleRad)).toFloat(),
                    center.y + (inner * sin(angleRad)).toFloat()
                ),
                end = Offset(
                    center.x + (outer * cos(angleRad)).toFloat(),
                    center.y + (outer * sin(angleRad)).toFloat()
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        // Compute hand angles
        val hourAngleDeg = (((hour24 % 12) + minute / 60.0 + second / 3600.0) * 30.0) - 90.0
        val minuteAngleDeg = ((minute + second / 60.0) * 6.0) - 90.0
        val secondAngleDeg = (second * 6.0) - 90.0

        val hourRad = hourAngleDeg * PI / 180.0
        val minuteRad = minuteAngleDeg * PI / 180.0
        val secondRad = secondAngleDeg * PI / 180.0

        // Hour hand
        val hourLength = dialRadius * 0.50f
        drawLine(
            color = accentColor,
            start = center,
            end = Offset(
                center.x + (hourLength * cos(hourRad)).toFloat(),
                center.y + (hourLength * sin(hourRad)).toFloat()
            ),
            strokeWidth = radius * 0.052f,
            cap = StrokeCap.Round
        )

        // Minute hand
        val minuteLength = dialRadius * 0.72f
        drawLine(
            color = InkPrimary,
            start = center,
            end = Offset(
                center.x + (minuteLength * cos(minuteRad)).toFloat(),
                center.y + (minuteLength * sin(minuteRad)).toFloat()
            ),
            strokeWidth = radius * 0.034f,
            cap = StrokeCap.Round
        )

        // Second hand with delicate counterweight tail
        if (showSeconds) {
            val secondLength = dialRadius * 0.80f
            val tailLength = dialRadius * 0.20f
            drawLine(
                color = TwilightCoral,
                start = Offset(
                    center.x - (tailLength * cos(secondRad)).toFloat(),
                    center.y - (tailLength * sin(secondRad)).toFloat()
                ),
                end = Offset(
                    center.x + (secondLength * cos(secondRad)).toFloat(),
                    center.y + (secondLength * sin(secondRad)).toFloat()
                ),
                strokeWidth = radius * 0.016f,
                cap = StrokeCap.Round
            )
        }

        // Center jewel pivot
        drawCircle(
            color = accentColor,
            radius = radius * 0.052f,
            center = center
        )
        drawCircle(
            color = Color(0xFF0A1020),
            radius = radius * 0.022f,
            center = center
        )
    }
}
