# 05 — Database

## 1. Overview
PocketLab menggunakan penyimpanan lokal untuk data pengguna. **Room** digunakan sebagai database relasional, sedangkan **DataStore** untuk preferensi sederhana. Referensi bawaan aplikasi disimpan sebagai file JSON terstruktur di direktori `assets/` dan dimuat melalui `ReferenceRepository`.

## 2. Data Categories
### App Reference Data
Formula, komponen, modul pembelajaran, referensi OSI, dan port jaringan disimpan sebagai JSON lokal di `assets/`. Item menggunakan ID string yang stabil, misalnya `form_ohms_law`, `comp_resistor`, `mod_dc_basics`, dan `net_tcp_80`. Referensi bersifat read-only pada MVP.

### User Data
Calculation history dan favorites disimpan di Room. Preferensi sederhana seperti tema disimpan di DataStore.

## 3. Proposed Room Entities
### CalculationHistory
- `id`: primary key.
- `toolId`: identifier alat.
- `toolName`: nama tampilan alat pada saat kalkulasi.
- `inputData`: JSON string terstruktur berupa daftar objek dengan `label`, `value`, `unit`.
- `resultData`: JSON string terstruktur berupa daftar objek dengan `label`, `value`, `unit`.
- `createdAt`: timestamp epoch milliseconds.
- `notes`: nullable/opsional.

Contoh bentuk konseptual `inputData`:
`[{"label":"Current (I)","value":"2","unit":"A"},{"label":"Resistance (R)","value":"5","unit":"Ω"}]`

Contoh bentuk konseptual `resultData`:
`[{"label":"Voltage (V)","value":"10","unit":"V"}]`

### Favorite
- `id`: primary key.
- `itemType`: jenis item (`tool`, `formula`, `component`, `module`).
- `itemId`: ID string stabil.
- `createdAt`: timestamp epoch milliseconds.

### UserPreference
Preferensi sederhana disimpan menggunakan DataStore, bukan wajib menjadi tabel Room.

## 4. Reference Data Model
Entitas konten dalam file JSON lokal:
- `Formula`: id, title, domain, expression, variable definitions, units, explanation, relatedToolId.
- `Component`: id, name, category, description, keyParameters, usageNotes.
- `LearningModule`: id, title, domain, content, relatedItems.
- `NetworkReference`: id, type, name, description, data.

Data JSON dimuat melalui `ReferenceRepository`. Identifier harus stabil agar favorites tetap merujuk item saat konten diperbarui.

## 5. Relationships
- Favorite menunjuk item referensi/tool menggunakan pasangan `itemType` + `itemId`.
- CalculationHistory mengacu pada `toolId`, dan tetap menyimpan `toolName` agar histori terbaca jika label berubah.
- Reference data dapat menunjuk alat terkait melalui identifier string.

## 6. History Retention
- Maksimum 200 entri.
- Ketika batas terlampaui, entri terlama dihapus dengan FIFO.
- Tidak ada penghapusan otomatis berdasarkan umur hari pada MVP.
- UI menyediakan **Clear All History** dengan dialog konfirmasi.
- History disimpan hanya ketika pengguna menekan **Save to History**.
- Export history terpisah tidak tersedia pada MVP.

## 7. Backup JSON Schema (Version 1)
Full backup menggunakan file `.json` UTF-8 dengan struktur tingkat atas berikut:
- `schemaVersion`: integer, nilai `1`.
- `exportedAt`: timestamp ISO-8601.
- `appVersion`: versi aplikasi saat backup dibuat.
- `history`: array data CalculationHistory.
- `favorites`: array data Favorite.

`inputData` dan `resultData` pada item history adalah JSON string terstruktur berisi objek satuan (`label`, `value`, `unit`). `createdAt` menggunakan epoch milliseconds.

## 8. Restore Validation and Atomicity
- Batas file: maksimum `5 * 1024 * 1024` bytes (5 MB).
- JSON harus valid secara sintaks.
- `schemaVersion` harus merupakan versi yang didukung (`1`).
- Array `history` dan `favorites` wajib tersedia dan valid.
- Restore beroperasi dengan strategi **replace** seluruh data lokal, setelah peringatan dan konfirmasi eksplisit.
- Penghapusan dan penyisipan dijalankan dalam satu transaksi Room (`@Transaction`).
- Jika operasi gagal, transaksi di-rollback agar data lama tetap utuh.

## 9. Migration
- Perubahan schema Room harus disertai migration.
- Migration harus diuji terhadap database versi sebelumnya.
- Jangan menghapus data pengguna tanpa jalur migrasi atau keputusan eksplisit.
- Evolusi format backup dilakukan dengan menaikkan `schemaVersion` dan menyediakan penanganan versi.

## 10. Seed and Asset Data
- Formula, referensi komponen, materi pembelajaran, OSI, dan port disediakan offline melalui JSON di `assets/`.
- File JSON referensi dimuat melalui `ReferenceRepository`.
- ID harus stabil dan unik.
- Pembaruan konten bawaan harus mempertimbangkan favorites yang merujuk ID tersebut.

## 11. JSON Encoding Note
Karena `inputData` dan `resultData` ditetapkan sebagai JSON string di dalam file backup JSON, tanda kutip internal harus di-escape ketika diserialisasi ke JSON luar. Gunakan serializer JSON, bukan concatenation string manual. Ini memastikan file backup tetap valid secara sintaks.
