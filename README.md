# Senyap — Auto Silent & Ring Scheduler

Aplikasi Android untuk menjadwalkan mode **Senyap**, **Getar**, dan **Bunyi** secara otomatis (termasuk jeda istirahat kantor, pengecualian tanggal merah Indonesia, cuti pribadi, interupsi sesi, widget layar utama, dan ikon aplikasi dinamis).

---

## Fitur Utama

- **Kontrol Cepat & Living Acoustic Chronograph Orb**
  - Ketuk *Acoustic Orb* di layar utama untuk beralih cepat antara **Senyap** dan **Bunyi** (interupsi sesi saat ini tanpa mematikan jadwal berikutnya).
  - Animasi gelombang sonar reaktif saat mode *Bunyi/Getar*, berhenti total saat *Senyap*, titik detik yang mengorbit *dial* 36-tick secara real-time, serta efek *shockwave* saat diketuk.
  - Jam digital real-time lengkap hingga detik (`HH:mm:ss`) dengan angka tabular (`tnum`) dan tanggal Indonesia.
  - Pemilih 3-mode (*sliding pill*): **Bunyi**, **Getar**, dan **Senyap**.

- **Feedback Taktil & Audio Saat Klik**
  - Klik **Senyap**: getaran konfirmasi singkat (`VibrationAttributes.USAGE_ALARM`).
  - Klik **Getar**: getaran pulsa ganda.
  - Klik **Bunyi**: memutar nada notifikasi default perangkat dan memulihkan volume dering terakhir.

- **Penjadwalan Otomatis & Template Kantor**
  - Mendukung 3 tipe jadwal: **Rentang (`Silent → Bunyi`)** (termasuk lintas tengah malam seperti `22:00 — 06:00`), **Hanya Silent**, dan **Hanya Bunyi**.
  - **Jeda Istirahat Otomatis**: dalam 1 jadwal rentang (mis. `08:00 — 17:00`), Anda dapat mengatur jam istirahat (`12:00 — 13:00`) agar HP otomatis berdering saat istirahat dan kembali senyap saat masuk kerja.
  - **Template Kantor 1-Klik**: langsung membuat dan mengaktifkan jadwal **Kantor Pagi (`08:00 — 12:00`)** dan **Kantor Siang (`13:00 — 17:00`)** Senin–Jumat.
  - Indikator **progress bar sesi berjalan** di tab *Kontrol* dan badge **`Aktif`** di tab *Jadwal*.
  - Otomatis mendaftarkan ulang seluruh jadwal setelah perangkat *restart* atau ganti zona waktu (`BootReceiver`).

- **Kalender Libur Nasional Indonesia & Mode Cuti**
  - Terintegrasi kalender hari libur nasional Indonesia **2026–2027** (`HolidayCalendar`).
  - Jadwal yang mengaktifkan **Tetap Bunyi saat Tanggal Merah** otomatis dilewati pada hari libur nasional.
  - **Mode Cuti Hari Ini** (1-klik di tab *Kontrol*) serta pemilih tanggal **`+ Cuti`** (*DatePicker*) di tab *Jadwal* untuk menandai cuti pribadi atau cuti bersama mendatang.

- **Senyap Cepat (Quick Timer)**
  - Timer sementara (`15m`, `30m`, `1 Jam`, `2 Jam`) untuk masuk mode *Senyap* dan otomatis kembali *Bunyi* setelah durasi berakhir.

- **Widget Layar Utama 3-Ikon (*Frosted Glass*)**
  - Menampilkan status saat ini dan jadwal terdekat berikutnya.
  - 3 tombol ikon langsung (**Bunyi**, **Getar**, **Senyap**) tanpa teks tombol yang berantakan.
  - Sinkron otomatis dengan perubahan mode dari tombol fisik HP, serta mendukung pemasangan langsung lewat tombol **Widget** di dalam aplikasi.

- **2 Ikon Aplikasi Dinamis & Tema Adaptif Sistem**
  - Ikon launcher otomatis berganti antara **ikon Dering** (3 bar gelombang + titik hijau) dan **ikon Senyap** (garis datar hening + titik oranye) menggunakan `activity-alias`.
  - Tampilan otomatis mengikuti **Light Mode** dan **Dark Mode** sistem HP.

---

## Teknologi & Arsitektur

- **Bahasa**: Kotlin
- **UI**: Jetpack Compose + Material 3 (`minSdk 26`, `targetSdk 34`, `compileSdk 34`)
- **Penjadwalan**: `AlarmManager` (`setExactAndAllowWhileIdle` dengan fallback `setAndAllowWhileIdle`) + `BroadcastReceiver`
- **Kontrol Audio & Haptik**: `AudioManager`, `NotificationManager` (DND Policy), `RingtoneManager`, `Vibrator` / `VibratorManager`
- **Penyimpanan**: `SharedPreferences` + JSON via Gson
- **Unit Test**: JUnit 4

### Struktur Proyek Utama

```text
app/src/main/java/com/risanggalih/senyap/
├── MainActivity.kt                  # Entry point, state refresh, dan receiver sinkronisasi
├── audio/
│   ├── RingerController.kt          # Kontrol Bunyi/Getar/Senyap, volume restore, dan feedback
│   └── LauncherIconManager.kt       # Switcher 2 ikon aplikasi (MainActivitySound / MainActivitySilent)
├── data/
│   └── ScheduleRepository.kt        # Persistensi jadwal, preset, timer cepat, dan tanggal cuti
├── model/
│   └── SilentModels.kt              # Model RingerTarget, ScheduleActionType, dan SilentSchedule
├── scheduler/
│   ├── HolidayCalendar.kt           # Kalender libur nasional Indonesia 2026-2027 & helper tanggal
│   ├── ScheduleTimeCalculator.kt    # Perhitungan trigger berikutnya & sesi aktif berjalan
│   ├── ScheduleAlarmManager.kt      # Penjadwalan dan pembatalan alarm eksak
│   ├── ScheduleAlarmReceiver.kt     # Eksekutor alarm terjadwal (memeriksa libur/cuti)
│   └── BootReceiver.kt              # Penjadwalan ulang setelah reboot / ubah waktu
├── ui/
│   ├── SenyapScreen.kt              # Layar utama 2-tab (Kontrol & Jadwal) + Acoustic Orb
│   ├── ScheduleEditorSheet.kt       # Bottom sheet tambah/edit jadwal
│   └── theme/Theme.kt               # Palet adaptif Light/Dark & tipografi
└── widget/
    └── SenyapWidgetProvider.kt      # Home screen widget 3-ikon & callback pin widget
```

---

## Izin yang Dibutuhkan

- `ACCESS_NOTIFICATION_POLICY` — Diperlukan sistem Android agar aplikasi dan widget dapat mengaktifkan mode **Senyap** (Do Not Disturb).
- `SCHEDULE_EXACT_ALARM` — Agar pergantian jadwal berjalan tepat waktu pada menit yang ditentukan.
- `RECEIVE_BOOT_COMPLETED` — Menjadwalkan ulang alarm aktif setelah HP dinyalakan ulang.
- `MODIFY_AUDIO_SETTINGS` & `VIBRATE` — Mengatur volume dering dan memberikan konfirmasi getar saat tombol ditekan.

---

## Menjalankan & Build

1. **Jalankan Unit Test**
   ```bash
   ./gradlew testDebugUnitTest
   ```
2. **Build APK Debug**
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`.
3. **Install ke Perangkat via ADB**
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
