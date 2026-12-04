package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.Sumber
import com.example.tugas_minggu2.data.pesanUntuk
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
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
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DaftarPeminjamanUiState.Memuat
            _uiState.value = try {
                DaftarPeminjamanUiState.Berhasil(sumber.semua())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DaftarPeminjamanUiState.Gagal(pesanUntuk(e))
            }
        }
    }

    fun kirimBaru(namaRuangan: String, catatan: String) {
        val stateSaatIni = _uiState.value
        val daftarLama = if (stateSaatIni is DaftarPeminjamanUiState.Berhasil) {
            stateSaatIni.daftar
        } else {
            emptyList()
        }

        viewModelScope.launch {
            try {
                val hasil = sumber.kirim(
                    Peminjaman(
                        idPeminjaman = "PNEW",
                        namaPeminjam = "Mahasiswa ITERA",
                        nimPeminjam = "123140099",
                        tanggalPeminjaman = "2026-11-05",
                        ruangLab = RuangLab("RNEW", namaRuangan.trim(), 40, "LAB", null),
                        status = StatusPeminjaman.Diajukan,
                        catatanAdmin = catatan.trim().ifBlank { null }
                    )
                )
                _uiState.value = DaftarPeminjamanUiState.Berhasil(listOf(hasil) + daftarLama)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DaftarPeminjamanUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
