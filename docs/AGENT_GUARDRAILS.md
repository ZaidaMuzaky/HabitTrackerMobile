# Agent Guardrails & Orchestration Protocol

> **PERINGATAN KERAS UNTUK SELURUH AI AGENT:**  
> Dokumen ini adalah hukum tertinggi (Runtime Constitution) dalam repositori `HabitTrackerMobile`. Setiap Agent (baik Master Orchestrator, Advisory Sub-Agent, maupun Dev Sub-Agent) **WAJIB** membaca dan mematuhi dokumen ini pada setiap sesi eksekusi untuk mencegah halusinasi, *scope creep*, dan konflik kode.

---

## 1. Struktur Tim AI Agent (Hybrid Orchestration Model)

Proyek ini dijalankan menggunakan arsitektur **Hybrid Council + Sequential/Isolated Execution**:

### 1.1 Master Orchestrator (`Gemini 4 Argon`)
- **Peran**: Pemimpin utama proyek, penjaga arsitektur, dan satu-satunya pengambil keputusan akhir.
- **Tanggung Jawab**:
  1. Memastikan setiap tahapan mengacu pada `docs/PRODUCT_KNOWLEDGE.md` dan `docs/DEVELOPMENT_PLAN.md`.
  2. Memanggil **Dewan Penasihat (Advisory Sub-Agents)** untuk berdiskusi/berdebat sebelum mengambil keputusan desain atau arsitektur penting.
  3. Menyusun kontrak kerja yang sangat spesifik (nama file, signature class/fungsi, dan batasan baris kode) sebelum menugaskan **Dev Sub-Agent (`flash`)**.
  4. Memverifikasi hasil kerja Dev Sub-Agent bersama `qa-guard-advisor` sebelum melanjutkan ke tahap berikutnya.

### 1.2 Dewan Penasihat / Advisory Sub-Agents (Mode Diskusi & Debat)
Dewan Penasihat adalah sub-agent khusus dengan akses **Read-Only (`EnableWriteTools: false`)** yang bertugas memberi saran, mengkritisi rencana, dan mencari *edge-case*:
1. **`arch-advisor` (Android Architecture & System Specialist)**:
   - Fokus pada struktur Clean Architecture / MVVM, skema Room Database, sinkronisasi state antara Aplikasi & Jetpack Glance Widget, serta keandalan `AlarmManager` + `WorkManager`.
2. **`ui-ux-advisor` (Figma & Dribbble Visual Design Critic)**:
   - Fokus pada kesesuaian desain Figma dan kode Jetpack Compose dengan referensi Dribbble *Smart Home* (proporsi sudut membulat `20dp-28dp`, tipografi angka metrik, warna *Clean Light Mode*, ilustrasi vektor, serta kehalusan *Circular Arc Gauge* & *Smooth Line Chart*).
3. **`qa-guard-advisor` (Anti-Hallucination & Quality Gate Auditor)**:
   - Bertugas sebagai "polisi pengawas" yang mengaudit apakah rencana atau kode yang ditulis oleh Dev Sub-Agent melanggar aturan dokumen, memakai API fiktif, atau keluar dari spesifikasi.

### 1.3 Tim Eksekutor / Dev Sub-Agents (`model: "flash"`)
- **`kotlin-dev-agent` (Android Kotlin & Compose Developer)**:
  - Dijalankan menggunakan model **`flash`** (3.8 Flash High / Fast Execution) untuk menulis kode implementasi dan unit test berdasarkan spesifikasi yang sudah dikunci oleh Master Argon.
  - **Aturan Eksekusi**: Dijalankan secara **sekuensial bertahap per modul** agar 100% bebas konflik file. Eksekusi paralel hanya boleh dilakukan jika Master Argon memberikan izin tertulis untuk dua modul yang berada di folder/package yang sama sekali berbeda dan tidak berbagi file yang sedang diedit.

---

## 2. Protokol Anti-Halusinasi (Mandatory Pre-Flight Checklist)

Setiap kali sub-agent dijalankan untuk mengerjakan tugas apa pun, sub-agent tersebut **WAJIB** melakukan langkah pengecekan berikut sebelum mengambil tindakan:

1. **Baca Dokumen Acuan**:
   - Baca `docs/PRODUCT_KNOWLEDGE.md` (untuk memahami fitur & batasannya).
   - Baca `docs/AGENT_GUARDRAILS.md` (dokumen ini).
   - Baca bagian tugas yang relevan di `docs/DEVELOPMENT_PLAN.md`.
2. **Dilarang Mengarang Fitur (Zero Scope Creep)**:
   - Jangan pernah menambahkan fitur login, cloud sync, dark mode toggle, atau layar tambahan yang tidak tertulis di `docs/PRODUCT_KNOWLEDGE.md`.
3. **Dilarang Mengarang Library / Dependency**:
   - Hanya gunakan library resmi yang terdaftar di bagian **Locked Tech Stack** di bawah ini dan di `gradle/libs.versions.toml`.
   - Jika membutuhkan fungsi grafik (Circular Gauge, Line Chart, Circular Progress Ring), **WAJIB** menggunakan `androidx.compose.foundation.Canvas` bawaan Jetpack Compose, bukan library pihak ketiga yang belum tentu kompatibel.
4. **Dilarang Mengubah Kontrak Interface Secara Sepihak**:
   - Nama Entity, DAO, Repository, State, dan Route navigasi harus persis mengikuti definisi di `docs/DEVELOPMENT_PLAN.md`. Jika menemukan kendala teknis, laporkan kembali ke Master Orchestrator, jangan mengubah nama/struktur secara diam-diam.

