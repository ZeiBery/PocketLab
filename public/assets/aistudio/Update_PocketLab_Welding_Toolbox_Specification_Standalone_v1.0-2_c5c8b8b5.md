# PocketLab --- Welding Toolbox

## Dokumen Spesifikasi Fitur Mandiri

**Versi:** 1.0\
**Status:** Spesifikasi mandiri untuk implementasi / pembaruan fitur\
**Platform:** Android native\
**Teknologi yang dituju:** Kotlin, Jetpack Compose, Material 3\
**Mode operasi:** Offline-first

------------------------------------------------------------------------

## 1. Tujuan Dokumen

Dokumen ini adalah spesifikasi mandiri untuk fitur **Welding Toolbox**
pada PocketLab. Dokumen ini menjelaskan ruang lingkup, input, aturan
validasi, rumus, output, perilaku UI, dan kriteria penerimaan fitur.

AI atau pengembang yang menerima dokumen ini harus dapat memahami serta
mengimplementasikan fitur Welding Toolbox berdasarkan dokumen ini saja,
tanpa perlu membaca dokumen PRD PocketLab sebelumnya atau menelusuri
riwayat perubahan.

Dokumen ini tidak menginstruksikan untuk mengubah atau menambahkan isi
ke dokumen PRD lama. Gunakan dokumen ini sebagai sumber spesifikasi
fitur Welding Toolbox yang berdiri sendiri.

## 2. Ringkasan Fitur

Welding Toolbox terdiri dari dua kalkulator:

1.  **Electrode & Welding Time Estimator** --- memperkirakan kebutuhan
    jumlah elektroda dan waktu aktif pengelasan berdasarkan data masukan
    pengguna.
2.  **Welding Travel Speed Calculator** --- menghitung kecepatan gerak
    pengelasan dari data pengukuran, atau memperkirakan waktu aktif
    berdasarkan panjang jalur dan kecepatan yang dimasukkan.

Kalkulator hanya melakukan perhitungan matematis berdasarkan input.
Aplikasi tidak menilai apakah nilai kecepatan, waktu, atau hasil
tersebut sesuai untuk proses, material, posisi, atau prosedur pengelasan
tertentu.

## 3. Ruang Lingkup

### Termasuk

-   Form input untuk kedua kalkulator.
-   Validasi input.
-   Perhitungan hasil.
-   Penyajian hasil dengan satuan yang jelas.
-   Penggunaan tanpa koneksi internet.
-   UI yang mendukung bahasa Indonesia dan Inggris.
-   Input angka dan pemformatan angka sesuai locale aplikasi.

### Tidak termasuk

-   Rekomendasi parameter pengelasan.
-   Penilaian kelayakan atau kualitas hasil pengelasan.
-   Integrasi perangkat keras atau sensor.
-   Penyimpanan otomatis setiap hasil kalkulasi.
-   Sinkronisasi cloud, akun, atau backend.
-   Logika simulasi proses pengelasan.

## 4. Kalkulator A --- Electrode & Welding Time Estimator

### 4.1 Input

  -------------------------------------------------------------------------
  Input         Tipe          Satuan                   Contoh Ketentuan
  ------------- ------------- ------------- ----------------- -------------
  Initial       Desimal       mm                          350 Harus lebih
  electrode                                                   besar dari
  length                                                      stub end

  Time consumed Desimal       detik                        60 Harus lebih
  per electrode                                               besar dari 0

  Weld path     Desimal       mm                          120 Harus lebih
  length per                                                  besar dari 0
  electrode                                                   

  Full weld     Desimal       mm                         1000 Harus lebih
  length                                                      besar dari 0

  Number of     Bilangan      layer                         3 Minimal 1
  layers        bulat                                         

  Stub end      Desimal       mm                           50 Opsional;
                                                              default 50
                                                              mm; tidak
                                                              boleh negatif
  -------------------------------------------------------------------------

### 4.2 Definisi dan rumus

Gunakan perhitungan internal dengan tipe `Double`.

1.  **Usable electrode length**\
    `usableElectrodeLength = initialElectrodeLength - stubEnd`

2.  **Total weld path length across all layers**\
    `totalWeldPathLength = fullWeldLength × numberOfLayers`

3.  **Theoretical electrode quantity**\
    `theoreticalElectrodeQuantity = totalWeldPathLength / weldPathLengthPerElectrode`

4.  **Physical electrode quantity to provide**\
    `physicalElectrodeQuantity = ceil(theoreticalElectrodeQuantity)`

5.  **Estimated leftover usable length**\
    `leftoverProportion = physicalElectrodeQuantity - theoreticalElectrodeQuantity`\
    `estimatedLeftoverLength = leftoverProportion × usableElectrodeLength`

