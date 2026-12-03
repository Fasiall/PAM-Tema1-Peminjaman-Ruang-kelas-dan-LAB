package com.example.tugas_minggu2.ui.viewmodel

data class FormPeminjamanUiState(
    val namaPeminjam: String = "",
    val nimPeminjam: String = "",
    val namaRuangan: String = "",
    val tanggalPeminjaman: String = "",
    val catatan: String = "",
    val sedangMenyimpan: Boolean = false,
    val pesan: String? = null
) {
    val galatNama: String?
        get() = if (namaPeminjam.isNotBlank() && namaPeminjam.trim().length < 3) {
            "Nama minimal 3 huruf"
        } else {
            null
        }

    val galatNim: String?
        get() = if (nimPeminjam.isNotBlank() && (nimPeminjam.length < 8 || !nimPeminjam.all { it.isDigit() })) {
            "NIM minimal 8 digit angka"
        } else {
            null
        }

    val galatRuangan: String?
        get() = if (namaRuangan.isNotBlank() && namaRuangan.trim().length < 3) {
            "Nama ruangan minimal 3 huruf"
        } else {
            null
        }

    val galatTanggal: String?
        get() = if (tanggalPeminjaman.isNotBlank() && tanggalPeminjaman.trim().length < 8) {
            "Isi tanggal, contoh: 2026-11-05"
        } else {
            null
        }

    val bisaSimpan: Boolean
        get() = !sedangMenyimpan &&
            namaPeminjam.trim().length >= 3 &&
            nimPeminjam.length >= 8 &&
            nimPeminjam.all { it.isDigit() } &&
            namaRuangan.trim().length >= 3 &&
            tanggalPeminjaman.trim().length >= 8
}
