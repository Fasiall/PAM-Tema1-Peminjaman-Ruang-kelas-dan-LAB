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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas_minggu2.ui.components.KolomTeks
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPeminjamanScreen(
    onKembali: () -> Unit,
    vm: FormPeminjamanViewModel = viewModel { FormPeminjamanViewModel() }
) {
    val state by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajukan Peminjaman Ruang/LAB") },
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
            KolomTeks(
                label = "Nama Peminjam",
                value = state.namaPeminjam,
                onValueChange = vm::ubahNamaPeminjam,
                pesanGalat = state.galatNama,
                placeholder = "Contoh: Rina Kartika"
            )

            KolomTeks(
                label = "NIM Peminjam",
                value = state.nimPeminjam,
                onValueChange = vm::ubahNimPeminjam,
                pesanGalat = state.galatNim,
                placeholder = "Contoh: 123140099"
            )

            KolomTeks(
                label = "Nama Ruangan / LAB",
                value = state.namaRuangan,
                onValueChange = vm::ubahNamaRuangan,
                pesanGalat = state.galatRuangan,
                placeholder = "Contoh: Lab Pemrograman 2"
            )

            KolomTeks(
                label = "Tanggal Peminjaman",
                value = state.tanggalPeminjaman,
                onValueChange = vm::ubahTanggalPeminjaman,
                pesanGalat = state.galatTanggal,
                placeholder = "Contoh: 2026-11-05"
            )

            KolomTeks(
                label = "Catatan (Opsional)",
                value = state.catatan,
                onValueChange = vm::ubahCatatan,
                placeholder = "Contoh: Praktikum PAM Minggu 4"
            )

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
                    onClick = { vm.simpan(onBerhasil = onKembali) },
                    enabled = state.bisaSimpan,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan")
                }
            }

            state.pesan?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
