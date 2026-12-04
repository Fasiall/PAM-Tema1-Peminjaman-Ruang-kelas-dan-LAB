# Tugas Proyek Minggu 8 — Fitur Platform & Izin Kamera (Peminjaman Ruang Kelas dan LAB)

## Checkpoint Kelompok Minggu 8

1. **Fitur Platform via Interface + `expect`/`actual` + Versi Palsu:**
   - Kontrak bersama: [`PengelolaBerkasBukti.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/platform/PengelolaBerkasBukti.kt) & [`StatusIzin.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/platform/StatusIzin.kt).
   - Versi palsu untuk preview & unit test: [`FakePengelolaBerkasBukti.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/platform/FakePengelolaBerkasBukti.kt) + [`FakePengelolaBerkasBuktiTest.kt`](./shared/src/commonTest/kotlin/com/example/tugas_minggu2/FakePengelolaBerkasBuktiTest.kt).
   - `expect`/`actual`: [`TombolBuktiPlatform.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/platform/TombolBuktiPlatform.kt).
2. **Implementasi Multiplatform (Android & iOS):**
   - **Android:** [`TombolBuktiPlatform.android.kt`](./shared/src/androidMain/kotlin/com/example/tugas_minggu2/platform/TombolBuktiPlatform.android.kt) (`RequestPermission`, `TakePicturePreview`, kompresi JPEG 85, `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`) + izin `CAMERA` di [`AndroidManifest.xml`](./androidApp/src/main/AndroidManifest.xml).
   - **iOS:** [`TombolBuktiPlatform.ios.kt`](./shared/src/iosMain/kotlin/com/example/tugas_minggu2/platform/TombolBuktiPlatform.ios.kt) + `NSCameraUsageDescription` di [`Info.plist`](./iosApp/iosApp/Info.plist).
3. **Alur Izin & Aplikasi Tetap Berjalan Saat Ditolak:**
   - Di [`FormBuktiPeminjamanScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/FormBuktiPeminjamanScreen.kt), izin kamera hanya diminta saat tombol **Ambil Foto Bukti** ditekan.
   - Jika izin ditolak, muncul pesan `"Izin kamera ditolak. Tanpa foto bukti, pengajuan tetap bisa dikirim."` beserta tombol **Buka Pengaturan**, dan pengguna tetap bisa menekan **Kirim Pengajuan** tanpa crash.

---

## Dokumentasi Klip / Tangkapan Layar Izin Kamera

### 1. Izin Kamera Diberikan
*(Tambahkan klip/tangkapan layar saat izin diberikan dan foto terlampir di sini)*

### 2. Izin Kamera Ditolak
*(Tambahkan klip/tangkapan layar saat izin ditolak, tombol Buka Pengaturan tampil, dan pengajuan tetap bisa dikirim di sini)*

---

## Fitur Minggu Sebelumnya yang Dibawa

- **Minggu 3-5:** filter + urutan, form `KolomTeks` + validasi, `NavHost` lima rute + tiga tab.
- **Minggu 6:** data REST dengan tiga keadaan dan tombol **Coba lagi**.
- **Minggu 7:** SQLDelight offline-first (`Peminjaman.sq`, `Draf.sq`, driver Android/iOS/desktop) dan draf form otomatis.
- Form bukti kamera sekarang menyatu dengan form draf: nama foto ikut tercatat di catatan pengajuan, dan pengajuan tetap bisa dikirim tanpa foto.
