package com.example.tugas_minggu2

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.tugas_minggu2.ai.AsistenGeminiPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjamanPalsu
import com.example.tugas_minggu2.ai.buatClientGemini
import com.example.tugas_minggu2.data.RepositoriPeminjaman
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.local.DriverFactory
import com.example.tugas_minggu2.data.local.createDatabase
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.model.Peminjaman
import com.example.tugas_minggu2.navigation.RuteBeranda
import com.example.tugas_minggu2.navigation.RuteDetail
import com.example.tugas_minggu2.navigation.RuteForm
import com.example.tugas_minggu2.navigation.RuteProfil
import com.example.tugas_minggu2.navigation.RuteRuangan
import com.example.tugas_minggu2.navigation.TAB_UTAMA
import com.example.tugas_minggu2.navigation.pindahTab
import com.example.tugas_minggu2.platform.rememberPengelolaBerkasBukti
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.DetailViewModel
import com.example.tugas_minggu2.ui.screen.FormBuktiPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanDetailScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen
import com.example.tugas_minggu2.ui.screen.ProfilScreen
import com.example.tugas_minggu2.ui.screen.RuanganScreen
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel

@Composable
@Preview
fun App(driverFactory: DriverFactory? = null, geminiApiKey: String = "") {
    MaterialTheme {
        if (driverFactory == null) {
            Text("Peminjaman Ruang Kelas & LAB (Preview)")
            return@MaterialTheme
        }

        val sumber: RepositoriPeminjaman = remember(driverFactory) {
            val db = createDatabase(driverFactory)
            SumberPeminjamanOffline(db = db, api = PeminjamanApi())
        }
        // Tanpa kunci di local.properties, asisten memakai versi palsu agar aplikasi tetap jalan
        val asisten: AsistenPeminjaman = remember(geminiApiKey) {
            if (geminiApiKey.isNotBlank()) {
                AsistenGeminiPeminjaman(buatClientGemini(), geminiApiKey)
            } else {
                AsistenPeminjamanPalsu()
            }
        }
        PeminjamanApp(sumber, asisten)
    }
}

@Composable
fun PeminjamanApp(sumber: RepositoriPeminjaman, asisten: AsistenPeminjaman) {
    // Semua layar membaca database lokal (offline-first)
    val semuaPeminjaman by remember(sumber) { sumber.pantauSemua() }
        .collectAsState(initial = emptyList<Peminjaman>())
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val tampilkanBottomBar = TAB_UTAMA.any { tab ->
        entry?.destination?.hasRoute(tab.rute::class) == true
    }

    Scaffold(
        bottomBar = {
            if (tampilkanBottomBar) {
                NavigationBar {
                    TAB_UTAMA.forEach { tab ->
                        NavigationBarItem(
                            selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = {
                                Icon(
                                    imageVector = tab.ikon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<RuteBeranda> {
                val daftarVm = viewModel { DaftarPeminjamanViewModel(sumber) }
                PeminjamanListScreen(
                    vm = daftarVm,
                    onItemClick = { id ->
                        nav.navigate(RuteDetail(id))
                    },
                    onTambahClick = {
                        nav.navigate(RuteForm)
                    }
                )
            }

            composable<RuteDetail> { backStackEntry ->
                val rute: RuteDetail = backStackEntry.toRoute()
                val detailVm = viewModel(key = "detail_${rute.id}") { DetailViewModel(sumber) }
                PeminjamanDetailScreen(
                    idPeminjaman = rute.id,
                    onBackClick = { nav.popBackStack() },
                    viewModel = detailVm
                )
            }

            composable<RuteForm> {
                val formVm = viewModel { FormPeminjamanViewModel(sumber) }
                val asistenVm = viewModel { AsistenPeminjamanViewModel(asisten) }
                FormBuktiPeminjamanScreen(
                    vm = formVm,
                    pengelolaBukti = rememberPengelolaBerkasBukti(),
                    asistenVm = asistenVm,
                    onKembali = { nav.popBackStack() },
                    onSelesaiSimpan = { idBaru ->
                        nav.navigate(RuteDetail(idBaru)) {
                            popUpTo<RuteBeranda>()
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<RuteRuangan> {
                RuanganScreen(daftar = semuaPeminjaman)
            }

            composable<RuteProfil> {
                ProfilScreen(daftar = semuaPeminjaman)
            }
        }
    }
}
