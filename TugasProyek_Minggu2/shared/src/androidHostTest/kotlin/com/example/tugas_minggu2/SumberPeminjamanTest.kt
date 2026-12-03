package com.example.tugas_minggu2

import com.example.tugas_minggu2.data.SumberPeminjamanPalsu
import com.example.tugas_minggu2.data.label
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class SumberPeminjamanTest {

    @Test
    fun pantauPerubahanStatusPeminjaman() = runBlocking {
        val sumber = SumberPeminjamanPalsu()
        val hasilStatus = mutableListOf<StatusPeminjaman>()

        println("=== Simulasi Perubahan Status Peminjaman ===")
        sumber.pantauStatus("PMJ-001").collect { peminjaman ->
            hasilStatus.add(peminjaman.status)
            val catatan = peminjaman.catatanAdmin ?: "Belum ada catatan admin"
            println(
                "[${peminjaman.idPeminjaman}] ${peminjaman.ruangLab.namaRuangan} | " +
                    "Status: ${peminjaman.status.label()} | Catatan: $catatan"
            )
        }

        assertEquals(
            listOf(
                StatusPeminjaman.Diajukan,
                StatusPeminjaman.Disetujui,
                StatusPeminjaman.Ditolak
            ),
            hasilStatus
        )
    }
}
