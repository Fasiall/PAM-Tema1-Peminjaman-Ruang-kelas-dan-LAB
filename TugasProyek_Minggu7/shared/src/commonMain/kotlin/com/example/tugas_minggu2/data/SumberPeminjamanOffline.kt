package com.example.tugas_minggu2.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.tugas_minggu2.data.model.PeminjamanBaruDto
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.data.model.kePeminjaman
import com.example.tugas_minggu2.database.AppDatabase
import com.example.tugasminggu2.database.PeminjamanEntity
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SumberPeminjamanOffline(
    private val db: AppDatabase,
    private val api: PeminjamanApi
) : RepositoriPeminjaman {
    private val peminjamanQueries = db.peminjamanQueries
    private val drafQueries = db.drafQueries

    override fun pantauSemua(): Flow<List<Peminjaman>> =
        peminjamanQueries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.keModel() } }

    fun semuaLokal(): List<Peminjaman> =
        peminjamanQueries.semua().executeAsList().map { it.keModel() }

    override fun ambil(id: String): Peminjaman? =
        peminjamanQueries.byId(id).executeAsOneOrNull()?.keModel()

    override suspend fun segarkan() {
        // Ambil data terbaru dari server terlebih dahulu
        val terbaru = api.semua().take(15).map { it.kePeminjaman() }

        // Setelah sukses, ganti data server di tabel lokal secara atomik dalam transaksi.
        // Pengajuan yang dibuat dari form (ID berawalan "PL") tetap dipertahankan.
        db.transaction {
            peminjamanQueries.hapusDataServer()
            terbaru.forEach { simpanLokal(it) }
        }
    }

    override suspend fun kirim(baru: Peminjaman): Peminjaman {
        api.kirim(
            PeminjamanBaruDto(
                namaRuangan = baru.ruangLab.namaRuangan,
                catatan = baru.catatanAdmin ?: "Pengajuan peminjaman oleh ${baru.namaPeminjam}"
            )
        )

        // Server percobaan selalu mengembalikan ID yang sama, jadi ID lokal dibuat sendiri
        val idBaru = "PL" + (peminjamanQueries.jumlahLokal().executeAsOne() + 1).toString().padStart(3, '0')
        val hasil = baru.copy(
            idPeminjaman = idBaru,
            ruangLab = baru.ruangLab.copy(idRuang = "R$idBaru")
        )
        simpanLokal(hasil)
        return hasil
    }

    override fun ambilDraf(): DrafPeminjaman? =
        drafQueries.ambil().executeAsOneOrNull()?.let {
            DrafPeminjaman(
                namaPeminjam = it.namaPeminjam,
                nimPeminjam = it.nimPeminjam,
                namaRuangan = it.namaRuangan,
                tanggalPeminjaman = it.tanggalPeminjaman,
                catatan = it.catatan
            )
        }

    override fun simpanDraf(draf: DrafPeminjaman) {
        drafQueries.simpan(
            namaPeminjam = draf.namaPeminjam,
            nimPeminjam = draf.nimPeminjam,
            namaRuangan = draf.namaRuangan,
            tanggalPeminjaman = draf.tanggalPeminjaman,
            catatan = draf.catatan
        )
    }

    override fun hapusDraf() {
        drafQueries.hapus()
    }

    private fun simpanLokal(item: Peminjaman) {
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
