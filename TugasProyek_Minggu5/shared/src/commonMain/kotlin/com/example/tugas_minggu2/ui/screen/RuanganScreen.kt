package com.example.tugas_minggu2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.ui.components.KolomTeks

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuanganScreen() {
    var kataKunci by rememberSaveable { mutableStateOf("") }
    val daftar by PeminjamanDataPenyimpanan.daftar.collectAsState()
    val daftarRuangan = daftar
        .map { it.ruangLab }
        .distinctBy { it.namaRuangan }
        .filter {
            kataKunci.isBlank() ||
                it.namaRuangan.contains(kataKunci, ignoreCase = true) ||
                it.jenis.contains(kataKunci, ignoreCase = true)
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Ruang Kelas & LAB") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KolomTeks(
                label = "Cari Ruangan / LAB",
                value = kataKunci,
                onValueChange = { kataKunci = it },
                placeholder = "Contoh: Lab atau Kelas"
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(daftarRuangan, key = { it.idRuang }) { ruang ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = ruang.namaRuangan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Jenis: ${ruang.jenis} • Kapasitas: ${ruang.kapasitas} orang",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!ruang.fasilitasDeskripsi.isNullOrBlank()) {
                                Text(
                                    text = "Fasilitas: ${ruang.fasilitasDeskripsi}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
