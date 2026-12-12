# PocketLab 1.1 --- Learning & Measurement Upgrade

## Dokumen Spesifikasi Upgrade Mandiri

**Versi dokumen:** 1.0\
**Versi produk target:** PocketLab 1.1\
**Status:** Spesifikasi mandiri untuk implementasi\
**Platform:** Android native\
**Teknologi target:** Kotlin, Jetpack Compose, Material 3\
**Arsitektur operasi:** Offline-first\
**Bahasa UI:** Bahasa Indonesia (`id`) dan English (`en`)

------------------------------------------------------------------------

## 1. Tujuan Dokumen

Dokumen ini menetapkan spesifikasi mandiri untuk upgrade PocketLab 1.1
yang berfokus pada pembelajaran teknik dan pencatatan hasil pengukuran
praktik.

Dokumen ini dapat diberikan langsung kepada AI atau pengembang untuk
memahami dan mengimplementasikan upgrade tanpa harus membaca dokumen PRD
sebelumnya atau riwayat percakapan.

Upgrade terdiri dari tiga area: 1. **Engineering Learning Mode** ---
penjelasan edukatif yang menyertai kalkulator. 2. **Engineering
Measurement Log** --- pencatatan dan analisis dasar hasil pengukuran
praktik. 3. **Formula Library Enhancement** --- peningkatan pencarian
dan penjelajahan formula teknik berdasarkan bidang, tingkat, dan konteks
penggunaan.

Implementasi harus menambahkan kemampuan tersebut tanpa mengubah
perilaku fitur PocketLab lain yang tidak disebutkan dalam dokumen ini.

## 2. Sasaran Pengguna dan Prinsip

### Sasaran pengguna

Pelajar SMK bidang teknik dan teknologi, termasuk: - Teknik Mesin dan
Pemesinan. - Teknik Pengelasan. - Teknik Otomotif. - Teknik
Elektronika. - Teknik Ketenagalistrikan. - Mekatronika dan Otomasi. -
Teknik Komputer dan Jaringan. - Konstruksi dan Bangunan. - Bidang teknik
atau laboratorium lain yang relevan.

### Prinsip

-   Membantu siswa memahami konsep, bukan hanya mendapatkan angka.
-   Mendukung aktivitas belajar dan pencatatan praktik.
-   Konten ringkas, jelas, dan sesuai untuk pemula.
-   Semua fitur bekerja secara offline.
-   Tidak memberikan penilaian keselamatan atau rekomendasi parameter
    kerja profesional.
-   Data pengguna disimpan secara lokal.
-   UI dan konten fitur ini mendukung Bahasa Indonesia dan English.

## 3. Ruang Lingkup

### Termasuk

-   Learning Mode yang dapat dibuka dari kalkulator yang didukung.
-   Halaman detail materi formula.
-   Filter Formula Library.
-   Pembuatan, pembacaan, pengubahan, dan penghapusan catatan
    pengukuran.
-   Tabel data pengukuran per catatan.
-   Statistik deskriptif dasar untuk satu set pengukuran yang
    kompatibel.
-   Penyimpanan offline.
-   Integrasi ke navigasi PocketLab.
-   Dukungan lokalisasi Indonesia dan Inggris.
-   Kriteria penerimaan dan pengujian.

### Tidak termasuk

-   Akun pengguna, sinkronisasi cloud, atau backend.
-   Kolaborasi guru-siswa atau berbagi catatan online.
-   Penilaian otomatis kompetensi siswa.
-   Simulasi proses teknik.
-   Pengambilan data otomatis dari sensor atau perangkat keras.
-   Analisis statistik lanjutan seperti regresi atau inferensi
    statistik.
-   Penyusunan laporan PDF/CSV pada upgrade ini.
-   Pengelolaan proyek siswa lengkap (Project Notebook).
-   Penulisan atau pengubahan materi bawaan oleh pengguna.

# BAGIAN A --- ENGINEERING LEARNING MODE

## 4. Deskripsi

Engineering Learning Mode adalah panel/halaman edukasi yang terhubung
dengan kalkulator. Pengguna dapat membuka mode ini untuk memahami
formula, variabel, dan proses perhitungan yang digunakan kalkulator.

Learning Mode tidak mengubah hasil kalkulator. Ini adalah lapisan
penjelasan untuk pembelajaran.

## 5. Struktur Konten Learning Mode

