package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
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
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPeminjamanScreen(
    vm: FormPeminjamanViewModel,
    onKembali: () -> Unit
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.pesan) {
        if (state.pesan == "Peminjaman terkirim") {
            onKembali()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Form Peminjaman (Draf Otomatis)") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Setiap perubahan otomatis tersimpan ke tabel Draf SQLite.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = state.namaPeminjam,
                onValueChange = vm::ubahNama,
                label = { Text("Nama Peminjam") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.nimPeminjam,
                onValueChange = vm::ubahNim,
                label = { Text("NIM Peminjam") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.namaRuangan,
                onValueChange = vm::ubahRuangan,
                label = { Text("Nama Ruangan / LAB") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.tanggalPeminjaman,
                onValueChange = vm::ubahTanggal,
                label = { Text("Tanggal Peminjaman (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.catatan,
                onValueChange = vm::ubahCatatan,
                label = { Text("Catatan (Opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = vm::kirim,
                enabled = state.bisaKirim,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.sedangMengirim) "Mengirim..." else "Kirim Peminjaman")
            }

            state.pesan?.let { pesan ->
                Text(
                    text = pesan,
                    color = if (pesan == "Peminjaman terkirim") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}
