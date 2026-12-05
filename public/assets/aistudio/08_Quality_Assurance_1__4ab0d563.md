# 08 — Quality Assurance

## 1. QA Objectives
Memastikan PocketLab menghasilkan kalkulasi benar, menangani input invalid dengan aman, tetap offline, dan memiliki UI yang dapat digunakan pada perangkat Android yang didukung.

## 2. Testing Strategy
### Unit Tests
- Formula kalkulator.
- Konversi satuan.
- Validasi input.
- Parsing subnet/CIDR.
- Serialization dan parsing data history/backup.

### Integration Tests
- Repository dengan Room.
- Penyimpanan dan pembacaan history/favorites.
- Backup dan restore.
- Migration database.

### UI Tests
- Navigasi antar halaman.
- Input kalkulator dan hasil.
- Error state dan empty state.
- Theme switching.
- Backup/restore flow.

### Manual Tests
- Penggunaan tanpa koneksi internet.
- Ukuran layar kecil.
- Font sistem diperbesar.
- Tema terang dan gelap.
- Perilaku saat aplikasi ditutup lalu dibuka kembali.

## 3. Test Case Examples
- `TC-ELC-001`: Ohm’s Law, input I=2 A dan R=5 Ω, hasil V=10 V.
- `TC-ELC-002`: Input tidak lengkap tidak menghasilkan nilai kalkulasi.
- `TC-ELC-003`: Pembagian dengan nol ditolak dengan pesan yang jelas.
- `TC-UNIT-001`: Konversi 1 km menjadi 1000 m.
- `TC-NET-001`: IPv4 dengan oktet di atas 255 ditolak.
- `TC-NET-002`: Prefix CIDR di luar 0–32 ditolak.
- `TC-DATA-001`: History hanya tersimpan setelah pengguna menekan Save to History.
- `TC-DATA-002`: Saat jumlah history melebihi 200, item terlama terhapus (FIFO).
- `TC-DATA-003`: Clear All History menampilkan konfirmasi dan menghapus seluruh history setelah disetujui.
- `TC-BACKUP-001`: Full Backup menghasilkan JSON UTF-8 dengan schemaVersion 1, exportedAt, appVersion, history, dan favorites.
- `TC-BACKUP-002`: File JSON valid dengan schemaVersion 1 dapat dipulihkan.
- `TC-BACKUP-003`: File malformed, schemaVersion tak didukung, atau ukuran lebih dari 5 MB ditolak tanpa mengubah data lokal.
- `TC-BACKUP-004`: Restore replace menampilkan ringkasan jumlah item dan meminta konfirmasi.
- `TC-BACKUP-005`: Kegagalan restore di tengah transaksi melakukan rollback; data lokal sebelumnya tetap utuh.
- `TC-BACKUP-006`: Tidak tersedia flow export history terpisah pada MVP.

## 4. Acceptance Criteria
- `AC-001`: Semua fitur MVP dapat diakses melalui navigasi aplikasi.
- `AC-002`: Kalkulator yang dirilis memiliki unit test untuk formula utama dan edge cases.
- `AC-003`: Input invalid tidak menyebabkan crash.
- `AC-004`: Fungsi inti dapat digunakan tanpa internet.
- `AC-005`: Tema Light, Dark, dan System berfungsi.
- `AC-006`: History dan favorites tersimpan secara lokal.
- `AC-007`: Backup/restore memvalidasi file dan memberikan umpan balik yang jelas.
- `AC-008`: Tidak terdapat blocker atau crash kritis pada pengujian rilis.

## 5. Defect Severity
- **Critical:** crash, kehilangan data, atau hasil kalkulasi berbahaya/keliru secara mendasar.
- **High:** fitur utama tidak dapat digunakan atau kalkulasi penting salah.
- **Medium:** fungsi terganggu tetapi terdapat workaround.
- **Low:** masalah visual atau minor yang tidak menghambat penggunaan.
