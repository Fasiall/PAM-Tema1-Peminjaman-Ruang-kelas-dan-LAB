package com.example.tugas_minggu2

import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.SaranPeminjaman
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanUiState
import com.example.tugas_minggu2.ui.asisten.AsistenPeminjamanViewModel
import com.example.tugas_minggu2.ui.screen.DetailUiState
import com.example.tugas_minggu2.ui.screen.DetailViewModel
import kotlinx.coroutines.CompletableDeferred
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
import kotlin.test.assertTrue

private class FakeAsistenSukses(
    private val hasil: SaranPeminjaman = SaranPeminjaman(
        jenisRuang = "Laboratorium Komputer",
        ruangan = "Labtek 1 Lab Komputer A",
        prioritas = "Tinggi",
        alasan = "Praktikum resmi butuh komputer"
    )
) : AsistenPeminjaman {
    var jumlahPanggilan = 0
    override suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman> {
        jumlahPanggilan++
        return Result.success(hasil)
    }
}

private class FakeAsistenGagal : AsistenPeminjaman {
    override suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman> =
        Result.failure(RuntimeException("Simulasi gagal tanpa jaringan"))
}

private class FakeAsistenTertunda(
    private val penunda: CompletableDeferred<Result<SaranPeminjaman>>
) : AsistenPeminjaman {
    var jumlahPanggilan = 0
    override suspend fun sarankan(deskripsiKebutuhan: String): Result<SaranPeminjaman> {
        jumlahPanggilan++
        return penunda.await()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelDanUiStateTest {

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
    fun test01_asistenStateAwal_kosong() {
        val vm = AsistenPeminjamanViewModel(FakeAsistenSukses())
        assertEquals(AsistenPeminjamanUiState.Kosong, vm.ui.value)
    }

    @Test
    fun test02_asistenMintaInputKosong_tetapKosongTanpaPanggilFake() = runTest {
        val fake = FakeAsistenSukses()
        val vm = AsistenPeminjamanViewModel(fake)
        vm.minta("   ")
        advanceUntilIdle()
        assertEquals(AsistenPeminjamanUiState.Kosong, vm.ui.value)
        assertEquals(0, fake.jumlahPanggilan)
    }

    @Test
    fun test03_asistenMintaBerhasil_stateMenjadiSaran() = runTest {
        val vm = AsistenPeminjamanViewModel(FakeAsistenSukses())
        vm.minta("Praktikum mobile 40 mahasiswa di Labtek 1")
        advanceUntilIdle()
        val state = vm.ui.value
        assertTrue(state is AsistenPeminjamanUiState.Saran)
        assertEquals("Laboratorium Komputer", state.isi.jenisRuang)
        assertEquals("Labtek 1 Lab Komputer A", state.isi.ruangan)
        assertEquals("Tinggi", state.isi.prioritas)
    }

    @Test
    fun test04_asistenMintaGagal_stateMenjadiGagalDenganPesanRamah() = runTest {
        val vm = AsistenPeminjamanViewModel(FakeAsistenGagal())
        vm.minta("Rapat himpunan sore ini")
        advanceUntilIdle()
        val state = vm.ui.value
        assertTrue(state is AsistenPeminjamanUiState.Gagal)
        assertTrue(state.pesan.contains("manual", ignoreCase = true))
    }

    @Test
    fun test05_asistenAbaikanSetelahSaran_kembaliKeKosong() = runTest {
        val vm = AsistenPeminjamanViewModel(FakeAsistenSukses())
        vm.minta("Kuliah pengganti di GKU 1")
        advanceUntilIdle()
        assertTrue(vm.ui.value is AsistenPeminjamanUiState.Saran)
        vm.abaikan()
        assertEquals(AsistenPeminjamanUiState.Kosong, vm.ui.value)
    }

    @Test
    fun test06_asistenAbaikanSetelahGagal_kembaliKeKosong() = runTest {
        val vm = AsistenPeminjamanViewModel(FakeAsistenGagal())
        vm.minta("Belajar kelompok di GKU 2")
        advanceUntilIdle()
        assertTrue(vm.ui.value is AsistenPeminjamanUiState.Gagal)
        vm.abaikan()
        assertEquals(AsistenPeminjamanUiState.Kosong, vm.ui.value)
    }

    @Test
    fun test07_asistenMintaSaatMemuat_abaikanPanggilanGanda() = runTest {
        val penunda = CompletableDeferred<Result<SaranPeminjaman>>()
        val fake = FakeAsistenTertunda(penunda)
        val vm = AsistenPeminjamanViewModel(fake)

        vm.minta("Permintaan pertama")
        testDispatcher.scheduler.runCurrent()
        assertEquals(AsistenPeminjamanUiState.Memuat, vm.ui.value)

        vm.minta("Permintaan kedua saat memuat")
        testDispatcher.scheduler.runCurrent()
        assertEquals(1, fake.jumlahPanggilan)

        penunda.complete(
            Result.success(
                SaranPeminjaman("Ruang Kelas", "GKU 1 R201", "Sedang", "Rapat")
            )
        )
        advanceUntilIdle()
        assertTrue(vm.ui.value is AsistenPeminjamanUiState.Saran)
    }

    @Test
    fun test08_detailStateAwal_memuat() {
        val vm = DetailViewModel(FakeRepositoriPeminjaman())
        assertEquals(DetailUiState.Memuat, vm.uiState.value)
    }

    @Test
    fun test09_detailMuatIdValid_stateBerhasilDanDataCocok() {
        val vm = DetailViewModel(FakeRepositoriPeminjaman())
        vm.muatDetail("P001")
        val state = vm.uiState.value
        assertTrue(state is DetailUiState.Berhasil)
        assertEquals("P001", state.peminjaman.idPeminjaman)
        assertEquals("Ahmad Fauzi", state.peminjaman.namaPeminjam)
    }

    @Test
    fun test10_detailMuatIdTidakValid_stateGagalMenyebutId() {
        val vm = DetailViewModel(FakeRepositoriPeminjaman())
        vm.muatDetail("P999")
        val state = vm.uiState.value
        assertTrue(state is DetailUiState.Gagal)
        assertTrue(state.pesan.contains("P999"))
    }
}