6.  **Estimated active welding time**\
    `estimatedActiveTimeSeconds = theoreticalElectrodeQuantity × timeConsumedPerElectrode`

### 4.3 Output

Tampilkan hasil berikut:

  -----------------------------------------------------------------------
  Output                              Format
  ----------------------------------- -----------------------------------
  Total weld path length              2 angka desimal, mm

  Theoretical electrode quantity      2 angka desimal

  Physical electrode quantity to      Bilangan bulat
  provide                             

  Estimated leftover length           2 angka desimal, mm, atau pesan
                                      tidak ada sisa

  Estimated active welding time       Detik dengan 2 angka desimal

  Estimated active welding time in    Menit dan detik
  readable format                     
  -----------------------------------------------------------------------

Aturan sisa elektroda: - Jika `estimatedLeftoverLength > 0.1 mm`,
tampilkan perkiraan panjang sisa elektroda yang masih dapat digunakan. -
Jika nilainya `≤ 0.1 mm`, tampilkan pesan **"No leftover / exact"** atau
terjemahan lokalnya. - Estimasi sisa tidak memasukkan stub end karena
stub end sudah dikurangkan dari panjang elektroda yang dapat digunakan.

Waktu yang ditampilkan merupakan estimasi waktu aktif berdasarkan rasio
input. Waktu jeda, persiapan, penggantian elektroda, dan aktivitas
non-pengelasan tidak dihitung kecuali telah tercakup dalam nilai input
pengguna.

## 5. Kalkulator B --- Welding Travel Speed Calculator

Kalkulator memiliki dua mode yang dipilih pengguna.

### 5.1 Mode A --- Calculate Measured Travel Speed

#### Input

  Input                       Tipe      Satuan   Ketentuan
  --------------------------- --------- -------- --------------------------
  Measured weld path length   Desimal   mm       Harus lebih besar dari 0
  Active arc-on duration      Desimal   detik    Harus lebih besar dari 0

#### Rumus

-   `travelSpeedMmPerSecond = measuredWeldPathLength / activeArcOnDuration`
-   `travelSpeedMmPerMinute = travelSpeedMmPerSecond × 60`

#### Output

-   Travel speed dalam mm/s, ditampilkan dengan 2 angka desimal.
-   Travel speed dalam mm/min, ditampilkan dengan 2 angka desimal.

Durasi aktif hanya mencakup waktu arc-on yang dimasukkan pengguna. Jeda,
penggantian elektroda, restart, dan persiapan tidak termasuk.

### 5.2 Mode B --- Estimate Active Welding Time

#### Input

  -----------------------------------------------------------------------
  Input             Tipe              Satuan            Ketentuan
  ----------------- ----------------- ----------------- -----------------
  Total weld path   Desimal           mm                Harus lebih besar
  length                                                dari 0; pengguna
                                                        memasukkan total
                                                        panjang semua
                                                        layer

  Travel speed      Desimal           mm/min            Harus lebih besar
                                                        dari 0
  -----------------------------------------------------------------------

#### Rumus

-   `estimatedActiveTimeSeconds = totalWeldPathLength / travelSpeedMmPerMinute × 60`

#### Output

-   Estimasi waktu aktif dalam detik, 2 angka desimal.
-   Estimasi waktu aktif dalam format menit dan detik.

Jika pekerjaan terdiri dari beberapa layer, input panjang total harus
sudah mencakup panjang jalur seluruh layer. Kalkulator tidak menambahkan
jumlah layer secara otomatis dalam Mode B.

## 6. Aturan Validasi

-   Semua input numerik wajib, kecuali `stubEnd`.
-   Input panjang harus lebih besar dari 0, kecuali stub end yang boleh
    bernilai 0.
-   Durasi harus lebih besar dari 0.
-   Travel speed harus lebih besar dari 0.
-   Number of layers harus bilangan bulat minimal 1.
-   Initial electrode length harus lebih besar daripada stub end.
-   Tolak input kosong, bukan numerik, tak hingga, atau NaN.
-   Jangan melakukan kalkulasi jika input tidak valid.
-   Tampilkan pesan validasi yang jelas dan dilokalkan.
-   Jangan mengubah input pengguna secara diam-diam untuk membuatnya
    valid.

## 7. Perilaku UI/UX

