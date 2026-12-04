package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas_minggu2.ai.AsistenGeminiPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjamanPalsu
import com.example.tugas_minggu2.ai.buatClientGemini
import com.example.tugas_minggu2.platform.rememberPengelolaBerkasBukti
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.FormBuktiPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen

@Composable
@Preview
fun App(geminiApiKey: String = "") {
    MaterialTheme {
        val pengelolaBukti = rememberPengelolaBerkasBukti()
        val asisten: AsistenPeminjaman = remember(geminiApiKey) {
            if (geminiApiKey.isNotBlank()) {
                AsistenGeminiPeminjaman(buatClientGemini(), geminiApiKey)
            } else {
                AsistenPeminjamanPalsu()
            }
        }
        val asistenVm = viewModel { AsistenPeminjamanViewModel(asisten) }
        var tampilForm by rememberSaveable { mutableStateOf(false) }

        if (tampilForm) {
            FormBuktiPeminjamanScreen(
                pengelolaBukti = pengelolaBukti,
                asistenVm = asistenVm,
                onKembali = { tampilForm = false }
            )
        } else {
            PeminjamanListScreen(
                onTambahClick = { tampilForm = true }
            )
        }
    }
}
