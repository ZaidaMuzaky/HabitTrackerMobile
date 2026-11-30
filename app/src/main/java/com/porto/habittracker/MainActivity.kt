package com.porto.habittracker

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.AppThemeMode
import com.porto.habittracker.reminder.NotificationHelper
import com.porto.habittracker.ui.navigation.HabitNavHost
import com.porto.habittracker.ui.theme.HabitTrackerTheme
import com.porto.habittracker.widget.DailyHabitListWidgetReceiver
import com.porto.habittracker.widget.SingleHabitWidgetReceiver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val appContainer = (application as HabitTrackerApplication).container

        handleIntent(intent, appContainer)

        setContent {
            val themeMode by appContainer.themePreferences.themeModeFlow.collectAsState(initial = AppThemeMode.SYSTEM)
            HabitTrackerTheme(themeMode = themeMode) {
                HabitNavHost(container = appContainer)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val appContainer = (application as HabitTrackerApplication).container
        handleIntent(intent, appContainer)
    }

    private fun handleIntent(intent: Intent?, appContainer: AppContainer) {
        if (intent == null) return
        val action = intent.action ?: return

        when (action) {
            "com.porto.habittracker.ACTION_PIN_WIDGET" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val appWidgetManager = AppWidgetManager.getInstance(this)
                    if (appWidgetManager.isRequestPinAppWidgetSupported) {
                        val widgetType = intent.getStringExtra("widget_type") ?: "single"
                        val providerClass = if (widgetType == "list") {
                            DailyHabitListWidgetReceiver::class.java
                        } else {
                            SingleHabitWidgetReceiver::class.java
                        }
                        val provider = ComponentName(this, providerClass)
                        appWidgetManager.requestPinAppWidget(provider, null, null)
                    }
                }
            }

            "com.porto.habittracker.ACTION_TEST_NOTIFICATION" -> {
                val habitId = intent.getLongExtra("habit_id", 1L)
                lifecycleScope.launch {
                    val habit = appContainer.habitRepository.getHabitByIdOnce(habitId)
                        ?: appContainer.habitRepository.getActiveHabitsOnce().firstOrNull()
                    if (habit != null) {
                        NotificationHelper.showReminderNotification(this@MainActivity, habit)
                    }
                }
            }
        }
    }
}
