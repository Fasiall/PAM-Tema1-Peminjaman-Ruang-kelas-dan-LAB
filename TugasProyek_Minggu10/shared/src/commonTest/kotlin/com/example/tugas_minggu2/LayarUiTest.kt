package com.example.tugas_minggu2

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.example.tugas_minggu2.ai.AsistenPeminjamanPalsu
import com.example.tugas_minggu2.platform.FakePengelolaBerkasBukti
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.DetailViewModel
import com.example.tugas_minggu2.ui.screen.FormBuktiPeminjamanScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanDetailScreen
import com.example.tugas_minggu2.ui.screen.PeminjamanListScreen
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LayarUiTest {

    @Test
    fun layar1_daftarPeminjaman_menampilkanJudulDaftarDanFabBerfungsi() = runComposeUiTest {
        var tombolTambahDitekan = false

        setContent {
            MaterialTheme {
                PeminjamanListScreen(
                    onTambahClick = { tombolTambahDitekan = true }
                )
            }
        }

        onNodeWithText("Peminjaman Ruang Kelas & LAB").assertIsDisplayed()
        onNodeWithText("Lab Pemrograman 1").assertIsDisplayed()
        onNodeWithContentDescription("Tambah Peminjaman").performClick()
        assertTrue(tombolTambahDitekan)
    }

    @Test
    fun layar2_detailPeminjaman_menampilkanDataDanTombolKembaliBerfungsi() = runComposeUiTest {
        var kembaliDitekan = false
        val vm = DetailViewModel()

        setContent {
            MaterialTheme {
                PeminjamanDetailScreen(
                    idPeminjaman = "P001",
                    onBackClick = { kembaliDitekan = true },
                    viewModel = vm
                )
            }
        }

        onNodeWithText("Detail Peminjaman").assertIsDisplayed()
        onNodeWithText("Lab Pemrograman 1").assertIsDisplayed()
        onNodeWithText("Ahmad Fauzi").assertIsDisplayed()
        onNodeWithContentDescription("Kembali").performClick()
        assertTrue(kembaliDitekan)
    }

    @Test
    fun layar3_formBuktiDanAsistenAi_menampilkanSaranDanBisaDiabaikan() = runComposeUiTest {
        val asistenVm = AsistenPeminjamanViewModel(AsistenPeminjamanPalsu())
        val pengelolaBukti = FakePengelolaBerkasBukti()

        setContent {
            MaterialTheme {
                FormBuktiPeminjamanScreen(
                    pengelolaBukti = pengelolaBukti,
                    onKembali = {},
                    asistenVm = asistenVm
                )
            }
        }

        onNodeWithText("Ajukan Peminjaman + Asisten AI").assertIsDisplayed()
        onNodeWithText("Deskripsi Kebutuhan Kegiatan (tanpa NIM/nama pribadi)")
            .performTextInput("Praktikum mobile di Labtek 1")
        onNodeWithText("Minta Saran AI").performClick()

        waitUntil(timeoutMillis = 3_000) {
            onAllNodesWithText("Saran AI Peminjaman").fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("Saran AI Peminjaman").assertIsDisplayed()
        onNodeWithText("Abaikan").performClick()
        onNodeWithText("Saran AI Peminjaman").assertDoesNotExist()
    }
}
