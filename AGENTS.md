# AGENTS.md — HabitTrackerMobile

Selamat datang di repositori **Habit Tracker (Android Native Kotlin + Jetpack Glance Widget)**.

## 🚨 ATURAN WAJIB SEBELUM MENJALANKAN TUGAS (MANDATORY PRE-FLIGHT CHECK)

Setiap AI Agent (Master Orchestrator, Advisory Sub-Agent, maupun Dev Sub-Agent) **WAJIB** membaca ketiga dokumen Single Source of Truth (SSOT) berikut sebelum memberikan saran, merancang UI, atau menulis satu baris kode pun:

1. **[`docs/AGENT_GUARDRAILS.md`](docs/AGENT_GUARDRAILS.md)** — Konstitusi runtime, struktur tim agent (Master Gemini 4 Argon + Dewan Penasihat + Dev 3.8 Flash), daftar larangan keras, dan protokol anti-halusinasi.
2. **[`docs/PRODUCT_KNOWLEDGE.md`](docs/PRODUCT_KNOWLEDGE.md)** — Spesifikasi fitur produk, estetika desain *Clean Light Mode* (referensi Dribbble Smart Home), rincian 5 layar utama, 2 ukuran Android Widget interaktif, serta sistem pengingat `AlarmManager` + `WorkManager`.
3. **[`docs/DEVELOPMENT_PLAN.md`](docs/DEVELOPMENT_PLAN.md)** — Arsitektur package, kontrak skema Room Database (`HabitEntity`, `HabitLogEntity`), dan urutan tahapan pengembangan Fase 1 hingga Fase 7.

---

## Ringkasan Hierarki Tim Agent

- **Master Orchestrator (`Gemini 4 Argon`)**: Pemimpin orkestrasi, pembuat keputusan akhir, dan pengunci kontrak kerja.
- **Dewan Penasihat (`arch-advisor`, `ui-ux-advisor`, `qa-guard-advisor`)**: Sub-agent *read-only* untuk berdebat, mencari celah arsitektur/UI, dan mengaudit kualitas kode agar tidak melenceng dari SSOT.
- **Eksekutor Dev (`kotlin-dev-agent` — Model `flash`)**: Mengeksekusi penulisan kode per modul secara sekuensial terkontrol sesuai kontrak yang diberikan Master Orchestrator.
