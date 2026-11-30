package com.porto.habittracker.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.color.ColorProvider
import com.porto.habittracker.HabitTrackerApplication
import com.porto.habittracker.MainActivity
import com.porto.habittracker.domain.model.HabitType
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class SingleHabitWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? HabitTrackerApplication
        val container = app?.container
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val selectedHabitId = container?.widgetPreferences?.getSelectedHabitId(appWidgetId)

        provideContent {
            val todayEpochDay = LocalDate.now().toEpochDay()
            val pairState by (container?.getDailyHabitsUseCase?.invoke(todayEpochDay)
                ?: kotlinx.coroutines.flow.emptyFlow()).collectAsState(initial = null)
            val allHabitsWithProgress = pairState?.second.orEmpty()

            val selectedHabitWithProgress = allHabitsWithProgress.firstOrNull { it.habit.id == selectedHabitId }
                ?: allHabitsWithProgress.firstOrNull()

            val bgCardColor = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1E293B))
            val textPrimaryColor = ColorProvider(day = Color(0xFF1E293B), night = Color(0xFFF8FAFC))
            val textSecondaryColor = ColorProvider(day = Color(0xFF64748B), night = Color(0xFF94A3B8))
            val warmOrangeColor = ColorProvider(day = Color(0xFFFF8A3D), night = Color(0xFFFF8A3D))
            val tealGreenColor = ColorProvider(day = Color(0xFF38B2AC), night = Color(0xFF2DD4BF))
            val surfaceVariantColor = ColorProvider(day = Color(0xFFF1F5F9), night = Color(0xFF334155))
            val elevatedCardColor = ColorProvider(day = Color(0xFFF8FAFC), night = Color(0xFF334155))
            val warmOrangeContainer = ColorProvider(day = Color(0xFFFFF7ED), night = Color(0xFF3A2312))
            val tealContainer = ColorProvider(day = Color(0xFFE6FFFA), night = Color(0xFF133835))
            val progressTrackColor = ColorProvider(day = Color(0xFFE2E8F0), night = Color(0xFF475569))
            val whiteColor = ColorProvider(day = Color.White, night = Color.White)

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(24.dp)
                    .background(bgCardColor)
                    .padding(12.dp)
            ) {
                if (selectedHabitWithProgress == null) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Habit Tracker",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimaryColor
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = "Open app to add habit",
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = textSecondaryColor
                            )
                        )
                    }
                } else {
                    val habit = selectedHabitWithProgress.habit
                    val isDone = selectedHabitWithProgress.isCompleted
                    val streak = selectedHabitWithProgress.currentStreak
                    val currentValue = selectedHabitWithProgress.currentValue
                    val targetValue = habit.targetValue
                    val progressRatio = selectedHabitWithProgress.progressRatio.coerceIn(0f, 1f)
                    val percentage = (progressRatio * 100).toInt()

                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Top Bar: Habit Title & Cycle Button
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = habit.title,
                                maxLines = 1,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimaryColor
                                ),
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .clickable(actionStartActivity<MainActivity>())
                            )
                            // Cycle button "↻"
                            Box(
                                modifier = GlanceModifier
                                    .size(24.dp)
                                    .cornerRadius(12.dp)
                                    .background(surfaceVariantColor)
                                    .clickable(actionRunCallback<CycleSingleHabitWidgetAction>()),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "↻",
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textSecondaryColor
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.height(2.dp))

                        // Streak Label
                        Text(
                            text = "🔥 $streak d streak",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = warmOrangeColor
                            )
                        )

                        Spacer(modifier = GlanceModifier.height(6.dp))

                        // Center Hero Visual Box
                        if (habit.type == HabitType.QUANTITY) {
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .cornerRadius(16.dp)
                                    .background(elevatedCardColor)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Column(modifier = GlanceModifier.fillMaxWidth()) {
                                    Row(
                                        modifier = GlanceModifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$currentValue",
                                            style = TextStyle(
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDone) tealGreenColor else warmOrangeColor
                                            )
                                        )
                                        Text(
                                            text = " / $targetValue ${habit.unit}",
                                            maxLines = 1,
                                            style = TextStyle(
                                                fontSize = 11.sp,
                                                color = textSecondaryColor
                                            ),
                                            modifier = GlanceModifier.defaultWeight()
                                        )
                                        Box(
                                            modifier = GlanceModifier
                                                .cornerRadius(8.dp)
                                                .background(if (isDone) tealContainer else warmOrangeContainer)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$percentage%",
                                                style = TextStyle(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDone) tealGreenColor else warmOrangeColor
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = GlanceModifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = progressRatio,
                                        modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                                        color = if (isDone) tealGreenColor else warmOrangeColor,
                                        backgroundColor = progressTrackColor
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .cornerRadius(16.dp)
                                    .background(if (isDone) tealContainer else warmOrangeContainer)
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Column(modifier = GlanceModifier.fillMaxWidth()) {
                                    Text(
                                        text = if (isDone) "✨ Completed Today" else "🎯 Daily Goal",
                                        style = TextStyle(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDone) tealGreenColor else warmOrangeColor
                                        )
                                    )
                                    Spacer(modifier = GlanceModifier.height(2.dp))
                                    Text(
                                        text = if (isDone) "All targets achieved!" else "Ready to complete",
                                        style = TextStyle(
                                            fontSize = 10.sp,
                                            color = textSecondaryColor
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = GlanceModifier.defaultWeight())

                        // Bottom Row: Status text on left & Action Button(s) on right
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isDone) "Done ✨" else "In Progress",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDone) tealGreenColor else textSecondaryColor
                                ),
                                modifier = GlanceModifier.defaultWeight()
                            )

                            if (habit.type == HabitType.QUANTITY && !isDone) {
                                // Dual action buttons: +1 and ✓
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // +1 Button
                                    Box(
                                        modifier = GlanceModifier
                                            .width(34.dp)
                                            .height(28.dp)
                                            .cornerRadius(14.dp)
                                            .background(warmOrangeColor)
                                            .clickable(
                                                actionRunCallback<ToggleHabitWidgetAction>(
                                                    actionParametersOf(
                                                        HabitIdKey to habit.id,
                                                        ActionTypeKey to "increment"
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+1",
                                            style = TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = whiteColor
                                            )
                                        )
                                    }

                                    Spacer(modifier = GlanceModifier.width(6.dp))

                                    // ✓ Toggle Complete Button
                                    Box(
                                        modifier = GlanceModifier
                                            .width(30.dp)
                                            .height(28.dp)
                                            .cornerRadius(14.dp)
                                            .background(surfaceVariantColor)
                                            .clickable(
                                                actionRunCallback<ToggleHabitWidgetAction>(
                                                    actionParametersOf(
                                                        HabitIdKey to habit.id,
                                                        ActionTypeKey to "toggle_complete"
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "✓",
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = tealGreenColor
                                            )
                                        )
                                    }
                                }
                            } else {
                                // Single ✓ button
                                Box(
                                    modifier = GlanceModifier
                                        .size(32.dp)
                                        .cornerRadius(16.dp)
                                        .background(if (isDone) tealGreenColor else warmOrangeColor)
                                        .clickable(
                                            actionRunCallback<ToggleHabitWidgetAction>(
                                                actionParametersOf(
                                                    HabitIdKey to habit.id,
                                                    ActionTypeKey to "toggle_complete"
                                                )
                                            )
                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✓",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = whiteColor
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
