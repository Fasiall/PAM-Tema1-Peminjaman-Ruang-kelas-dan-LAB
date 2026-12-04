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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tugas_minggu2.platform.BerkasBukti
import com.example.tugas_minggu2.platform.HasilAksiPlatform
import com.example.tugas_minggu2.platform.PengelolaBerkasBukti
import com.example.tugas_minggu2.platform.StatusIzin
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanUiState
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.asisten.KartuSaranPeminjaman
import com.example.tugas_minggu2.ui.components.KolomTeks
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormBuktiPeminjamanScreen(
    pengelolaBukti: PengelolaBerkasBukti,
    onKembali: () -> Unit,
    onSelesaiSimpan: (String) -> Unit = {},
    vm: FormPeminjamanViewModel = koinViewModel(),
    asistenVm: AsistenPeminjamanViewModel = koinViewModel()
) {
    val state by vm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val statusIzin by pengelolaBukti.statusIzin.collectAsState()
    val asistenState by asistenVm.ui.collectAsState()

    var deskripsiKebutuhan by rememberSaveable { mutableStateOf("") }

    var berkasTerlampir by remember { mutableStateOf<BerkasBukti?>(null) }
    var pesanInfo by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.idTersimpan) {
        state.idTersimpan?.let { idBaru ->
            onSelesaiSimpan(idBaru)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajukan Peminjaman + Asisten AI") },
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
            // Form minggu 4 + draf otomatis minggu 7
            Text(
                text = "Setiap perubahan otomatis tersimpan ke tabel Draf SQLite.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Fitur AI minggu 9: saran terstruktur yang bisa dipakai, diubah, atau diabaikan
            OutlinedTextField(
                value = deskripsiKebutuhan,
                onValueChange = { deskripsiKebutuhan = it },
                label = { Text("Deskripsi Kebutuhan Kegiatan (tanpa NIM/nama pribadi)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedButton(
                onClick = { asistenVm.minta(deskripsiKebutuhan) },
                enabled = deskripsiKebutuhan.isNotBlank() && asistenState != AsistenPeminjamanUiState.Memuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (asistenState == AsistenPeminjamanUiState.Memuat) {
                        "Meminta Saran AI..."
                    } else {
                        "Minta Saran AI"
                    }
                )
            }

            when (val saranState = asistenState) {
                AsistenPeminjamanUiState.Kosong -> Unit

                AsistenPeminjamanUiState.Memuat -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Asisten AI sedang menganalisis kebutuhan ruangan...")
                    }
                }

                is AsistenPeminjamanUiState.Saran -> {
                    KartuSaranPeminjaman(
                        saran = saranState.isi,
                        onPakai = {
                            vm.terapkanSaran(saranState.isi)
                            pesanInfo = "Saran AI diterapkan. Anda masih bisa mengubah isian form sebelum mengirim."
                            asistenVm.abaikan()
                        },
                        onAbaikan = {
                            asistenVm.abaikan()
                        }
                    )
                }

                is AsistenPeminjamanUiState.Gagal -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = saranState.pesan,
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(
                            onClick = { asistenVm.minta(deskripsiKebutuhan) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            KolomTeks("Nama Peminjam", state.namaPeminjam, vm::ubahNama, state.galatNama, "Contoh: Rina Kartika")
            KolomTeks("NIM Peminjam", state.nimPeminjam, vm::ubahNim, state.galatNim, "Contoh: 123140099")
            KolomTeks("Nama Ruangan / LAB", state.namaRuangan, vm::ubahRuangan, state.galatRuangan, "Contoh: Lab Pemrograman 2")
            KolomTeks("Tanggal Peminjaman", state.tanggalPeminjaman, vm::ubahTanggal, state.galatTanggal, "Contoh: 2026-11-05")
            KolomTeks("Jenis Ruangan (bisa diubah manual)", state.jenisRuang, vm::ubahJenisRuang, null, "Contoh: Laboratorium Komputer")
            KolomTeks("Prioritas (Rendah / Sedang / Tinggi)", state.prioritas, vm::ubahPrioritas, null, "Contoh: Tinggi")
            KolomTeks("Catatan (Opsional)", state.catatan, vm::ubahCatatan, null, "Contoh: Praktikum PAM")

            // Fitur platform minggu 8: izin kamera diminta saat tombol ditekan
            Button(
                onClick = {
                    scope.launch {
                        val izin = pengelolaBukti.mintaIzin()
                        if (izin is StatusIzin.Diterima) {
                            when (val hasil = pengelolaBukti.pilihBerkasBukti()) {
                                is HasilAksiPlatform.Berhasil -> {
                                    berkasTerlampir = hasil.data
                                    vm.lampirkanBukti(hasil.data.namaBerkas)
                                    pesanInfo = null
                                }
                                is HasilAksiPlatform.Dibatalkan -> {
                                    pesanInfo = "Pengambilan foto dibatalkan. Pengajuan tetap bisa dikirim."
                                }
                                is HasilAksiPlatform.IzinDitolak -> {
                                    pesanInfo = "Tanpa foto bukti, pengajuan tetap bisa dilanjutkan."
                                }
                                is HasilAksiPlatform.Gagal -> {
                                    pesanInfo = hasil.pesanError
                                }
                            }
                        } else {
                            pesanInfo = "Tanpa foto bukti, pengajuan tetap bisa dilanjutkan."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ambil Foto Bukti")
            }

            berkasTerlampir?.let { berkas ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Foto terlampir: ${berkas.namaBerkas}")
                        Text("Ukuran: ${berkas.ukuranBytes / 1024} KB")
                    }
                }
            }

            if (statusIzin is StatusIzin.Ditolak || statusIzin is StatusIzin.DitolakPermanen) {
                Text(
                    text = "Izin kamera ditolak. Tanpa foto bukti, pengajuan tetap bisa dikirim.",
                    color = MaterialTheme.colorScheme.error
                )

                OutlinedButton(
                    onClick = { pengelolaBukti.bukaPengaturanAplikasi() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buka Pengaturan")
                }
            }

            pesanInfo?.let { info ->
                Text(
                    text = info,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        vm.kosongkan()
                        berkasTerlampir = null
                    },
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
                    Text(if (state.sedangMenyimpan) "Mengirim..." else "Kirim Pengajuan")
                }
            }

            state.pesan?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
