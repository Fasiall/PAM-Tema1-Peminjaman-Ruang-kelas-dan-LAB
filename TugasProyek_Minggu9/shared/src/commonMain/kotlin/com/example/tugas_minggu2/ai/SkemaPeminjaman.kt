package com.example.tugas_minggu2.ai

import kotlinx.serialization.Serializable

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null
)

val SKEMA_PEMINJAMAN = Skema(
    type = "OBJECT",
    properties = mapOf(
        "jenisRuang" to Skema("STRING", enum = JENIS_RUANG),
        "ruangan" to Skema("STRING", enum = RUANGAN_TERSEDIA),
        "prioritas" to Skema("STRING", enum = PRIORITAS),
        "alasan" to Skema("STRING")
    ),
    required = listOf(
        "jenisRuang",
        "ruangan",
        "prioritas"
    )
)
