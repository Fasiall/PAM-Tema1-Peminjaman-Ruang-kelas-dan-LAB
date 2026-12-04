package com.example.tugas_minggu2.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranPeminjaman(
    val jenisRuang: String,
    val ruangan: String,
    val prioritas: String,
    val alasan: String = ""
)
