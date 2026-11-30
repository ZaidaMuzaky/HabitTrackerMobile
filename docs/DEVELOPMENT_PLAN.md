# Detailed Development Plan: Habit Tracker (Android Native + Widget)

> **ACUAN UTAMA:** Dokumen ini menerjemahkan `docs/PRODUCT_KNOWLEDGE.md` dan `docs/AGENT_GUARDRAILS.md` menjadi rencana teknis, struktur kode, skema data, dan tahapan eksekusi.

---

## 1. Arsitektur Aplikasi & Struktur Package

Aplikasi menggunakan pola **Clean MVVM + Unidirectional Data Flow (UDF)** dengan struktur modul tunggal yang terorganisir rapi berdasarkan fitur dan layer:

```text
com.porto.habittracker/
├── di/
│   └── AppContainer.kt
├── data/
│   ├── local/
│   │   ├── database/
│   │   │   ├── HabitDatabase.kt
│   │   │   ├── Converters.kt
│   │   │   ├── dao/
│   │   │   │   ├── HabitDao.kt
│   │   │   │   └── HabitLogDao.kt
│   │   │   └── entity/
│   │   │       ├── HabitEntity.kt
│   │   │       └── HabitLogEntity.kt
│   │   └── preferences/
│   │       └── WidgetPreferencesDataStore.kt
│   └── repository/
│       └── HabitRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   ├── Habit.kt
│   │   ├── HabitType.kt
│   │   ├── HabitWithProgress.kt
│   │   ├── DailySummary.kt
│   │   └── HabitStatistics.kt
│   ├── repository/
│   │   └── HabitRepository.kt
│   └── usecase/
│       ├── CalculateStreakUseCase.kt
│       ├── GetDailyHabitsUseCase.kt
│       ├── GetMonthlyHeatmapUseCase.kt
│       ├── GetHabitStatisticsUseCase.kt
│       └── UpdateHabitProgressUseCase.kt
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   ├── Shape.kt
│   │   └── Theme.kt
│   ├── components/
│   │   ├── RoundedSoftCard.kt
│   │   ├── HabitToggleRowCard.kt
│   │   ├── SummaryMetricCard.kt
│   │   ├── CircularArcGauge.kt
│   │   ├── SmoothBezierLineChart.kt
│   │   ├── CircularPercentageCard.kt
│   │   └── HabitVectorIllustrations.kt
│   ├── navigation/
│   │   ├── ScreenRoute.kt
│   │   └── HabitNavHost.kt
│   └── screens/
│       ├── home/
│       │   ├── HomeScreen.kt
│       │   └── HomeViewModel.kt
│       ├── detail/
│       │   ├── HabitDetailScreen.kt
│       │   └── HabitDetailViewModel.kt
│       ├── calendar/
│       │   ├── CalendarScreen.kt
│       │   └── CalendarViewModel.kt
│       ├── stats/
│       │   ├── StatisticsScreen.kt
│       │   └── StatisticsViewModel.kt
│       └── form/
│           ├── HabitFormScreen.kt
│           └── HabitFormViewModel.kt
├── reminder/
│   ├── HabitAlarmScheduler.kt
│   ├── HabitReminderReceiver.kt
│   ├── BootCompletedReceiver.kt
│   ├── NotificationHelper.kt
│   └── DailyHabitMaintenanceWorker.kt
├── widget/
│   ├── SingleHabitWidget.kt
│   ├── SingleHabitWidgetReceiver.kt
│   ├── DailyHabitListWidget.kt
│   ├── DailyHabitListWidgetReceiver.kt
│   ├── WidgetToggleActionCallback.kt
│   └── WidgetUpdater.kt
├── HabitTrackerApplication.kt
└── MainActivity.kt
```

---

## 2. Kontrak Skema Database (Room Single Source of Truth)

Seluruh agent wajib mengikuti skema tabel berikut tanpa mengubah nama kolom:

