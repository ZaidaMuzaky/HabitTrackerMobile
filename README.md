# Habit Tracker Mobile

Aplikasi pelacak kebiasaan harian (*Habit Tracker*) native Android berbasis **Kotlin** dan **Jetpack Compose** dengan estetika *Clean Smart Home* (mendukung **Light Mode** & **Slate Modern Dark Mode**), dilengkapi **Android Home Screen Widgets interaktif (Jetpack Glance)**, **Calendar Heatmap**, **Statistics Bezier Chart**, serta pengingat harian presisi menggunakan **AlarmManager** dan **WorkManager**.

---

## Fitur Utama

### 1. 5 Layar Utama
- **Home Dashboard (`HomeScreen`)**: Ringkasan metrik harian (`Today's %`, `Streak`, `Weekly pts`), daftar habit interaktif (checklist & quantity target dengan tombol `+1` dan toggle), tombol cepat pin widget ke Home Screen, serta pemilih tema (`ThemeSelectorDialog`).
- **Habit Detail (`HabitDetailScreen`)**: Visualisasi progres dengan *Circular Arc Gauge* kustom, kontrol stepper `-` / `+`, status pengingat aktif, tombol pin ke Widget 2x2, serta kartu statistik *Current Streak* dan *30-Day Rate*.
- **Calendar & Heatmap (`CalendarScreen`)**: Kalender bulanan dengan pewarnaan heatmap intensitas penyelesaian harian (`0%` hingga `100%`) dan rincian daftar habit pada tanggal terpilih.
- **Statistics (`StatisticsScreen`)**: Total penyelesaian sepanjang waktu, grafik tren 7 hari (*Smooth Cubic Bezier Line Chart* native Canvas), serta kartu persentase *Completion Rate* (30 hari) dan *Consistency*.
- **Habit Form (`HabitFormScreen`)**: Buat dan edit habit bertipe **Checklist (Yes/No)** maupun **Quantity Target** (misal 8 gelas air, 20 halaman buku), pemilihan ikon & warna aksen, serta pengaturan jam & menit *Daily Reminder*.

### 2. Clean Light Mode & Slate Modern Dark Mode
- Mendukung 3 mode tema: **Ikuti Sistem (`SYSTEM`)**, **Mode Terang (`LIGHT`)**, dan **Mode Gelap (`DARK`)** yang tersimpan persisten di Jetpack DataStore (`ThemePreferences`).
- Menggunakan palet *Slate Modern Dark* (`#0F172A`, `#1E293B`, `#334155`) agar nyaman di mata dengan aksen `WarmOrange` (`#FF8A3D`) dan `TealMint` (`#2DD4BF`).
- Status bar & navigation bar transparan (*edge-to-edge*) dengan warna ikon yang beradaptasi otomatis.

### 3. Android Home Screen Widgets Interaktif (Jetpack Glance)
- **Single Habit Widget (`2x2`)**: Memantau satu habit pilihan, menampilkan streak & progress bar, tombol *cycle* (`↻`) untuk berpindah antar habit, serta tombol aksi `+1` / centang langsung dari Home Screen.
- **Daily Habit List Widget (`4x2`)**: Menampilkan daftar habit hari ini beserta badge persentase penyelesaian dan aksi cepat `+1` (mendukung multi-click beruntun secara reaktif) maupun centang selesai.
- Kedua widget otomatis beradaptasi dengan mode terang/gelap sistem Android menggunakan `ColorProvider(day, night)`.

### 4. Pengingat & Penyimpanan Offline-First
- **Offline-First**: Seluruh data habit dan log progres harian tersimpan lokal di **Room Database** (`HabitEntity`, `HabitLogEntity`).
- **Exact Daily Reminders**: Penjadwalan notifikasi menggunakan `AlarmManager` (`HabitAlarmScheduler`, `HabitReminderReceiver`), pemulihan jadwal otomatis setelah perangkat restart (`BootCompletedReceiver`), serta pemeliharaan harian oleh `WorkManager` (`DailyHabitMaintenanceWorker`).

---

## Tech Stack

