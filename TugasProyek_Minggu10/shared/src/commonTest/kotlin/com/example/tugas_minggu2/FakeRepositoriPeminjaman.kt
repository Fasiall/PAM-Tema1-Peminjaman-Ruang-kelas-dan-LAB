package com.example.tugas_minggu2

import com.example.tugas_minggu2.data.DrafPeminjaman
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.data.RepositoriPeminjaman
import com.example.tugas_minggu2.model.Peminjaman
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Repositori palsu untuk test: tanpa jaringan dan tanpa database. */
class FakeRepositoriPeminjaman(
    awal: List<Peminjaman> = PeminjamanDataPenyimpanan.daftarPeminjaman
) : RepositoriPeminjaman {
    private val daftar = MutableStateFlow(awal)
    var draf: DrafPeminjaman? = null
        private set
    var jumlahSegarkan = 0
        private set
    var gagal = false

    override fun pantauSemua(): Flow<List<Peminjaman>> = daftar

    override fun ambil(id: String): Peminjaman? = daftar.value.find { it.idPeminjaman == id }

    override suspend fun segarkan() {
        if (gagal) error("internet kampus mati")
        jumlahSegarkan++
    }

    override suspend fun kirim(baru: Peminjaman): Peminjaman {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(idPeminjaman = "PL" + (daftar.value.size + 1).toString().padStart(3, '0'))
        daftar.update { listOf(hasil) + it }
        return hasil
    }

    override fun ambilDraf(): DrafPeminjaman? = draf

    override fun simpanDraf(draf: DrafPeminjaman) {
        this.draf = draf
    }

    override fun hapusDraf() {
        draf = null
    }
}
