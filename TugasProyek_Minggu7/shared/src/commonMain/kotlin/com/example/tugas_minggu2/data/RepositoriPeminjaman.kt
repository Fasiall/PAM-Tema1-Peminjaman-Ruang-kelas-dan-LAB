package com.example.tugas_minggu2.data

import com.example.tugas_minggu2.model.Peminjaman
import kotlinx.coroutines.flow.Flow

data class DrafPeminjaman(
    val namaPeminjam: String,
    val nimPeminjam: String,
    val namaRuangan: String,
    val tanggalPeminjaman: String,
    val catatan: String
)

/**
 * Kontrak sumber data utama aplikasi. Implementasi aslinya [SumberPeminjamanOffline]
 * (SQLite + REST), sedangkan test memakai versi palsu tanpa jaringan dan tanpa database.
 */
interface RepositoriPeminjaman {
    fun pantauSemua(): Flow<List<Peminjaman>>
    fun ambil(id: String): Peminjaman?
    suspend fun segarkan()
    suspend fun kirim(baru: Peminjaman): Peminjaman
    fun ambilDraf(): DrafPeminjaman?
    fun simpanDraf(draf: DrafPeminjaman)
    fun hapusDraf()
}