Setiap materi yang tersedia harus memiliki bagian berikut, jika
relevan: 1. **Concept Overview** --- penjelasan singkat tentang konsep.
2. **When to Use** --- konteks akademik atau situasi umum penggunaan
rumus. 3. **Formula** --- rumus yang digunakan. 4. **Variable
Definitions** --- nama, simbol, arti, dan satuan variabel. 5.
**Calculation Steps** --- urutan langkah perhitungan yang mudah
dipahami. 6. **Result Interpretation** --- penjelasan makna hasil secara
konseptual. 7. **Academic Example** --- contoh soal beserta penyelesaian
edukatif. 8. **Common Mistakes** --- kesalahan pemahaman umum yang
relevan. 9. **Related Tools** --- tautan ke kalkulator terkait yang
tersedia. 10. **Related Formulas** --- tautan ke materi formula lain
yang relevan.

Bagian yang tidak relevan boleh tidak ditampilkan. Jangan tampilkan
section kosong.

## 6. Perilaku Learning Mode

-   Pengguna membuka Learning Mode dari tombol/tautan **Learn** pada
    halaman kalkulator yang didukung.
-   Learning Mode menampilkan materi yang terkait dengan kalkulator atau
    formula tersebut.
-   Navigasi kembali mengembalikan pengguna ke konteks kalkulator
    sebelumnya.
-   Materi dapat dibuka dari Formula Library tanpa harus membuka
    kalkulator terlebih dahulu.
-   Konten tersedia offline dan menggunakan bahasa aktif aplikasi.
-   Contoh angka akademik hanya untuk menjelaskan penggunaan rumus;
    tidak dinyatakan sebagai parameter praktik yang direkomendasikan.
-   Learning Mode tidak mengubah input atau hasil kalkulator yang sedang
    aktif.
-   Jika materi belum tersedia, tampilkan empty state yang menyatakan
    materi belum tersedia, bukan halaman kosong.

## 7. Cakupan Konten Awal

Learning Mode harus memiliki arsitektur yang dapat diperluas. Konten
awal diprioritaskan untuk kalkulator dan formula yang sudah termasuk
dalam PocketLab saat ini, termasuk: - Matematika dasar dan kalkulator
ilmiah dasar. - Konversi satuan. - Formula elektronika dasar. - Formula
jaringan dan sistem bilangan. - Formula Welding Toolbox yang telah
tersedia.

Materi khusus untuk modul jurusan baru seperti machining, automotive,
construction, HVAC, atau agriculture tidak diwajibkan dalam upgrade ini
kecuali kontennya sudah tersedia dalam proyek.

## 8. Model Data Konten Learning Mode

Konten bawaan disimpan sebagai data referensi lokal yang dapat dimuat
offline. Setiap item materi sekurang-kurangnya memiliki:

  -----------------------------------------------------------------------
  Field                   Tipe                    Keterangan
  ----------------------- ----------------------- -----------------------
  `id`                    String                  ID stabil dan unik

  `formulaId`             String                  ID formula terkait

  `toolId`                String nullable         ID kalkulator terkait
                                                  jika tersedia

  `categoryId`            String                  Bidang/kategori teknik

  `difficulty`            Enum                    `beginner`,
                                                  `intermediate`,
                                                  `advanced`

  `titleId` / `titleEn`   String                  Judul Indonesia /
                                                  English

  `conceptId` /           String                  Penjelasan konsep kedua
  `conceptEn`                                     bahasa

  `whenToUseId` /         String nullable         Konteks penggunaan
  `whenToUseEn`                                   kedua bahasa

  `formula`               String                  Representasi formula

  `variables`             Array                   Definisi variabel,
                                                  simbol, dan unit

  `stepsId` / `stepsEn`   Array                   Langkah perhitungan
                                                  kedua bahasa

  `exampleId` /           Object nullable         Contoh akademik kedua
  `exampleEn`                                     bahasa

  `commonMistakesId` /    Array nullable          Kesalahan umum kedua
  `commonMistakesEn`                              bahasa

  `relatedFormulaIds`     Array                   ID formula terkait
  -----------------------------------------------------------------------

ID harus stabil agar tautan dari kalkulator dan Formula Library tidak
rusak saat konten diperbarui.

# BAGIAN B --- ENGINEERING MEASUREMENT LOG

## 9. Deskripsi

Engineering Measurement Log memungkinkan pengguna menyimpan hasil
pengukuran dari kegiatan praktik atau pembelajaran. Satu log dapat
berisi metadata kegiatan dan beberapa baris data pengukuran.

