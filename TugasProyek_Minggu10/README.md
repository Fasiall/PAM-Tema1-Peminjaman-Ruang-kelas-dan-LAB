# Tugas Proyek Minggu 10 — Peminjaman Ruang Kelas dan LAB (Koin DI, Unit Test, & Compose UI Test)

Implementasi **Checkpoint Kelompok Minggu 10** untuk aplikasi **Tema 1: Peminjaman Ruang Kelas dan LAB**:

1. **Koin Dependency Injection (`di/ModulAplikasi.kt`)**
   - `modulData(geminiApiKey)`: menyediakan `PeminjamanDataPenyimpanan`, `HttpClient` (`buatClientGemini()`), dan `AsistenPeminjaman` (`AsistenGeminiPeminjaman` jika API key tersedia, atau `AsistenPeminjamanPalsu`).
   - `modulUi`: mendaftarkan `AsistenPeminjamanViewModel` dan `DetailViewModel`.
   - `App.kt` membungkus UI dengan `KoinApplication`, sementara `FormBuktiPeminjamanScreen` dan `PeminjamanDetailScreen` mengambil ViewModel menggunakan `koinViewModel()`.

2. **10 Unit Test `UiState` & `ViewModel` dengan Fake (`ViewModelDanUiStateTest.kt`)**
   - Berjalan lokal tanpa jaringan dan tanpa API key menggunakan `FakeAsistenSukses`, `FakeAsistenGagal`, `FakeAsistenTertunda`, serta `PeminjamanDataPenyimpanan`.
   - Menguji state awal, validasi input kosong, sukses, gagal, `abaikan()`, pencegahan panggilan ganda saat `Memuat`, serta `DetailViewModel` (`Memuat`, `Berhasil`, `Gagal`).

3. **3 Layar Diuji dengan `runComposeUiTest` (`LayarUiTest.kt`)**
   - `PeminjamanListScreen`: menampilkan judul, daftar ruangan, dan aksi klik FAB `+`.
   - `PeminjamanDetailScreen`: menampilkan detail peminjaman `"P001"` dan aksi tombol `Kembali`.
   - `FormBuktiPeminjamanScreen`: menampilkan form, meminta saran AI dengan `AsistenPeminjamanPalsu`, menampilkan `KartuSaranPeminjaman`, dan menyembunyikannya saat `Abaikan` ditekan.

---

## Perintah Menjalankan Test

Jalankan dari dalam folder `TugasProyek_Minggu10`:

```bash
# Menjalankan seluruh unit test + Compose UI test di target Desktop JVM
./gradlew :shared:desktopTest

# (Opsional) Menjalankan unit test Android host
./gradlew :shared:testAndroidHostTest
```

---

## Tangkapan Layar `desktopTest` Lulus

> Letakkan tangkapan layar hasil `./gradlew :shared:desktopTest` yang lulus di folder `docs/` dengan nama `desktop_test_lulus.png`:

![Hasil desktopTest Lulus](docs/desktop_test_lulus.png)
