package com.example.tugas_minggu2.ai

import kotlinx.coroutines.delay

interface AsistenPeminjaman {
    suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman>
}

class AsistenPeminjamanPalsu : AsistenPeminjaman {
    override suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman> {
        delay(800)
        return Result.success(
            SaranPeminjaman(
                jenisRuang = "Laboratorium Komputer",
                ruangan = "Labtek 1 Lab Komputer A",
                prioritas = "Tinggi",
                alasan = "Kegiatan praktikum membutuhkan perangkat komputer di laboratorium."
            )
        )
    }
}

class AsistenPeminjamanGagal(
    private val pesan: String = "Koneksi ke layanan AI gagal"
) : AsistenPeminjaman {
    override suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman> {
        delay(500)
        return Result.failure(RuntimeException(pesan))
    }
}
