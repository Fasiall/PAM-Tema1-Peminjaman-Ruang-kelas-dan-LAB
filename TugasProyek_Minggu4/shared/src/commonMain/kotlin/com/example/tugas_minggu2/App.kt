package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.tugas_minggu2.ui.screen.FormPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen

@Composable
@Preview
fun App() {
    MaterialTheme {
        var tampilForm by rememberSaveable { mutableStateOf(false) }

        if (tampilForm) {
            FormPeminjamanScreen(
                onKembali = { tampilForm = false }
            )
        } else {
            PeminjamanListScreen(
                onTambahClick = { tampilForm = true }
            )
        }
    }
}
