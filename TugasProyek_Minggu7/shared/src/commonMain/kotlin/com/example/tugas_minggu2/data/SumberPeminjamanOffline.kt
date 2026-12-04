package com.example.tugas_minggu2.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.tugas_minggu2.data.model.PeminjamanBaruDto
import com.example.tugas_minggu2.data.model.kePeminjaman
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.database.AppDatabase
import com.example.tugas_minggu2.database.PeminjamanEntity
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class DrafPeminjaman(
    val namaPeminjam: String,
    val nimPeminjam: String,
    val namaRuangan: String,
    val tanggalPeminjaman: String,
    val catatan: String
)

class SumberPeminjamanOffline(
    private val db: AppDatabase,
    private val api: PeminjamanApi
) {
    private val peminjamanQueries = db.peminjamanQueries
    private val drafQueries = db.drafQueries

    fun pantauSemua(): Flow<List<Peminjaman>> =
        peminjamanQueries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.keModel() } }

    fun semuaLokal(): List<Peminjaman> =
        peminjamanQueries.semua().executeAsList().map { it.keModel() }

    suspend fun segarkan() {
        // Ambil data terbaru dari server terlebih dahulu
        val terbaru = api.semua().take(15).map { it.kePeminjaman() }

        // Setelah sukses, ganti isi tabel lokal secara atomik dalam transaksi
        db.transaction {
            peminjamanQueries.hapusSemua()
            terbaru.forEach { item ->
                peminjamanQueries.simpan(
                    idPeminjaman = item.idPeminjaman,
                    namaPeminjam = item.namaPeminjam,
                    nimPeminjam = item.nimPeminjam,
                    tanggalPeminjaman = item.tanggalPeminjaman,
                    idRuang = item.ruangLab.idRuang,
                    namaRuangan = item.ruangLab.namaRuangan,
                    kapasitas = item.ruangLab.kapasitas.toLong(),
                    jenis = item.ruangLab.jenis,
                    status = item.status.keTeks(),
                    catatanAdmin = item.catatanAdmin
                )
            }
        }
    }

    suspend fun kirim(baru: Peminjaman): Peminjaman {
        val hasil = api.kirim(
            PeminjamanBaruDto(
                namaRuangan = baru.ruangLab.namaRuangan,
                catatan = baru.catatanAdmin ?: "Pengajuan peminjaman oleh ${baru.namaPeminjam}"
            )
        ).kePeminjaman().copy(
            namaPeminjam = baru.namaPeminjam,
            nimPeminjam = baru.nimPeminjam,
            tanggalPeminjaman = baru.tanggalPeminjaman,
            catatanAdmin = baru.catatanAdmin
        )

        peminjamanQueries.simpan(
            idPeminjaman = hasil.idPeminjaman,
            namaPeminjam = hasil.namaPeminjam,
            nimPeminjam = hasil.nimPeminjam,
            tanggalPeminjaman = hasil.tanggalPeminjaman,
            idRuang = hasil.ruangLab.idRuang,
            namaRuangan = hasil.ruangLab.namaRuangan,
            kapasitas = hasil.ruangLab.kapasitas.toLong(),
            jenis = hasil.ruangLab.jenis,
            status = hasil.status.keTeks(),
            catatanAdmin = hasil.catatanAdmin
        )
        return hasil
    }

    fun ambilDraf(): DrafPeminjaman? =
        drafQueries.ambil().executeAsOneOrNull()?.let {
            DrafPeminjaman(
                namaPeminjam = it.namaPeminjam,
                nimPeminjam = it.nimPeminjam,
                namaRuangan = it.namaRuangan,
                tanggalPeminjaman = it.tanggalPeminjaman,
                catatan = it.catatan
            )
        }

    fun simpanDraf(draf: DrafPeminjaman) {
        drafQueries.simpan(
            namaPeminjam = draf.namaPeminjam,
            nimPeminjam = draf.nimPeminjam,
            namaRuangan = draf.namaRuangan,
            tanggalPeminjaman = draf.tanggalPeminjaman,
            catatan = draf.catatan
        )
    }

    fun hapusDraf() {
        drafQueries.hapus()
    }
}

private fun PeminjamanEntity.keModel(): Peminjaman = Peminjaman(
    idPeminjaman = idPeminjaman,
    namaPeminjam = namaPeminjam,
    nimPeminjam = nimPeminjam,
    tanggalPeminjaman = tanggalPeminjaman,
    ruangLab = RuangLab(
        idRuang = idRuang,
        namaRuangan = namaRuangan,
        kapasitas = kapasitas.toInt(),
        jenis = jenis,
        fasilitasDeskripsi = null
    ),
    status = when (status) {
        "Disetujui" -> StatusPeminjaman.Disetujui
        "Ditolak" -> StatusPeminjaman.Ditolak
        else -> StatusPeminjaman.Diajukan
    },
    catatanAdmin = catatanAdmin
)

private fun StatusPeminjaman.keTeks(): String = when (this) {
    is StatusPeminjaman.Diajukan -> "Diajukan"
    is StatusPeminjaman.Disetujui -> "Disetujui"
    is StatusPeminjaman.Ditolak -> "Ditolak"
}
