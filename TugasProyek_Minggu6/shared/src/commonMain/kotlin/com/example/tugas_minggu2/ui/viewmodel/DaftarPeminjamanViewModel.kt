package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.data.Sumber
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
    private val sumber: Sumber<Peminjaman>
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarPeminjamanUiState>(DaftarPeminjamanUiState.Memuat)
    val uiState: StateFlow<DaftarPeminjamanUiState> = _uiState.asStateFlow()

    init {
        // Pengajuan baru dari layar form ikut tampil tanpa memuat ulang dari server
        viewModelScope.launch {
            PeminjamanDataPenyimpanan.daftar.collect { daftar ->
                if (_uiState.value is DaftarPeminjamanUiState.Berhasil) {
                    _uiState.value = DaftarPeminjamanUiState.Berhasil(daftar)
                }
            }
        }
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DaftarPeminjamanUiState.Memuat
            _uiState.value = try {
                PeminjamanDataPenyimpanan.gantiDataServer(sumber.semua())
                DaftarPeminjamanUiState.Berhasil(PeminjamanDataPenyimpanan.daftarPeminjaman)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DaftarPeminjamanUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
