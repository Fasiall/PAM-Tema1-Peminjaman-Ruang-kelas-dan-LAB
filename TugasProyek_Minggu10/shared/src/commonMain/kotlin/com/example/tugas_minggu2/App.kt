package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.tugas_minggu2.di.modulData
import com.example.tugas_minggu2.di.modulUi
import com.example.tugas_minggu2.platform.rememberPengelolaBerkasBukti
import com.example.tugas_minggu2.ui.screen.FormBuktiPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen
import org.koin.compose.KoinApplication

@Composable
@Preview
fun App(geminiApiKey: String = "") {
    KoinApplication(application = {
        modules(modulData(geminiApiKey), modulUi)
    }) {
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
}
