package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.tugas_minggu2.platform.rememberPengelolaBerkasBukti
import com.example.tugas_minggu2.ui.screen.FormBuktiPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen

@Composable
@Preview
fun App() {
    MaterialTheme {
        val pengelolaBukti = rememberPengelolaBerkasBukti()
        var tampilForm by rememberSaveable { mutableStateOf(false) }

        if (tampilForm) {
            FormBuktiPeminjamanScreen(
                pengelolaBukti = pengelolaBukti,
                onKembali = { tampilForm = false }
            )
        } else {
            PeminjamanListScreen(
                onTambahClick = { tampilForm = true }
            )
        }
    }
}
