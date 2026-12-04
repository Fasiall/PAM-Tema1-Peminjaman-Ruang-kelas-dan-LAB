package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.ui.components.BarisFilterStatus
import com.example.tugas_minggu2.ui.components.FilterStatus
import com.example.tugas_minggu2.ui.components.saringDanUrutkan
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.StatusPeminjaman

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeminjamanListScreen(
    onItemClick: (String) -> Unit = {},
    onTambahClick: () -> Unit = {}
) {
    val daftarPeminjaman by PeminjamanDataPenyimpanan.daftar.collectAsState()
    var filterAktif by rememberSaveable { mutableStateOf(FilterStatus.SEMUA) }
    val daftarTampil = remember(daftarPeminjaman, filterAktif) {
        daftarPeminjaman.saringDanUrutkan(filterAktif)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Peminjaman Ruang Kelas & LAB") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambahClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Peminjaman", tint = Color.White)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BarisFilterStatus(
                filterAktif = filterAktif,
                onPilih = { filterAktif = it }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(daftarTampil, key = { it.idPeminjaman }) { peminjaman ->
                    PeminjamanItemCard(
                        peminjaman = peminjaman,
                        onClick = { onItemClick(peminjaman.idPeminjaman) }
                    )
                }
            }
        }
    }
}

@Composable
fun PeminjamanItemCard(
    peminjaman: Peminjaman,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    fontSize = 16.sp
                )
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
                    color = MaterialTheme.colorScheme.error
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
