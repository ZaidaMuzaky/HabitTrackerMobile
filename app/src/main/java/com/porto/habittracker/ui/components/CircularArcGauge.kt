package com.porto.habittracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porto.habittracker.ui.theme.CardSurface
import com.porto.habittracker.ui.theme.SoftBackground
import com.porto.habittracker.ui.theme.SoftDivider
import com.porto.habittracker.ui.theme.TealGreen
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.TextPrimary
import com.porto.habittracker.ui.theme.TextSecondary
import com.porto.habittracker.ui.theme.TrackInactive
import com.porto.habittracker.ui.theme.WarmOrange
import com.porto.habittracker.ui.theme.WarmYellow
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CircularArcGauge(
    currentValue: Int,
    targetValue: Int,
    unit: String,
    isCompleted: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressRatio = (currentValue.toFloat() / maxOf(1, targetValue).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = tween(durationMillis = 600),
        label = "gauge_progress"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Arc & Center Circle Area
        val inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        val centerCardBg = MaterialTheme.colorScheme.surface
        val textPrimaryColor = MaterialTheme.colorScheme.onSurface
        val textSecondaryColor = MaterialTheme.colorScheme.onSurfaceVariant

        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Compose Canvas for Arc Gauge
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                val strokeWidth = 7.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                val startAngle = 150f
                val totalSweep = 240f
                val currentSweep = (animatedProgress * totalSweep).coerceAtLeast(1f)

                // Background Inactive Track
                drawArc(
                    color = inactiveTrackColor,
                    startAngle = startAngle,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Active Gradient Track
                val gradientBrush = Brush.sweepGradient(
                    colors = listOf(TealGreen, WarmYellow, WarmOrange),
                    center = Offset(size.width / 2f, size.height / 2f)
                )

                drawArc(
                    brush = gradientBrush,
                    startAngle = startAngle,
                    sweepAngle = currentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Thumb at the tip of progress arc
                val currentAngleRad = Math.toRadians((startAngle + currentSweep).toDouble())
                val radius = diameter / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val thumbX = cx + (radius * cos(currentAngleRad)).toFloat()
                val thumbY = cy + (radius * sin(currentAngleRad)).toFloat()

                drawCircle(
                    color = Color.White,
                    radius = 9.dp.toPx(),
                    center = Offset(thumbX, thumbY)
                )
                drawCircle(
                    color = if (animatedProgress >= 1f) WarmOrange else TealGreen,
                    radius = 4.5.dp.toPx(),
                    center = Offset(thumbX, thumbY)
                )
            }

            // Center Floating Neumorphic Circle
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        spotColor = Color(0x2464748B),
                        ambientColor = Color(0x1A64748B)
                    )
                    .clip(CircleShape)
                    .background(centerCardBg),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$currentValue",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light,
                        color = if (isCompleted) WarmOrange else textPrimaryColor,
                        lineHeight = 48.sp
                    )
                    Text(
                        text = "of $targetValue $unit",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isCompleted) "Target Reached ✨" else "Daily Target",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isCompleted) TealGreen else textSecondaryColor.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Scale numbers under gauge
        Row(
            modifier = Modifier.width(240.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "0", fontSize = 12.sp, color = textSecondaryColor.copy(alpha = 0.7f))
            if (targetValue > 1) {
                Text(text = "${targetValue / 2}", fontSize = 12.sp, color = textSecondaryColor.copy(alpha = 0.7f))
            }
            Text(text = "$targetValue", fontSize = 12.sp, color = textSecondaryColor.copy(alpha = 0.7f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom Controls: Minus, Large Power/Check Button, Plus
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Decrement Button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(14.dp), spotColor = Color(0x1F64748B))
                    .clip(RoundedCornerShape(14.dp))
                    .background(centerCardBg)
                    .clickable { onDecrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = textSecondaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(28.dp))

            // Large Center Button (Power / Complete)
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        spotColor = if (isCompleted) Color(0x33FF8A3D) else Color(0x2664748B)
                    )
                    .clip(CircleShape)
                    .background(if (isCompleted) WarmOrange else centerCardBg)
                    .clickable { onToggleComplete() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Mark Complete",
                    tint = if (isCompleted) Color.White else WarmOrange,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(28.dp))

            // Increment Button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(14.dp), spotColor = Color(0x1F64748B))
                    .clip(RoundedCornerShape(14.dp))
                    .background(centerCardBg)
                    .clickable { onIncrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = textSecondaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
