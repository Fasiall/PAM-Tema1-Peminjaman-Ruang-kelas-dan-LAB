package com.example.tugas_minggu2.data

import com.example.tugas_minggu2.data.model.PeminjamanBaruDto
import com.example.tugas_minggu2.data.model.kePeminjaman
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.model.Peminjaman
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SumberPeminjamanJaringan(
    private val api: PeminjamanApi
) : Sumber<Peminjaman> {

    override suspend fun semua(): List<Peminjaman> =
        api.semua().take(15).map { it.kePeminjaman() }

    override suspend fun ambil(id: Int): Peminjaman =
        api.ambil(id).kePeminjaman()

    override fun pantau(id: Int): Flow<Peminjaman> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: Peminjaman): Peminjaman =
        api.kirim(
            PeminjamanBaruDto(
                namaRuangan = baru.ruangLab.namaRuangan,
                catatan = baru.catatanAdmin ?: "Pengajuan peminjaman oleh ${baru.namaPeminjam}"
            )
        ).kePeminjaman()
}