### 2.1 `HabitEntity` (Tabel `habits`)
```kotlin
enum class HabitType {
    CHECKLIST, // Target = 1 (Selesai / Belum)
    QUANTITY   // Target >= 1 dengan satuan (misal: 8 Gelas)
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val iconName: String,          // Identifier ikon, misal "water", "book", "run", "meditate"
    val colorHex: String,          // Hex warna aksen, misal "#FF8A3D", "#38B2AC", "#4A90E2"
    val type: HabitType,
    val targetValue: Int,          // 1 untuk CHECKLIST, N untuk QUANTITY
    val unit: String = "",         // Kosong untuk CHECKLIST, misal "Gelas" / "Halaman" untuk QUANTITY
    val reminderEnabled: Boolean = false,
    val reminderHour: Int? = null, // 0..23
    val reminderMinute: Int? = null, // 0..59
    val isArchived: Boolean = false,
    val createdAtEpochDay: Long    // LocalDate.now().toEpochDay()
)
```

### 2.2 `HabitLogEntity` (Tabel `habit_logs`)
Menyimpan progres harian per habit. Kombinasi `(habitId, epochDay)` bersifat unik:
```kotlin
@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId", "epochDay"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long,            // LocalDate.toEpochDay()
    val currentValue: Int,         // 0..targetValue (atau lebih)
    val isCompleted: Boolean,      // true jika currentValue >= targetValue
    val updatedAtMillis: Long = System.currentTimeMillis()
)
```

### 2.3 Kontrak Tambahan Hasil Audit Dewan Penasihat (`arch-advisor`, `ui-ux-advisor`, `qa-guard-advisor`)
1. **Lokasi Tunggal `HabitType`**: Enum `HabitType` didefinisikan satu kali di `domain/model/HabitType.kt` dan di-import oleh `HabitEntity.kt` serta `Converters.kt`.
2. **Pemetaan Multi-Instance `SingleHabitWidget`**: `WidgetPreferencesDataStore` menyimpan pemetaan `longPreferencesKey("widget_habit_$appWidgetId") -> habitId: Long` dengan fallback ke habit aktif pertama bila belum disetel/dihapus, serta menyediakan aksi *cycle habit* (`↻`) langsung dari widget.
3. **Aturan Ketat `AlarmManager` & `BroadcastReceiver`**:
   - Gunakan `val pendingResult = goAsync()` + `CoroutineScope(Dispatchers.IO)` dengan `pendingResult.finish()` di dalam blok `finally` pada `HabitReminderReceiver` & `BootCompletedReceiver`.
   - `PendingIntent` wajib deterministik dengan `FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`: request code `habitId.toInt()` untuk trigger alarm, dan `habitId.toInt() + 100_000` untuk aksi cepat *"Selesai"* dari notifikasi.
   - Cek `alarmManager.canScheduleExactAlarms()` pada Android 12+ (`API 31+`) sebelum memanggil `setExactAndAllowWhileIdle()`, dengan fallback `setAndAllowWhileIdle()`.
4. **Parameter Visual Terkunci (`ui-ux-advisor`)**:
   - **Radius & Shadow**: `20dp` untuk `HabitToggleRowCard` (tinggi `72dp`), `24dp` untuk `SummaryMetricCard` (`110dp x 134dp`) dan Widget; *soft ambient shadow* `#94A3B8` opacity `10%–12%`.
   - **`CircularArcGauge`**: `startAngle = 150f`, `sweepAngle = 240f`, `strokeWidth = 4.dp`, `StrokeCap.Round`, gradasi `#38B2AC` → `#FBBF24` → `#FF8A3D`, lingkaran tengah putih `168dp` dengan angka `44sp Light/Regular` dan tombol aksi bulat `68dp` di bawah.
   - **`SmoothBezierLineChart`**: Kurva `cubicTo` `strokeWidth = 3.dp` bergradasi `#38B2AC` → `#4A90E2`, garis bantu vertikal tipis `#E2E8F0`, dan *peak node* putih `12dp`.

---

## 3. Rincian Fase Pengembangan (Step-by-Step Roadmap)

