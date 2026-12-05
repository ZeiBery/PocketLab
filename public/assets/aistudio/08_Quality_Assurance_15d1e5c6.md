# 08 — Quality Assurance

## 1. QA Objectives
Memastikan PocketLab menghasilkan kalkulasi benar, menangani input invalid dengan aman, tetap offline, dan memiliki UI yang dapat digunakan pada perangkat Android yang didukung dalam Bahasa Indonesia dan English.

## 2. Testing Strategy
### Unit Tests
- Formula kalkulator.
- Konversi satuan.
- Validasi input.
- Parsing subnet/CIDR.
- Serialization dan parsing data history/backup.
- Locale resolution dan formatter locale-sensitive.

### Integration Tests
- Repository dengan Room.
- Penyimpanan dan pembacaan history/favorites.
- Backup dan restore.
- Migration database.
- Penyimpanan serta pemuatan preferensi bahasa.

### UI Tests
- Navigasi antar halaman.
- Input kalkulator dan hasil.
- Error state dan empty state pada kedua bahasa.
- Language switching dan persistensi setelah aplikasi dibuka ulang.
- Theme switching.
- Backup/restore flow.

### Manual Tests
- Penggunaan tanpa koneksi internet.
- Ukuran layar kecil.
- Font sistem diperbesar.
- Tema terang dan gelap.
- Bahasa Indonesia dan English.
- Perilaku saat aplikasi ditutup lalu dibuka kembali.

## 3. Test Case Examples
- `TC-ELC-001`: Ohm’s Law, input I=2 A dan R=5 Ω, hasil V=10 V.
- `TC-ELC-002`: Input tidak lengkap tidak menghasilkan nilai kalkulasi.
- `TC-ELC-003`: Pembagian dengan nol ditolak dengan pesan yang jelas.
- `TC-UNIT-001`: Konversi 1 km menjadi 1000 m.
- `TC-NET-001`: IPv4 dengan oktet di atas 255 ditolak.
- `TC-NET-002`: Prefix CIDR di luar 0–32 ditolak.
- `TC-DATA-001`: History tersimpan dan tetap tersedia setelah aplikasi dibuka ulang.
- `TC-BACKUP-001`: File JSON valid dapat diproses sesuai alur restore.
- `TC-BACKUP-002`: File malformed ditolak tanpa mengubah data lokal.
- `TC-I18N-001`: Pemilihan English mengubah seluruh string UI yang tercakup ke English.
- `TC-I18N-002`: Pemilihan Bahasa Indonesia mengubah seluruh string UI yang tercakup ke Bahasa Indonesia.
- `TC-I18N-003`: Preferensi bahasa bertahan setelah aplikasi dimulai ulang.
- `TC-I18N-004`: Perubahan bahasa tidak menghapus atau mengubah history dan favorites.
- `TC-I18N-005`: Perangkat dengan locale yang tidak didukung menggunakan fallback Bahasa Indonesia.
- `TC-I18N-006`: Layout tidak mengalami clipping pada string yang lebih panjang di salah satu bahasa.

## 4. Acceptance Criteria
- `AC-001`: Semua fitur MVP dapat diakses melalui navigasi aplikasi.
- `AC-002`: Kalkulator yang dirilis memiliki unit test untuk formula utama dan edge cases.
- `AC-003`: Input invalid tidak menyebabkan crash.
- `AC-004`: Fungsi inti dapat digunakan tanpa internet.
- `AC-005`: Tema Light, Dark, dan System berfungsi.
- `AC-006`: History dan favorites tersimpan secara lokal.
- `AC-007`: Backup/restore memvalidasi file dan memberikan umpan balik yang jelas.
- `AC-008`: Tidak terdapat blocker atau crash kritis pada pengujian rilis.
- `AC-009`: Pengguna dapat memilih Bahasa Indonesia atau English.
- `AC-010`: Bahasa terpilih diterapkan secara konsisten dan dipertahankan setelah aplikasi dibuka kembali.

## 5. Defect Severity
- **Critical:** crash, kehilangan data, atau hasil kalkulasi berbahaya/keliru secara mendasar.
- **High:** fitur utama tidak dapat digunakan atau kalkulasi penting salah.
- **Medium:** fungsi terganggu tetapi terdapat workaround.
- **Low:** masalah visual atau minor yang tidak menghambat penggunaan.
