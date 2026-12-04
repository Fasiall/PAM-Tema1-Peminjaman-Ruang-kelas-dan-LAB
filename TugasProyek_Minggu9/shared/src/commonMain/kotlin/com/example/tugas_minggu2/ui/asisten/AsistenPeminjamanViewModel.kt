package com.example.tugas_minggu2.ui.asisten

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.ai.AsistenPeminjaman
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsistenPeminjamanViewModel(
    private val asisten: AsistenPeminjaman
) : ViewModel() {

    private val _ui = MutableStateFlow<AsistenPeminjamanUiState>(AsistenPeminjamanUiState.Kosong)
    val ui = _ui.asStateFlow()

    fun minta(deskripsiKebutuhan: String) {
        if (deskripsiKebutuhan.isBlank()) return
        if (_ui.value == AsistenPeminjamanUiState.Memuat) return

        viewModelScope.launch {
            _ui.value = AsistenPeminjamanUiState.Memuat
            _ui.value = asisten.sarankan(deskripsiKebutuhan).fold(
                onSuccess = { AsistenPeminjamanUiState.Saran(it) },
                onFailure = {
                    AsistenPeminjamanUiState.Gagal(
                        "Saran AI belum bisa dibuat. Silakan isi form peminjaman secara manual."
                    )
                }
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenPeminjamanUiState.Kosong
    }
}
