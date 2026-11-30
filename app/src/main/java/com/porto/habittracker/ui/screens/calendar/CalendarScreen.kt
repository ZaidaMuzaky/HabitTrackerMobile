package com.porto.habittracker.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porto.habittracker.ui.components.HabitToggleRowCard
import com.porto.habittracker.ui.components.RoundedSoftCard
import com.porto.habittracker.ui.theme.CardSurface
import com.porto.habittracker.ui.theme.SoftBackground
import com.porto.habittracker.ui.theme.SoftDivider
import com.porto.habittracker.ui.theme.TealGreen
import com.porto.habittracker.ui.theme.TealMint
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.TextPrimary
import com.porto.habittracker.ui.theme.TextSecondary
import com.porto.habittracker.ui.theme.WarmOrange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onHabitClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val monthTitle = state.currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    val selectedDateString = state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Screen Header
        Text(
            text = "History & Heatmap",
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
        )

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WarmOrange)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Calendar Card
            item {
                RoundedSoftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Month Selector Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.previousMonth() }) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Previous Month",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = monthTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { viewModel.nextMonth() }) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Next Month",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Day of week labels (Mon..Sun)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Calendar Grid (Heatmap Days)
                        val daysInMonth = state.currentMonth.lengthOfMonth()
                        val firstDayOfMonth = state.currentMonth.atDay(1)
                        // Day of week offset: 1 (Mon) -> 0, 7 (Sun) -> 6
                        val startOffset = (firstDayOfMonth.dayOfWeek.value - 1) % 7

                        val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7
                        val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant

                        for (week in 0 until (totalCells / 7)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (dayCol in 0..6) {
                                    val cellIndex = week * 7 + dayCol
                                    val dayNumber = cellIndex - startOffset + 1

                                    if (dayNumber in 1..daysInMonth) {
                                        val date = state.currentMonth.atDay(dayNumber)
                                        val ratio = state.dailyRatios[date] ?: 0f
                                        val isSelected = date == state.selectedDate

                                        val cellColor = when {
                                            ratio >= 1.0f -> WarmOrange
                                            ratio > 0.5f -> TealGreen
                                            ratio > 0.0f -> TealMint.copy(alpha = 0.5f)
                                            else -> emptyCellColor
                                        }

                                        val textColor = when {
                                            ratio >= 0.5f -> Color.White
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(2.dp)
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(cellColor)
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(10.dp))
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .clickable { viewModel.selectDate(date) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNumber",
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = textColor
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).padding(2.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Heatmap Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "0%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(emptyCellColor))
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(TealMint.copy(alpha = 0.5f)))
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(TealGreen))
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(WarmOrange))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "100%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Section Header: Selected Date Detail
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedDateString,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val doneCount = state.habitsOnSelectedDate.count { it.isCompleted }
                    val totalCount = state.habitsOnSelectedDate.size
                    val allDone = doneCount == totalCount && totalCount > 0

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (allDone) WarmOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$doneCount / $totalCount Done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (allDone) WarmOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // List of habits for selected date
            if (state.habitsOnSelectedDate.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tidak ada jadwal kebiasaan pada tanggal ini",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = state.habitsOnSelectedDate,
                    key = { it.habit.id }
                ) { habitWithProgress ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        HabitToggleRowCard(
                            habitWithProgress = habitWithProgress,
                            onToggleClick = { viewModel.toggleHabit(habitWithProgress.habit) },
                            onCardClick = { onHabitClick(habitWithProgress.habit.id) },
                            onIncrementClick = null
                        )
                    }
                }
            }
        }
    }
}
