package com.example.tugas_minggu2.data.model

import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PeminjamanDto(
    val id: Int,
    @SerialName("title") val namaRuangan: String,
    @SerialName("body") val catatan: String? = null,
    val namaPeminjam: String = "Mahasiswa ITERA",
    val nimPeminjam: String = "123140001",
    val tanggalPeminjaman: String = "2026-11-05",
    val status: String = "Diajukan"
)

@Serializable
data class PeminjamanBaruDto(
    @SerialName("title") val namaRuangan: String,
    @SerialName("body") val catatan: String
)

fun PeminjamanDto.kePeminjaman(): Peminjaman {
    val statusModel = when (status) {
        "Disetujui" -> StatusPeminjaman.Disetujui
        "Ditolak" -> StatusPeminjaman.Ditolak
        else -> StatusPeminjaman.Diajukan
    }
    val jenis = if (namaRuangan.contains("lab", ignoreCase = true)) "LAB" else "Kelas"
    return Peminjaman(
        idPeminjaman = "P" + id.toString().padStart(3, '0'),
        namaPeminjam = namaPeminjam,
        nimPeminjam = nimPeminjam,
        tanggalPeminjaman = tanggalPeminjaman,
        ruangLab = RuangLab(
            idRuang = "R$id",
            namaRuangan = namaRuangan,
            kapasitas = 40,
            jenis = jenis,
            fasilitasDeskripsi = null
        ),
        status = statusModel,
        catatanAdmin = catatan
    )
}
