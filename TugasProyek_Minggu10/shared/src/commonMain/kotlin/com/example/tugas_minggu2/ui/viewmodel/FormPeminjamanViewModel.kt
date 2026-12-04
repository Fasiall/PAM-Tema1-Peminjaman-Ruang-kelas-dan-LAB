package com.example.tugas_minggu2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas_minggu2.ai.SaranPeminjaman
import com.example.tugas_minggu2.data.DrafPeminjaman
import com.example.tugas_minggu2.data.RepositoriPeminjaman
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
    val pesan: String? = null,
    val namaBerkasBukti: String? = null,
    val jenisRuang: String = "",
    val prioritas: String = ""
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
    private val sumber: RepositoriPeminjaman
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormPeminjamanUiState())
    val uiState: StateFlow<FormPeminjamanUiState> = _uiState.asStateFlow()

    init {
        // Isi form yang belum terkirim kembali muncul setelah aplikasi dibuka ulang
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

    fun kosongkan() {
        _uiState.value = FormPeminjamanUiState()
        sumber.hapusDraf()
    }

    fun ubahJenisRuang(teks: String) = _uiState.update { it.copy(jenisRuang = teks.take(40), pesan = null) }
    fun ubahPrioritas(teks: String) = _uiState.update { it.copy(prioritas = teks.take(20), pesan = null) }

    // Fitur AI minggu 9: saran hanya mengisi form, pengguna tetap bisa mengubahnya sebelum mengirim
    fun terapkanSaran(saran: SaranPeminjaman) {
        _uiState.update {
            it.copy(
                namaRuangan = if (saran.ruangan != "Tidak disebut") saran.ruangan else it.namaRuangan,
                jenisRuang = saran.jenisRuang,
                prioritas = saran.prioritas,
                pesan = null
            )
        }
        simpanDraf()
    }

    // Fitur platform minggu 8: nama foto bukti yang diambil dari kamera (boleh kosong)
    fun lampirkanBukti(namaBerkas: String?) {
        _uiState.update { it.copy(namaBerkasBukti = namaBerkas) }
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

    fun simpan() {
        val s = _uiState.value
        if (!s.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesan = null) }
            val jenis = s.jenisRuang.trim().ifBlank {
                if (s.namaRuangan.contains("lab", ignoreCase = true)) "LAB" else "Kelas"
            }
            _uiState.value = try {
                val hasil = sumber.kirim(
                    Peminjaman(
                        idPeminjaman = "PNEW",
                        namaPeminjam = s.namaPeminjam.trim(),
                        nimPeminjam = s.nimPeminjam.trim(),
                        tanggalPeminjaman = s.tanggalPeminjaman.trim(),
                        ruangLab = RuangLab("RNEW", s.namaRuangan.trim(), 40, jenis, null),
                        status = StatusPeminjaman.Diajukan,
                        catatanAdmin = gabungCatatan(s.catatan, s.namaBerkasBukti, s.prioritas)
                    )
                )
                sumber.hapusDraf()
                FormPeminjamanUiState(idTersimpan = hasil.idPeminjaman)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Gagal kirim (misalnya offline): isi form tetap aman di tabel draf
                s.copy(sedangMenyimpan = false, pesan = pesanUntuk(e))
            }
        }
    }
}

private fun gabungCatatan(catatan: String, namaBerkasBukti: String?, prioritas: String): String? {
    val bagian = listOfNotNull(
        catatan.trim().ifBlank { null },
        prioritas.trim().ifBlank { null }?.let { "Prioritas: $it" },
        namaBerkasBukti?.let { "Bukti foto: $it" }
    )
    return bagian.joinToString(" | ").ifBlank { null }
}
