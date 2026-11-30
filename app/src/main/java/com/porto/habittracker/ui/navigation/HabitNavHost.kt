package com.porto.habittracker.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.porto.habittracker.domain.model.AppThemeMode
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.ui.screens.calendar.CalendarScreen
import com.porto.habittracker.ui.screens.calendar.CalendarViewModel
import com.porto.habittracker.ui.screens.detail.HabitDetailScreen
import com.porto.habittracker.ui.screens.detail.HabitDetailViewModel
import com.porto.habittracker.ui.screens.form.HabitFormScreen
import com.porto.habittracker.ui.screens.form.HabitFormViewModel
import com.porto.habittracker.ui.screens.home.HomeScreen
import com.porto.habittracker.ui.screens.home.HomeViewModel
import com.porto.habittracker.ui.screens.stats.StatisticsScreen
import com.porto.habittracker.ui.screens.stats.StatisticsViewModel
import com.porto.habittracker.ui.theme.CardSurface
import com.porto.habittracker.ui.theme.SoftBackground
import com.porto.habittracker.ui.theme.SoftDivider
import com.porto.habittracker.ui.theme.TextMuted
import com.porto.habittracker.ui.theme.WarmOrange

@Composable
fun HabitNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentThemeMode by container.themePreferences.themeModeFlow.collectAsState(initial = AppThemeMode.SYSTEM)
    val coroutineScope = rememberCoroutineScope()

    val isRootScreen = currentRoute == ScreenRoute.Home.route ||
            currentRoute == ScreenRoute.Calendar.route ||
            currentRoute == ScreenRoute.Statistics.route

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = isRootScreen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                FloatingBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddHabitClick = {
                        navController.navigate(ScreenRoute.Form.createRoute())
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Screen 1: Home Dashboard
            composable(ScreenRoute.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.provideFactory(container)
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    currentThemeMode = currentThemeMode,
                    onSelectTheme = { mode ->
                        coroutineScope.launch {
                            container.themePreferences.setThemeMode(mode)
                        }
                    },
                    onHabitClick = { habitId ->
                        navController.navigate(ScreenRoute.Detail.createRoute(habitId))
                    },
                    onAddHabitClick = {
                        navController.navigate(ScreenRoute.Form.createRoute())
                    }
                )
            }

            // Screen 2: Calendar Heatmap
            composable(ScreenRoute.Calendar.route) {
                val calendarViewModel: CalendarViewModel = viewModel(
                    factory = CalendarViewModel.provideFactory(container)
                )
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onHabitClick = { habitId ->
                        navController.navigate(ScreenRoute.Detail.createRoute(habitId))
                    }
                )
            }

            // Screen 3: Statistics & Trends
            composable(ScreenRoute.Statistics.route) {
                val statsViewModel: StatisticsViewModel = viewModel(
                    factory = StatisticsViewModel.provideFactory(container)
                )
                StatisticsScreen(viewModel = statsViewModel)
            }

            // Screen 4: Habit Detail (Circular Arc Gauge)
            composable(
                route = ScreenRoute.Detail.route,
                arguments = listOf(
                    navArgument("habitId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
                val detailViewModel: HabitDetailViewModel = viewModel(
                    factory = HabitDetailViewModel.provideFactory(habitId, container)
                )
                HabitDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() },
                    onEditHabit = { id ->
                        navController.navigate(ScreenRoute.Form.createRoute(id))
                    }
                )
            }

            // Screen 5: Add / Edit Habit Form
            composable(
                route = ScreenRoute.Form.route,
                arguments = listOf(
                    navArgument("habitId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val habitIdString = backStackEntry.arguments?.getString("habitId")
                val habitId = habitIdString?.toLongOrNull()
                val formViewModel: HabitFormViewModel = viewModel(
                    factory = HabitFormViewModel.provideFactory(habitId, container)
                )
                HabitFormScreen(
                    viewModel = formViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun FloatingBottomNavigationBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(26.dp),
                    spotColor = Color(0x2E64748B),
                    ambientColor = Color(0x1F64748B)
                ),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Slot 1: Home
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    BottomNavIconSlot(
                        icon = Icons.Default.Home,
                        label = "Home",
                        isSelected = currentRoute == ScreenRoute.Home.route,
                        onClick = { onNavigateToRoute(ScreenRoute.Home.route) }
                    )
                }

                // Slot 2: Calendar
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    BottomNavIconSlot(
                        icon = Icons.Default.CalendarMonth,
                        label = "Calendar",
                        isSelected = currentRoute == ScreenRoute.Calendar.route,
                        onClick = { onNavigateToRoute(ScreenRoute.Calendar.route) }
                    )
                }

                // Slot 3: Stats
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    BottomNavIconSlot(
                        icon = Icons.Default.BarChart,
                        label = "Stats",
                        isSelected = currentRoute == ScreenRoute.Statistics.route,
                        onClick = { onNavigateToRoute(ScreenRoute.Statistics.route) }
                    )
                }

                // Slot 4: Add Action
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(WarmOrange)
                            .clickable { onAddHabitClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Habit",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavIconSlot(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 36.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) WarmOrange.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) WarmOrange else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(22.dp)
        )
    }
}
