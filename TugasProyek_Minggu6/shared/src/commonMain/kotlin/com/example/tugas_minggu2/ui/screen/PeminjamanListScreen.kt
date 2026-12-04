package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.StatusPeminjaman
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanUiState
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeminjamanListScreen(
    vm: DaftarPeminjamanViewModel
) {
    val state by vm.uiState.collectAsState()
    var tampilDialogTambah by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Peminjaman Ruang Kelas & LAB") },
                actions = {
                    IconButton(onClick = vm::muat) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { tampilDialogTambah = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Peminjaman", tint = Color.White)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val currentState = state) {
                DaftarPeminjamanUiState.Memuat -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Memuat data peminjaman dari server...")
                    }
                }

                is DaftarPeminjamanUiState.Gagal -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = currentState.pesan,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp
                        )
                        Button(onClick = vm::muat) {
                            Text("Coba lagi")
                        }
                    }
                }

                is DaftarPeminjamanUiState.Berhasil -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(currentState.daftar, key = { it.idPeminjaman }) { peminjaman ->
                            PeminjamanItemCard(peminjaman = peminjaman)
                        }
                    }
                }
            }
        }
    }

    if (tampilDialogTambah) {
        var namaRuangan by remember { mutableStateOf("") }
        var catatan by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { tampilDialogTambah = false },
            title = { Text("Ajukan Peminjaman Baru (POST)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = namaRuangan,
                        onValueChange = { namaRuangan = it },
                        label = { Text("Nama Ruangan / LAB") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.kirimBaru(namaRuangan, catatan)
                        tampilDialogTambah = false
                    },
                    enabled = namaRuangan.trim().length >= 3
                ) {
                    Text("Kirim")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogTambah = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun PeminjamanItemCard(peminjaman: Peminjaman) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = peminjaman.ruangLab.namaRuangan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusLabel(status = peminjaman.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Peminjam: ${peminjaman.namaPeminjam} (${peminjaman.nimPeminjam})",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tanggal: ${peminjaman.tanggalPeminjaman}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!peminjaman.catatanAdmin.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Catatan: ${peminjaman.catatanAdmin}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun StatusLabel(status: StatusPeminjaman) {
    val (text, backgroundColor) = when (status) {
        is StatusPeminjaman.Diajukan -> "Diajukan" to Color(0xFFFF9800)   // Oranye
        is StatusPeminjaman.Disetujui -> "Disetujui" to Color(0xFF4CAF50) // Hijau
        is StatusPeminjaman.Ditolak -> "Ditolak" to Color(0xFFE53935)     // Merah
    }

    Box(
        modifier = Modifier
            .background(backgroundColor, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
