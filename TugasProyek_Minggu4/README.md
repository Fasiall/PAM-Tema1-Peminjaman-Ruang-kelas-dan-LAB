# Tugas Proyek Minggu 4 — Peminjaman Ruang Kelas dan LAB

## Checkpoint Kelompok Minggu 4

1. **Komponen `KolomTeks` Stateless** — [`KolomTeks.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/components/KolomTeks.kt) dipakai ulang untuk semua kolom input pada [`FormPeminjamanScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/FormPeminjamanScreen.kt) (Nama Peminjam, NIM Peminjam, Nama Ruangan/LAB, Tanggal Peminjaman, Catatan).
2. **`UiState` & `ViewModel` dengan `StateFlow`** — [`FormPeminjamanUiState.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/FormPeminjamanUiState.kt) menyediakan properti terhitung `bisaSimpan` dan validasi tiap kolom; [`FormPeminjamanViewModel.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/viewmodel/FormPeminjamanViewModel.kt) mengelola `StateFlow` dan hanya menyimpan data bila `bisaSimpan` bernilai `true`.
3. **Penyimpanan & Layar Daftar** — [`PenyimpananPeminjaman.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/PenyimpananPeminjaman.kt) menyimpan daftar peminjaman dalam `StateFlow`; data baru yang disimpan dari form langsung tampil di bagian teratas [`PeminjamanListScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/PeminjamanListScreen.kt).

## Tangkapan Layar
*(Tambahkan tangkapan layar aplikasi di folder `image/` lalu sematkan di sini)*

---

## Fitur Minggu Sebelumnya yang Dibawa

- **Minggu 3:** filter status (Semua/Diajukan/Disetujui/Ditolak) dan urutan tanggal terbaru di atas pada layar daftar ([`FilterStatus.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/components/FilterStatus.kt)).
