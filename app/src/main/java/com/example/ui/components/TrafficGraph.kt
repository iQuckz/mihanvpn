package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCardSurface
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekIndigoLight

@Composable
fun TrafficGraph(
    downloadHistory: List<Long>,
    uploadHistory: List<Long>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SleekCardSurface)
            .border(1.dp, SleekCardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw subtle horizontal grid lines
            val gridColor = Color(0x14FFFFFF)
            drawLine(
                color = gridColor,
                start = Offset(0f, height * 0.25f),
                end = Offset(width, height * 0.25f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
            drawLine(
                color = gridColor,
                start = Offset(0f, height * 0.75f),
                end = Offset(width, height * 0.75f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )

            if (downloadHistory.size < 2) return@Canvas

            val maxSpeed = maxOf(
                downloadHistory.maxOrNull() ?: 1L,
                uploadHistory.maxOrNull() ?: 1L,
                1_000_000L
            ).toFloat()

            // Draw Download Line (Indigo / Emerald)
            val dlPath = Path()
            val dlFillPath = Path()
            val stepX = width / (downloadHistory.size - 1)

            downloadHistory.forEachIndexed { index, value ->
                val x = index * stepX
                val normalizedY = 1f - (value.toFloat() / maxSpeed).coerceIn(0.05f, 0.95f)
                val y = normalizedY * height

                if (index == 0) {
                    dlPath.moveTo(x, y)
                    dlFillPath.moveTo(x, height)
                    dlFillPath.lineTo(x, y)
                } else {
                    val prevX = (index - 1) * stepX
                    val prevY = (1f - (downloadHistory[index - 1].toFloat() / maxSpeed).coerceIn(0.05f, 0.95f)) * height
                    val midX = (prevX + x) / 2f
                    dlPath.cubicTo(midX, prevY, midX, y, x, y)
                    dlFillPath.cubicTo(midX, prevY, midX, y, x, y)
                }
            }
            dlFillPath.lineTo(width, height)
            dlFillPath.close()

            // Draw gradient fill for download
            drawPath(
                path = dlFillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(SleekEmerald.copy(alpha = 0.25f), Color.Transparent)
                )
            )

            // Draw download stroke line
            drawPath(
                path = dlPath,
                color = SleekEmerald,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Upload Line (Indigo)
            if (uploadHistory.size >= 2) {
                val ulPath = Path()
                uploadHistory.forEachIndexed { index, value ->
                    val x = index * stepX
                    val normalizedY = 1f - (value.toFloat() / maxSpeed).coerceIn(0.05f, 0.95f)
                    val y = normalizedY * height

                    if (index == 0) {
                        ulPath.moveTo(x, y)
                    } else {
                        val prevX = (index - 1) * stepX
                        val prevY = (1f - (uploadHistory[index - 1].toFloat() / maxSpeed).coerceIn(0.05f, 0.95f)) * height
                        val midX = (prevX + x) / 2f
                        ulPath.cubicTo(midX, prevY, midX, y, x, y)
                    }
                }
                drawPath(
                    path = ulPath,
                    color = SleekIndigoLight,
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

