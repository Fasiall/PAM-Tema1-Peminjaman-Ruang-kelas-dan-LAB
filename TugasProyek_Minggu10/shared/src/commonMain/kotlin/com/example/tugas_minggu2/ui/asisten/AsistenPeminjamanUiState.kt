package com.example.tugas_minggu2.ui.asisten

import com.example.tugas_minggu2.ai.SaranPeminjaman

sealed interface AsistenPeminjamanUiState {
    data object Kosong : AsistenPeminjamanUiState
    data object Memuat : AsistenPeminjamanUiState
    data class Saran(val isi: SaranPeminjaman) : AsistenPeminjamanUiState
    data class Gagal(val pesan: String) : AsistenPeminjamanUiState
}
