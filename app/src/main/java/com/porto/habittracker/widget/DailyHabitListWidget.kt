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
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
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
import com.porto.habittracker.domain.model.DailySummary
import com.porto.habittracker.domain.model.HabitType
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DailyHabitListWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? HabitTrackerApplication
        val container = app?.container

        provideContent {
            val todayEpochDay = LocalDate.now().toEpochDay()
            val pairState by (container?.getDailyHabitsUseCase?.invoke(todayEpochDay)
                ?: kotlinx.coroutines.flow.emptyFlow()).collectAsState(initial = null)
            val summary = pairState?.first ?: DailySummary(0, 0, 0, 0, 0, 0)
            val habits = pairState?.second.orEmpty()
            android.util.Log.d("DailyHabitListWidget", "provideContent recomposed: habits=${habits.map { "${it.habit.title}=${it.currentValue}" }}")

            val bgCardColor = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1E293B))
            val textPrimaryColor = ColorProvider(day = Color(0xFF1E293B), night = Color(0xFFF8FAFC))
            val textSecondaryColor = ColorProvider(day = Color(0xFF64748B), night = Color(0xFF94A3B8))
            val warmOrangeColor = ColorProvider(day = Color(0xFFFF8A3D), night = Color(0xFFFF8A3D))
            val tealGreenColor = ColorProvider(day = Color(0xFF38B2AC), night = Color(0xFF2DD4BF))
            val rowBgColor = ColorProvider(day = Color(0xFFF1F5F9), night = Color(0xFF334155))
            val checkBtnBgColor = ColorProvider(day = Color(0xFFE2E8F0), night = Color(0xFF475569))
            val checkBtnTextColor = ColorProvider(day = Color(0xFF64748B), night = Color(0xFFCBD5E1))
            val whiteColor = ColorProvider(day = Color.White, night = Color.White)

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(24.dp)
                    .background(bgCardColor)
                    .padding(14.dp)
            ) {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    // Header Area (clickable to open app)
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .clickable(actionStartActivity<MainActivity>()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Habits",
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimaryColor
                            ),
                            modifier = GlanceModifier.defaultWeight()
                        )

                        // Percentage Badge
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(10.dp)
                                .background(if (summary.completionPercentage >= 100) tealGreenColor else warmOrangeColor)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${summary.completionPercentage}% Done",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = whiteColor
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(10.dp))

                    if (habits.isEmpty()) {
                        Box(
                            modifier = GlanceModifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No habits scheduled today",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = textSecondaryColor
                                )
                            )
                        }
                    } else {
                        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                            items(
                                items = habits,
                                itemId = { habitWithProgress ->
                                    habitWithProgress.habit.id * 100000L + (if (habitWithProgress.isCompleted) 50000L else 0L) + habitWithProgress.currentValue
                                }
                            ) { habitWithProgress ->
                                val habit = habitWithProgress.habit
                                val isDone = habitWithProgress.isCompleted

                                Box(
                                    modifier = GlanceModifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .cornerRadius(14.dp)
                                        .background(rowBgColor)
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        modifier = GlanceModifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = GlanceModifier
                                                .defaultWeight()
                                                .clickable(actionStartActivity<MainActivity>())
                                        ) {
                                            Text(
                                                text = habit.title,
                                                maxLines = 1,
                                                style = TextStyle(
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textPrimaryColor
                                                )
                                            )
                                            val subText = if (habit.type == HabitType.QUANTITY) {
                                                "${habitWithProgress.currentValue}/${habit.targetValue} ${habit.unit}"
                                            } else {
                                                if (isDone) "Completed" else "Pending"
                                            }
                                            Text(
                                                text = subText,
                                                style = TextStyle(
                                                    fontSize = 10.sp,
                                                    color = if (isDone) tealGreenColor else textSecondaryColor
                                                )
                                            )
                                        }

                                        Spacer(modifier = GlanceModifier.width(8.dp))

                                        if (habit.type == HabitType.QUANTITY && !isDone) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                // +1 Button
                                                Box(
                                                    modifier = GlanceModifier
                                                        .width(30.dp)
                                                        .height(26.dp)
                                                        .cornerRadius(13.dp)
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
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = whiteColor
                                                        )
                                                    )
                                                }

                                                Spacer(modifier = GlanceModifier.width(4.dp))

                                                // ✓ Button
                                                Box(
                                                    modifier = GlanceModifier
                                                        .width(26.dp)
                                                        .height(26.dp)
                                                        .cornerRadius(13.dp)
                                                        .background(checkBtnBgColor)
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
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = checkBtnTextColor
                                                        )
                                                    )
                                                }
                                            }
                                        } else {
                                            // Single ✓ Button
                                            Box(
                                                modifier = GlanceModifier
                                                    .size(28.dp)
                                                    .cornerRadius(14.dp)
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
                                                        fontSize = 12.sp,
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
        }
    }
}
