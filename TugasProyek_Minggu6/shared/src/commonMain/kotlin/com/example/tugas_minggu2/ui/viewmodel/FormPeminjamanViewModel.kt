package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.data.Sumber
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
    val sedangMenyimpan: Boolean = false,
    val idTersimpan: String? = null,
    val pesan: String? = null
) {
    val galatNama: String?
        get() = if (namaPeminjam.isNotBlank() && namaPeminjam.trim().length < 3) "Minimal 3 huruf" else null

    val galatNim: String?
        get() = if (nimPeminjam.isNotBlank() && (nimPeminjam.length < 8 || !nimPeminjam.all { it.isDigit() })) {
            "NIM minimal 8 digit angka"
        } else null

    val galatRuangan: String?
        get() = if (namaRuangan.isNotBlank() && namaRuangan.trim().length < 3) "Minimal 3 huruf" else null

    val galatTanggal: String?
        get() = if (tanggalPeminjaman.isNotBlank() && tanggalPeminjaman.trim().length < 8) {
            "Contoh format: 2026-11-05"
        } else null

    val bisaSimpan: Boolean
        get() = !sedangMenyimpan &&
            namaPeminjam.trim().length >= 3 &&
            nimPeminjam.length >= 8 &&
            nimPeminjam.all { it.isDigit() } &&
            namaRuangan.trim().length >= 3 &&
            tanggalPeminjaman.trim().length >= 8
}

class FormPeminjamanViewModel(
    private val sumber: Sumber<Peminjaman>
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormPeminjamanUiState())
    val uiState: StateFlow<FormPeminjamanUiState> = _uiState.asStateFlow()

    fun ubahNama(teks: String) = _uiState.update { it.copy(namaPeminjam = teks.take(50), pesan = null) }
    fun ubahNim(teks: String) = _uiState.update { it.copy(nimPeminjam = teks.take(15), pesan = null) }
    fun ubahRuangan(teks: String) = _uiState.update { it.copy(namaRuangan = teks.take(50), pesan = null) }
    fun ubahTanggal(teks: String) = _uiState.update { it.copy(tanggalPeminjaman = teks.take(20), pesan = null) }
    fun ubahCatatan(teks: String) = _uiState.update { it.copy(catatan = teks.take(100), pesan = null) }
    fun kosongkan() { _uiState.value = FormPeminjamanUiState() }

    fun simpan() {
        val saatIni = _uiState.value
        if (!saatIni.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesan = null) }

            val idBaru = PeminjamanDataPenyimpanan.buatIdBaru()
            val jenis = if (saatIni.namaRuangan.contains("lab", ignoreCase = true)) "LAB" else "Kelas"
            val baru = Peminjaman(
                idPeminjaman = idBaru,
                namaPeminjam = saatIni.namaPeminjam.trim(),
                nimPeminjam = saatIni.nimPeminjam.trim(),
                tanggalPeminjaman = saatIni.tanggalPeminjaman.trim(),
                ruangLab = RuangLab("R$idBaru", saatIni.namaRuangan.trim(), 40, jenis, null),
                status = StatusPeminjaman.Diajukan,
                catatanAdmin = saatIni.catatan.trim().ifBlank { null }
            )

            _uiState.value = try {
                // Kirim ke REST API (POST), lalu simpan ke daftar setelah server menerima
                sumber.kirim(baru)
                PeminjamanDataPenyimpanan.tambah(baru)
                FormPeminjamanUiState(idTersimpan = idBaru)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                saatIni.copy(sedangMenyimpan = false, pesan = pesanUntuk(e))
            }
        }
    }
}
