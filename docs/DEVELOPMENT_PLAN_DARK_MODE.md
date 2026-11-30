# Rencana Pengembangan Dark Mode: Habit Tracker (Aplikasi & Jetpack Glance Widget)

> **Untuk Pekerja Agentik (Flash Model):** Dokumen ini adalah acuan spesifikasi dan implementasi teknis penambahan fitur **Dark Mode** (Mode Gelap) pada aplikasi **Habit Tracker Mobile** dan widget Android **Jetpack Glance**. Langkah-langkah menggunakan format checklist (`- [ ]`) untuk pelacakan.

**Goal:** Mengimplementasikan tema gelap (*Dark Mode*) yang elegan, konsisten dengan estetika *Clean Dribbble Smart Home* (menggunakan *Slate Dark* bukan hitam pekat), dengan pengaturan tema (*System Default*, *Light*, *Dark*) yang tersimpan persisten, serta dukungan otomatis mode gelap pada widget Android Glance.

**Arsitektur:** Menggunakan `ThemePreferencesDataStore` di layer data untuk menyimpan preferensi tema, di-expose melalui `AppContainer` dan `MainActivity`, diteruskan ke `HabitTrackerTheme` Compose, dan pada Glance Widget menggunakan `ColorProvider(day = ..., night = ...)` untuk adaptasi sistem.

**Tech Stack:** Jetpack Compose Material 3 (`darkColorScheme`), Android DataStore Preferences, Jetpack Glance (`ColorProvider`), Compose Canvas.

