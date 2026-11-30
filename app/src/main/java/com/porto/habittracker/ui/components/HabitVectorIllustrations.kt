package com.porto.habittracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porto.habittracker.ui.theme.CardSurface
import com.porto.habittracker.ui.theme.SoftBackground
import com.porto.habittracker.ui.theme.TealGreen
import com.porto.habittracker.ui.theme.TealMint
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.TextPrimary
import com.porto.habittracker.ui.theme.TextSecondary
import com.porto.habittracker.ui.theme.WarmOrange
import com.porto.habittracker.ui.theme.WarmYellow

@Composable
fun HabitCategoryIcon(
    iconName: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (iconName.lowercase()) {
            "water" -> {
                // Water drop
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.15f)
                    cubicTo(w * 0.75f, h * 0.5f, w * 0.85f, h * 0.65f, w * 0.85f, h * 0.75f)
                    cubicTo(w * 0.85f, h * 0.9f, w * 0.7f, h * 0.95f, w * 0.5f, h * 0.95f)
                    cubicTo(w * 0.3f, h * 0.95f, w * 0.15f, h * 0.9f, w * 0.15f, h * 0.75f)
                    cubicTo(w * 0.15f, h * 0.65f, w * 0.25f, h * 0.5f, w * 0.5f, h * 0.15f)
                    close()
                }
                drawPath(path, color = tint)
            }
            "book" -> {
                // Open book pages
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.3f)
                    cubicTo(w * 0.35f, h * 0.25f, w * 0.2f, h * 0.25f, w * 0.12f, h * 0.28f)
                    lineTo(w * 0.12f, h * 0.82f)
                    cubicTo(w * 0.2f, h * 0.8f, w * 0.35f, h * 0.8f, w * 0.5f, h * 0.85f)
                    cubicTo(w * 0.65f, h * 0.8f, w * 0.8f, h * 0.8f, w * 0.88f, h * 0.82f)
                    lineTo(w * 0.88f, h * 0.28f)
                    cubicTo(w * 0.8f, h * 0.25f, w * 0.65f, h * 0.25f, w * 0.5f, h * 0.3f)
                }
                drawPath(path, color = tint, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                drawLine(
                    color = tint,
                    start = Offset(w * 0.5f, h * 0.3f),
                    end = Offset(w * 0.5f, h * 0.85f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
            }
            "meditate" -> {
                // Zen circles / lotus
                drawCircle(color = tint, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.25f))
                val bodyPath = Path().apply {
                    moveTo(w * 0.2f, h * 0.8f)
                    cubicTo(w * 0.3f, h * 0.5f, w * 0.4f, h * 0.45f, w * 0.5f, h * 0.45f)
                    cubicTo(w * 0.6f, h * 0.45f, w * 0.7f, h * 0.5f, w * 0.8f, h * 0.8f)
                    close()
                }
                drawPath(bodyPath, color = tint)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.15f, h * 0.75f),
                    size = Size(w * 0.7f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.06f, h * 0.06f)
                )
            }
            "flame" -> {
                // Outer Fire silhouette with distinct curves
                val outerFlame = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    cubicTo(w * 0.55f, h * 0.25f, w * 0.72f, h * 0.35f, w * 0.75f, h * 0.52f)
                    cubicTo(w * 0.78f, h * 0.62f, w * 0.72f, h * 0.72f, w * 0.85f, h * 0.65f)
                    cubicTo(w * 0.90f, h * 0.82f, w * 0.75f, h * 0.95f, w * 0.5f, h * 0.95f)
                    cubicTo(w * 0.25f, h * 0.95f, w * 0.12f, h * 0.80f, w * 0.15f, h * 0.62f)
                    cubicTo(w * 0.18f, h * 0.48f, w * 0.30f, h * 0.40f, w * 0.35f, h * 0.52f)
                    cubicTo(w * 0.36f, h * 0.35f, w * 0.42f, h * 0.22f, w * 0.5f, h * 0.1f)
                    close()
                }
                drawPath(outerFlame, color = tint)

                // Inner tongue of flame (hot core)
                val innerFlame = Path().apply {
                    moveTo(w * 0.5f, h * 0.48f)
                    cubicTo(w * 0.58f, h * 0.62f, w * 0.65f, h * 0.70f, w * 0.62f, h * 0.82f)
                    cubicTo(w * 0.58f, h * 0.92f, w * 0.42f, h * 0.92f, w * 0.38f, h * 0.82f)
                    cubicTo(w * 0.35f, h * 0.72f, w * 0.42f, h * 0.62f, w * 0.5f, h * 0.48f)
                    close()
                }
                drawPath(innerFlame, color = Color.White.copy(alpha = 0.55f))
            }
            "run" -> {
                // Runner / lightning
                val path = Path().apply {
                    moveTo(w * 0.55f, h * 0.1f)
                    lineTo(w * 0.25f, h * 0.55f)
                    lineTo(w * 0.5f, h * 0.55f)
                    lineTo(w * 0.45f, h * 0.9f)
                    lineTo(w * 0.75f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.45f)
                    close()
                }
                drawPath(path, color = tint)
            }
            else -> {
                // Default target / star
                drawCircle(color = tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.1f))
                drawCircle(color = tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
    }
}

@Composable
fun AllHabitsDoneBanner(
    modifier: Modifier = Modifier
) {
    RoundedSoftCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "All Caught Up! 🎉",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You completed all scheduled habits today. Outstanding consistency!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Modern Sun / Trophy Vector
            Canvas(modifier = Modifier.size(54.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.width * 0.32f

                // Outer decorative ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WarmYellow.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.width * 0.5f
                    ),
                    radius = size.width * 0.5f,
                    center = Offset(cx, cy)
                )

                // Sun / Medal Circle
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(WarmOrange, WarmYellow),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )

                // Checkmark inside
                val checkPath = Path().apply {
                    moveTo(cx - r * 0.45f, cy)
                    lineTo(cx - r * 0.1f, cy + r * 0.35f)
                    lineTo(cx + r * 0.45f, cy - r * 0.35f)
                }
                drawPath(
                    path = checkPath,
                    color = Color.White,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun EmptyHabitsIllustration(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Floating rounded card vector with warm icon
        Canvas(modifier = Modifier.size(96.dp)) {
            val w = size.width
            val h = size.height

            // Soft shadow back card
            drawRoundRect(
                color = Color(0x1A64748B),
                topLeft = Offset(w * 0.18f, h * 0.22f),
                size = Size(w * 0.68f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, h * 0.22f)
            )

            // Front card
            drawRoundRect(
                color = cardBg,
                topLeft = Offset(w * 0.12f, h * 0.12f),
                size = Size(w * 0.68f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, h * 0.22f)
            )

            // Center spark circle
            drawCircle(
                brush = Brush.linearGradient(listOf(WarmOrange, WarmYellow)),
                radius = w * 0.18f,
                center = Offset(w * 0.46f, h * 0.46f)
            )

            // Plus inside
            drawLine(
                color = Color.White,
                start = Offset(w * 0.46f, h * 0.36f),
                end = Offset(w * 0.46f, h * 0.56f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(w * 0.36f, h * 0.46f),
                end = Offset(w * 0.56f, h * 0.46f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No Habits Scheduled Yet",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Tap the button below to add your first daily habit.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(WarmOrange)
                .clickable { onAddClick() }
                .padding(horizontal = 22.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Habit",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add First Habit",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}
