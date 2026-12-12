# PocketLab: Your Pocket Engineering Laboratory

[![Android CI & Release](../../actions/workflows/build-and-release.yml/badge.svg)](../../actions/workflows/build-and-release.yml)
![Version](https://img.shields.io/badge/version-v1.2.0-0F2942)
![Build](https://img.shields.io/badge/build-3-00ACC1)
![Platform](https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-100%25-7F52FF)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4)
![Bilingual](https://img.shields.io/badge/language-ID%20%7C%20EN-00ACC1)
![Offline](https://img.shields.io/badge/mode-100%25%20Offline--First-success)

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" alt="PocketLab App Logo" width="180" />
</p>

<p align="center">
  <strong>Calculate. Understand. Learn. Anywhere.</strong><br/>
  Aplikasi Android offline-first untuk kalkulator teknik, konverter satuan, dan pustaka referensi pembelajaran.
</p>

---

## Tentang & Tujuan Repositori

**PocketLab** adalah aplikasi Android **offline-first** yang menggabungkan kalkulator teknik dasar, konverter satuan, serta pustaka referensi dan modul pembelajaran ke dalam satu aplikasi ringan tanpa memerlukan koneksi internet, akun pengguna, maupun server backend.

Repositori ini dibuat untuk membantu:
- **Siswa SMK** (termasuk jurusan Teknik Komputer dan Jaringan / Elektronika) memahami konsep dasar sambil melakukan perhitungan praktis.
- **Mahasiswa bidang teknik** yang membutuhkan alat hitung cepat lengkap dengan rumus dan asumsi perhitungannya.
- **Teknisi pemula, maker, praktisi pengelasan, dan penggemar elektronika** yang memerlukan referensi komponen, kode warna/SMD resistor, kalkulator daya/baterai, alat subnetting IPv4, serta estimator elektroda & kecepatan las di lapangan.

---

## Informasi Versi & Spesifikasi Teknis

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | PocketLab |
| **Versi Saat Ini** | `1.2.0` (`versionCode: 3` — **Build 3 / PocketLab 1.1 Learning & Measurement Upgrade**) |
| **Cakupan Alat** | **23 alat & referensi luring** dalam 6 kategori, **19 panduan Mode Belajar**, **20 formula teknik**, serta **Catatan Pengukuran + Statistik Deskriptif** |
| **Platform** | Android (Minimum SDK 24 / Android 7.0, Target SDK 36) |
| **Bahasa Aplikasi** | Dwibahasa penuh: **Bahasa Indonesia** & **English** (mengikuti sistem atau pilih manual di Pengaturan) |
| **Bahasa Pemrograman** | **Kotlin** (100% Kotlin + Gradle Kotlin DSL `.gradle.kts`) |
| **UI Framework** | **Jetpack Compose** + **Material Design 3** |
| **Arsitektur** | MVVM + Repository Pattern (`Domain` / `Data` / `UI`) |
| **Penyimpanan Lokal** | **Room Database v2** (dengan migrasi `1 → 2` non-destruktif & KSP), **DataStore Preferences**, dan aset JSON offline (`assets/`) |
| **Serialisasi JSON** | **Moshi** (`moshi-kotlin-codegen`) |
| **Izin Perangkat** | **0 izin (`<uses-permission>` kosong)** — tidak mengakses internet, penyimpanan luas, kamera, lokasi, atau kontak |
| **Mode Operasi** | 100% Offline-first (tanpa akun, tanpa iklan, tanpa backend) |

---

## Cara Mengunduh & Menginstal APK

Anda tidak perlu meng-compile kode sendiri untuk menggunakan aplikasi ini. Unduh APK hasil build otomatis **GitHub Actions** melalui halaman **GitHub Releases**:

1. Buka tab **[Releases](../../releases)** pada repositori GitHub ini.
2. Pilih rilis versi terbaru (misalnya **`PocketLab v1.2.0`** untuk **Build 3** atau **`PocketLab v1.1.0`** untuk Build 2).
3. Pada bagian **Assets**, unduh **`PocketLab-v1.2.0-release.apk`** jika tersedia (build rilis non-debuggable yang direkomendasikan), atau **`PocketLab-v1.2.0-debug.apk`**.
4. Buka file `.apk` yang sudah terunduh di ponsel Android Anda.
5. Jika muncul peringatan keamanan Android untuk sumber aplikasi, pilih **Settings** → aktifkan **Allow from this source / Izinkan dari sumber ini**, lalu tekan **Install**.
6. Jika muncul dialog **Google Play Protect** (lihat bagian di bawah), pilih **`Tetap instal`** (*Install anyway*).
7. Setelah terinstal, buka **PocketLab** dan gunakan seluruh fitur secara offline.

> **Catatan:** Jika Anda beralih dari build **Debug APK** ke **Signed Release APK** (atau sebaliknya) dengan kunci penandatangan yang berbeda, hapus instalasi versi lama terlebih dahulu agar tidak ditolak oleh installer Android akibat perbedaan sertifikat (*App not installed*).

---

## Mengatasi Peringatan Google Play Protect (Sideload APK)

Jika saat memasang APK muncul pesan *"Aplikasi diblokir untuk melindungi perangkat Anda — Play Protect belum pernah melihat aplikasi dari developer ini sebelumnya"*:

### 1. Mengapa Peringatan Ini Muncul?
- Pesan tersebut **bukan deteksi malware**, melainkan pemeriksaan reputasi sertifikat pengembang Google Play Protect untuk APK yang diinstal langsung dari luar Google Play Store (*sideloading*).
- Setiap pembaruan besar (seperti penambahan fitur dwibahasa Indonesia/Inggris beserta aset JSON dan kelas lokalisasi baru) menghasilkan **hash APK baru**, sehingga Play Protect melakukan verifikasi ulang terhadap APK dan sertifikat penandatangannya.
- **PocketLab aman digunakan:** Aplikasi ini **100% offline** dan mendeklarasikan **nol `<uses-permission>`** di `AndroidManifest.xml`.

### 2. Solusi Langsung untuk Pengguna
Pastikan file `.apk` diunduh langsung dari halaman **[Releases](../../releases)** resmi repositori ini (dapat diverifikasi melalui `checksums-sha256.txt`), lalu ketuk **`Tetap instal`** (*Install anyway*) pada dialog Play Protect.

### 3. Solusi Build Produksi untuk Pemilik Repositori
Workflow GitHub Actions sudah mendukung build **Signed Release APK** (`debuggable = false`) secara otomatis apabila Anda menyimpan keystore rilis privat di **GitHub Repository Secrets**:

1. Buat keystore rilis privat (cukup sekali dan simpan dengan aman, jangan di-commit ke repo):
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks \
     -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Konversi file keystore menjadi Base64:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
3. Tambahkan 3 secret di **GitHub Repo → Settings → Secrets and variables → Actions**:
   - `RELEASE_KEYSTORE_BASE64`: isi string Base64 dari `my-upload-key.jks`
   - `STORE_PASSWORD`: password keystore Anda
   - `KEY_PASSWORD`: password key alias `upload`
4. Jalankan ulang workflow untuk menghasilkan **`PocketLab-v<versi>-release.apk`** yang ditandatangani secara konsisten dan tidak berstatus `debuggable`.

> **Catatan Penting:** Untuk menghilangkan peringatan *"developer belum dikenal"* secara menyeluruh di semua perangkat Android publik tanpa menekan *Tetap instal*, APK/AAB harus didaftarkan dan didistribusikan melalui **Google Play Console** menggunakan akun pengembang terverifikasi.

---

## Fitur Utama

- **Dwibahasa Penuh (Indonesia & English):** Ganti bahasa kapan saja di halaman **Settings** (Ikuti Sistem / Bahasa Indonesia / English) dengan pemformatan angka sesuai pilihan pengguna.
- **Dashboard & Global Search:** Pintasan kategori toolbox, akses cepat *Favorites*, dan pencarian lokal lintas alat, formula, komponen, modul, serta port jaringan.
- **Electronics Toolbox:** Ohm's Law, Electrical Power, Voltage Divider, Resistor Series & Parallel, LED Resistor (dengan rekomendasi standar E24), Resistor Color Code (4-band & 5-band visual), SMD Resistor Decoder (3-digit, 4-digit, notasi `R`), dan SI Prefix Tool.
- **Electrical Toolbox:** Energy Calculator (`Wh`, `kWh`, `J`), Electricity Cost Calculator, Battery Runtime Estimator (dengan faktor efisiensi & asumsi terbuka), serta Voltage Drop Calculator (Tembaga/Aluminium).
- **Mathematics Toolbox:** Scientific Calculator, Number Base Converter (`BIN`, `OCT`, `DEC`, `HEX`), dan Percentage Calculator.
- **Networking Toolbox:** IPv4 Subnet Calculator (termasuk penjelasan `/31` RFC 3021 dan `/32`), CIDR Converter, Binary Networking Helper, Referensi Model OSI 7-Layer, dan Daftar Port TCP/UDP Umum.
- **Unit Converter:** Konversi Panjang, Massa, Waktu, Suhu (dengan offset skala), Tekanan, dan Besaran Listrik (Kapasitansi, Frekuensi, Induktansi, Muatan).
- **Welding Toolbox (Pengelasan):** *Electrode & Welding Time Estimator* (kebutuhan elektroda teoritis & fisik *ceiling*, sisa pakai di luar *stub end* default `50 mm`, dan estimasi waktu aktif) serta *Welding Travel Speed Calculator* (**Mode A**: kecepatan gerak terukur dalam `mm/s` & `mm/min`; **Mode B**: estimasi waktu aktif dari panjang total & kecepatan gerak). Kalkulator bersifat matematis murni tanpa rekomendasi parameter atau penilaian kualitas las.
- **Engineering Learning Mode (Baru di Build 3):** Tombol **Pelajari / Learn** langsung di dalam kalkulator (dalam sheet modal yang menjaga input & hasil aktif tetap utuh) serta **Mode Belajar** di Pustaka/Beranda berisi ringkasan konsep, kapan digunakan, rumus, definisi variabel, langkah perhitungan, interpretasi hasil, contoh soal ilustratif, kesalahan umum, dan tautan rumus/alat terkait.
- **Measurement Log & Descriptive Statistics (Baru di Build 3):** Pencatatan hasil pengukuran praktik/lab lengkap (CRUD log & baris pengukuran, pencarian berdasarkan judul/objek, pengurutan terbaru/terlama, dialog konfirmasi hapus, dukungan log kosong) beserta statistik deskriptif otomatis (**Count n, Mean, Min, Max, Range**) yang dikelompokkan ketat per pasangan `(parameter, satuan)` tanpa konversi otomatis atau penilaian kualitas.
- **Enhanced Engineering Library (Ditingkatkan di Build 3):** Pustaka Rumus kini mendukung penyaringan **12 Bidang Teknik** (*Mathematics, Mechanical, Welding, Electrical, Electronics, Automotive, Networking, Construction, HVAC, Design, Laboratory, Other*), **Tingkat Kesulitan** (*Beginner / Intermediate / Advanced*), dan **Ketersediaan Kalkulator** (*All / With Calculator / Reference Only*), plus pencarian kata kunci & simbol variabel serta tautan ke Mode Belajar dan rumus terkait.
- **Calculation History & Favorites:** Simpan riwayat secara manual lewat tombol **Save to History** (kapasitas maks. 200 entri dengan mekanisme FIFO, dilengkapi *Clear All History* dengan dialog konfirmasi).
- **Settings & Full Backup/Restore:** Pilihan tema **Light / Dark / System**, pilihan bahasa & format angka, ekspor **Full Backup** ke JSON UTF-8 (`schemaVersion = 2`, maks. 5 MB — mencakup riwayat, favorit, dan catatan pengukuran, tetap mendukung pemulihan cadangan `schemaVersion = 1`) dengan pratinjau dan konfirmasi atomik.

---

## Otomatisasi Build & Release (GitHub Actions)

Repositori ini dilengkapi workflow CI/CD pada `.github/workflows/build-and-release.yml` yang berjalan otomatis saat:
- Ada `push` ke branch `main` / `master` atau tag versi (`v*`, misalnya `v1.2.0`).
- Ada `pull_request` ke `main` / `master` (menjalankan unit test & build artifact).
- Dijalankan secara manual melalui tab **Actions** → **Build APK & GitHub Release** → **Run workflow**.

Alur workflow akan:
1. Menjalankan unit test (`./gradlew :app:testDebugUnitTest`).
2. Mem-build APK Debug (`./gradlew :app:assembleDebug`).
3. Mem-build **Signed Release APK** (`./gradlew :app:assembleRelease`) secara otomatis jika GitHub Secrets (`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) tersedia.
4. Membaca `versionName` dan `versionCode` dari `app/build.gradle.kts`, menghasilkan `checksums-sha256.txt`, dan mempublikasikannya ke **GitHub Releases**.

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

# Build Signed Release APK (setelah menyiapkan my-upload-key.jks dengan alias 'upload')
KEYSTORE_PATH=./my-upload-key.jks STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew :app:assembleRelease
```

Hasil APK lokal berada di `app/build/outputs/apk/debug/app-debug.apk` dan `app/build/outputs/apk/release/app-release.apk`.
