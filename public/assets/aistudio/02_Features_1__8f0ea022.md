# 02 — Features

## 1. Dashboard
### Tujuan
Menjadi titik masuk ke alat dan referensi yang sering digunakan.

### Isi
- Shortcut ke kategori toolbox.
- Akses fitur favorit.
- Akses pencarian global.
- Ringkasan atau rekomendasi penggunaan fitur (tanpa personalisasi berbasis server).

## 2. Electronics Toolbox
### 2.1 Ohm’s Law Calculator
Menghitung tegangan (`V`), arus (`I`), atau resistansi (`R`) berdasarkan dua nilai yang diketahui.

### 2.2 Electrical Power Calculator
Menghitung daya (`P`) dengan relasi tegangan, arus, dan resistansi.

### 2.3 Voltage Divider
Menghitung tegangan keluaran pembagi tegangan resistif.

### 2.4 Resistor Calculator
- Rangkaian resistor seri.
- Rangkaian resistor paralel.

### 2.5 LED Resistor Calculator
Menghitung resistansi pembatas LED berdasarkan tegangan sumber, tegangan maju LED, dan arus target.

### 2.6 Resistor Color Code
Mendukung resistor 4-band dan 5-band; menampilkan nilai resistansi dan toleransi.

### 2.7 SMD Resistor Decoder
Mendukung notasi 3 digit, 4 digit, dan notasi `R` sebagai penanda desimal.

### 2.8 SI Prefix Tool
Mengubah nilai dengan prefiks SI, misalnya milli, micro, kilo, dan mega.

## 3. Electrical Toolbox
- **Energy Calculator:** menghitung energi berdasarkan daya dan durasi.
- **Electricity Cost Calculator:** memperkirakan biaya berdasarkan konsumsi energi dan tarif yang dimasukkan.
- **Battery Runtime Estimator:** estimasi waktu pakai baterai berdasarkan kapasitas dan beban; asumsi harus ditampilkan.
- **Voltage Drop Calculator:** menghitung estimasi jatuh tegangan berdasarkan parameter yang dimasukkan.

## 4. Mathematics Toolbox
- Kalkulator ilmiah dasar.
- Konverter basis bilangan (binary, octal, decimal, hexadecimal).
- Kalkulator persentase.

## 5. Networking Toolbox
- IPv4 subnet calculator.
- CIDR converter.
- Binary networking helper.
- Referensi model OSI.
- Referensi port jaringan umum.

## 6. Unit Converter
Kategori satuan:
- Panjang.
- Massa.
- Waktu.
- Suhu.
- Tekanan.
- Besaran listrik.

Konverter menampilkan satuan asal, satuan tujuan, dan hasil konversi.

## 7. Formula Library
- Daftar formula yang dikelompokkan berdasarkan bidang.
- Nama formula, rumus, definisi variabel, satuan, dan deskripsi singkat.
- Akses ke kalkulator terkait bila tersedia.

## 8. Component Reference Library
Referensi komponen dasar, misalnya resistor, kapasitor, dioda, LED, transistor, dan komponen relevan lainnya. Setiap entri berisi fungsi, simbol atau deskripsi, parameter utama, serta catatan penggunaan edukatif.

## 9. Learning Modules
Materi ringkas offline yang menjelaskan konsep dasar. Materi disusun per topik dan dapat menghubungkan konsep ke alat kalkulasi terkait.

## 10. Calculation History
- History disimpan secara manual melalui tombol **Save to History**; tidak ada auto-save pada MVP.
- Maksimal 200 entri. Saat batas terlampaui, entri terlama dihapus (FIFO).
- Tidak ada retensi berbasis umur hari.
- Menampilkan input, output, satuan, nama alat, dan waktu kalkulasi.
- Pengguna dapat membuka detail, menghapus entri, atau menekan **Clear All History** dengan dialog konfirmasi.
- Export history terpisah tidak tersedia; data history termasuk pada Full Backup JSON.

## 11. Favorites
Pengguna dapat menandai kalkulator, formula, referensi komponen, atau modul untuk akses cepat.

## 12. Global Search
Pencarian lokal terhadap nama fitur, formula, komponen, modul, dan referensi.

## 13. Full Backup & Restore
- Full Backup mengekspor data pengguna (history dan favorites) ke file `.json` UTF-8 terstruktur.
- Backup menyertakan `schemaVersion = 1`, `exportedAt`, dan `appVersion`.
- Ukuran file maksimal 5 MB.
- Restore memvalidasi ukuran, sintaks JSON, schema version, serta array history/favorites.
- Restore memakai strategi replace seluruh data lokal, setelah ringkasan dan peringatan serta konfirmasi eksplisit pengguna.
- Restore dijalankan atomik dalam satu transaksi Room; kegagalan harus rollback.
- Export history terpisah tidak termasuk MVP.

## 14. Settings
- Tema: Light, Dark, System.
- Pengaturan preferensi dasar.
- Pengelolaan riwayat dan data lokal.
- Informasi aplikasi, versi, serta opsi backup/restore.

## 15. Feature Priority
**MVP core:** kalkulator elektronika, konverter satuan, kalkulator matematika dasar, alat jaringan dasar, formula/reference, history, favorites, search, settings, backup/restore.

Fitur simulasi rangkaian tidak termasuk MVP.
