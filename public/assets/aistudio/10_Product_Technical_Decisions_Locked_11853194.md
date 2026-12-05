# 10 — Product & Technical Decisions (Locked)

Dokumen ini mengunci keputusan produk dan teknis yang sebelumnya berstatus terbuka pada `03_Business_Rules.md` dan `05_Database.md` untuk ruang lingkup **PocketLab MVP**.

---

## 1. Keputusan Aturan Bisnis (`03_Business_Rules.md`)

| ID | Poin Terbuka | Keputusan Final (Locked) | Rasional & Implementasi |
| :--- | :--- | :--- | :--- |
| **DEC-BR-01** | **Penyimpanan History** | **Manual (tombol *Save to History*)**, dengan opsi toggle di *Settings* untuk mode otomatis di pengembangan lanjutan. | Mencegah riwayat penuh oleh hitung-coba atau input sementara yang belum selesai. |
| **DEC-BR-02** | **Strategi Restore Backup** | **Replace seluruh data lokal saat ini** setelah pengguna membaca peringatan konsekuensi dan memberikan konfirmasi eksplisit. | Menghindari konflik duplikasi ID maupun timestamp pada MVP serta menjaga proses pemulihan tetap atomik. |
| **DEC-BR-03** | **Batas Jumlah Entri History** | **Maksimal 200 entri** (mekanisme FIFO: entri terlama dihapus otomatis ketika batas terlampaui). | Menjaga performa query Room, rendering daftar UI, dan ukuran file backup tetap ringan pada perangkat entry-level. |
| **DEC-BR-04** | **Kebijakan Pembulatan** | Simpan presisi penuh (`Double`) di lapisan domain; tampilkan **maksimal 4 angka desimal** untuk hasil umum (tanpa trailing zero berlebih) dan **2 desimal** untuk biaya/persentase bila sesuai. | Memisahkan presisi internal dari tampilan agar kalkulasi berantai tidak mengalami akumulasi galat pembulatan. |
| **DEC-BR-05** | **Format & Batas Ukuran Backup** | Format **`.json` UTF-8** terstruktur dengan field versi skema; **batas ukuran file maksimal 5 MB**. | Memudahkan validasi struktur, mencegah pembekuan UI akibat file terlalu besar, dan mendukung evolusi skema. |

---

## 2. Keputusan Data & Teknis (`05_Database.md`)

| ID | Poin Terbuka | Keputusan Final (Locked) | Rasional & Implementasi |
| :--- | :--- | :--- | :--- |
| **DEC-DB-01** | **Penyimpanan Referensi Bawaan** | Disimpan sebagai **file JSON terstruktur di `assets/`** yang dimuat melalui `ReferenceRepository` dengan ID string stabil (mis. `form_ohms_law`, `comp_resistor`, `mod_dc_basics`, `net_tcp_80`). | Memudahkan pembaruan konten formula, komponen, modul belajar, OSI, dan port tanpa memerlukan migrasi tabel Room setiap kali data referensi bertambah. |
| **DEC-DB-02** | **Struktur Detail `inputData` & `resultData`** | Disimpan sebagai **JSON string terstruktur** yang merepresentasikan daftar objek ber-satuan (`label`, `value`, `unit`). | Fleksibel untuk berbagai jumlah input/output antar kalkulator sekaligus mudah di-parse ulang untuk tampilan detail riwayat. |
| **DEC-DB-03** | **Kebijakan Retensi History** | **Retensi berbasis kapasitas (maks. 200 item)** ditambah tombol *Clear All History* dengan dialog konfirmasi; tanpa penghapusan otomatis berbasis usia hari pada MVP. | Perilaku yang mudah diprediksi oleh pengguna dan tidak menghapus catatan belajar lama ketika aplikasi jarang dibuka. |
| **DEC-DB-04** | **Export History Terpisah** | **Tidak tersedia di MVP**; seluruh ekspor data pengguna dipusatkan pada fitur *Full Backup/Restore* JSON. | Mengurangi duplikasi alur file picker, validasi skema, dan komponen UI pada rilis perdana. |

---

## 3. Spesifikasi Skema Backup JSON (`schemaVersion = 1`)

Untuk memenuhi aturan `BR-DATA-004`, `BR-DATA-005`, dan `BR-BACKUP-001` hingga `BR-BACKUP-004`, berkas backup menggunakan struktur wajib berikut:

```json
{
  "schemaVersion": 1,
  "exportedAt": "2026-12-05T15:00:00Z",
  "appVersion": "1.0.0",
  "history": [
    {
      "id": 1,
      "toolId": "calc_ohms_law",
      "toolName": "Ohm's Law Calculator",
      "inputData": "[{"label":"Current (I)","value":"2","unit":"A"},{"label":"Resistance (R)","value":"5","unit":"Ω"}]",
      "resultData": "[{"label":"Voltage (V)","value":"10","unit":"V"}]",
      "createdAt": 1796482800000,
      "notes": null
    }
  ],
  "favorites": [
    {
      "id": 1,
      "itemType": "tool",
      "itemId": "calc_ohms_law",
      "createdAt": 1796482800000
    }
  ]
}
```

### Aturan Validasi Restore (Atomik)
1. **Validasi Ukuran:** Tolak berkas jika ukuran melebihi `5 MB` (`5 * 1024 * 1024` bytes).
2. **Validasi Sintaks & Skema:** Pastikan JSON valid, memiliki `schemaVersion` yang didukung (`1`), serta memiliki array `history` dan `favorites` yang valid.
3. **Konfirmasi Pengguna:** Tampilkan ringkasan jumlah item yang akan dipulihkan dan peringatan bahwa data lokal saat ini akan ditimpa (*replace*).
4. **Eksekusi Atomik:** Jalankan penghapusan data lama dan penyisipan data baru dalam satu transaksi database Room (`@Transaction`). Jika terjadi kegagalan, seluruh perubahan di-rollback sehingga data lokal tetap utuh.