-   Sediakan halaman atau bagian **Welding Toolbox** di dalam PocketLab.
-   Tampilkan dua kalkulator sebagai pilihan yang mudah dibedakan.
-   Kalkulator Travel Speed menampilkan pilihan Mode A dan Mode B.
-   Label setiap input harus mencantumkan satuan.
-   Nilai default `Stub end` adalah 50 mm.
-   Hasil ditampilkan dalam bagian hasil yang terpisah dari form input.
-   Pengguna dapat mengubah input dan menghitung ulang.
-   Gunakan tombol aksi yang jelas, misalnya **Calculate**.
-   Layout harus nyaman pada layar Android dan mendukung scrolling.
-   Jangan menampilkan hasil lama seolah-olah merupakan hasil dari input
    yang baru berubah. Hasil diperbarui setelah pengguna menjalankan
    kalkulasi lagi, atau tandai hasil sebagai belum diperbarui.
-   Gunakan format angka sesuai bahasa/locale yang dipilih.
-   Terjemahkan seluruh label, instruksi, pesan validasi, dan label
    hasil ke Bahasa Indonesia dan Inggris.
-   Simbol teknis dan satuan standar (mm, mm/s, mm/min, s) tidak
    diterjemahkan.

## 8. Bahasa

Fitur harus mendukung: - Bahasa Indonesia (`id`) - Bahasa Inggris (`en`)

Ketentuan: - Ikuti preferensi bahasa aplikasi. - Semua teks UI Welding
Toolbox harus tersedia dalam kedua bahasa. - Format angka mengikuti
locale aktif. - Jika string terjemahan tidak tersedia, gunakan Bahasa
Indonesia sebagai fallback.

## 9. Ketentuan Teknis

-   Implementasikan kalkulasi sebagai fungsi/domain logic terpisah dari
    composable UI.
-   Gunakan `Double` untuk kalkulasi internal.
-   Pembulatan hanya diterapkan pada tampilan, bukan pada nilai
    perantara perhitungan.
-   Gunakan fungsi ceiling untuk menentukan jumlah elektroda fisik.
-   Jangan mengandalkan nilai tampilan yang sudah dibulatkan untuk
    kalkulasi lanjutan.
-   Kalkulator harus berfungsi offline dan tidak membutuhkan API atau
    backend.
-   Buat unit test untuk rumus, batas validasi, dan kasus pembulatan.

## 10. Kriteria Penerimaan

### Electrode & Welding Time Estimator

-   [ ] Form memiliki seluruh enam input yang ditentukan.
-   [ ] Stub end default 50 mm dan dapat diubah pengguna.
-   [ ] Total panjang jalur menghitung full weld length × layers.
-   [ ] Jumlah elektroda teoritis ditampilkan dengan 2 angka desimal.
-   [ ] Jumlah elektroda fisik dibulatkan ke atas menjadi bilangan
    bulat.
-   [ ] Estimasi sisa mengikuti ambang 0.1 mm dan tidak memasukkan stub
    end.
-   [ ] Waktu aktif ditampilkan sebagai detik serta menit-detik.
-   [ ] Input tidak valid menghasilkan pesan dan mencegah kalkulasi.

### Welding Travel Speed Calculator

-   [ ] Mode A menghitung mm/s dan mm/min dari panjang dan durasi
    arc-on.
-   [ ] Mode B menghitung detik serta menit-detik dari panjang total dan
    travel speed.
-   [ ] Semua input harus bernilai positif.
-   [ ] Definisi waktu aktif dan pengecualian jeda dijelaskan di UI/help
    text.

### Umum

-   [ ] Seluruh fitur berfungsi tanpa internet.
-   [ ] Bahasa Indonesia dan Inggris tersedia.
-   [ ] Label input, satuan, output, dan pesan validasi konsisten.
-   [ ] Perhitungan menggunakan nilai internal presisi sebelum
    pemformatan.
-   [ ] Tidak ada rekomendasi atau penilaian parameter pengelasan yang
    dihasilkan kalkulator.

## 11. Instruksi Implementasi untuk AI / Pengembang

Implementasikan fitur Welding Toolbox berdasarkan spesifikasi dalam
dokumen ini sebagai unit fitur mandiri. Jangan mengubah fitur PocketLab
lain yang tidak disebutkan di sini. Jangan menganggap ada requirement
tambahan dari dokumen atau percakapan sebelumnya. Jika integrasi
navigasi atau struktur proyek diperlukan, gunakan pola arsitektur yang
sudah ada di proyek, tetapi pertahankan perilaku kalkulator dan aturan
bisnis yang ditetapkan di dokumen ini.

Jika suatu detail implementasi tidak ditentukan, pilih solusi teknis
sederhana yang konsisten dengan Kotlin, Jetpack Compose, Material 3, dan
prinsip offline-first. Jangan mengubah rumus, validasi, atau definisi
output tanpa instruksi eksplisit.
