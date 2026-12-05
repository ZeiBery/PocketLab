# 04 — Workflows

## 1. Application Startup
1. Pengguna membuka PocketLab.
2. Aplikasi memuat preferensi tema dan bahasa serta data lokal yang diperlukan.
3. Bahasa ditentukan berdasarkan preferensi manual pengguna; jika belum ada, gunakan bahasa perangkat yang didukung (`id` atau `en`), dengan Bahasa Indonesia sebagai fallback.
4. Dashboard ditampilkan dalam bahasa terpilih.
5. Jika terjadi kegagalan memuat data, aplikasi menampilkan keadaan error yang dapat dipulihkan dalam bahasa aktif.

## 2. Language Selection Workflow
1. Pengguna membuka Settings.
2. Pengguna memilih bagian Language/Bahasa.
3. Aplikasi menampilkan pilihan Bahasa Indonesia dan English (opsi System dapat disediakan).
4. Pengguna memilih bahasa.
5. Preferensi disimpan secara lokal.
6. UI, navigasi, dialog, pesan, dan konten teks lokal diperbarui tanpa mengubah history atau favorites.

## 3. Navigation Workflow
1. Pengguna membuka Dashboard.
2. Pengguna memilih kategori atau menggunakan pencarian.
3. Pengguna membuka alat atau referensi.
4. Pengguna dapat kembali ke halaman sebelumnya tanpa kehilangan input yang masih relevan, sesuai perilaku screen.

Struktur navigasi final harus ditentukan pada dokumen UI/UX.

## 4. Calculator Workflow
1. Pengguna memilih kalkulator.
2. Aplikasi menampilkan field input beserta label dan satuan.
3. Pengguna memasukkan nilai.
4. Aplikasi memvalidasi input.
5. Jika valid, aplikasi menghitung dan menampilkan hasil.
6. Aplikasi menampilkan formula atau penjelasan yang relevan.
7. Pengguna dapat menghapus input, mengubah nilai, menandai alat sebagai favorit, atau menyimpan kalkulasi ke history bila didukung.

## 5. History Workflow
1. Pengguna menekan **Save to History** setelah kalkulasi.
2. Aplikasi menyimpan entri sesuai aturan retensi.
3. Pengguna membuka halaman History.
4. Entri ditampilkan dengan nama alat, ringkasan hasil, dan waktu.
5. Pengguna membuka detail atau menghapus entri.

## 6. Search Workflow
1. Pengguna memasukkan kata kunci.
2. Sistem mencari pada indeks lokal untuk teks yang tersedia.
3. Hasil dikelompokkan atau diberi label tipe konten.
4. Pengguna memilih hasil untuk membuka konten terkait.
5. Jika tidak ada hasil, aplikasi menampilkan empty state yang informatif.

## 7. Favorites Workflow
1. Pengguna menekan aksi Favorite pada item.
2. Item ditambahkan ke daftar favorit.
3. Pengguna dapat membuka item dari Dashboard atau halaman Favorites.
4. Pengguna dapat menghapus penanda favorit kapan saja.

## 8. Backup Workflow
1. Pengguna memilih Backup.
2. Aplikasi menyiapkan data pengguna yang termasuk dalam backup.
3. Aplikasi menghasilkan file JSON.
4. Pengguna memilih lokasi atau metode penyimpanan melalui mekanisme Android yang sesuai.
5. Aplikasi memberi status berhasil atau gagal dalam bahasa aktif.

## 9. Restore Workflow
1. Pengguna memilih file backup.
2. Aplikasi membaca dan memvalidasi struktur serta versi file.
3. Aplikasi menampilkan ringkasan dan konsekuensi restore dalam bahasa aktif.
4. Pengguna mengonfirmasi.
5. Data dipulihkan dengan strategi replace secara atomik.
6. Aplikasi menampilkan status dan memperbarui UI.

## 10. Error and Empty States
Setiap workflow perlu mempertimbangkan:
- Input tidak valid.
- Hasil pencarian kosong.
- Data belum tersedia.
- File backup rusak atau tidak kompatibel.
- Kegagalan baca/tulis.
- Pembatalan aksi oleh pengguna.

Semua pesan tersebut harus tersedia dalam Bahasa Indonesia dan English.
