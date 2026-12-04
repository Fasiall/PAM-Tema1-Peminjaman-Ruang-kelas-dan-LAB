package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.local.DriverFactory
import com.example.tugas_minggu2.data.local.createDatabase
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.ui.screen.FormPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel

@Composable
@Preview
fun App(driverFactory: DriverFactory? = null) {
    MaterialTheme {
        if (driverFactory == null) {
            Text("Peminjaman Ruang Kelas & LAB (Preview)")
            return@MaterialTheme
        }

        val sumber = remember(driverFactory) {
            val db = createDatabase(driverFactory)
            SumberPeminjamanOffline(db = db, api = PeminjamanApi())
        }

        var tampilForm by rememberSaveable { mutableStateOf(false) }

        if (tampilForm) {
            val formVm = viewModel(key = "form_peminjaman") {
                FormPeminjamanViewModel(sumber)
            }
            FormPeminjamanScreen(
                vm = formVm,
                onKembali = { tampilForm = false }
            )
        } else {
            val daftarVm = viewModel(key = "daftar_peminjaman") {
                DaftarPeminjamanViewModel(sumber)
            }
            PeminjamanListScreen(
                vm = daftarVm,
                onTambahClick = { tampilForm = true }
            )
        }
    }
}
