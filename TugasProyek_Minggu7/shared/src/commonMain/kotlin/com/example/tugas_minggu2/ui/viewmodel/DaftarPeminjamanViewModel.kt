package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.pesanUntuk
import com.example.tugas_minggu2.model.Peminjaman
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DaftarPeminjamanUiState {
    data object Memuat : DaftarPeminjamanUiState
    data class Berhasil(val daftar: List<Peminjaman>) : DaftarPeminjamanUiState
    data class Gagal(val pesan: String) : DaftarPeminjamanUiState
}

class DaftarPeminjamanViewModel(
    private val sumber: SumberPeminjamanOffline
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarPeminjamanUiState>(DaftarPeminjamanUiState.Memuat)
    val uiState: StateFlow<DaftarPeminjamanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sumber.pantauSemua().collect { daftarLokal ->
                if (daftarLokal.isNotEmpty()) {
                    _uiState.value = DaftarPeminjamanUiState.Berhasil(daftarLokal)
                }
            }
        }
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            if (_uiState.value !is DaftarPeminjamanUiState.Berhasil) {
                _uiState.value = DaftarPeminjamanUiState.Memuat
            }
            try {
                sumber.segarkan()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value !is DaftarPeminjamanUiState.Berhasil) {
                    _uiState.value = DaftarPeminjamanUiState.Gagal(pesanUntuk(e))
                }
            }
        }
    }
}