Contoh penggunaan: - Mengarsipkan beberapa pengukuran dimensi benda
kerja. - Mencatat hasil pengamatan pada kegiatan elektronika. -
Menyimpan data pengukuran praktik otomotif. - Mencatat hasil ukur untuk
tugas konstruksi atau laboratorium.

Log merupakan catatan pengguna, bukan sistem validasi kualitas atau
kepatuhan standar.

## 10. Fungsi Utama

Pengguna dapat: - Membuat measurement log baru. - Melihat daftar log
tersimpan. - Membuka detail log. - Mengedit metadata dan baris
pengukuran. - Menambahkan dan menghapus baris pengukuran. - Menghapus
satu log. - Mencari log berdasarkan judul atau nama objek. - Mengurutkan
log berdasarkan tanggal terbaru atau terlama.

## 11. Form Metadata Measurement Log

  ------------------------------------------------------------------------
  Field            Tipe                             Wajib Ketentuan
  ---------------- ---------------- --------------------- ----------------
  Title            String                              Ya Judul catatan,
                                                          tidak boleh
                                                          kosong

  Activity /       String                           Tidak Nama kegiatan
  Practice Name                                           praktik

  Object Name      String                           Tidak Objek yang
                                                          diukur

  Date             Date                                Ya Default tanggal
                                                          lokal saat
                                                          dibuat

  Category / Field String pilihan                   Tidak Kategori teknik
                                                          atau bidang

  Notes            String                           Tidak Catatan bebas
                                                          pengguna
  ------------------------------------------------------------------------

Kategori dapat meliputi bidang teknik umum. Pengguna tidak wajib memilih
jurusan tertentu.

## 12. Baris Data Pengukuran

  ------------------------------------------------------------------------
  Field            Tipe                             Wajib Ketentuan
  ---------------- ---------------- --------------------- ----------------
  Measurement      String                              Ya Nama dimensi,
  Label                                                   titik, atau
                                                          parameter

  Value            Double                              Ya Nilai numerik
                                                          finite

  Unit             String                              Ya Satuan nilai

  Notes            String                           Tidak Catatan opsional
                                                          per baris
  ------------------------------------------------------------------------

Ketentuan: - Baris data dapat ditambah dan dihapus. - Nilai harus berupa
angka finite, bukan NaN atau Infinity. - Satuan dicatat sebagai string
yang dipilih atau dimasukkan pengguna. - Jangan melakukan konversi
satuan otomatis antarbaris yang berbeda. - Statistik hanya dihitung pada
kelompok nilai dengan satuan dan parameter yang sama. - Log dapat
disimpan dengan satu atau lebih baris. - Log kosong harus ditandai
secara jelas.

## 13. Statistik Deskriptif

Untuk kelompok data numerik yang kompatibel dan memiliki satuan yang
sama, aplikasi dapat menghitung: - **Count (n):** jumlah data. -
**Mean:** rata-rata aritmetika. - **Minimum:** nilai terendah. -
**Maximum:** nilai tertinggi. - **Range:** maximum − minimum.

Rumus: - `mean = sum(values) / count` - `range = maximum - minimum`

Aturan: - Statistik hanya tersedia jika terdapat minimal satu nilai
valid. - Semua nilai harus memiliki parameter dan unit yang sama. -
Statistik dihitung dari presisi internal penuh; pembulatan hanya untuk
tampilan. - Statistik bersifat deskriptif, tidak menilai apakah hasil
memenuhi toleransi atau standar. - Jangan menampilkan statistik lintas
satuan atau parameter berbeda.

## 14. Perilaku UI Measurement Log

### Daftar Log

Tampilkan judul, tanggal, nama kegiatan atau objek jika tersedia, dan
jumlah baris pengukuran. Sediakan tombol tambah, pencarian lokal,
pengurutan tanggal, dan empty state informatif.

### Detail Log

Tampilkan metadata, baris pengukuran, catatan, statistik yang tersedia,
serta aksi Edit dan Delete.

### Form Create/Edit

-   Field metadata dan baris pengukuran ditampilkan dengan jelas.
-   Validasi dilakukan pada field terkait.
-   Aksi Save dan Cancel tersedia.
-   Penghapusan log atau baris membutuhkan konfirmasi jika tidak dapat
    dibatalkan.
-   Data tidak boleh hilang saat bahasa atau tema berubah.

## 15. Model Data Measurement Log

Gunakan penyimpanan lokal yang konsisten dengan arsitektur proyek.
Entitas konseptual minimum:

