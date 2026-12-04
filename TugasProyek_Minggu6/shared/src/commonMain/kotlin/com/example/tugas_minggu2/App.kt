package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas_minggu2.data.Sumber
import com.example.tugas_minggu2.data.SumberPeminjamanJaringan
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel

@Composable
@Preview
fun App() {
    MaterialTheme {
        val sumber: Sumber<Peminjaman> = remember {
            SumberPeminjamanJaringan(PeminjamanApi())
        }
        val vm = viewModel { DaftarPeminjamanViewModel(sumber) }

        PeminjamanListScreen(vm = vm)
    }
}