### Fase 1: Dokumentasi SSOT & Orkestrasi Tim AI Agent (Selesai di Tahap Ini)
1. Menyusun `docs/PRODUCT_KNOWLEDGE.md`, `docs/AGENT_GUARDRAILS.md`, `docs/DEVELOPMENT_PLAN.md`, dan `AGENTS.md`.
2. Mendefinisikan 3 Sub-Agent Penasihat (`arch-advisor`, `ui-ux-advisor`, `qa-guard-advisor`) dan 1 Sub-Agent Dev (`kotlin-dev-agent` dengan model `flash`).
3. Melakukan **Sidang Dewan Penasihat Perdana** untuk memvalidasi kesiapan menuju Fase 2.

---

### Fase 2: Desain UI & Ilustrasi di Figma (via Figma MCP)
> **Prasyarat Wajib**: Membaca skill `figma-create-new-file`, `figma-use`, dan `figma-generate-design` / `figma-generate-library` sebelum memanggil tool Figma.
1. **Inisialisasi File Figma**:
   - Membuat file Figma Design baru bernama `"Habit Tracker — Android & Widget Design"`.
2. **Design System & Ilustrasi Vektor**:
   - Menyusun *Color Styles / Variables* (Background `#F4F6F9`, Surface Card `#FFFFFF`, Warm Orange `#FF8A3D`, Teal `#38B2AC`, Soft Blue `#4A90E2`, Slate Text).
   - Membuat **Frame Ilustrasi Vektor Modern** dengan estetika *rounded geometric* yang selaras dengan gaya Dribbble untuk ditampilkan di *header banner* / *empty state*.
3. **Desain 5 Layar Utama + 2 Android Widget di Canvas Figma**:
   - Frame 1: **Home Dashboard** (Summary Cards horisontal + Habit List dengan toggle switch oranye).
   - Frame 2: **Habit Detail (Circular Gauge)** (Busur melingkar bergradasi + angka metrik besar di tengah + tombol bulat di bawah).
   - Frame 3: **Monthly Calendar Heatmap** (Kalender bulanan membulat + detail log harian).
   - Frame 4: **Statistics & Analytics** (Angka total besar + Smooth Line Chart + 2 kartu Circular Percentage).
   - Frame 5: **Add/Edit Habit & Reminder Sheet/Screen**.
   - Frame 6: **Android Home Screen Widgets** (`2x2 Single Habit Widget` & `4x2 Daily Habit List Widget`).
4. **Review Desain**:
   - Meminta audit visual dari `ui-ux-advisor` dan konfirmasi pengguna.

---

### Fase 3: Scaffolding Project Android Native Kotlin
1. **Sidang Singkat Dewan Penasihat**: Memastikan versi Gradle, Kotlin, KSP, Room, Compose BOM, WorkManager, dan Glance sinkron tanpa konflik versi.
2. **Eksekusi oleh `kotlin-dev-agent` (`flash`)**:
   - Membuat struktur project Android Gradle (`settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`).
   - Mengimplementasikan `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`) sesuai token warna dan bentuk membulat (`RoundedCornerShape(24.dp)`) dari Figma & referensi Dribbble.
3. **Gate Verifikasi**: `./gradlew assembleDebug` harus berhasil.

---

### Fase 4: Implementasi Data Layer & Domain Logic
1. **Sidang Dewan Penasihat (`arch-advisor`)**: Mengunci logika perhitungan *Current Streak*, *Best Streak*, serta query rentang tanggal untuk grafik dan kalender.
2. **Eksekusi Sekuensial oleh `kotlin-dev-agent` (`flash`)**:
   - **Modul 4A (Database & DAO)**: `HabitEntity`, `HabitLogEntity`, `HabitDao`, `HabitLogDao`, `HabitDatabase`, dan `WidgetPreferencesDataStore`.
   - **Modul 4B (Repository & UseCases)**: `HabitRepository`, `HabitRepositoryImpl`, `CalculateStreakUseCase`, `GetDailyHabitsUseCase`, `GetMonthlyHeatmapUseCase`, `GetHabitStatisticsUseCase`, dan `UpdateHabitProgressUseCase`.
   - **Modul 4C (Unit Tests)**: Unit test JUnit untuk menguji kalkulasi streak (termasuk kasus hari bolong, pergantian bulan, dan habit kuantitas).
