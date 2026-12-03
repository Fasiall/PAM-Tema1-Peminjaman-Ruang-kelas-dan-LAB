package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_minggu2.data.SumberPeminjaman
import com.example.tugas_minggu2.data.SumberPeminjamanPalsu
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.StatusPeminjaman

private enum class FilterStatus(val label: String) {
    SEMUA("Semua"),
    DIAJUKAN("Diajukan"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeminjamanListScreen(
    sumberPeminjaman: SumberPeminjaman = remember { SumberPeminjamanPalsu() }
) {
    val semuaPeminjaman = remember(sumberPeminjaman) {
        sumberPeminjaman.ambilSemuaPeminjaman()
    }
    var filterAktif by remember { mutableStateOf(FilterStatus.SEMUA) }

    // Filter berdasarkan status dan urutkan dari tanggal peminjaman terbaru di atas
    val daftarTampil = remember(semuaPeminjaman, filterAktif) {
        semuaPeminjaman
            .filter { peminjaman ->
                when (filterAktif) {
                    FilterStatus.SEMUA -> true
                    FilterStatus.DIAJUKAN -> peminjaman.status is StatusPeminjaman.Diajukan
                    FilterStatus.DISETUJUI -> peminjaman.status is StatusPeminjaman.Disetujui
                    FilterStatus.DITOLAK -> peminjaman.status is StatusPeminjaman.Ditolak
                }
            }
            .sortedByDescending { it.tanggalPeminjaman }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Peminjaman Ruang Kelas & LAB",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Belum perlu berfungsi sesuai instruksi minggu 3 */ },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah pengajuan peminjaman ruang"
                    )
                },
                text = {
                    Text("Ajukan", fontWeight = FontWeight.Medium)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FilterStatus.entries) { status ->
                    FilterChip(
                        selected = filterAktif == status,
                        onClick = { filterAktif = status },
                        label = { Text(status.label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(daftarTampil, key = { it.idPeminjaman }) { peminjaman ->
                    PeminjamanItemCard(peminjaman = peminjaman)
                }
            }
        }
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
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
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
