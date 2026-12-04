package com.example.tugas_minggu2

import com.example.tugas_minggu2.ui.screen.FormPeminjamanUiState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormPeminjamanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        val state = FormPeminjamanUiState()                 // Arrange
        val hasil = state.bisaKirim                         // Act
        assertFalse(hasil)                                  // Assert
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        val state = FormPeminjamanUiState(judul = "   ", lokasi = "GKU 1 R201")
        assertFalse(state.bisaKirim)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        val state = FormPeminjamanUiState(judul = "Praktikum Mobile", lokasi = "GKU 1 R201")
        assertTrue(state.bisaKirim)
    }

    @Test
    fun sedangMengirimTidakBisaDikirimLagi() {
        val state = FormPeminjamanUiState(
            judul = "Praktikum Mobile",
            lokasi = "GKU 1 R201",
            sedangMengirim = true
        )
        assertFalse(state.bisaKirim)
    }
}
