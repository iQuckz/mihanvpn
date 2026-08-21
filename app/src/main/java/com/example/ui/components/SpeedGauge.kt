package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekEmeraldLight
import com.example.ui.theme.SleekIndigoLight
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedGauge(
    currentSpeedMbps: Float,
    maxSpeedMbps: Float = 200f,
    isTesting: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (currentSpeedMbps / maxSpeedMbps).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "gauge_progress"
    )

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width * 0.40f

            // Start angle 140deg, sweep 260deg
            val startAngle = 140f
            val totalSweep = 260f

            // Track background arc
            drawArc(
                color = Color(0x33334155),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )

            // Progress Gradient Arc
            val activeSweep = totalSweep * animatedProgress
            if (activeSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to SleekIndigoLight,
                        0.5f to SleekEmerald,
                        1.0f to SleekEmeraldLight
                    ),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Draw tick marks
            for (i in 0..10) {
                val tickFraction = i / 10f
                val tickAngle = Math.toRadians((startAngle + tickFraction * totalSweep).toDouble())
                val innerR = radius - 18.dp.toPx()
                val outerR = radius - 26.dp.toPx()

                val p1 = Offset(
                    (center.x + innerR * cos(tickAngle)).toFloat(),
                    (center.y + innerR * sin(tickAngle)).toFloat()
                )
                val p2 = Offset(
                    (center.x + outerR * cos(tickAngle)).toFloat(),
                    (center.y + outerR * sin(tickAngle)).toFloat()
                )

                drawLine(
                    color = if (tickFraction <= animatedProgress) SleekEmerald else Color(0x33FFFFFF),
                    start = p1,
                    end = p2,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Center readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", currentSpeedMbps),
                color = Slate100,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "MBPS",
                color = SleekEmeraldLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isTesting) "MEASURING..." else "PEAK BANDWIDTH",
                color = Slate500,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }
    }
}