### `MeasurementLog`

  Field            Tipe              Keterangan
  ---------------- ----------------- ------------------
  `id`             String            ID unik
  `title`          String            Judul log
  `activityName`   String nullable   Nama kegiatan
  `objectName`     String nullable   Nama objek
  `date`           Date/time         Tanggal kegiatan
  `categoryId`     String nullable   Kategori bidang
  `notes`          String nullable   Catatan
  `createdAt`      Date/time         Waktu dibuat
  `updatedAt`      Date/time         Waktu diperbarui

### `MeasurementEntry`

  Field         Tipe              Keterangan
  ------------- ----------------- --------------------------
  `id`          String            ID unik
  `logId`       String            Relasi ke MeasurementLog
  `label`       String            Nama pengukuran
  `value`       Double            Nilai pengukuran
  `unit`        String            Satuan
  `notes`       String nullable   Catatan baris
  `sortOrder`   Integer           Urutan tampilan

Kebutuhan persistensi: - Relasi entry ke log harus konsisten. -
Menghapus log harus menghapus entry terkait. - Operasi simpan/update
harus konsisten dan atomik jika melibatkan beberapa entitas. - Data
harus tetap ada setelah aplikasi ditutup dan dibuka kembali.

## 16. Integrasi Backup & Restore

Measurement Log merupakan data pengguna dan harus termasuk dalam full
backup/restore PocketLab setelah upgrade ini.

Ketentuan: - Backup menyertakan seluruh log dan entry terkait. - Restore
mengikuti alur restore data aplikasi yang telah ditetapkan, termasuk
konfirmasi eksplisit dan penggantian data lokal. - Struktur backup
memiliki versi skema yang dapat divalidasi. - Restore tidak boleh
menghasilkan entry tanpa parent log. - Data referensi Learning Mode dan
Formula Library bawaan tidak termasuk data pengguna yang di-backup. -
Perubahan skema backup harus kompatibel atau memiliki penanganan versi
eksplisit. - Batas ukuran backup proyek tetap berlaku kecuali diubah
melalui keputusan produk terpisah.

# BAGIAN C --- FORMULA LIBRARY ENHANCEMENT

## 17. Deskripsi

Formula Library Enhancement meningkatkan kemampuan pengguna dalam
menemukan dan memahami formula yang disediakan PocketLab. Upgrade ini
tidak menggantikan Formula Library yang ada dan tidak mensyaratkan
penambahan semua formula untuk seluruh jurusan.

## 18. Filter dan Penjelajahan

Formula Library harus mendukung: - **Engineering Field:** Mathematics,
Mechanical, Welding, Electrical, Electronics, Automotive, Networking,
Construction, HVAC, Design, Laboratory, Other. - **Difficulty:**
Beginner, Intermediate, Advanced. - **Availability:** formula dengan
kalkulator terkait atau formula referensi saja.

Kategori dapat ditambah di kemudian hari tanpa mengubah struktur dasar
fitur.

## 19. Detail Formula

Setiap item formula menampilkan, jika tersedia: - Nama formula. - Bidang
teknik. - Tingkat kesulitan. - Rumus. - Definisi variabel. - Satuan. -
Penjelasan singkat. - Konteks penggunaan akademik. - Link ke Learning
Mode. - Link ke kalkulator terkait. - Formula terkait.

Jika kalkulator tersedia, sediakan aksi **Open Calculator**. Jika tidak,
formula tetap dapat dibaca sebagai referensi.

## 20. Search Behavior

-   Pencarian berjalan secara lokal/offline.
-   Pengguna dapat mencari nama formula, kata kunci, bidang, simbol,
    atau deskripsi.
-   Pencarian mempertimbangkan konten Bahasa Indonesia dan English.
-   Hasil dapat difilter dan diurutkan secara konsisten.
-   Empty state memberi informasi ketika tidak ada hasil.

## 21. Model Data Formula Library Enhancement

  Field                               Tipe              Keterangan
  ----------------------------------- ----------------- --------------------------------
  `id`                                String            ID stabil
  `categoryId`                        String            Bidang teknik
  `difficulty`                        Enum              Beginner/Intermediate/Advanced
  `titleId` / `titleEn`               String            Nama Indonesia / English
  `keywordsId` / `keywordsEn`         Array             Kata kunci kedua bahasa
  `formula`                           String            Formula teknis
  `variables`                         Array             Definisi variabel dan satuan
  `descriptionId` / `descriptionEn`   String            Deskripsi kedua bahasa
  `learningContentId`                 String nullable   ID Learning Mode terkait
  `calculatorId`                      String nullable   ID kalkulator terkait
  `relatedFormulaIds`                 Array             Formula terkait

