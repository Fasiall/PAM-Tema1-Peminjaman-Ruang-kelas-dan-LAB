package com.example.tugas_minggu2.di

import com.example.tugas_minggu2.ai.AsistenGeminiPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjamanPalsu
import com.example.tugas_minggu2.ai.buatClientGemini
import com.example.tugas_minggu2.data.PeminjamanDataPenyimpanan
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.DetailViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun modulData(geminiApiKey: String = "") = module {
    single { PeminjamanDataPenyimpanan }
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
    viewModel { AsistenPeminjamanViewModel(asisten = get()) }
    viewModel { DetailViewModel() }
}
