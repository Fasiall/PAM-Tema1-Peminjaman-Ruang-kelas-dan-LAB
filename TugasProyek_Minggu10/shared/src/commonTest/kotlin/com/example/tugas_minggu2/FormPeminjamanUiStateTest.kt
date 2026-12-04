package com.example.tugas_minggu2

import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanUiState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormPeminjamanUiStateTest {

    @Test
    fun formKosongTidakBisaDisimpan() {
        val state = FormPeminjamanUiState() // Arrange
        val hasil = state.bisaSimpan        // Act
        assertFalse(hasil)                  // Assert
    }

    @Test
    fun spasiSajaTidakBisaDisimpan() {
        val state = FormPeminjamanUiState( // Arrange
            namaPeminjam = "   ",
            nimPeminjam = "        ",
            namaRuangan = "   ",
            tanggalPeminjaman = "        "
        )
        val hasil = state.bisaSimpan        // Act
        assertFalse(hasil)                  // Assert
    }

    @Test
    fun isianValidBisaDisimpan() {
        val state = FormPeminjamanUiState( // Arrange
            namaPeminjam = "Rina Kartika",
            nimPeminjam = "124140099",
            namaRuangan = "Labtek 1 Lab Komputer A",
            tanggalPeminjaman = "2026-12-10"
        )
        val hasil = state.bisaSimpan        // Act
        assertTrue(hasil)                   // Assert
    }

    @Test
    fun sedangMenyimpanTidakBisaDisimpan() {
        val state = FormPeminjamanUiState( // Arrange
            namaPeminjam = "Rina Kartika",
            nimPeminjam = "124140099",
            namaRuangan = "Labtek 1 Lab Komputer A",
            tanggalPeminjaman = "2026-12-10",
            sedangMenyimpan = true
        )
        val hasil = state.bisaSimpan        // Act
        assertFalse(hasil)                  // Assert
    }
}