3. **Gate Verifikasi**: `./gradlew testDebugUnitTest` wajib lulus 100%.

---

### Fase 5: Implementasi UI Jetpack Compose (5 Layar Utama)
1. **Sidang Dewan Penasihat (`ui-ux-advisor` & `arch-advisor`)**: Memastikan detail ukuran sudut, ketebalan busur `Canvas`, dan state ViewModel.
2. **Eksekusi Sekuensial oleh `kotlin-dev-agent` (`flash`)**:
   - **Modul 5A (Reusable Components & Custom Canvas)**:
     - `RoundedSoftCard`, `SummaryMetricCard`, `HabitToggleRowCard`.
     - `CircularArcGauge` (Compose `Canvas` dengan gradasi warna & animasi nilai mulus).
     - `SmoothBezierLineChart` (Compose `Canvas` dengan kurva *cubic bezier*, garis bantu tipis, dan titik *highlight*).
     - `CircularPercentageCard` & `HabitVectorIllustrations` (ilustrasi vektor Compose `Canvas`/`ImageVector` hasil terjemahan desain Figma).
   - **Modul 5B (Home Dashboard & Habit Detail Screen)**:
     - `HomeViewModel` + `HomeScreen`
     - `HabitDetailViewModel` + `HabitDetailScreen`
   - **Modul 5C (Calendar Heatmap, Statistics, & Habit Form Screen)**:
     - `CalendarViewModel` + `CalendarScreen`
     - `StatisticsViewModel` + `StatisticsScreen`
     - `HabitFormViewModel` + `HabitFormScreen`
   - **Modul 5D (Navigation & MainActivity Integration)**:
     - `ScreenRoute`, `HabitNavHost` dengan Bottom Navigation membulat.
3. **Gate Verifikasi**: `./gradlew assembleDebug` + audit kode oleh `qa-guard-advisor`.

---

### Fase 6: Sistem Pengingat (`AlarmManager` + `WorkManager`) & Multi-Widget (`Jetpack Glance`)
1. **Sidang Dewan Penasihat (`arch-advisor`)**: Memastikan alur sinkronisasi dua arah antara Database ↔ Aplikasi ↔ Notifikasi ↔ Glance Widget.
2. **Eksekusi Sekuensial oleh `kotlin-dev-agent` (`flash`)**:
   - **Modul 6A (Reminder System)**:
     - `NotificationHelper`, `HabitAlarmScheduler`, `HabitReminderReceiver` (termasuk aksi cepat *"Selesai"* dari notifikasi), `BootCompletedReceiver`, dan `DailyHabitMaintenanceWorker` (`WorkManager`).
   - **Modul 6B (Multi-Widget Jetpack Glance)**:
     - `SingleHabitWidget` + `SingleHabitWidgetReceiver` + xml metadata `single_habit_widget_info.xml` (`2x2`).
     - `DailyHabitListWidget` + `DailyHabitListWidgetReceiver` + xml metadata `daily_habit_list_widget_info.xml` (`4x2`).
     - `WidgetToggleActionCallback` & `WidgetUpdater` (sinkronisasi instan saat habit dicentang dari widget maupun dari dalam app).
3. **Gate Verifikasi**: `./gradlew assembleDebug` + `./gradlew testDebugUnitTest` + audit `qa-guard-advisor`.

---

### Fase 7: Verifikasi Akhir & Dokumentasi Walkthrough
1. Menjalankan full audit bersama seluruh anggota Dewan Penasihat (`arch-advisor`, `ui-ux-advisor`, `qa-guard-advisor`).
2. Memastikan seluruh kriteria di `docs/PRODUCT_KNOWLEDGE.md` terpenuhi tanpa ada halusinasi atau fitur yang terlewat.
3. Menyusun `walkthrough.md` untuk pengguna.
