package com.example.tugas_minggu2

import com.example.tugas_minggu2.ai.SaranPeminjaman
import com.example.tugas_minggu2.data.DrafPeminjaman
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanUiState
import com.example.tugas_minggu2.ui.viewmodel.DaftarPeminjamanViewModel
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Test tambahan untuk ViewModel yang dibawa dari minggu 4-7 (daftar, form, draf), memakai repositori palsu
@OptIn(ExperimentalCoroutinesApi::class)
class FormDanDaftarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun siapkanMain() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun bersihkanMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun daftar_dataLokalAda_stateBerhasilDanSegarkanDipanggil() = runTest {
        val repo = FakeRepositoriPeminjaman()
        val vm = DaftarPeminjamanViewModel(repo)
        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is DaftarPeminjamanUiState.Berhasil)
        assertEquals(10, state.daftar.size)
        assertEquals(1, repo.jumlahSegarkan)
    }

    @Test
    fun form_isianTidakValid_tidakBisaSimpan() {
        val vm = FormPeminjamanViewModel(FakeRepositoriPeminjaman())
        vm.ubahNama("Ri")
        vm.ubahNim("12ab")
        val state = vm.uiState.value
        assertFalse(state.bisaSimpan)
        assertNotNull(state.galatNama)
        assertNotNull(state.galatNim)
    }

    @Test
    fun form_drafLamaDimuatSaatDibukaUlang() {
        val repo = FakeRepositoriPeminjaman()
        repo.simpanDraf(DrafPeminjaman("Rina Kartika", "124140099", "Lab Pemrograman 2", "2026-12-10", ""))
        val vm = FormPeminjamanViewModel(repo)
        assertEquals("Rina Kartika", vm.uiState.value.namaPeminjam)
        assertEquals("Lab Pemrograman 2", vm.uiState.value.namaRuangan)
    }

    @Test
    fun form_saranAiDiterapkanDanSimpanBerhasil_drafDihapus() = runTest {
        val repo = FakeRepositoriPeminjaman()
        val vm = FormPeminjamanViewModel(repo)
        vm.ubahNama("Rina Kartika")
        vm.ubahNim("124140099")
        vm.ubahTanggal("2026-12-10")
        vm.terapkanSaran(SaranPeminjaman("Laboratorium Komputer", "Labtek 1 Lab Komputer A", "Tinggi"))
        assertEquals("Labtek 1 Lab Komputer A", vm.uiState.value.namaRuangan)
        assertNotNull(repo.ambilDraf())

        vm.simpan()
        advanceUntilIdle()

        val idBaru = vm.uiState.value.idTersimpan
        assertNotNull(idBaru)
        assertEquals("Laboratorium Komputer", repo.ambil(idBaru)?.ruangLab?.jenis)
        assertNull(repo.ambilDraf())
    }

    @Test
    fun kirimBerhasilMengosongkanForm() = runTest {
        val sumber = FakeRepositoriPeminjaman(awal = emptyList())
        val vm = FormPeminjamanViewModel(sumber)
        vm.ubahNama("Rina Kartika")
        vm.ubahNim("124140099")
        vm.ubahRuangan("GKU 1 R201")
        vm.ubahTanggal("2026-12-10")
        vm.simpan()
        advanceUntilIdle()
        val idBaru = vm.uiState.value.idTersimpan
        assertNotNull(idBaru)
        assertNotNull(sumber.ambil(idBaru))
        assertEquals("", vm.uiState.value.namaPeminjam)
    }

    @Test
    fun kirimGagalTidakMenghapusIsian() = runTest {
        val sumber = FakeRepositoriPeminjaman()
        sumber.gagal = true
        val vm = FormPeminjamanViewModel(sumber)
        vm.ubahNama("Rina Kartika")
        vm.ubahNim("124140099")
        vm.ubahRuangan("GKU 1 R201")
        vm.ubahTanggal("2026-12-10")
        vm.simpan()
        advanceUntilIdle()
        assertEquals("Rina Kartika", vm.uiState.value.namaPeminjam)
        assertNotNull(vm.uiState.value.pesan)
    }
}
