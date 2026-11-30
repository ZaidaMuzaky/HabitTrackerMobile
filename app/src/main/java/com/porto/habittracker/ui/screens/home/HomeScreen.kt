package com.porto.habittracker.ui.screens.home

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porto.habittracker.domain.model.AppThemeMode
import com.porto.habittracker.domain.model.HabitWithProgress
import com.porto.habittracker.ui.components.AllHabitsDoneBanner
import com.porto.habittracker.ui.components.EmptyHabitsIllustration
import com.porto.habittracker.ui.components.HabitToggleRowCard
import com.porto.habittracker.ui.components.RoundedSoftCard
import com.porto.habittracker.ui.components.SummaryMetricCard
import com.porto.habittracker.ui.components.ThemeSelectorDialog
import com.porto.habittracker.ui.theme.SoftBackground
import com.porto.habittracker.ui.theme.TealGreen
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.TextPrimary
import com.porto.habittracker.ui.theme.TextSecondary
import com.porto.habittracker.ui.theme.WarmOrange
import com.porto.habittracker.widget.DailyHabitListWidgetReceiver
import com.porto.habittracker.widget.SingleHabitWidgetReceiver
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onHabitClick: (Long) -> Unit,
    onAddHabitClick: () -> Unit,
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSelectTheme: (AppThemeMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val today = LocalDate.ofEpochDay(state.selectedEpochDay)
    val dateString = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    var showThemeDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemeSelectorDialog(
            currentMode = currentThemeMode,
            onModeSelected = { newMode ->
                onSelectTheme(newMode)
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "My Habits",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateString,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { showThemeDialog = true },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    imageVector = when (currentThemeMode) {
                        AppThemeMode.LIGHT -> Icons.Default.LightMode
                        AppThemeMode.DARK -> Icons.Default.DarkMode
                        AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                    },
                    contentDescription = "Theme Settings",
                    tint = WarmOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = WarmOrange)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                // Section 1: Overview Summary Cards (3 Columns Equal Width)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMetricCard(
                            title = "Today's",
                            value = "${state.summary.completionPercentage}",
                            unit = "%",
                            subtitle = "${state.summary.completedCount}/${state.summary.totalHabitsCount} done",
                            accentColor = if (state.summary.completionPercentage >= 100) TealGreen else WarmOrange,
                            modifier = Modifier.weight(1f),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = TealGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )

                        SummaryMetricCard(
                            title = "Streak",
                            value = "${state.summary.activeBestStreak}",
                            unit = "d",
                            subtitle = "Best: ${state.summary.allTimeBestStreak} days",
                            accentColor = WarmOrange,
                            modifier = Modifier.weight(1f),
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = WarmOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )

                        SummaryMetricCard(
                            title = "Weekly",
                            value = "${state.summary.weeklyCompletedTotal}",
                            unit = "pts",
                            subtitle = "Completed",
                            modifier = Modifier.weight(1f),
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.ElectricBolt,
                                    contentDescription = null,
                                    tint = WarmOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                // Banner celebration if all habits done
                if (state.summary.totalHabitsCount > 0 && state.summary.completedCount == state.summary.totalHabitsCount) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            AllHabitsDoneBanner()
                        }
                    }
                }

                // Section 2: Header "Today's Habits"
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Habits",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.habits.size} active",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Empty state or Habits Vertical List
                if (state.habits.isEmpty()) {
                    item {
                        EmptyHabitsIllustration(
                            onAddClick = onAddHabitClick,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    items(
                        items = state.habits,
                        key = { it.habit.id }
                    ) { habitWithProgress ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                            HabitToggleRowCard(
                                habitWithProgress = habitWithProgress,
                                onToggleClick = { viewModel.toggleHabit(habitWithProgress.habit) },
                                onCardClick = { onHabitClick(habitWithProgress.habit.id) },
                                onIncrementClick = { viewModel.incrementHabit(habitWithProgress.habit) }
                            )
                        }
                    }
                }

                // Section 3: Android Home Widgets Quick Pin
                item {
                    Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)) {
                        WidgetQuickPinCard()
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetQuickPinCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appWidgetManager = remember { AppWidgetManager.getInstance(context) }
    val isPinSupported = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appWidgetManager.isRequestPinAppWidgetSupported
        } else false
    }

    if (!isPinSupported) return

    RoundedSoftCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Android Home Widgets",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Glance",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmOrange
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pantau dan centang kebiasaan harian langsung dari layar utama ponselmu.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val provider = ComponentName(context, SingleHabitWidgetReceiver::class.java)
                        appWidgetManager.requestPinAppWidget(provider, null, null)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "+ Widget 2x2",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = {
                        val provider = ComponentName(context, DailyHabitListWidgetReceiver::class.java)
                        appWidgetManager.requestPinAppWidget(provider, null, null)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "+ Daftar 4x2",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
