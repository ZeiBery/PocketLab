# 03 — Business Rules

## 1. General Rules
- `BR-GEN-001`: Fitur inti harus dapat dijalankan offline.
- `BR-GEN-002`: Aplikasi tidak mewajibkan akun pengguna.
- `BR-GEN-003`: Setiap kalkulasi harus menjelaskan satuan input dan output.
- `BR-GEN-004`: Jika kalkulasi menggunakan asumsi, asumsi harus ditampilkan atau tersedia dalam penjelasan.

## 2. Calculation Rules
- `BR-CALC-001`: Kalkulasi menggunakan formula fisika/matematika yang sesuai dan konsisten dengan satuan.
- `BR-CALC-002`: Input yang tidak cukup untuk menentukan hasil harus menghasilkan pesan validasi, bukan nilai tebakan.
- `BR-CALC-003`: Pembagian dengan nol, nilai non-finite, atau operasi tidak valid harus ditolak secara aman.
- `BR-CALC-004`: Presisi penuh (`Double`) dipertahankan pada lapisan domain. Jangan membulatkan nilai internal sebelum kalkulasi selesai.
- `BR-CALC-005`: Hasil umum ditampilkan maksimal 4 angka desimal, tanpa trailing zero berlebih.
- `BR-CALC-006`: Biaya dan persentase ditampilkan 2 angka desimal bila sesuai dengan konteks.
- `BR-CALC-007`: Kalkulator harus menyatakan kondisi ideal atau batasan model bila relevan.

## 3. Unit Rules
- `BR-UNIT-001`: Nilai harus dikonversi ke satuan dasar yang konsisten sebelum formula diterapkan, bila diperlukan.
- `BR-UNIT-002`: Konversi suhu harus memperhitungkan offset, bukan hanya faktor skala.
- `BR-UNIT-003`: Satuan output ditampilkan secara eksplisit.
- `BR-UNIT-004`: Aplikasi tidak boleh mencampur satuan yang tidak kompatibel.

## 4. Validation Rules
- `BR-VAL-001`: Input numerik harus dapat diparse dan berada dalam domain kalkulasi.
- `BR-VAL-002`: Field wajib tidak boleh kosong.
- `BR-VAL-003`: Nilai negatif hanya diperbolehkan jika makna fisik atau matematika alat mendukungnya.
- `BR-VAL-004`: Pesan kesalahan harus membantu pengguna memperbaiki input.
- `BR-VAL-005`: Input ekstrem harus ditangani tanpa crash atau freeze.

## 5. History Rules
- `BR-HIST-001`: History disimpan **secara manual** hanya ketika pengguna menekan tombol **Save to History**.
- `BR-HIST-002`: Penyimpanan otomatis bukan bagian dari MVP; toggle untuk mode otomatis hanya dipertimbangkan pada pengembangan lanjutan.
- `BR-HIST-003`: Maksimal 200 entri history disimpan.
- `BR-HIST-004`: Ketika jumlah entri melampaui 200, entri terlama dihapus menggunakan mekanisme FIFO.
- `BR-HIST-005`: History tidak dihapus berdasarkan umur hari pada MVP.
- `BR-HIST-006`: Pengguna dapat menekan **Clear All History**; aplikasi wajib menampilkan dialog konfirmasi.

## 6. Data Management Rules
- `BR-DATA-001`: Data pengguna disimpan secara lokal.
- `BR-DATA-002`: Item history hanya disimpan melalui aksi manual **Save to History**.
- `BR-DATA-003`: Penghapusan data harus meminta konfirmasi bila tindakan sulit dibatalkan.
- `BR-DATA-004`: File backup harus divalidasi sebelum data diimpor.
- `BR-DATA-005`: Format backup menyertakan `schemaVersion` agar kompatibilitas dapat ditangani.
- `BR-DATA-006`: Full backup/restore menggunakan file JSON UTF-8 dengan ukuran maksimum 5 MB.
- `BR-DATA-007`: Ekspor history terpisah tidak tersedia pada MVP; ekspor data pengguna hanya melalui Full Backup.

## 7. Networking Rules
- `BR-NET-001`: IPv4 input harus terdiri dari empat oktet valid (0–255).
- `BR-NET-002`: CIDR IPv4 harus berada pada rentang prefix yang valid (0–32).
- `BR-NET-003`: Output subnet perlu menyertakan network address, broadcast address, subnet mask, dan rentang host bila applicable.
- `BR-NET-004`: Perbedaan konvensi khusus (misalnya subnet /31 atau /32) harus dijelaskan.

## 8. Backup/Restore Rules
- `BR-BACKUP-001`: Backup menggunakan JSON UTF-8 terstruktur dengan `schemaVersion = 1` pada skema MVP.
- `BR-BACKUP-002`: Restore menolak file malformed, ukuran lebih dari 5 MB, atau skema yang tidak didukung.
- `BR-BACKUP-003`: Restore menggunakan strategi **replace seluruh data lokal**; UI menjelaskan bahwa data lokal saat ini akan ditimpa dan meminta konfirmasi eksplisit.
- `BR-BACKUP-004`: Restore dilakukan secara atomik dalam satu transaksi Room (`@Transaction`); jika gagal, semua perubahan di-rollback.
- `BR-BACKUP-005`: Sebelum konfirmasi, UI menampilkan ringkasan jumlah item history dan favorites yang akan dipulihkan.

## 9. Rules Requiring Product Decision
Tidak ada keputusan terbuka untuk history, strategi restore, batas backup, pembulatan, atau format referensi bawaan dalam lingkup keputusan terkunci yang tercantum pada `Product_desission.md`. Keputusan tambahan dapat dicatat pada dokumen keputusan berikutnya.
