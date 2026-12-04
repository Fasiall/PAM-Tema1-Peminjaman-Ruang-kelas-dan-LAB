package com.example.tugas_minggu2.di

import com.example.tugas_minggu2.ai.AsistenGeminiPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjamanPalsu
import com.example.tugas_minggu2.ai.buatClientGemini
import com.example.tugas_minggu2.data.RepositoriPeminjaman
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.local.DriverFactory
import com.example.tugas_minggu2.data.local.createDatabase
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.DetailViewModel
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun modulData(driverFactory: DriverFactory, geminiApiKey: String = "") = module {
    // Data minggu 6-7: database lokal + REST API dalam satu repositori offline-first
    single { createDatabase(driverFactory) }
    single { PeminjamanApi() }
    single<RepositoriPeminjaman> { SumberPeminjamanOffline(db = get(), api = get()) }

    // AI minggu 9: tanpa kunci di local.properties, asisten memakai versi palsu
    single<HttpClient> { buatClientGemini() }
    single<AsistenPeminjaman> {
        if (geminiApiKey.isNotBlank()) {
            AsistenGeminiPeminjaman(client = get(), kunci = geminiApiKey)
        } else {
            AsistenPeminjamanPalsu()
        }
    }
}

val modulUi = module {
    viewModel { DaftarPeminjamanViewModel(sumber = get()) }
    viewModel { FormPeminjamanViewModel(sumber = get()) }
    viewModel { DetailViewModel(sumber = get()) }
    viewModel { AsistenPeminjamanViewModel(asisten = get()) }
}