Gunakan ID stabil. Data referensi bawaan harus dapat dimuat offline.

# BAGIAN D --- NAVIGASI DAN INTEGRASI

## 22. Entry Points

Tambahkan akses berikut dalam struktur navigasi PocketLab: - **Learn:**
daftar materi Learning Mode dan Formula Library. - **Measurement Log:**
daftar catatan pengukuran. - **Formula Library:** akses filter dan
detail formula.

Integrasi tidak boleh menghapus atau mengubah tujuan navigasi yang telah
ada. Gunakan pola navigasi dan komponen visual proyek yang tersedia.

## 23. Favorites dan Search

-   Formula yang ditandai favorit harus tetap terintegrasi dengan
    mekanisme Favorites aplikasi jika dukungan favorit formula tersedia.
-   Search lokal dapat menemukan judul Learning Mode dan Formula
    Library.
-   Measurement Log memiliki pencarian daftar berdasarkan title dan
    objectName.
-   Jangan memperluas pencarian Measurement Log ke isi seluruh entry
    kecuali diperlukan dan disetujui.

## 24. Localization

Seluruh UI baru mendukung Bahasa Indonesia (`id`) dan English (`en`),
termasuk label, tombol, navigasi, field, pesan validasi, empty state,
dialog, statistik, dan konten Learning Mode serta Formula Library.

Formula matematika, simbol teknik, dan unit standar tidak diterjemahkan.
Format tanggal dan angka mengikuti locale aplikasi.

# BAGIAN E --- ATURAN DAN KETENTUAN TEKNIS

## 25. Validasi Umum

-   String wajib tidak boleh kosong setelah trim.
-   Nilai numerik harus finite.
-   Field tanggal harus memiliki nilai valid.
-   Entry pengukuran harus memiliki label, nilai, dan unit.
-   Statistik hanya dijalankan pada himpunan data kompatibel.
-   Error tampil dekat field terkait.
-   Jangan mengubah input secara diam-diam.
-   Aksi delete membutuhkan konfirmasi yang sesuai.

## 26. Arsitektur

-   Implementasikan domain logic terpisah dari UI Compose.
-   Gunakan repository untuk membaca dan menulis data.
-   Konten referensi bawaan bersifat offline dan menggunakan ID stabil.
-   Measurement Log disimpan secara lokal.
-   Gunakan transaksi untuk operasi data yang membutuhkan konsistensi.
-   Perubahan bahasa tidak boleh menghapus data pengguna.
-   Jangan menambahkan API, backend, atau koneksi internet sebagai
    dependensi fitur.

## 27. Presisi dan Formatting

-   Gunakan `Double` untuk nilai pengukuran dan kalkulasi statistik.
-   Jangan membulatkan nilai perantara.
-   Pemformatan hasil hanya dilakukan di layer tampilan.
-   Format angka mengikuti locale aktif.
-   Satuan ditampilkan bersama nilai.
-   Hindari pemotongan teks atau angka pada layar kecil.

# BAGIAN F --- QUALITY ASSURANCE

## 28. Test Cases: Learning Mode

-   [ ] Learning Mode dapat dibuka dari kalkulator yang didukung.
-   [ ] Materi formula dapat dibuka langsung dari Formula Library.
-   [ ] Materi menampilkan formula dan definisi variabel jika tersedia.
-   [ ] Section konten yang tidak tersedia tidak menampilkan ruang
    kosong.
-   [ ] Navigasi kembali mempertahankan konteks sebelumnya.
-   [ ] Konten tersedia saat perangkat offline.
-   [ ] Perubahan bahasa mengubah teks materi tanpa mengubah formula
    teknis.
-   [ ] Learning Mode tidak mengubah input atau hasil kalkulator.

## 29. Test Cases: Measurement Log

-   [ ] Pengguna dapat membuat log dengan metadata valid.
-   [ ] Pengguna dapat menambahkan beberapa entry pengukuran.
-   [ ] Entry dapat diedit dan dihapus.
-   [ ] Log dapat dibuka kembali setelah aplikasi restart.
-   [ ] Log dapat dicari berdasarkan judul atau nama objek.
-   [ ] Pengurutan tanggal terbaru dan terlama bekerja.
-   [ ] Nilai kosong, NaN, Infinity, atau label/unit kosong ditolak.
-   [ ] Mean, minimum, maximum, dan range dihitung benar.
-   [ ] Statistik tidak menghitung entry berbeda parameter atau unit.
-   [ ] Menghapus log juga menghapus entry terkait.
-   [ ] Dialog konfirmasi tersedia untuk penghapusan yang sesuai.

