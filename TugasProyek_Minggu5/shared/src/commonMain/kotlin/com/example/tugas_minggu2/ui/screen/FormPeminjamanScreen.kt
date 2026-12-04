package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.RuangLab
import com.example.tugas_minggu2.model.StatusPeminjaman
import com.example.tugas_minggu2.ui.components.KolomTeks
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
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
    val idTersimpan: String? = null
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

class FormPeminjamanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FormPeminjamanUiState())
    val uiState = _uiState.asStateFlow()

    fun ubahNama(teks: String) = _uiState.update { it.copy(namaPeminjam = teks.take(50)) }
    fun ubahNim(teks: String) = _uiState.update { it.copy(nimPeminjam = teks.take(15)) }
    fun ubahRuangan(teks: String) = _uiState.update { it.copy(namaRuangan = teks.take(50)) }
    fun ubahTanggal(teks: String) = _uiState.update { it.copy(tanggalPeminjaman = teks.take(20)) }
    fun ubahCatatan(teks: String) = _uiState.update { it.copy(catatan = teks.take(100)) }
    fun kosongkan() { _uiState.value = FormPeminjamanUiState() }

    fun simpan() {
        val saatIni = _uiState.value
        if (!saatIni.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            delay(500)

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
            PeminjamanDataPenyimpanan.tambah(baru)

            _uiState.value = FormPeminjamanUiState(idTersimpan = idBaru)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPeminjamanScreen(
    onKembali: () -> Unit,
    onSelesaiSimpan: (String) -> Unit,
    vm: FormPeminjamanViewModel = viewModel { FormPeminjamanViewModel() }
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.idTersimpan) {
        state.idTersimpan?.let { idBaru ->
            onSelesaiSimpan(idBaru)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajukan Peminjaman") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KolomTeks("Nama Peminjam", state.namaPeminjam, vm::ubahNama, state.galatNama, "Contoh: Rina Kartika")
            KolomTeks("NIM Peminjam", state.nimPeminjam, vm::ubahNim, state.galatNim, "Contoh: 123140099")
            KolomTeks("Nama Ruangan / LAB", state.namaRuangan, vm::ubahRuangan, state.galatRuangan, "Contoh: Lab Pemrograman 2")
            KolomTeks("Tanggal Peminjaman", state.tanggalPeminjaman, vm::ubahTanggal, state.galatTanggal, "Contoh: 2026-11-05")
            KolomTeks("Catatan (Opsional)", state.catatan, vm::ubahCatatan, null, "Contoh: Praktikum PAM")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = vm::kosongkan,
                    enabled = !state.sedangMenyimpan,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Kosongkan")
                }

                Button(
                    onClick = vm::simpan,
                    enabled = state.bisaSimpan,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan")
                }
            }
        }
    }
}
