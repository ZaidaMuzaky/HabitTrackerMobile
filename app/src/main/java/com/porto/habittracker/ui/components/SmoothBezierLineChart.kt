package com.porto.habittracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porto.habittracker.domain.model.DailyTrendPoint
import com.porto.habittracker.ui.theme.SoftBlue
import com.porto.habittracker.ui.theme.SoftDivider
import com.porto.habittracker.ui.theme.TealGreen
import com.porto.habittracker.ui.theme.TealLight
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.TextSecondary

@Composable
fun SmoothBezierLineChart(
    points: List<DailyTrendPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                val w = size.width
                val h = size.height
                val paddingBottom = 26.dp.toPx()
                val chartHeight = h - paddingBottom
                val paddingTop = 28.dp.toPx()
                val n = points.size

                val insetX = 16.dp.toPx()
                val usableWidth = w - 2 * insetX
                val stepX = usableWidth / (n - 1).coerceAtLeast(1)
                val maxRatio = points.maxOfOrNull { it.completionRatio }?.coerceAtLeast(0.1f) ?: 1f

                val offsets = points.mapIndexed { index, point ->
                    val x = insetX + index * stepX
                    val norm = (point.completionRatio / maxRatio).coerceIn(0f, 1f)
                    val y = chartHeight - (norm * (chartHeight - paddingTop))
                    Offset(x, y)
                }

                // 1. Draw Thin Vertical Grid Lines for each day
                offsets.forEach { pt ->
                    drawLine(
                        color = gridLineColor,
                        start = Offset(pt.x, paddingTop * 0.5f),
                        end = Offset(pt.x, chartHeight),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 2. Draw Smooth Cubic Bezier Line & Fill
                if (offsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(offsets[0].x, offsets[0].y)
                        for (i in 0 until offsets.size - 1) {
                            val p1 = offsets[i]
                            val p2 = offsets[i + 1]
                            val cx1 = p1.x + (p2.x - p1.x) / 2f
                            val cy1 = p1.y
                            val cx2 = p1.x + (p2.x - p1.x) / 2f
                            val cy2 = p2.y
                            cubicTo(cx1, cy1, cx2, cy2, p2.x, p2.y)
                        }
                    }

                    // Fill under line
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(offsets.last().x, chartHeight)
                        lineTo(offsets.first().x, chartHeight)
                        close()
                    }

                    val fillGradient = Brush.verticalGradient(
                        colors = listOf(TealGreen.copy(alpha = 0.22f), Color.Transparent),
                        startY = paddingTop,
                        endY = chartHeight
                    )
                    drawPath(path = fillPath, brush = fillGradient)

                    // Stroke line
                    val lineGradient = Brush.horizontalGradient(
                        colors = listOf(TealGreen, SoftBlue)
                    )
                    drawPath(
                        path = linePath,
                        brush = lineGradient,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 3. Highlight Peak Node
                val peakIndex = points.indices.maxByOrNull { points[it].completionRatio } ?: 0
                val peakOffset = offsets[peakIndex]

                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = peakOffset
                )
                drawCircle(
                    color = TealGreen,
                    radius = 4.dp.toPx(),
                    center = peakOffset
                )

                // 4. Day Labels at Bottom
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#94A3B8")
                    textSize = 11.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }

                points.forEachIndexed { index, point ->
                    val x = insetX + index * stepX
                    drawContext.canvas.nativeCanvas.drawText(
                        point.dayLabel,
                        x,
                        h - 4.dp.toPx(),
                        paint
                    )
                }
            }
        }
    }
}
