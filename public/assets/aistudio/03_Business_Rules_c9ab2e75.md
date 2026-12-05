# 03 — Business Rules

## 1. General Rules
- `BR-GEN-001`: Fitur inti harus dapat dijalankan offline.
- `BR-GEN-002`: Aplikasi tidak mewajibkan akun pengguna.
- `BR-GEN-003`: Setiap kalkulasi harus menjelaskan satuan input dan output.
- `BR-GEN-004`: Jika kalkulasi menggunakan asumsi, asumsi harus ditampilkan atau tersedia dalam penjelasan.
- `BR-GEN-005`: UI MVP mendukung Bahasa Indonesia (`id`) dan English (`en`).
- `BR-GEN-006`: Preferensi bahasa manual disimpan secara lokal dan mengesampingkan bahasa perangkat.
- `BR-GEN-007`: Jika belum ada preferensi manual, gunakan bahasa perangkat jika `id` atau `en`; fallback adalah Bahasa Indonesia.

## 2. Calculation Rules
- `BR-CALC-001`: Kalkulasi menggunakan formula fisika/matematika yang sesuai dan konsisten dengan satuan.
- `BR-CALC-002`: Input yang tidak cukup untuk menentukan hasil harus menghasilkan pesan validasi, bukan nilai tebakan.
- `BR-CALC-003`: Pembagian dengan nol, nilai non-finite, atau operasi tidak valid harus ditolak secara aman.
- `BR-CALC-004`: Presisi internal dipisahkan dari format pembulatan tampilan.
- `BR-CALC-005`: Hasil pembulatan harus mengikuti aturan yang konsisten dan terdokumentasi.
- `BR-CALC-006`: Kalkulator harus menyatakan kondisi ideal atau batasan model bila relevan.

## 3. Unit Rules
- `BR-UNIT-001`: Nilai harus dikonversi ke satuan dasar yang konsisten sebelum formula diterapkan, bila diperlukan.
- `BR-UNIT-002`: Konversi suhu harus memperhitungkan offset, bukan hanya faktor skala.
- `BR-UNIT-003`: Satuan output ditampilkan secara eksplisit.
- `BR-UNIT-004`: Aplikasi tidak boleh mencampur satuan yang tidak kompatibel.

## 4. Validation Rules
- `BR-VAL-001`: Input numerik harus dapat diparse dan berada dalam domain kalkulasi.
- `BR-VAL-002`: Field wajib tidak boleh kosong.
- `BR-VAL-003`: Nilai negatif hanya diperbolehkan jika makna fisik atau matematika alat mendukungnya.
- `BR-VAL-004`: Pesan kesalahan harus membantu pengguna memperbaiki input dan tersedia dalam Bahasa Indonesia serta English.
- `BR-VAL-005`: Input ekstrem harus ditangani tanpa crash atau freeze.

## 5. Data Management Rules
- `BR-DATA-001`: Data pengguna disimpan secara lokal.
- `BR-DATA-002`: History hanya disimpan ketika pengguna memilih Save to History.
- `BR-DATA-003`: History maksimal 200 entri; entri terlama dihapus otomatis ketika batas terlampaui (FIFO).
- `BR-DATA-004`: Penghapusan data harus meminta konfirmasi bila tindakan sulit dibatalkan.
- `BR-DATA-005`: File backup harus divalidasi sebelum data diimpor.
- `BR-DATA-006`: Format backup menyertakan versi skema agar kompatibilitas dapat ditangani.
- `BR-DATA-007`: Preferensi bahasa tidak mengubah atau menghapus history, favorites, atau data pengguna.

## 6. Networking Rules
- `BR-NET-001`: IPv4 input harus terdiri dari empat oktet valid (0–255).
- `BR-NET-002`: CIDR IPv4 harus berada pada rentang prefix yang valid (0–32).
- `BR-NET-003`: Output subnet perlu menyertakan network address, broadcast address, subnet mask, dan rentang host bila applicable.
- `BR-NET-004`: Perbedaan konvensi khusus (misalnya subnet /31 atau /32) harus dijelaskan.

## 7. Backup/Restore Rules
- `BR-BACKUP-001`: Backup menggunakan JSON UTF-8 dengan schema version.
- `BR-BACKUP-002`: Restore menolak file malformed atau skema yang tidak didukung.
- `BR-BACKUP-003`: UI menjelaskan konsekuensi restore sebelum pengguna mengonfirmasi, menggunakan bahasa aktif.
- `BR-BACKUP-004`: Data tidak boleh diubah sebagian jika proses validasi gagal; gunakan proses atomik.
- `BR-BACKUP-005`: Batas file backup adalah 5 MB.

## 8. Locked Decisions
- Penyimpanan History manual melalui Save to History.
- Restore replace seluruh data lokal setelah konfirmasi.
- History maksimum 200 item dengan FIFO.
- Presisi internal Double; hasil umum maksimal 4 angka desimal, biaya/persentase 2 desimal bila sesuai.
- Backup JSON UTF-8 maksimal 5 MB.
- Reference data disimpan sebagai JSON terstruktur di assets dengan ID stabil.
- InputData dan ResultData history berupa JSON string terstruktur dengan item label, value, unit.
- Export history terpisah tidak tersedia di MVP; full backup/restore JSON menjadi mekanisme ekspor pengguna.
