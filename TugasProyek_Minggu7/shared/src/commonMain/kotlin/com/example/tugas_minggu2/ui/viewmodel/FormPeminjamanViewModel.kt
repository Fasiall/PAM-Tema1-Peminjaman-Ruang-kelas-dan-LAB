package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.DrafPeminjaman
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.pesanUntuk
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormPeminjamanUiState(
    val namaPeminjam: String = "",
    val nimPeminjam: String = "",
    val namaRuangan: String = "",
    val tanggalPeminjaman: String = "",
    val catatan: String = "",
    val sedangMengirim: Boolean = false,
    val pesan: String? = null
) {
    val bisaKirim: Boolean
        get() = !sedangMengirim &&
            namaPeminjam.trim().length >= 3 &&
            nimPeminjam.length >= 8 &&
            namaRuangan.trim().length >= 3 &&
            tanggalPeminjaman.trim().length >= 8
}

class FormPeminjamanViewModel(
    private val sumber: SumberPeminjamanOffline
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormPeminjamanUiState())
    val uiState: StateFlow<FormPeminjamanUiState> = _uiState.asStateFlow()

    init {
        sumber.ambilDraf()?.let { draf ->
            _uiState.update {
                it.copy(
                    namaPeminjam = draf.namaPeminjam,
                    nimPeminjam = draf.nimPeminjam,
                    namaRuangan = draf.namaRuangan,
                    tanggalPeminjaman = draf.tanggalPeminjaman,
                    catatan = draf.catatan
                )
            }
        }
    }

    fun ubahNama(teks: String) {
        _uiState.update { it.copy(namaPeminjam = teks.take(50), pesan = null) }
        simpanDraf()
    }

    fun ubahNim(teks: String) {
        _uiState.update { it.copy(nimPeminjam = teks.take(15), pesan = null) }
        simpanDraf()
    }

    fun ubahRuangan(teks: String) {
        _uiState.update { it.copy(namaRuangan = teks.take(50), pesan = null) }
        simpanDraf()
    }

    fun ubahTanggal(teks: String) {
        _uiState.update { it.copy(tanggalPeminjaman = teks.take(20), pesan = null) }
        simpanDraf()
    }

    fun ubahCatatan(teks: String) {
        _uiState.update { it.copy(catatan = teks.take(100), pesan = null) }
        simpanDraf()
    }

    private fun simpanDraf() {
        val s = _uiState.value
        sumber.simpanDraf(
            DrafPeminjaman(
                namaPeminjam = s.namaPeminjam,
                nimPeminjam = s.nimPeminjam,
                namaRuangan = s.namaRuangan,
                tanggalPeminjaman = s.tanggalPeminjaman,
                catatan = s.catatan
            )
        )
    }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
            _uiState.value = try {
                sumber.kirim(
                    Peminjaman(
                        idPeminjaman = "PNEW",
                        namaPeminjam = s.namaPeminjam.trim(),
                        nimPeminjam = s.nimPeminjam.trim(),
                        tanggalPeminjaman = s.tanggalPeminjaman.trim(),
                        ruangLab = RuangLab("RNEW", s.namaRuangan.trim(), 40, "LAB", null),
                        status = StatusPeminjaman.Diajukan,
                        catatanAdmin = s.catatan.trim().ifBlank { null }
                    )
                )
                sumber.hapusDraf()
                FormPeminjamanUiState(pesan = "Peminjaman terkirim")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
