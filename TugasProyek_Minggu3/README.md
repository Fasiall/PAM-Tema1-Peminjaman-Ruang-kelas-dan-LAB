# Tugas Proyek Minggu 3 — Peminjaman Ruang Kelas & LAB

Aplikasi Compose Multiplatform (**Kelompok T**) untuk menampilkan daftar peminjaman ruang kelas dan laboratorium menggunakan `LazyColumn`, `sealed class StatusPeminjaman`, pengolahan koleksi (`filter` & `sortedByDescending`), dan `FloatingActionButton`.

## Checklist Checkpoint Kelompok Minggu 3

1. **`LazyColumn` berisi kartu entitas utama + label status dari `sealed class` minggu lalu (minimal 10 data contoh)**
   - Menggunakan sumber data palsu dari minggu 2 (`SumberPeminjamanPalsu.ambilSemuaPeminjaman()`) berisi 10 data peminjaman (`P001`–`P010`).
   - Setiap kartu (`PeminjamanItemCard`) menampilkan nama ruangan, peminjam, NIM, tanggal, catatan admin, dan `StatusLabel` dari `sealed class StatusPeminjaman` (`Diajukan`, `Disetujui`, `Ditolak`).
2. **Filter dan urutan dengan fungsi koleksi**
   - Filter status (`Semua`, `Diajukan`, `Disetujui`, `Ditolak`) menggunakan `.filter { ... }` melalui `FilterChip`.
   - Urutan terbaru di atas menggunakan `.sortedByDescending { it.tanggalPeminjaman }`.
3. **FAB tambah data, tangkapan layar, dan pembagian kerja di README**
   - `FloatingActionButton` dengan ikon tambah (`Icons.Default.Add`) pada `Scaffold` (belum aktif sesuai instruksi minggu 3).

## Tangkapan Layar

> Letakkan hasil tangkapan layar di folder `image/` dengan nama `LayarUtama.png`.

![Tangkapan Layar LayarUtama](image/LayarUtama.png)

## Pembagian Kerja Kelompok

| No | Nama | NIM | Pembagian Tugas Minggu 3 |
|:--:|:-----|:---:|:-------------------------|
| 1 | **Faisal H. Sinambela** | 124140020 | Integrasi `SumberPeminjamanPalsu` & struktur proyek KMP |
| 2 | **Hafidz Haqiqi** | 124140016 | Implementasi `PeminjamanItemCard` & `StatusLabel` |
| 3 | **Muhammad Rofik Asidiqi** | 124140010 | Implementasi `LazyColumn`, `FilterChip` (`filter`), & `sortedByDescending` |
| 4 | **Stevan Immanuel Simbolon** | 124140130 | Implementasi `Scaffold`, `TopAppBar`, & `FloatingActionButton` |
| 5 | **Gede Valendra** | 124140142 | Pengujian tampilan, tangkapan layar, & dokumentasi `README.md` |

## Cara Menjalankan

- **Android**: `./gradlew :androidApp:assembleDebug` atau jalankan konfigurasi `androidApp` di Android Studio.
- **iOS**: buka folder `./iosApp` di Xcode lalu jalankan.
