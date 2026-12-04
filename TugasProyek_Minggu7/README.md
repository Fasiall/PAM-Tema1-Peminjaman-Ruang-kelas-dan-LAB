# Tugas Proyek Minggu 7 — Offline-First dengan SQLDelight & Draf Otomatis

## Tema Proyek
**Peminjaman Ruang Kelas dan LAB**

---

## Checkpoint Kelompok Minggu 7

1. **Skema `.sq` untuk Entitas Utama (`semua`, `byId`, `simpan`, `hapusSemua`):**
   - [`Peminjaman.sq`](./shared/src/commonMain/sqldelight/com/example/tugas_minggu2/database/Peminjaman.sq) — tabel `PeminjamanEntity` lengkap dengan query `semua`, `byId`, `simpan`, dan `hapusSemua`.
   - [`RuangLab.sq`](./shared/src/commonMain/sqldelight/com/example/tugas_minggu2/database/RuangLab.sq) — tabel `RuangLabEntity` dengan query `semua`, `byId`, `simpan`, dan `hapusSemua`.
2. **`expect` dan `actual` `DriverFactory`:**
   - [`DriverFactory.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/local/DriverFactory.kt) (`expect` + `createDatabase`)
   - [`DriverFactory.android.kt`](./shared/src/androidMain/kotlin/com/example/tugas_minggu2/data/local/DriverFactory.android.kt) (`AndroidSqliteDriver`)
   - [`DriverFactory.ios.kt`](./shared/src/iosMain/kotlin/com/example/tugas_minggu2/data/local/DriverFactory.ios.kt) (`NativeSqliteDriver`)
3. **Sumber Offline (`pantauSemua` & `segarkan`):**
   - [`SumberPeminjamanOffline.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/SumberPeminjamanOffline.kt) — layar mengamati database SQLite secara reaktif lewat `pantauSemua()`, sedangkan `segarkan()` mengambil data dari [`PeminjamanApi.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/network/PeminjamanApi.kt) terlebih dahulu lalu menulisnya ke database dalam satu transaksi.
   - [`DaftarPeminjamanViewModel.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/DaftarPeminjamanViewModel.kt) mempertahankan data lokal saat perangkat offline.
4. **Tabel `Draf` Otomatis:**
   - [`Draf.sq`](./shared/src/commonMain/sqldelight/com/example/tugas_minggu2/database/Draf.sq) (`ambil`, `simpan`, `hapus`).
   - [`FormPeminjamanViewModel.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/FormPeminjamanViewModel.kt) & [`FormPeminjamanScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/FormPeminjamanScreen.kt) otomatis menyimpan draf saat mengetik, memuatnya kembali saat form dibuka ulang, dan menghapusnya setelah peminjaman berhasil dikirim.
