package com.example.tugas_minggu2.data

import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface SumberPeminjaman {
    fun pantauStatus(idPeminjaman: String): Flow<Peminjaman>
}

fun StatusPeminjaman.label(): String = when (this) {
    StatusPeminjaman.Diajukan -> "Diajukan (Menunggu verifikasi admin)"
    StatusPeminjaman.Disetujui -> "Disetujui"
    StatusPeminjaman.Ditolak -> "Ditolak"
}

class SumberPeminjamanPalsu : SumberPeminjaman {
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
