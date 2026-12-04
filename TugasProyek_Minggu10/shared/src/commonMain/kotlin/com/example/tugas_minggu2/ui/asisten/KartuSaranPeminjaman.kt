package com.example.tugas_minggu2.ui.asisten

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tugas_minggu2.ai.SaranPeminjaman

@Composable
fun KartuSaranPeminjaman(
    saran: SaranPeminjaman,
    onPakai: () -> Unit,
    onAbaikan: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Saran AI Peminjaman",
                fontWeight = FontWeight.Bold
            )
            Text("Jenis Ruang: ${saran.jenisRuang}")
            Text("Rekomendasi Ruangan: ${saran.ruangan}")
            Text("Prioritas: ${saran.prioritas}")

            if (saran.alasan.isNotBlank()) {
                Text(
                    text = saran.alasan,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = onAbaikan) {
                    Text("Abaikan")
                }
                Button(onClick = onPakai) {
                    Text("Pakai Saran")
                }
            }
        }
    }
}
