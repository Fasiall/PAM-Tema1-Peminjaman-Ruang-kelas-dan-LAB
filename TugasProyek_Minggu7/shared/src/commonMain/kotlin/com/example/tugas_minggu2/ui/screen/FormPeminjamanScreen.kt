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
import com.example.tugas_minggu2.ui.components.KolomTeks
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPeminjamanScreen(
    onKembali: () -> Unit,
    onSelesaiSimpan: (String) -> Unit,
    vm: FormPeminjamanViewModel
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
            Text(
                text = "Setiap perubahan otomatis tersimpan ke tabel Draf SQLite.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                    Text(if (state.sedangMenyimpan) "Mengirim..." else "Kirim")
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