**Dokumen Acuan:** [`docs/PRODUCT_KNOWLEDGE.md`](file:///home/helel/porto/HabitTrackerMobile/docs/PRODUCT_KNOWLEDGE.md), [`docs/DEVELOPMENT_PLAN.md`](file:///home/helel/porto/HabitTrackerMobile/docs/DEVELOPMENT_PLAN.md).

---

## 1. Desain Palet Warna Dark Mode (*Slate Modern Dark*)

Sesuai filosofi desain *Clean Dribbble Smart Home*, Dark Mode tidak menggunakan hitam pekat `#000000` (yang membuat kontras terlalu tajam dan cepat melelahkan mata), melainkan menggunakan palet *Slate Blue-Grey* berlapis kedalaman (*elevation layering*):

| Token Warna | Light Mode (Hex) | Dark Mode (Hex) | Peran & Penggunaan |
| :--- | :--- | :--- | :--- |
| **`Background`** | `#F4F6F9` (Soft Grey) | `#0F172A` (Slate 900) | Latar belakang layar utama |
| **`SurfaceCard`** | `#FFFFFF` (White) | `#1E293B` (Slate 800) | Kartu habit, container utama, bottom nav |
| **`SurfaceElevated`** | `#F8FAFC` (Slate 50) | `#334155` (Slate 700) | Inner card, progress hero box, track slider |
| **`TextPrimary`** | `#1E293B` (Slate 800) | `#F8FAFC` (Slate 50) | Judul habit, metrik angka utama |
| **`TextSecondary`** | `#64748B` (Slate 500) | `#94A3B8` (Slate 400) | Subtitle, streak count, satuan |
| **`TextMuted`** | `#94A3B8` (Slate 400) | `#64748B` (Slate 500) | Garis pembantu grafik, label sekunder |
| **`Divider`** | `#E2E8F0` (Slate 200) | `#334155` (Slate 700) | Garis pemisah, batas kartu |
| **`WarmOrange`** | `#FF8A3D` | `#FF8A3D` | Aksen primer (tetap vibran dan kontras tinggi) |
| **`WarmOrangeContainer`** | `#FFF7ED` (Cream) | `#3A2312` (Dark Amber) | Latar badge oranye, kapsul aktif nav bar |
| **`TealGreen`** | `#38B2AC` | `#2DD4BF` (Teal Mint) | Aksen tuntas/sukses (sedikit lebih terang di dark) |
| **`TealContainer`** | `#F0FDFA` (Soft Mint) | `#133835` (Dark Teal) | Latar badge selesai |
| **`Shadow/Glow`** | `#94A3B8` (12% opacity) | `#000000` (40% opacity) | Bayangan kartu & elevasi |

---

## 2. Struktur File & Modul

```text
app/src/main/java/com/porto/habittracker/
├── data/local/preferences/
│   └── ThemePreferences.kt               [Baru: DataStore untuk simpan mode tema]
├── domain/model/
│   └── AppThemeMode.kt                   [Baru: Enum SYSTEM, LIGHT, DARK]
├── ui/theme/
│   ├── Color.kt                          [Modifikasi: Menambahkan token warna Dark]
│   └── Theme.kt                          [Modifikasi: Menambahkan CleanDarkColorScheme & dynamic insets]
├── ui/components/
│   ├── RoundedSoftCard.kt                [Modifikasi: Shadow & border adaptif]
│   ├── HabitToggleRowCard.kt             [Modifikasi: Background adaptif]
│   ├── CircularArcGauge.kt               [Modifikasi: Track & center glow adaptif]
│   ├── SmoothBezierLineChart.kt          [Modifikasi: Gridline & fill gradient adaptif]
│   └── ThemeSelectorDialog.kt            [Baru: Dialog pilihan tema untuk pengguna]
├── ui/screens/home/
│   └── HomeScreen.kt                     [Modifikasi: Tombol toggle tema cepat di top bar]
└── widget/
    ├── SingleHabitWidget.kt              [Modifikasi: ColorProvider(day, night)]
    └── DailyHabitListWidget.kt           [Modifikasi: ColorProvider(day, night)]
```

---

## 3. Rincian Tahapan Implementasi (Bite-Sized Tasks)

### Task 1: Data Layer & Preferensi Tema Persisten
- [x] Buat enum `AppThemeMode` (`SYSTEM`, `LIGHT`, `DARK`) di `domain/model/AppThemeMode.kt`.
- [x] Buat `ThemePreferences` berbasis Jetpack DataStore di `data/local/preferences/ThemePreferences.kt` untuk membaca dan menyimpan `AppThemeMode`.
- [x] Integrasikan `ThemePreferences` ke dalam `AppContainer.kt`.
- [x] Buat unit test di `ThemePreferencesTest.kt` untuk memastikan serialisasi enum aman dan default ke `SYSTEM`.

### Task 2: Token Warna & Skema Dark Theme Material 3
- [x] Buka `ui/theme/Color.kt`, tambahkan token:
  - `DarkBackground = Color(0xFF0F172A)`
  - `DarkSurface = Color(0xFF1E293B)`
  - `DarkSurfaceVariant = Color(0xFF334155)`
  - `DarkTextPrimary = Color(0xFFF8FAFC)`
  - `DarkTextSecondary = Color(0xFF94A3B8)`
  - `DarkDivider = Color(0xFF334155)`
  - `DarkOrangeContainer = Color(0xFF3A2312)`
  - `DarkTealContainer = Color(0xFF133835)`
- [x] Di `ui/theme/Theme.kt`, buat `CleanDarkColorScheme = darkColorScheme(...)`.
- [x] Perbarui `HabitTrackerTheme(themeMode: AppThemeMode, content: @Composable () -> Unit)`:
  - Logika: `val isDark = when(themeMode) { SYSTEM -> isSystemInDarkTheme(), LIGHT -> false, DARK -> true }`
  - Set `insetsController.isAppearanceLightStatusBars = !isDark`
  - Set `insetsController.isAppearanceLightNavigationBars = !isDark`

### Task 3: Adaptasi Komponen Custom & Canvas
- [x] **`RoundedSoftCard.kt`**: Warna latar menggunakan `MaterialTheme.colorScheme.surface` dan bayangan disesuaikan (`if (isDark) Color.Black.copy(0.35f) else Color(0x1F64748B)`).
- [x] **`HabitToggleRowCard.kt`**: Subtitle dan latar divider menggunakan warna tema adaptif.
- [x] **`CircularArcGauge.kt`**: Warna busur non-aktif (*track background*) menggunakan `MaterialTheme.colorScheme.surfaceVariant` (`#334155` di dark mode) agar angka putih di tengah kontras dan terbaca jelas.
- [x] **`SmoothBezierLineChart.kt`**: Garis kisi-kisi vertikal menggunakan divider gelap, dan titik puncak (*peak node*) mempertahankan kontras tinggi.
- [x] **`FloatingBottomNavigationBar`**: Warna surface nav bar menggunakan kartu dark surface dengan indikator kapsul aktif `WarmOrange.copy(0.2f)`.

### Task 4: UI Pengaturan / Penggantian Tema oleh Pengguna
- [x] Buat `ThemeSelectorDialog.kt` dengan 3 opsi:
  - 📱 Mengikuti Sistem (*System Default*)
  - ☀️ Mode Terang (*Light Mode*)
  - 🌙 Mode Gelap (*Dark Mode*)
- [x] Tambahkan ikon tombol tema di top bar `HomeScreen.kt` (misal ikon matahari/bulan) yang membuka dialog pilihan tema.
- [x] Hubungkan `MainActivity.kt` agar mengamati `themePreferences.themeMode` Flow dan menyuplaikannya ke `HabitTrackerTheme`.

### Task 5: Adaptasi Dark Mode pada Android Widgets (Jetpack Glance)
- [x] Di `SingleHabitWidget.kt`, ganti warna statis menjadi `ColorProvider(day = LightColor, night = DarkColor)`.
- [x] Di `DailyHabitListWidget.kt`, terapkan `ColorProvider` pada:
  - Latar widget (`#FFFFFF` siang, `#1E293B` malam)
  - Kartu baris habit (`#F1F5F9` siang, `#334155` malam)
  - Teks judul (`#1E293B` siang, `#F8FAFC` malam)
  - Teks subtitle (`#64748B` siang, `#94A3B8` malam)
- [x] Verifikasi widget di emulator saat sistem Android berpindah antara Light Theme dan Dark Theme.

### Task 6: Verifikasi & Pengujian Otomatis
- [x] Jalankan `./gradlew testDebugUnitTest` untuk memvalidasi tidak ada regresi logika.
- [x] Jalankan `./gradlew assembleDebug`.
- [x] Uji langsung di emulator:
  1. Pergantian mode sistem via quick settings (`Dark theme on/off`).
  2. Pergantian manual lewat dialog pengaturan tema di aplikasi.
  3. Tampilan visual 5 layar utama di dark mode.
  4. Tampilan widget 2x2 dan 4x2 di dark mode.

---

## 4. Kriteria Keberhasilan (*Definition of Done*)
1. Tidak ada teks atau angka yang menjadi "hilang/tidak terbaca" karena kontras rendah di dark mode.
2. Warna oranye Dribbble tetap menjadi identitas visual utama yang hangat dan nyaman di mata.
3. Transisi status bar dan navigation bar transparan dan ikon menyesuaikan warna secara mulus.
4. Widget di Home Screen Android otomatis beradaptasi dengan mode gelap sistem Android tanpa perlu intervensi manual.
