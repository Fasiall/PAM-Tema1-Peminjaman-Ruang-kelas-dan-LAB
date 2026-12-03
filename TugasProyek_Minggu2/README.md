# Tugas Proyek Minggu 2 — Peminjaman Ruang Kelas & LAB

Modul ini berisi implementasi **Checkpoint Kelompok Minggu 2** untuk aplikasi **Peminjaman Ruang Kelas dan LAB** menggunakan Kotlin Multiplatform (KMP).

## Struktur Model & Sumber Data (`commonMain`)

1. **Model (`shared/src/commonMain/kotlin/com/example/tugas_minggu2/model/`)**
   - `Peminjaman.kt`: `data class Peminjaman` (kolom nullable: `catatanAdmin: String?`) dan `sealed class StatusPeminjaman` (`Diajukan`, `Disetujui`, `Ditolak`).
   - `RuangLab.kt`: `data class RuangLab` (kolom nullable: `fasilitasDeskripsi: String?`).
2. **Sumber Data & Flow (`shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/`)**
   - `SumberPeminjaman.kt`: interface `SumberPeminjaman` dan implementasi `SumberPeminjamanPalsu` dengan `delay(500)` dan `Flow<Peminjaman>` yang memancarkan perubahan status menggunakan `copy(status = ...)`.
3. **Test Konsol (`shared/src/androidHostTest/kotlin/com/example/tugas_minggu2/`)**
   - `SumberPeminjamanTest.kt`: mengoleksi `Flow` dari `SumberPeminjamanPalsu`, mencetak setiap perubahan status ke konsol, dan memverifikasi urutan status.

## Cara Menjalankan Test

```bash
./gradlew :shared:testAndroidHostTest
```

## Contoh Keluaran Konsol

```text
=== Simulasi Perubahan Status Peminjaman ===
[PMJ-001] Lab Pemrograman Mobile GKU 1 | Status: Diajukan (Menunggu verifikasi admin) | Catatan: Belum ada catatan admin
[PMJ-001] Lab Pemrograman Mobile GKU 1 | Status: Disetujui | Catatan: Disetujui, ambil kunci di ruang teknisi
[PMJ-001] Lab Pemrograman Mobile GKU 1 | Status: Ditolak | Catatan: Dibatalkan karena ada jadwal praktikum mendadak
```

## Pembagian Kerja (Kelompok T)

| No | Nama | NIM | Pembagian Tugas Minggu 2 |
|:--:|:-----|:---:|:---|
| 1 | **Faisal H. Sinambela** | 124140020 | Koordinasi repositori, setup proyek KMP Minggu 2, dan review kode |
| 2 | **Hafidz Haqiqi** | 124140016 | Pemodelan `data class RuangLab` dan penentuan properti nullable |
| 3 | **Muhammad Rofik Asidiqi** | 124140010 | Pemodelan `data class Peminjaman` dan `sealed class StatusPeminjaman` |
| 4 | **Stevan Immanuel Simbolon** | 124140130 | Implementasi `SumberPeminjaman` & `SumberPeminjamanPalsu` (`delay` + `Flow`) |
| 5 | **Gede Valendra** | 124140142 | Pembuatan unit test konsol (`SumberPeminjamanTest`) dan dokumentasi `README.md` |
