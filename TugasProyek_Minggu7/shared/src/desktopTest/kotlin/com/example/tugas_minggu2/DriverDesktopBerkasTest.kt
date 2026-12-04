package com.example.tugas_minggu2

import com.example.tugas_minggu2.data.DrafPeminjaman
import com.example.tugas_minggu2.data.SumberPeminjamanOffline
import com.example.tugas_minggu2.data.local.DriverFactory
import com.example.tugas_minggu2.data.network.PeminjamanApi
import com.example.tugas_minggu2.database.AppDatabase
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DriverDesktopBerkasTest {

    @Test
    fun dataBertahanSetelahDriverDitutupDanDibukaUlang() {
        val fileDb = File.createTempFile("peminjaman_test_", ".db").apply {
            delete()
        }
        try {
            // Sesi 1: buat database berbasis berkas, simpan data, lalu tutup driver
            val driver1 = DriverFactory.dariBerkas(fileDb).createDriver()
            val db1 = AppDatabase(driver1)
            db1.ruangLabQueries.simpan(
                idRuang = "R-PERSIST",
                namaRuangan = "Lab Jaringan GKU 2",
                kapasitas = 36L,
                jenis = "LAB",
                fasilitasDeskripsi = "Router, Switch, AC",
                statusKetersediaan = "Tersedia",
                urlGambar = null
            )
            driver1.close()

            assertTrue(fileDb.exists(), "Berkas database SQLite harus tercipta di disk")

            // Sesi 2: buka ulang driver dari berkas yang sama tanpa memanggil Schema.create lagi
            val driver2 = DriverFactory.dariBerkas(fileDb).createDriver()
            val db2 = AppDatabase(driver2)
            val tersimpan = db2.ruangLabQueries.byId("R-PERSIST").executeAsOneOrNull()
            driver2.close()

            assertNotNull(tersimpan, "Data harus tetap bertahan setelah dibuka ulang")
            assertEquals("Lab Jaringan GKU 2", tersimpan.namaRuangan)
            assertEquals(36L, tersimpan.kapasitas)
        } finally {
            fileDb.delete()
        }
    }

    @Test
    fun drafFormKembaliSetelahAplikasiDibukaUlang() {
        val fileDb = File.createTempFile("draf_test_", ".db").apply {
            delete()
        }
        try {
            // Sesi 1: pengguna mengetik di form, draf tersimpan otomatis
            val driver1 = DriverFactory.dariBerkas(fileDb).createDriver()
            SumberPeminjamanOffline(AppDatabase(driver1), PeminjamanApi()).simpanDraf(
                DrafPeminjaman(
                    namaPeminjam = "Rina Kartika",
                    nimPeminjam = "124140099",
                    namaRuangan = "Lab Pemrograman 2",
                    tanggalPeminjaman = "2026-12-10",
                    catatan = "Praktikum PAM"
                )
            )
            driver1.close()

            // Sesi 2: aplikasi dibuka ulang, draf dibaca kembali dari berkas
            val driver2 = DriverFactory.dariBerkas(fileDb).createDriver()
            val draf = SumberPeminjamanOffline(AppDatabase(driver2), PeminjamanApi()).ambilDraf()
            driver2.close()

            assertNotNull(draf, "Draf harus kembali setelah aplikasi dibuka ulang")
            assertEquals("Rina Kartika", draf.namaPeminjam)
            assertEquals("Lab Pemrograman 2", draf.namaRuangan)
        } finally {
            fileDb.delete()
        }
    }
}
