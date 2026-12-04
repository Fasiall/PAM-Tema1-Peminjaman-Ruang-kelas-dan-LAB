package com.example.tugas_minggu2.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.model.StatusPeminjaman

// Dibawa dari checkpoint minggu 3: filter status dan urutan terbaru di atas
enum class FilterStatus(val label: String) {
    SEMUA("Semua"),
    DIAJUKAN("Diajukan"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak")
}

fun List<Peminjaman>.saringDanUrutkan(filter: FilterStatus): List<Peminjaman> =
    filter { peminjaman ->
        when (filter) {
            FilterStatus.SEMUA -> true
            FilterStatus.DIAJUKAN -> peminjaman.status is StatusPeminjaman.Diajukan
            FilterStatus.DISETUJUI -> peminjaman.status is StatusPeminjaman.Disetujui
            FilterStatus.DITOLAK -> peminjaman.status is StatusPeminjaman.Ditolak
        }
    }.sortedByDescending { it.tanggalPeminjaman }

@Composable
fun BarisFilterStatus(
    filterAktif: FilterStatus,
    onPilih: (FilterStatus) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FilterStatus.entries) { status ->
            FilterChip(
                selected = filterAktif == status,
                onClick = { onPilih(status) },
                label = { Text(status.label) }
            )
        }
    }
}
