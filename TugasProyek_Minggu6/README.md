# Tugas Proyek Minggu 6 — Networking REST API dengan Ktor

## Tema Proyek
**Peminjaman Ruang Kelas dan LAB**

---

## Checkpoint Kelompok Minggu 6

### 1. Server / API yang Dipilih
- **Base URL (satu konstanta di [`ApiConfig.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/network/ApiConfig.kt)):** `https://jsonplaceholder.typicode.com`
- **Format Respons:** `application/json`
- **Endpoint yang Digunakan:**
  - `GET /posts` — Mengambil daftar pengajuan peminjaman
  - `GET /posts/{id}` — Mengambil detail satu peminjaman berdasarkan ID
  - `POST /posts` — Mengirim pengajuan peminjaman baru

### 2. DTO `@Serializable` dan Kelas API (`GET` & `POST`)
- [`PeminjamanDto.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/model/PeminjamanDto.kt) — `PeminjamanDto`, `PeminjamanBaruDto`, dan fungsi konversi `kePeminjaman()`.
- [`Jaringan.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/network/Jaringan.kt) — konfigurasi `HttpClient` (`ContentNegotiation` + `ignoreUnknownKeys = true`, `HttpTimeout` 10 detik, `expectSuccess = true`).
- [`PeminjamanApi.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/network/PeminjamanApi.kt) — fungsi `semua()`, `ambil(id)`, dan `kirim(baru)` menggunakan `ApiConfig.BASE_URL`.
- Izin `android.permission.INTERNET` sudah ditambahkan di [`AndroidManifest.xml`](./androidApp/src/main/AndroidManifest.xml).

### 3. Implementasi `Sumber` dan ViewModel
- [`Sumber.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/Sumber.kt) — interface kontrak `Sumber<T>`.
- [`SumberPeminjamanJaringan.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/SumberPeminjamanJaringan.kt) — implementasi `Sumber<Peminjaman>` yang memanggil `PeminjamanApi`.
- [`PesanError.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/PesanError.kt) — menerjemahkan exception jaringan (`HttpRequestTimeoutException`, `ClientRequestException`, `ServerResponseException`, offline) ke pesan ramah pengguna.
- [`DaftarPeminjamanViewModel.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/DaftarPeminjamanViewModel.kt) — mengelola `StateFlow<DaftarPeminjamanUiState>`, `muat()`, dan `kirimBaru()`.

### 4. Tiga Keadaan Layar (`Memuat`, `Berhasil`, `Gagal`)
Di [`PeminjamanListScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/PeminjamanListScreen.kt):
- **`Memuat`**: menampilkan `CircularProgressIndicator`.
- **`Berhasil`**: menampilkan daftar `PeminjamanItemCard` dari server + FAB `+` untuk `POST` peminjaman baru.
- **`Gagal`**: menampilkan pesan error ramah pengguna dan tombol **`Coba lagi`** (`vm::muat`).

---

## Fitur Minggu Sebelumnya yang Dibawa

- **Minggu 3:** filter status dan urutan terbaru di atas, diterapkan pada data dari REST API.
- **Minggu 4:** form `KolomTeks` + validasi lewat [`FormPeminjamanViewModel.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/FormPeminjamanViewModel.kt); tombol Kirim melakukan `POST` lewat `Sumber`, lalu data baru tampil di daftar.
- **Minggu 5:** `NavHost` dengan lima rute (Beranda, Detail, Form, Ruangan, Profil), kartu membuka detail, tiga tab dengan `popUpTo`, `saveState`, `restoreState`.