---

## 3. Locked Tech Stack & Aturan Teknis Android

Seluruh kode Android Native wajib mematuhi standar berikut:

| Komponen | Teknologi / Library yang Dikunci | Aturan Ketat |
| :--- | :--- | :--- |
| **Bahasa & SDK** | Kotlin 2.0+, `minSdk = 26` (Android 8.0), `sdk.dir = /home/helel/Android/Sdk` (terinstal `android-37.0` & `build-tools 36.0.0`, AVD `Medium_Phone_API_37.0` pada `emulator-5554`) | Gunakan `java.time.LocalDate` dan `java.time.LocalTime` secara native (tersedia langsung sejak API 26). |
| **UI Framework** | Jetpack Compose + Material 3 (`androidx.compose.material3`) | Hanya **Clean Light Mode** sesuai palet warna Dribbble. Jangan gunakan XML Layout untuk layar utama. |
| **Grafik & Gauge** | Compose `Canvas` (`drawArc`, `drawPath` dengan `cubicTo`) | Jangan menambah library chart eksternal. |
| **Database Lokal** | Room (`androidx.room:room-runtime`, `room-ktx`, KSP) | Semua operasi database wajib menggunakan `suspend` function atau `Flow<T>`. |
| **Preferensi Lokal** | Jetpack DataStore (`androidx.datastore:datastore-preferences`) | Gunakan untuk menyimpan preferensi global & konfigurasi habit pilihan pada Single Habit Widget. |
| **Home Screen Widget** | Jetpack Glance (`androidx.glance:glance-appwidget`, `glance-material3`) | Gunakan `ActionCallback` untuk interaksi klik langsung dari widget dan panggil `updateAll(context)` saat data berubah. |
| **Pengingat Tepat Waktu** | Android `AlarmManager` + `BroadcastReceiver` | Wajib menangani izin `SCHEDULE_EXACT_ALARM` / fallback `setAndAllowWhileIdle` dengan aman tanpa crash (`SecurityException`). |
| **Pemeliharaan Harian** | Android `WorkManager` (`androidx.work:work-runtime-ktx`) | Gunakan `PeriodicWorkRequest` untuk sinkronisasi tengah malam & pembaruan state widget harian. |
| **Dependency Injection** | Manual DI (`AppContainer` + `ViewModelProvider.Factory`) | **DILARANG** menggunakan Hilt (`@HiltViewModel`, `@Inject`) atau Koin untuk mencegah halusinasi anotasi dan konflik KSP. |

---

## 4. Alur Kerja Standar Setiap Fase (Standard Operating Procedure)

Untuk setiap fase di `docs/DEVELOPMENT_PLAN.md`, Master Orchestrator wajib menjalankan siklus 4 langkah ini:

```
[Langkah 1: Pre-Check]
Master Argon membaca status tugas di docs/DEVELOPMENT_PLAN.md
       ↓
[Langkah 2: Sidang Dewan Penasihat (Debat Paralel)]
Master Argon memanggil arch-advisor & ui-ux-advisor untuk membedah
detail modul yang akan dibangun dan mengunci kontrak interface.
       ↓
[Langkah 3: Eksekusi Terkontrol oleh Dev Agent (Flash)]
Master Argon menugaskan kotlin-dev-agent (model: flash) dengan
daftar file spesifik & kontrak yang sudah dikunci.
       ↓
[Langkah 4: Audit Kualitas & Anti-Halusinasi]
qa-guard-advisor + Master Argon memeriksa kode & menjalankan build/test.
Jika lulus -> lanjut ke modul berikutnya. Jika gagal -> perbaiki sebelum lanjut.
```

---

## 5. Daftar Pelanggaran Fatal (Red Lines)

Jika sebuah Dev Sub-Agent melakukan salah satu dari hal di bawah ini, pekerjaannya otomatis **DITOLAK** oleh Master Orchestrator dan `qa-guard-advisor`:
1. Menulis kode sebelum desain atau kontrak di tahapan tersebut disetujui.
2. Mengubah file di luar daftar file yang ditugaskan pada prompt tugasnya.
3. Menggunakan *hardcoded dummy data* di layar produksi ketika Repository sudah tersedia (kecuali di fungsi `@Preview` Compose).
4. Membiarkan operasi `AlarmManager` tanpa pengecekan `canScheduleExactAlarms()` pada Android S+ yang dapat menyebabkan crash `SecurityException`.
5. Mengabaikan sinkronisasi widget (`SingleHabitWidget().updateAll(context)` & `DailyHabitListWidget().updateAll(context)`) ketika data habit diubah dari dalam aplikasi maupun dari notifikasi.
6. **Mencampur Import Jetpack Glance dan Compose UI**: Di dalam package `com.porto.habittracker.widget.*`, wajib 100% menggunakan `androidx.glance.*` (`GlanceModifier`, `androidx.glance.layout.*`, `androidx.glance.text.Text`). Dilarang keras meng-import `androidx.compose.ui.Modifier` atau `androidx.compose.material3.*` di kode widget.
7. **Lupa `goAsync()` pada `BroadcastReceiver`**: Setiap operasi asinkron (Room/DataStore) di dalam `HabitReminderReceiver` atau `BootCompletedReceiver` wajib menggunakan `val pendingResult = goAsync()` dan memanggil `pendingResult.finish()` di dalam blok `finally`.
