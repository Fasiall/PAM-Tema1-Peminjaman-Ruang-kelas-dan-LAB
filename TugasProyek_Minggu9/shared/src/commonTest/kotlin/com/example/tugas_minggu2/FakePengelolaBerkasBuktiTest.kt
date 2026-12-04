package com.example.tugas_minggu2

import com.example.tugas_minggu2.platform.FakePengelolaBerkasBukti
import com.example.tugas_minggu2.platform.HasilAksiPlatform
import com.example.tugas_minggu2.platform.StatusIzin
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FakePengelolaBerkasBuktiTest {

    @Test
    fun izinDiterima_pilihBerkas_berhasil() = runBlocking {
        val fake = FakePengelolaBerkasBukti()
        fake.apakahBisaMemberiIzin = true

        val status = fake.mintaIzin()
        assertEquals(StatusIzin.Diterima, status)

        val hasil = fake.pilihBerkasBukti()
        assertTrue(hasil is HasilAksiPlatform.Berhasil)
        assertEquals("surat_izin_peminjaman_lab.pdf", hasil.data.namaBerkas)
    }

    @Test
    fun izinDitolak_pilihBerkas_mengembalikanIzinDitolakDanBukaPengaturan() = runBlocking {
        val fake = FakePengelolaBerkasBukti()
        fake.apakahBisaMemberiIzin = false

        val status = fake.mintaIzin()
        assertEquals(StatusIzin.Ditolak, status)

        val hasil = fake.pilihBerkasBukti()
        assertTrue(hasil is HasilAksiPlatform.IzinDitolak)

        fake.bukaPengaturanAplikasi()
        assertEquals(1, fake.jumlahBukaPengaturanDipanggil)
    }
}
