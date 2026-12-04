# Tugas Proyek Minggu 5 — Peminjaman Ruang Kelas dan LAB

## Checkpoint Kelompok Minggu 5

1. **`NavHost` dengan 5 Rute Bertipe (`@Serializable`)** — [`RutePeminjaman.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/navigation/RutePeminjaman.kt):
   - `RuteBeranda` (Daftar Peminjaman)
   - `RuteDetail(val id: String)` (Detail Peminjaman membawa `idPeminjaman`)
   - `RuteForm` (Form Pengajuan Peminjaman)
   - `RuteRuangan` (Daftar Ruang Kelas & LAB)
   - `RuteProfil` (Profil Peminjam)
2. **Kartu di Daftar Membuka Detail lewat ViewModel** — Klik kartu di [`PeminjamanListScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/PeminjamanListScreen.kt) mengirim `idPeminjaman` ke `RuteDetail(id)`, lalu [`PeminjamanDetailScreen.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/screen/PeminjamanDetailScreen.kt) memuat datanya sendiri lewat `DetailViewModel` dari [`PeminjamanDataPenyimpanan.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/data/PeminjamanDataPenyimpanan.kt).
3. **Tiga Tab dengan `popUpTo`, `saveState`, dan `restoreState`** — [`TabNavigasi.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/navigation/TabNavigasi.kt) (`Beranda`, `Ruangan`, `Profil`) dan `pindahTab()` di [`App.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/App.kt).
4. **Peta Navigasi & Tangkapan Layar Kelima Layar** — tercantum di bawah ini.

---

## Peta Navigasi Aplikasi

```mermaid
flowchart TD
    APP["App.kt (NavHost + NavigationBar)"]

    B["1. RuteBeranda<br/>PeminjamanListScreen"]
    D["2. RuteDetail(id)<br/>PeminjamanDetailScreen + DetailViewModel"]
    F["3. RuteForm<br/>FormPeminjamanScreen + FormPeminjamanViewModel"]
    R["4. RuteRuangan<br/>RuanganScreen"]
    P["5. RuteProfil<br/>ProfilScreen"]

    APP --> B
    B -- "Klik Kartu (id)" --> D
    D -- "popBackStack()" --> B

    B -- "Klik FAB (+)" --> F
    F -- "Simpan -> navigate(RuteDetail(idBaru))<br/>popUpTo(RuteBeranda)" --> D
    F -- "Kembali -> popBackStack()" --> B

    B <-->|"pindahTab (popUpTo, saveState, restoreState)"| R
    R <-->|"pindahTab (popUpTo, saveState, restoreState)"| P
    B <-->|"pindahTab (popUpTo, saveState, restoreState)"| P
```

---

## Tangkapan Layar Kelima Layar

*(Simpan tangkapan layar ke folder `image/` lalu sematkan untuk 5 layar: Beranda, Detail Peminjaman, Form Peminjaman, Ruangan, dan Profil)*

---

## Fitur Minggu Sebelumnya yang Dibawa

- **Minggu 3:** filter status dan urutan terbaru di atas pada layar Beranda ([`FilterStatus.kt`](./shared/src/commonMain/kotlin/com/example/tugas_minggu2/ui/components/FilterStatus.kt)).
- **Minggu 4:** form dengan `KolomTeks`, `UiState` + `ViewModel`, simpan hanya bila valid (sudah ada di minggu ini).
