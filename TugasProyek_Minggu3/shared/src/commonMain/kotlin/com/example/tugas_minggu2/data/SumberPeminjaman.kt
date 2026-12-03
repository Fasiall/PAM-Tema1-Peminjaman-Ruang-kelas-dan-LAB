package com.example.tugas_minggu2.data

import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface SumberPeminjaman {
    fun ambilSemuaPeminjaman(): List<Peminjaman>
    fun pantauStatus(idPeminjaman: String): Flow<Peminjaman>
}

fun StatusPeminjaman.label(): String = when (this) {
    StatusPeminjaman.Diajukan -> "Diajukan"
    StatusPeminjaman.Disetujui -> "Disetujui"
    StatusPeminjaman.Ditolak -> "Ditolak"
}

class SumberPeminjamanPalsu : SumberPeminjaman {
    override fun ambilSemuaPeminjaman(): List<Peminjaman> = listOf(
        Peminjaman("P001", "Ahmad Fauzi", "123140001", "2026-10-24", RuangLab("R01", "Lab Pemrograman 1", 40, "LAB", "PC Core i7, AC"), StatusPeminjaman.Diajukan, "Menunggu konfirmasi admin"),
        Peminjaman("P002", "Siti Aminah", "123140002", "2026-10-25", RuangLab("R02", "Ruang Kuliah A.2.1", 50, "Kelas", "Proyektor, Papan Tulis"), StatusPeminjaman.Disetujui, null),
        Peminjaman("P003", "Budi Santoso", "123140003", "2026-10-26", RuangLab("R03", "Lab Jaringan Komputer", 35, "LAB", "Router Cisco, Switch"), StatusPeminjaman.Ditolak, "Jadwal bentrok dengan perkuliahan"),
        Peminjaman("P004", "Dewi Lestari", "123140004", "2026-10-27", RuangLab("R04", "Ruang Kuliah B.1.2", 45, "Kelas", "AC, Sound System"), StatusPeminjaman.Diajukan, null),
        Peminjaman("P005", "Eko Prasetyo", "123140005", "2026-10-28", RuangLab("R05", "Lab Multimedia", 30, "LAB", "MacBook, Kamera"), StatusPeminjaman.Disetujui, "Disetujui untuk kegiatan praktikum"),
        Peminjaman("P006", "Fitri Handayani", "123140006", "2026-10-29", RuangLab("R06", "Ruang Kuliah C.3.4", 60, "Kelas", "Kapasitas besar"), StatusPeminjaman.Diajukan, null),
        Peminjaman("P007", "Gilang Ramadhan", "123140007", "2026-10-30", RuangLab("R07", "Lab Basis Data", 40, "LAB", "Server lokal, PC"), StatusPeminjaman.Disetujui, null),
        Peminjaman("P008", "Hesti Rahmawati", "123140008", "2026-10-31", RuangLab("R08", "Ruang Kuliah A.1.3", 50, "Kelas", "Standar"), StatusPeminjaman.Ditolak, "Ruangan sedang dalam perbaikan"),
        Peminjaman("P009", "Irfan Hakim", "123140009", "2026-11-01", RuangLab("R09", "Lab Sistem Embedded", 25, "LAB", "Arduino, Sensor Kit"), StatusPeminjaman.Diajukan, null),
        Peminjaman("P010", "Joko Widodo", "123140010", "2026-11-02", RuangLab("R10", "Ruang Sidang Utama", 100, "Kelas", "Full AC, Mic Wireless"), StatusPeminjaman.Disetujui, "Acara seminar resmi")
    )

    override fun pantauStatus(idPeminjaman: String): Flow<Peminjaman> = flow {
        val ruang = RuangLab(
            idRuang = "LAB-01",
            namaRuangan = "Lab Pemrograman Mobile GKU 1",
            kapasitas = 40,
            jenis = "Laboratorium",
            fasilitasDeskripsi = "AC, Proyektor, 40 PC"
        )
        val awal = Peminjaman(
            idPeminjaman = idPeminjaman,
            namaPeminjam = "Gede Valendra",
            nimPeminjam = "124140142",
            tanggalPeminjaman = "2026-03-10",
            ruangLab = ruang,
            status = StatusPeminjaman.Diajukan,
            catatanAdmin = null
        )

        emit(awal)
        delay(500)
        emit(
            awal.copy(
                status = StatusPeminjaman.Disetujui,
                catatanAdmin = "Disetujui, ambil kunci di ruang teknisi"
            )
        )
        delay(500)
        emit(
            awal.copy(
                status = StatusPeminjaman.Ditolak,
                catatanAdmin = "Dibatalkan karena ada jadwal praktikum mendadak"
            )
        )
    }
}
