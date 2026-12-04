package com.example.tugas_minggu2

import com.example.tugas_minggu2.ai.JENIS_RUANG
import com.example.tugas_minggu2.ai.PRIORITAS
import com.example.tugas_minggu2.ai.RUANGAN_TERSEDIA
import com.example.tugas_minggu2.ai.SKEMA_PEMINJAMAN
import com.example.tugas_minggu2.ai.SaranPeminjaman
import com.example.tugas_minggu2.ai.permintaanPeminjaman
import com.example.tugas_minggu2.ai.susunPromptPeminjaman
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AsistenPeminjamanTest {

    @Test
    fun promptMemuatEmpatBagianDanDeskripsiDiAkhir() {
        val deskripsi = "Praktikum pemrograman mobile 40 mahasiswa di Labtek 1"
        val prompt = susunPromptPeminjaman(deskripsi)

        assertTrue(prompt.contains("Kamu membantu admin pengelola peminjaman"))
        assertTrue(prompt.contains("Jenis ruang:"))
        assertTrue(prompt.contains("Jawab hanya dengan JSON"))
        assertTrue(prompt.contains("Contoh:"))
        assertTrue(prompt.trimEnd().endsWith("Deskripsi kebutuhan peminjam: $deskripsi"))
    }

    @Test
    fun skemaDanPermintaanStructuredOutputValid() {
        val req = permintaanPeminjaman(susunPromptPeminjaman("Rapat himpunan"))

        assertEquals("application/json", req.generationConfig.responseMimeType)
        assertEquals("OBJECT", req.generationConfig.responseSchema.type)
        assertEquals(listOf("jenisRuang", "ruangan", "prioritas"), SKEMA_PEMINJAMAN.required)
        assertEquals(JENIS_RUANG, SKEMA_PEMINJAMAN.properties?.get("jenisRuang")?.enum)
        assertEquals(RUANGAN_TERSEDIA, SKEMA_PEMINJAMAN.properties?.get("ruangan")?.enum)
        assertEquals(PRIORITAS, SKEMA_PEMINJAMAN.properties?.get("prioritas")?.enum)
    }

    @Test
    fun decodeJsonSaranPeminjamanBerhasil() {
        val raw = """
            {
              "jenisRuang": "Laboratorium Komputer",
              "ruangan": "Labtek 1 Lab Komputer A",
              "prioritas": "Tinggi",
              "alasan": "Praktikum resmi membutuhkan PC lab."
            }
        """.trimIndent()

        val saran = Json { ignoreUnknownKeys = true }.decodeFromString<SaranPeminjaman>(raw)
        assertEquals("Laboratorium Komputer", saran.jenisRuang)
        assertEquals("Labtek 1 Lab Komputer A", saran.ruangan)
        assertEquals("Tinggi", saran.prioritas)
    }
}
