# 09 — Release & Deployment

## 1. Build Types
- **Debug:** untuk pengembangan dan pengujian.
- **Release:** build distribusi dengan konfigurasi optimasi dan signing yang sesuai.

## 2. Versioning
Gunakan version name yang mudah dibaca, misalnya `1.0.0`, serta version code integer yang meningkat pada setiap rilis Android.

Skema semver dapat digunakan:
- Major: perubahan besar atau inkompatibel.
- Minor: penambahan fitur.
- Patch: perbaikan bug.

## 3. Build Configuration
Konfigurasi build perlu menetapkan:
- Application ID.
- Minimum SDK dan target SDK.
- Version name/code.
- Signing configuration untuk release.
- Proguard/R8 rules jika minification diaktifkan.

Secret signing tidak boleh disimpan dalam repository publik.

## 4. CI/CD (Proposed)
GitHub Actions dapat digunakan untuk:
- Build APK debug pada push atau pull request.
- Menjalankan unit tests.
- Mengunggah APK sebagai workflow artifact.
- Menyiapkan release saat tag versi dibuat, setelah pipeline tervalidasi.

Workflow otomatis tidak boleh mengklaim build sukses sebelum job selesai dengan status berhasil.

## 5. Distribution
Pilihan distribusi awal:
- APK debug untuk pengujian internal.
- APK release untuk distribusi terbatas.
- Google Play dapat dipertimbangkan setelah kesiapan produk dan pemenuhan kebijakan.

## 6. Release Checklist
- [ ] Unit dan integration tests lulus.
- [ ] Smoke test dilakukan pada perangkat Android.
- [ ] Fitur inti offline telah diuji.
- [ ] Backup/restore diuji.
- [ ] Tidak ada crash blocker.
- [ ] Version name/code diperbarui.
- [ ] Release signing aman.
- [ ] Changelog dibuat.
- [ ] APK dihasilkan dan diverifikasi.
- [ ] Dokumentasi rilis diperbarui.

## 7. Release Notes
Catatan rilis merangkum:
- Fitur baru.
- Perbaikan bug.
- Perubahan yang berdampak pada pengguna.
- Batasan yang masih diketahui.
