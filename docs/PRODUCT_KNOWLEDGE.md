# Product Knowledge & Design Specification: Habit Tracker

> **STATUS DOKUMEN:** SINGLE SOURCE OF TRUTH (LOCKED)  
> **NAMA APLIKASI:** Habit Tracker  
> **PLATFORM:** Android Native (Kotlin, Jetpack Compose, Jetpack Glance)  
> **ARSITEKTUR DATA:** Full Offline / Local-First (Room Database + Jetpack DataStore)  
> **FIGMA DESIGN FILE:** [Habit Tracker — Android & Widget Design](https://www.figma.com/design/oECxppWMSutpnuK5z7PlZ1) (`fileKey: oECxppWMSutpnuK5z7PlZ1` — Nodes: `1:2` Hero Vector Illustration, `2:2` Design System & Vector Illustrations, `2:128` 3 Core Screens Dribbble Layout, `2:272` Calendar Heatmap & Habit Form Screens, `2:360` Android Home Screen Widgets)

---

## 1. Visi Produk & Filosofi Desain
**Habit Tracker** adalah aplikasi pelacak kebiasaan harian di Android yang mengutamakan kemudahan interaksi cepat (baik dari dalam aplikasi maupun langsung melalui **Home Screen Widget**) serta keandalan pengingat harian tepat waktu.

### 1.1 Referensi Visual Utama (Dribbble Smart Home Aesthetic)
Tampilan antarmuka mengadaptasi gaya visual *Clean Light Mode* modern dengan karakteristik:
- **Permukaan & Latar Belakang**: Latar layar menggunakan *Soft Cool Gray / Off-White* (`#F4F6F9`), sedangkan kartu komponen menggunakan *Pure Crisp White* (`#FFFFFF`) dengan bayangan lembut (*soft ambient shadow*) dan sudut sangat membulat (*rounded corners* `20dp` hingga `28dp`).
- **Tipografi Bersih & Hierarkis**:
  - Angka metrik utama (seperti angka target/statistik `20°C` atau `32.059` pada referensi) ditampilkan besar, tipis-medium (*Light/Medium weight* `36sp`–`48sp`), dan sangat mudah dipindai mata.
  - Judul halaman berada di bagian atas tengah/kiri dengan ukuran `24sp`–`28sp` (*SemiBold*), didampingi sub-judul dropdown/filter kecil (`13sp`, warna abu-abu lembut).
- **Palet Warna Aksen**:
  - **Primary Accent (Warm Orange)**: `#FF8A3D` — digunakan pada toggle switch yang aktif, indikator api *streak*, dan titik awal gradasi *circular gauge*.
  - **Secondary Accent (Teal / Mint Green)**: `#2DD4BF` / `#38B2AC` — digunakan pada grafik garis (*smooth line chart*), indikator persentase selesai, dan status *completed*.
  - **Tertiary Accent (Soft Sky Blue)**: `#4A90E2` — digunakan untuk habit bertipe kuantitas/target angka (misalnya hidrasi/fokus) dan transisi gradasi grafik.
  - **Text Primary**: `#1E293B` (Slate 800)
  - **Text Secondary / Muted**: `#64748B` (Slate 500)
  - **Card Border / Divider**: `#E2E8F0` (Slate 200, ketebalan `1dp` opsional)
- **Ilustrasi Modern**:
  - Disediakan tempat khusus untuk ilustrasi vektor minimalis dengan bentuk-bentuk membulat (*rounded geometric illustration*) yang dirancang di Figma untuk menghiasi kartu *banner* sambutan, *empty state* (saat belum ada habit), dan perayaan ketika seluruh habit hari ini selesai 100%.

---

## 2. Cakupan Fitur Utama (Core Features)

### 2.1 Dua Jenis Habit (Tipe Pelacakan)
1. **Checklist Habit (`HabitType.CHECKLIST`)**:
   - Pelacakan biner harian: **Selesai (`1`)** atau **Belum Selesai (`0`)** pada hari tersebut.
   - Pada daftar layar utama, diwakili oleh kartu membulat dengan **Toggle Switch** modern berwarna Warm Orange (`#FF8A3D`) saat aktif (persis seperti daftar *Devices: Smart lights* pada referensi desain).
2. **Target Kuantitas / Angka (`HabitType.QUANTITY`)**:
   - Pelacakan progres bertahap menuju target angka harian beserta satuannya (contoh: *"Minum Air" — Target: 8 Gelas*, *"Membaca Buku" — Target: 20 Halaman*).
   - Dapat ditambah cepat (`+1` atau *custom step*) dari kartu utama/widget, atau diatur secara interaktif melalui **Circular Arc Gauge** pada layar Detail Habit.
   - Habit dinyatakan **Selesai (Completed)** pada hari tersebut apabila `currentValue >= targetValue`.

### 2.2 Perhitungan Streak & Konsistensi
- **Current Streak**: Jumlah hari berturut-turut sebuah habit mencapai status *Completed* hingga hari ini (atau hingga kemarin jika hari ini belum berakhir).
- **Best Streak**: Rekor hari berturut-turut tertinggi sepanjang masa untuk habit tersebut.
- **Daily Completion Rate (%)**: Persentase habit yang sudah mencapai target dibagi total habit aktif yang dijadwalkan pada hari tersebut.

### 2.3 Sistem Pengingat Harian Presisi (AlarmManager + WorkManager)
Agar pengingat tetap muncul tepat waktu meskipun aplikasi ditutup paksa (*force-closed* / tidak berjalan di background):
1. **`AlarmManager` (Notifikasi Tepat Waktu)**:
   - Setiap habit yang mengaktifkan pengingat (*Reminder Enabled* + `reminderTime: HH:mm`) dijadwalkan menggunakan `AlarmManager.setExactAndAllowWhileIdle(...)` (dengan fallback `AlarmManager.setAndAllowWhileIdle(...)` bila izin exact alarm belum diberikan pengguna pada Android 12+).
   - Saat waktu tiba, `HabitReminderReceiver` (`BroadcastReceiver`) menampilkan notifikasi dengan tombol aksi cepat (**"Tandai Selesai"** / **"+1 Progres"**) langsung dari bilah notifikasi.
   - Setelah alarm berbunyi, sistem otomatis menjadwalkan ulang alarm untuk keesokan harinya pada jam yang sama.
2. **`WorkManager` (Pemeliharaan Background & Sinkronisasi)**:
   - `DailyHabitMaintenanceWorker` berjalan secara berkala (termasuk saat pergantian hari tengah malam) untuk:
     - Memastikan seluruh jadwal alarm aktif tetap terdaftar.
     - Memperbarui tampilan **Android Home Screen Widget (Jetpack Glance)** agar data hari baru selalu segar (*up-to-date*).
3. **`BootCompletedReceiver` (`ACTION_BOOT_COMPLETED` & `ACTION_TIME_CHANGED`)**:
   - Menjadwalkan ulang seluruh alarm habit aktif secara otomatis ketika perangkat Android baru dinyalakan ulang (*reboot*).

---

## 3. Susunan 5 Layar Utama Aplikasi & Navigasi

Aplikasi memiliki **Bottom Navigation Bar** melayang/membulat bersih dengan 4 item persis seperti referensi Dribbble (**Home**, **Calendar**, **Statistics**, dan **Add Habit (`HabitFormScreen`)**), ditambah layar **Habit Detail (Gauge)** saat kartu habit diklik.

### Layar 1: Home Dashboard (`HomeScreen`)
Mengadaptasi layar pertama referensi Dribbble (*"My Home"*):
- **Header Area**: Judul `"My Habits"` di tengah/kiri atas, sub-label tanggal hari ini (misal `"Kamis, 12 Nov"`), dan kartu ilustrasi ringkas bila semua target tercapai.
- **Section 1 — Summary Cards (`Overview` - Horizontal Scroll)**:
  - Tiga kartu kotak membulat (`110dp x 130dp`) berjajar horisontal (seperti kartu *Temperature / Energy / Humidity* pada referensi):
    1. **Today's Progress**: Menampilkan persentase penyelesaian hari ini (misal `75%`) + jumlah habit selesai (`6/8 selesai`).
    2. **Active Streak**: Menampilkan angka *streak* tertinggi saat ini (misal `14 Hari`) dengan ikon panah/api oranye.
    3. **Total Done**: Menampilkan total penyelesaian minggu ini beserta tren singkat.
- **Section 2 — Daftar Habit Hari Ini (`Today's Habits` - Vertical List)**:
  - Kartu persegi panjang membulat penuh (seperti kartu *Smart lights / Solar panels / Door locks* pada referensi):
    - Ikon habit di kiri + Nama Habit + Sub-info (`Streak • Target/Progres saat ini, misal 5/8 gelas atau 78%`).
    - Di sisi kanan: **Toggle Switch** (untuk *Checklist Habit*) atau tombol pill **`+` / Switch** yang mudah ditekan.
    - Mengetuk kartu akan membuka **Layar 2 (Habit Detail & Circular Gauge)**.
- **Floating Action Button / Header Action**: Tombol `+` membulat untuk menambah habit baru.

### Layar 2: Habit Detail & Circular Gauge (`HabitDetailScreen`)
Mengadaptasi layar tengah referensi Dribbble (*"Temperature 20°C"*):
- **Top Bar**: Tombol tutup (`✕`), Nama Habit di tengah, dan sub-label kategori/jadwal di bawahnya, serta tombol Edit di kanan atas.
- **Centerpiece — Interactive Circular Arc Gauge**:
  - Busur melingkar (*arc* `240°`) dengan gradasi warna lembut (Biru-Hijau-Oranye) dan *thumb indicator* bulat di sepanjang garis busur.
  - Lingkaran putih timbul (*soft neumorphic circle*) di tengah yang menampilkan angka progres saat ini secara besar (misal **`6` / 8** `gelas` atau **`100%`**) dan label `"Target hari ini"`.
  - Pengguna dapat menekan tombol **`+` / `-`** atau menggeser busur untuk mengubah nilai kuantitas hari ini.
- **Sub-Status Bar**: Di bawah lingkaran tengah menampilkan informasi jam pengingat aktif (misal `🔔 08:00 WIB • Pengingat Aktif`).
- **Bottom Action & Mini Metrics**:
  - Kiri bawah: **Current Streak** (misal `12 Hari`).
  - Kanan bawah: **Completion Rate 30 Hari** (misal `85%`).
  - Tengah bawah: **Tombol Bulat Besar (`Complete / Check Button`)** bergaya tombol *Power* pada referensi untuk langsung menuntas-selesaikan target hari ini dalam satu ketukan.

### Layar 3: Kalender Riwayat Bulanan (`CalendarScreen`)
Tab khusus pada Bottom Navigation untuk meninjau riwayat kepatuhan:
- **Header Bulan & Filter Habit**: Navigasi bulan (`< November 2026 >`) dan filter untuk melihat *"Semua Habit"* atau satu habit spesifik.
- **Grid Kalender Heatmap Bulanan**:
  - Setiap tanggal ditampilkan dalam kotak membulat (`rounded square`).
  - Intensitas warna hijau/oranye menunjukkan tingkat penyelesaian pada tanggal tersebut (`0%` = abu-abu tipis, `1–99%` = hijau muda/oranye muda, `100%` = hijau/oranye penuh).
- **Detail Riwayat Tanggal Terpilih**:
  - Saat sebuah tanggal diklik, bagian bawah menampilkan daftar habit pada tanggal tersebut beserta status pencapaiannya.

### Layar 4: Statistik & Analitik (`StatisticsScreen`)
Mengadaptasi layar kanan referensi Dribbble (*"Solar panels 32.059"*):
- **Header & Filter Periode**: Judul `"Statistics"` dengan pemilih rentang waktu (`Minggu Ini` / `Bulan Ini`).
- **Hero Metric**: Angka besar di tengah atas yang menampilkan total seluruh target habit yang telah diselesaikan (misal **`142`** `"Total Habit Completed"`).
- **Smooth Cubic Bezier Line Chart**:
  - Grafik garis melengkung halus dengan gradasi hijau-biru (`#38B2AC` ke `#4A90E2`), garis bantu vertikal tipis per hari (`Sen`, `Sel`, `Rab`, dst.), serta titik *highlight* putih dengan tooltip nilai tertinggi.
- **Bottom Circular Percentage Cards (2 Kolom)**:
  - Kartu Kiri: **Circular Ring (`%`)** untuk **Completion Rate** (persentase rata-rata keberhasilan).
  - Kartu Kanan: **Circular Ring (`%`)** untuk **Streak Consistency** (rasio hari aktif dibanding total hari).

### Layar 5: Form Tambah/Edit Habit & Pengaturan Pengingat (`HabitFormScreen`)
- Input Nama Habit & Catatan singkat.
- Pemilihan Ikon & Warna Aksen.
- Pemilihan Tipe Habit:
  - **Checklist Harian** (Target otomatis = `1`).
  - **Target Kuantitas** (Input angka target harian, misal `8`, dan satuan, misal `Gelas`, `Halaman`, `Menit`).
- Pengaturan **Pengingat Harian (Reminder)**:
  - Toggle aktif/nonaktif + pemilih jam (`TimePicker` `HH:mm`).

---

## 4. Spesifikasi Multi-Widget Android (Jetpack Glance)

Aplikasi menyediakan **2 jenis App Widget** yang dapat dipasang pengguna di Home Screen Android:

### 4.1 Widget 1: Single Habit Quick Widget (`SingleHabitWidget` — Ukuran Kecil `2x2`)
- **Fungsi**: Melacak dan mencentang 1 habit spesifik pilihan pengguna langsung dari Home Screen (mendukung *multi-instance* per `appWidgetId`).
- **Tampilan**:
  - Kartu putih membulat (`24dp` corner radius) dengan nama habit, ikon, tombol kecil ganti habit (`↻` untuk mengganti habit yang ditampilkan pada widget tersebut), dan angka progres hari ini (`6/8 gelas` atau status `Selesai`).
  - Tombol aksi cepat (`ActionCallback`) di pojok kanan bawah untuk menambah progres `+1` atau mencentang selesai tanpa membuka aplikasi.

### 4.2 Widget 2: Daily Habit Dashboard Widget (`DailyHabitListWidget` — Ukuran Sedang/Besar `4x2` & `4x3`)
- **Fungsi**: Menampilkan ringkasan progres hari ini sekaligus daftar habit harian yang interaktif.
- **Tampilan**:
  - Bagian atas: Header `"Today's Habits"` + badge persentase selesai hari ini (misal `4/6 • 67%`) + ilustrasi/indikator mini.
  - Bagian isi: Daftar bergulir (`LazyColumn` Glance) berisi habit hari ini. Setiap baris memiliki tombol centang / `+1` interaktif yang langsung memperbarui Room Database dan me-refresh tampilan widget seketika.

---

## 5. Batasan Non-Goal (Apa yang TIDAK Dibuat)
Agar tim AI Agent tidak keluar jalur (*scope creep* / halusinasi):
1. **Tidak ada fitur Login, Autentikasi, atau Backend Cloud** — Aplikasi 100% berjalan lokal (*offline-first*).
2. **Tidak ada Dark Mode pada fase MVP ini** — Seluruh fokus visual diarahkan untuk menyempurnakan **Clean Light Mode** agar 100% presisi dengan referensi Dribbble.
3. **Tidak ada fitur Sosial / Leaderboard / Chat**.
4. **Tidak menggunakan library grafik berat atau berbayar** — Seluruh *Circular Arc Gauge*, *Circular Ring Progress*, dan *Smooth Line Chart* digambar secara native menggunakan **Jetpack Compose `Canvas`** agar ringan, mulus, dan sepenuhnya sesuai desain Figma.
