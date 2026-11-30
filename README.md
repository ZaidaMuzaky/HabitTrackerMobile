# Habit Tracker Mobile

A native Android daily habit tracker built with **Kotlin** and **Jetpack Compose**, featuring a *Clean Smart Home* aesthetic (**Light Mode** & **Slate Modern Dark Mode**), **interactive Android Home Screen Widgets (Jetpack Glance)**, a **Calendar Heatmap**, a **Statistics Bezier Chart**, and exact daily reminders powered by **AlarmManager** and **WorkManager**.

---

## Key Features

### 1. Five Core Screens
- **Home Dashboard (`HomeScreen`)**: Daily summary metrics (`Today's %`, `Streak`, `Weekly pts`), interactive habit list (both checklist and quantity-target habits with `+1` and toggle controls), quick widget pin buttons, and a theme selector (`ThemeSelectorDialog`).
- **Habit Detail (`HabitDetailScreen`)**: Progress visualization using a custom *Circular Arc Gauge*, `-` / `+` stepper controls, active reminder status badge, quick pin to the 2x2 Widget, plus *Current Streak* and *30-Day Rate* metric cards.
- **Calendar & Heatmap (`CalendarScreen`)**: Monthly calendar with completion-intensity heatmap coloring (`0%` to `100%`) and a per-date habit breakdown below.
- **Statistics (`StatisticsScreen`)**: All-time total completions, a 7-day trend chart (*Smooth Cubic Bezier Line Chart* drawn with native Compose Canvas), plus *Completion Rate* (30-day window) and *Consistency* circular percentage cards.
- **Habit Form (`HabitFormScreen`)**: Create and edit **Checklist (Yes/No)** or **Quantity Target** habits (e.g., 8 glasses of water, 20 pages), choose custom icons & accent colors, and configure hour/minute *Daily Reminders*.

### 2. Clean Light Mode & Slate Modern Dark Mode
- Supports 3 theme modes: **System Default (`SYSTEM`)**, **Light Mode (`LIGHT`)**, and **Dark Mode (`DARK`)**, persisted via Jetpack DataStore (`ThemePreferences`).
- Uses a layered *Slate Modern Dark* palette (`#0F172A`, `#1E293B`, `#334155`) instead of harsh pure black, paired with `WarmOrange` (`#FF8A3D`) and `TealMint` (`#2DD4BF`) accents.
- Edge-to-edge transparent status and navigation bars with automatically adapting icon contrast.

### 3. Interactive Android Home Screen Widgets (Jetpack Glance)
- **Single Habit Widget (`2x2`)**: Tracks a selected habit with streak & progress bar, a cycle button (`↻`) to switch between habits, and direct `+1` / check actions from the Home Screen.
- **Daily Habit List Widget (`4x2`)**: Displays today's habits with a completion percentage badge, reactive multi-click `+1` increment support, and instant check-off toggles.
- Both widgets automatically adapt to Android's system light/dark theme using `ColorProvider(day, night)`.

### 4. Offline-First Persistence & Exact Reminders
- **Offline-First Storage**: All habits and daily progress logs are stored locally in **Room Database** (`HabitEntity`, `HabitLogEntity`).
- **Exact Daily Reminders**: Scheduled via `AlarmManager` (`HabitAlarmScheduler`, `HabitReminderReceiver`), automatically restored after device reboot (`BootCompletedReceiver`), and maintained daily by `WorkManager` (`DailyHabitMaintenanceWorker`).

---

## Tech Stack

| Category | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language & Build** | Kotlin, AGP, Gradle, JDK | Kotlin `2.2.21`, AGP `8.13.2`, Gradle `9.0.0`, Java `17` |
| **UI Framework** | Jetpack Compose (BOM, Material 3, Icons Extended) | Compose BOM `2026.02.01` |
| **Navigation** | Navigation Compose | `2.9.6` |
| **Widgets** | Jetpack Glance (`glance-appwidget`, `glance-material3`) | `1.2.0` |
| **Local Database** | Room Runtime & KTX + KSP | Room `2.8.5`, KSP `2.2.21-2.0.5` |
| **Preferences** | Jetpack DataStore Preferences | `1.1.7` |
| **Background & Alarms** | WorkManager + Android `AlarmManager` | WorkManager `2.11.2` |
| **Async** | Kotlinx Coroutines | `1.10.2` |
| **Testing** | JUnit 4 & Coroutines Test | JUnit `4.13.2` |
| **Android SDK** | SDK Levels | `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36` |

---

## Architecture & Project Structure

The project follows **Clean Architecture (Data / Domain / UI)** with manual dependency injection via `AppContainer`:

```text
app/src/main/java/com/porto/habittracker/
├── data/
│   ├── local/
│   │   ├── database/          # HabitDatabase, Converters, DAOs, & Entities
│   │   └── preferences/       # ThemePreferences & WidgetPreferencesDataStore
│   └── repository/            # HabitRepositoryImpl
├── di/                        # AppContainer (Singleton dependencies)
├── domain/
│   ├── model/                 # Habit, HabitType, AppThemeMode, DailySummary, HabitStatistics
│   ├── repository/            # HabitRepository interface
│   └── usecase/               # CalculateStreak, GetDailyHabits, GetMonthlyHeatmap, GetHabitStatistics, UpdateHabitProgress
├── reminder/                  # HabitAlarmScheduler, HabitReminderReceiver, BootCompletedReceiver, NotificationHelper, DailyHabitMaintenanceWorker
├── ui/
│   ├── components/            # RoundedSoftCard, CircularArcGauge, SmoothBezierLineChart, ThemeSelectorDialog, etc.
│   ├── navigation/            # HabitNavHost & ScreenRoute
│   ├── screens/               # home/, detail/, calendar/, stats/, form/
│   └── theme/                 # Color, Shape, Type, Theme (Light & Dark ColorSchemes)
└── widget/                    # SingleHabitWidget, DailyHabitListWidget, WidgetToggleActionCallback, WidgetUpdater
```

---

## Building & Running Locally

### Prerequisites
- **JDK 17**
- **Android SDK** (`platforms;android-36`, `build-tools;36.0.0`)
- Android Studio or an Android Emulator / physical device (Android 8.0 / API 26+)

### Gradle Commands
```bash
# 1. Run unit tests
./gradlew testDebugUnitTest

# 2. Build Debug APK
./gradlew assembleDebug

# 3. Install on a connected device/emulator via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## APK Downloads & Automated GitHub Releases

This repository includes a CI/CD workflow at [`.github/workflows/release.yml`](.github/workflows/release.yml):
- Pushing any version tag matching `v*` (e.g., `v1.0.0`) automatically runs `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`, then publishes a **GitHub Release** with the ready-to-install `.apk` attached.
- The workflow can also be triggered manually from **Actions → Build & Release APK → Run workflow**.

---

## Project Documentation

Detailed product specs and development plans are available in [`docs/`](docs/):
- [`docs/PRODUCT_KNOWLEDGE.md`](docs/PRODUCT_KNOWLEDGE.md) — Product specifications, design aesthetic, 5 core screens, widgets, & reminder system.
- [`docs/DEVELOPMENT_PLAN.md`](docs/DEVELOPMENT_PLAN.md) — Package architecture, Room Database schema, and development phases 1–7.
- [`docs/DEVELOPMENT_PLAN_DARK_MODE.md`](docs/DEVELOPMENT_PLAN_DARK_MODE.md) — Phase 8 (Dark Mode) specification and implementation checklist.
