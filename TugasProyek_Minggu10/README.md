# Tugas Proyek Minggu 10 — Peminjaman Ruang Kelas dan LAB (Koin DI, Unit Test, & Compose UI Test)

Implementasi **Checkpoint Kelompok Minggu 10** untuk aplikasi **Tema 1: Peminjaman Ruang Kelas dan LAB**:

1. **Koin Dependency Injection (`di/ModulAplikasi.kt`)**
   - `modulData(driverFactory, geminiApiKey)`: menyediakan `AppDatabase`, `PeminjamanApi`, `RepositoriPeminjaman` (`SumberPeminjamanOffline`), `HttpClient` (`buatClientGemini()`), dan `AsistenPeminjaman` (`AsistenGeminiPeminjaman` jika API key tersedia, atau `AsistenPeminjamanPalsu`).
   - `modulUi`: mendaftarkan `DaftarPeminjamanViewModel`, `FormPeminjamanViewModel`, `DetailViewModel`, dan `AsistenPeminjamanViewModel`.
   - `App.kt` membungkus UI dengan `KoinApplication`, sementara `PeminjamanListScreen`, `FormBuktiPeminjamanScreen`, dan `PeminjamanDetailScreen` mengambil ViewModel menggunakan `koinViewModel()`.

2. **10 Unit Test `UiState` & `ViewModel` dengan Fake (`ViewModelDanUiStateTest.kt`)**
   - Berjalan lokal tanpa jaringan dan tanpa API key menggunakan `FakeAsistenSukses`, `FakeAsistenGagal`, `FakeAsistenTertunda`, serta `PeminjamanDataPenyimpanan`.
   - Menguji state awal, validasi input kosong, sukses, gagal, `abaikan()`, pencegahan panggilan ganda saat `Memuat`, serta `DetailViewModel` (`Memuat`, `Berhasil`, `Gagal`).

3. **3 Layar Diuji dengan `runComposeUiTest` (`LayarUiTest.kt`)**
   - `PeminjamanListScreen`: menampilkan judul, daftar dari repositori palsu (terbaru di atas), dan aksi klik FAB `+`.
   - `PeminjamanDetailScreen`: menampilkan detail peminjaman `"P001"` dan aksi tombol `Kembali`.
   - `FormBuktiPeminjamanScreen`: menampilkan form, meminta saran AI dengan `AsistenPeminjamanPalsu`, menampilkan `KartuSaranPeminjaman`, dan menyembunyikannya saat `Abaikan` ditekan.


---

## Fitur Minggu Sebelumnya yang Dibawa

- **Minggu 3-5:** filter + urutan, form `KolomTeks` + validasi, `NavHost` lima rute + tiga tab.
- **Minggu 6-7:** data REST, tiga keadaan, SQLDelight offline-first, draf form otomatis (driver desktop berbasis berkas).
- **Minggu 8-9:** foto bukti kamera + alur izin, asisten AI Gemini dengan saran yang bisa diubah/diabaikan.
- Koin kini juga menyediakan database, `RepositoriPeminjaman`, `DaftarPeminjamanViewModel`, dan `FormPeminjamanViewModel`; semua layar mengambil ViewModel dengan `koinViewModel()`.
- Test tambahan [`FormDanDaftarViewModelTest.kt`](./shared/src/commonTest/kotlin/com/example/tugas_minggu2/FormDanDaftarViewModelTest.kt) (4 test) memakai `FakeRepositoriPeminjaman`, tanpa jaringan dan tanpa database.

---

## Perintah Menjalankan Test

Jalankan dari dalam folder `TugasProyek_Minggu10`:

```bash
# Menjalankan seluruh unit test + Compose UI test di target Desktop JVM
./gradlew :shared:desktopTest

# (Opsional) Menjalankan unit test Android host
./gradlew :shared:testAndroidHostTest
```

> Catatan: `LayarUiTest` (Compose UI test) hanya berjalan di `desktopTest`. Di `testAndroidHostTest` ketiganya gagal karena JVM host tidak punya `android.os.Build` (butuh Robolectric/emulator).

---

## Tangkapan Layar `desktopTest` Lulus

> Letakkan tangkapan layar hasil `./gradlew :shared:desktopTest` yang lulus di folder `docs/` dengan nama `desktop_test_lulus.png`:

![Hasil desktopTest Lulus](docs/desktop_test_lulus.png)