| Kategori | Teknologi / Library | Versi |
| :--- | :--- | :--- |
| **Bahasa & Build** | Kotlin, AGP, Gradle, JDK | Kotlin `2.2.21`, AGP `8.13.2`, Gradle `9.0.0`, Java `17` |
| **UI Framework** | Jetpack Compose (BOM, Material 3, Icons Extended) | Compose BOM `2026.02.01` |
| **Navigasi** | Navigation Compose | `2.9.6` |
| **Widget** | Jetpack Glance (`glance-appwidget`, `glance-material3`) | `1.2.0` |
| **Database Lokal** | Room Runtime & KTX + KSP | Room `2.8.5`, KSP `2.2.21-2.0.5` |
| **Preferensi** | Jetpack DataStore Preferences | `1.1.7` |
| **Background & Alarm** | WorkManager + Android `AlarmManager` | WorkManager `2.11.2` |
| **Async** | Kotlinx Coroutines | `1.10.2` |
| **Testing** | JUnit 4 & Coroutines Test | JUnit `4.13.2` |
| **Target SDK** | Android SDK | `minSdk = 26`, `targetSdk = 36`, `compileSdk = 37` |

---

## Arsitektur & Struktur Proyek

Proyek ini menggunakan pendekatan **Clean Architecture (Data / Domain / UI)** dengan *Manual Dependency Injection* melalui `AppContainer`:

```text
app/src/main/java/com/porto/habittracker/
├── data/
│   ├── local/
│   │   ├── database/          # HabitDatabase, Converters, DAO, & Entity
│   │   └── preferences/       # ThemePreferences & WidgetPreferencesDataStore
│   └── repository/            # HabitRepositoryImpl
├── di/                        # AppContainer (Singleton dependencies)
├── domain/
│   ├── model/                 # Habit, HabitType, AppThemeMode, DailySummary, HabitStatistics
│   ├── repository/            # HabitRepository interface
│   └── usecase/               # CalculateStreak, GetDailyHabits, GetMonthlyHeatmap, GetHabitStatistics, UpdateHabitProgress
├── reminder/                  # HabitAlarmScheduler, HabitReminderReceiver, BootCompletedReceiver, NotificationHelper, DailyHabitMaintenanceWorker
├── ui/
│   ├── components/            # RoundedSoftCard, CircularArcGauge, SmoothBezierLineChart, ThemeSelectorDialog, dll.
│   ├── navigation/            # HabitNavHost & ScreenRoute
│   ├── screens/               # home/, detail/, calendar/, stats/, form/
│   └── theme/                 # Color, Shape, Type, Theme (Light & Dark ColorScheme)
└── widget/                    # SingleHabitWidget, DailyHabitListWidget, WidgetToggleActionCallback, WidgetUpdater
```

---

## Cara Build & Menjalankan Secara Lokal

### Prasyarat
- **JDK 17**
- **Android SDK** (`platforms;android-37`, `build-tools;36.0.0`)
- Android Studio atau Android Emulator / perangkat fisik (Android 8.0 / API 26+)

### Perintah Gradle
```bash
# 1. Jalankan unit test
./gradlew testDebugUnitTest

# 2. Build APK Debug
./gradlew assembleDebug

# 3. Instal ke perangkat/emulator yang terhubung via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Unduh APK & GitHub Release Otomatis

Repositori ini dilengkapi workflow CI/CD di [`.github/workflows/release.yml`](.github/workflows/release.yml):
- Setiap push tag versi dengan pola `v*` (contoh: `v1.0.0`) akan otomatis menjalankan `./gradlew testDebugUnitTest` dan `./gradlew assembleDebug`, lalu menerbitkan **GitHub Release** beserta file `.apk` yang siap diunduh di tab **Releases**.
- Workflow juga dapat dijalankan secara manual melalui tab **Actions → Build & Release APK → Run workflow**.

---

## Dokumentasi Internal Proyek

Dokumen spesifikasi dan rencana pengembangan lengkap tersedia di folder [`docs/`](docs/):
- [`docs/PRODUCT_KNOWLEDGE.md`](docs/PRODUCT_KNOWLEDGE.md) — Spesifikasi produk, estetika desain, 5 layar utama, widget, & sistem pengingat.
- [`docs/DEVELOPMENT_PLAN.md`](docs/DEVELOPMENT_PLAN.md) — Arsitektur package, skema Room Database, dan fase pengembangan 1–7.
- [`docs/DEVELOPMENT_PLAN_DARK_MODE.md`](docs/DEVELOPMENT_PLAN_DARK_MODE.md) — Spesifikasi dan checklist implementasi Fase 8 (Dark Mode).
