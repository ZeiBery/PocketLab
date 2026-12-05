# PocketLab

**Your Pocket Engineering Laboratory** — *Calculate. Understand. Learn. Anywhere.*

[![Android CI & Release](../../actions/workflows/build-and-release.yml/badge.svg)](../../actions/workflows/build-and-release.yml)

---

## Tentang & Tujuan Repositori

**PocketLab** adalah aplikasi Android **offline-first** yang menggabungkan kalkulator teknik dasar, konverter satuan, serta pustaka referensi dan modul pembelajaran ke dalam satu aplikasi ringan tanpa memerlukan koneksi internet, akun pengguna, maupun server backend.

Repositori ini dibuat untuk membantu:
- **Siswa SMK** (termasuk jurusan Teknik Komputer dan Jaringan / Elektronika) memahami konsep dasar sambil melakukan perhitungan praktis.
- **Mahasiswa bidang teknik** yang membutuhkan alat hitung cepat lengkap dengan rumus dan asumsi perhitungannya.
- **Teknisi pemula, maker, dan penggemar elektronika** yang memerlukan referensi komponen, kode warna/SMD resistor, kalkulator daya/baterai, serta alat subnetting IPv4 di lapangan.

---

## Informasi Versi & Spesifikasi Teknis

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | PocketLab |
| **Versi Saat Ini** | `1.0.0` (`versionCode: 1`) |
| **Platform** | Android (Minimum SDK 24 / Android 7.0, Target SDK 36) |
| **Bahasa Pemrograman** | **Kotlin** (100% Kotlin + Gradle Kotlin DSL `.gradle.kts`) |
| **UI Framework** | **Jetpack Compose** + **Material Design 3** |
| **Arsitektur** | MVVM + Repository Pattern (`Domain` / `Data` / `UI`) |
| **Penyimpanan Lokal** | **Room Database** (dengan KSP), **DataStore Preferences**, dan aset JSON offline (`assets/`) |
| **Serialisasi JSON** | **Moshi** (`moshi-kotlin-codegen`) |
| **Mode Operasi** | 100% Offline-first (tanpa akun, tanpa iklan, tanpa backend) |

---

## Cara Mengunduh & Menginstal APK (Tanpa Ribet)

Anda tidak perlu meng-compile kode sendiri untuk mencoba aplikasi ini. Cukup unduh APK Debug hasil build otomatis **GitHub Actions** melalui halaman **GitHub Releases**:

1. Buka tab **[Releases](../../releases)** pada repositori GitHub ini (di sisi kanan halaman repo atau melalui menu Releases).
2. Pilih rilis versi terbaru (misalnya **`PocketLab v1.0.0 (Debug Build)`**).
3. Pada bagian **Assets**, klik dan unduh file **`PocketLab-v1.0.0-debug.apk`**.
4. Buka file `.apk` yang sudah terunduh di ponsel Android Anda.
5. Jika muncul peringatan keamanan Android, pilih **Settings** → aktifkan **Allow from this source / Izinkan dari sumber ini**, lalu tekan **Install**.
6. Setelah terinstal, buka **PocketLab** dan langsung gunakan semua kalkulator serta materi belajar secara offline.

> **Catatan:** Build yang disediakan di Release adalah **Debug APK** untuk pengujian dan penggunaan langsung. Jika sebelumnya Anda pernah menginstal versi debug dengan signature berbeda, hapus instalasi versi lama terlebih dahulu sebelum memasang APK baru.

---

## Fitur Utama MVP

- **Dashboard & Global Search:** Pintasan kategori toolbox, akses cepat *Favorites*, dan pencarian lokal lintas alat, formula, komponen, modul, serta port jaringan.
- **Electronics Toolbox:** Ohm's Law, Electrical Power, Voltage Divider, Resistor Series & Parallel, LED Resistor (dengan rekomendasi standar E24), Resistor Color Code (4-band & 5-band visual), SMD Resistor Decoder (3-digit, 4-digit, notasi `R`), dan SI Prefix Tool.
- **Electrical Toolbox:** Energy Calculator (`Wh`, `kWh`, `J`), Electricity Cost Calculator, Battery Runtime Estimator (dengan faktor efisiensi & asumsi terbuka), serta Voltage Drop Calculator (Tembaga/Aluminium).
- **Mathematics Toolbox:** Scientific Calculator, Number Base Converter (`BIN`, `OCT`, `DEC`, `HEX`), dan Percentage Calculator.
- **Networking Toolbox:** IPv4 Subnet Calculator (termasuk penjelasan `/31` RFC 3021 dan `/32`), CIDR Converter, Binary Networking Helper, Referensi Model OSI 7-Layer, dan Daftar Port TCP/UDP Umum.
- **Unit Converter:** Konversi Panjang, Massa, Waktu, Suhu (dengan offset skala), Tekanan, dan Besaran Listrik (Kapasitansi, Frekuensi, Induktansi, Muatan).
- **Engineering Library:** Kumpulan Formula, Referensi Komponen Elektronika, dan Modul Belajar ringkas offline dengan tautan langsung ke kalkulator terkait.
- **Calculation History & Favorites:** Simpan riwayat secara manual lewat tombol **Save to History** (kapasitas maks. 200 entri dengan mekanisme FIFO, dilengkapi *Clear All History* dengan dialog konfirmasi).
- **Settings & Full Backup/Restore:** Pilihan tema **Light / Dark / System**, ekspor **Full Backup** ke JSON UTF-8 (`schemaVersion = 1`, maks. 5 MB), dan **Restore** atomik dalam transaksi Room dengan pratinjau serta konfirmasi pengguna.

---

## Otomatisasi Build & Release (GitHub Actions)

Repositori ini dilengkapi workflow CI/CD pada `.github/workflows/build-and-release.yml` yang berjalan otomatis saat:
- Ada `push` ke branch `main` / `master` atau tag versi (`v*`, misalnya `v1.0.0`).
- Ada `pull_request` ke `main` / `master` (hanya menjalankan test & build artifact).
- Dijalankan secara manual melalui tab **Actions** → **Build Debug APK & GitHub Release** → **Run workflow**.

Alur workflow akan:
1. Menjalankan unit test (`./gradlew :app:testDebugUnitTest`).
2. Mem-build APK Debug (`./gradlew :app:assembleDebug`).
3. Membaca `versionName` dan `versionCode` dari `app/build.gradle.kts`.
4. Mengunggah `PocketLab-v<versi>-debug.apk` sebagai artifact dan mempublikasikannya ke **GitHub Releases**.

---

## Build Lokal (Untuk Developer)

Persyaratan: **JDK 17/21**, **Android SDK (API 36)**, atau **Android Studio**.

```bash
# Clone repositori
git clone <URL_REPO_GITHUB_ANDA>
cd PocketLab

# Jalankan unit test
./gradlew :app:testDebugUnitTest

# Build APK Debug
./gradlew :app:assembleDebug
```

Hasil APK lokal akan berada di `app/build/outputs/apk/debug/app-debug.apk`.
