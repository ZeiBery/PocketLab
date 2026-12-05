# 07 — Technical Specifications

## 1. Platform
- Native Android.
- Bahasa utama: Kotlin.
- UI: Jetpack Compose.
- Design system: Material 3.
- Minimum SDK: API 26 (Android 8.0) sebagai baseline awal.
- Target SDK: mengikuti persyaratan Android/Google Play yang berlaku saat rilis.

## 2. Proposed Tech Stack
- Kotlin.
- Jetpack Compose + Material 3.
- Navigation Compose.
- MVVM.
- Repository pattern.
- Room untuk data relasional lokal.
- DataStore untuk preferensi.
- Kotlin Coroutines dan Flow.
- KSP untuk pemrosesan annotation bila diperlukan.
- Android resource localization (`res/values/strings.xml` dan `res/values-id/strings.xml`) untuk string UI.

Versi library ditentukan dan dikunci ketika proyek mulai dibangun; versi harus kompatibel satu sama lain.

## 3. Architecture
Rancangan lapisan:
- **UI:** Compose screens, UI state, event handling.
- **ViewModel:** state dan koordinasi logic UI.
- **Domain/Calculation:** formula serta use cases yang dapat diuji terpisah.
- **Data:** repository, Room, DataStore, dan referensi lokal.

Kalkulasi matematis penting tidak boleh tertanam hanya di composable UI.

## 4. Localization Architecture
- Bahasa antarmuka mendukung `id` dan `en`.
- String UI dikelola melalui Android resources, bukan hard-coded pada composables.
- Preferensi bahasa pengguna disimpan secara lokal (DataStore atau mekanisme app locale yang sesuai).
- Locale resolution: preferensi manual; jika tidak ada, bahasa perangkat yang didukung; fallback `id`.
- Konten referensi di assets menggunakan model teks lokal, misalnya field `title_id/title_en`, `description_id/description_en`, atau struktur locale-map yang konsisten.
- Format tanggal, angka, dan desimal mengikuti locale aktif; format teknis tertentu dapat ditetapkan tetap.
- Formula dan simbol SI tidak diterjemahkan.

## 5. Offline Architecture
- Fitur kalkulasi dan konten referensi inti tersedia lokal.
- Aplikasi tidak bergantung pada API eksternal untuk menjalankan MVP.
- Aplikasi tidak memerlukan backend atau login.
- Aset dan data referensi dibundel atau dipasang ke database lokal.

## 6. Calculation Engine
- Formula diletakkan dalam fungsi domain yang terpisah.
- Input/output memakai tipe data dan satuan yang jelas.
- Kalkulasi mengembalikan hasil atau error terdefinisi, bukan crash.
- Unit tests digunakan untuk formula dan edge cases.

## 7. Security and Privacy
- Data history dan favorites tetap lokal.
- Tidak mengumpulkan data pribadi yang tidak dibutuhkan.
- Backup file dapat berisi data pengguna; UI harus memperingatkan pengguna untuk menyimpannya secara aman.
- Permission Android hanya diminta jika benar-benar diperlukan.
- Tidak ada credential atau secret API karena MVP tidak memakai backend.

## 8. Performance
- Operasi database tidak dilakukan di main thread.
- UI menggunakan state yang efisien.
- Pencarian lokal dan daftar besar mempertimbangkan lazy rendering.
- Startup dan kalkulasi sederhana harus terasa responsif pada perangkat kelas menengah dan entry-level.

## 9. Project Structure (Proposal)
```text
app/
  data/
    local/
    repository/
    models/
    localization/
  domain/
    calculator/
    usecase/
    model/
  ui/
    dashboard/
    tools/
    library/
    history/
    settings/
    components/
  navigation/
  core/
    units/
    validation/
```

Struktur final dapat berubah mengikuti ukuran proyek; hindari abstraksi berlebihan untuk MVP.
