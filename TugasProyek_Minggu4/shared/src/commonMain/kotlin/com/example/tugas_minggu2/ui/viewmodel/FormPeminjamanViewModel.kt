package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.PenyimpananPeminjaman
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormPeminjamanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FormPeminjamanUiState())
    val uiState = _uiState.asStateFlow()

    fun ubahNamaPeminjam(teks: String) = _uiState.update {
        it.copy(namaPeminjam = teks.take(50), pesan = null)
    }

    fun ubahNimPeminjam(teks: String) = _uiState.update {
        it.copy(nimPeminjam = teks.take(15), pesan = null)
    }

    fun ubahNamaRuangan(teks: String) = _uiState.update {
        it.copy(namaRuangan = teks.take(50), pesan = null)
    }

    fun ubahTanggalPeminjaman(teks: String) = _uiState.update {
        it.copy(tanggalPeminjaman = teks.take(20), pesan = null)
    }

    fun ubahCatatan(teks: String) = _uiState.update {
        it.copy(catatan = teks.take(100), pesan = null)
    }

    fun kosongkan() {
        _uiState.value = FormPeminjamanUiState()
    }

    fun simpan(onBerhasil: () -> Unit = {}) {
        val saatIni = _uiState.value
        if (!saatIni.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }

            delay(500)

            val idBaru = PenyimpananPeminjaman.buatIdBaru()
            val jenisRuang = if (saatIni.namaRuangan.contains("lab", ignoreCase = true)) "LAB" else "Kelas"
            val peminjamanBaru = Peminjaman(
                idPeminjaman = idBaru,
                namaPeminjam = saatIni.namaPeminjam.trim(),
                nimPeminjam = saatIni.nimPeminjam.trim(),
                tanggalPeminjaman = saatIni.tanggalPeminjaman.trim(),
                ruangLab = RuangLab(
                    idRuang = "R$idBaru",
                    namaRuangan = saatIni.namaRuangan.trim(),
                    kapasitas = 40,
                    jenis = jenisRuang,
                    fasilitasDeskripsi = null
                ),
                status = StatusPeminjaman.Diajukan,
                catatanAdmin = saatIni.catatan.trim().ifBlank { null }
            )

            PenyimpananPeminjaman.tambah(peminjamanBaru)

            _uiState.value = FormPeminjamanUiState(
                pesan = "Peminjaman berhasil disimpan"
            )
            onBerhasil()
        }
    }
}
