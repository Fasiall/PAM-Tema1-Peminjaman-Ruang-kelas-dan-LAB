package com.example.tugas_minggu2.ui.screen

data class FormPeminjamanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val sedangMengirim: Boolean = false,
    val pesan: String? = null
) {
    val bisaKirim: Boolean
        get() = !sedangMengirim && listOf(judul, lokasi).all { it.isNotBlank() }
}