## 30. Test Cases: Formula Library Enhancement

-   [ ] Filter bidang teknik berfungsi.
-   [ ] Filter tingkat kesulitan berfungsi.
-   [ ] Filter availability kalkulator berfungsi.
-   [ ] Pencarian mencakup nama, kata kunci, simbol, dan deskripsi.
-   [ ] Detail formula menampilkan variabel dan satuan.
-   [ ] Open Calculator hanya tersedia jika calculatorId valid.
-   [ ] Link Learning Mode hanya tersedia jika learningContentId valid.
-   [ ] ID referensi tetap stabil saat konten diperbarui.
-   [ ] UI tersedia dalam Bahasa Indonesia dan English.

## 31. Test Cases: Integrasi

-   [ ] Fitur baru tidak merusak kalkulator dan halaman yang telah ada.
-   [ ] Measurement Log termasuk dalam full backup.
-   [ ] Restore memvalidasi versi dan relasi log-entry.
-   [ ] Restore gagal tidak meninggalkan data setengah terpasang.
-   [ ] Favorites dan history yang sudah ada tetap dipertahankan sesuai
    alur aplikasi.
-   [ ] Semua fitur baru berjalan offline.
-   [ ] UI mendukung layar kecil dan scrolling.
-   [ ] Aksesibilitas dasar: label, kontras, target sentuh, dan ukuran
    teks.

# BAGIAN G --- KRITERIA PENERIMAAN DAN INSTRUKSI IMPLEMENTASI

## 32. Acceptance Criteria

Upgrade PocketLab 1.1 dianggap selesai jika: 1. Learning Mode tersedia
dari kalkulator yang memiliki materi dan dari Formula Library. 2. Materi
menjelaskan konsep, formula, variabel, dan langkah perhitungan sesuai
konten yang tersedia. 3. Measurement Log memungkinkan pengguna menyimpan
dan mengelola log berisi banyak entry. 4. Statistik deskriptif dasar
menghitung data kompatibel dengan benar. 5. Formula Library dapat
difilter berdasarkan bidang, tingkat kesulitan, dan ketersediaan
kalkulator. 6. Formula detail menyediakan akses ke materi belajar atau
kalkulator terkait jika tersedia. 7. Data Measurement Log tersimpan
lokal dan termasuk full backup/restore. 8. Semua UI fitur baru mendukung
Bahasa Indonesia dan English. 9. Fitur bekerja offline. 10. Tidak ada
perubahan tidak terkait pada fitur PocketLab lainnya.

## 33. Instruksi untuk AI / Pengembang

Implementasikan **PocketLab 1.1 --- Learning & Measurement Upgrade**
berdasarkan dokumen ini sebagai spesifikasi mandiri.

-   Perlakukan dokumen ini sebagai sumber kebutuhan upgrade yang lengkap
    untuk tiga area yang dijelaskan.
-   Jangan mengubah fitur PocketLab lain yang tidak disebutkan.
-   Jangan menghapus atau mengganti fitur yang telah tersedia.
-   Gunakan arsitektur, pola navigasi, dan komponen UI yang sudah ada di
    proyek sebagai konteks integrasi, tanpa mengharuskan pembaca
    menelusuri PRD lama untuk memahami requirement fitur ini.
-   Pertahankan offline-first dan dukungan Bahasa Indonesia-English.
-   Pastikan Measurement Log ikut dalam full backup/restore dan lakukan
    penanganan versi skema secara eksplisit.
-   Jangan menambahkan ekspor PDF/CSV, Project Notebook, modul jurusan
    baru, atau fitur simulasi dalam upgrade ini.
-   Jika detail teknis kecil tidak ditentukan, pilih implementasi
    sederhana yang konsisten dengan Kotlin, Jetpack Compose, Material 3,
    dan penyimpanan lokal.
-   Jangan mengubah formula, aturan validasi, atau acceptance criteria
    tanpa instruksi eksplisit.

**Deliverable implementasi:** Learning Mode, Measurement Log, Formula
Library Enhancement, integrasi navigasi, penyimpanan lokal, lokalisasi,
dan unit/UI tests terkait.
