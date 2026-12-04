package com.example.tugas_minggu2

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.tugas_minggu2.data.local.DriverFactory
import java.io.File
import java.util.Properties

private fun bacaGeminiApiKey(): String {
    val berkasLokal = listOf(File("local.properties"), File("../local.properties"))
        .firstOrNull { it.exists() } ?: return ""
    return Properties().apply { berkasLokal.inputStream().use(::load) }
        .getProperty("GEMINI_API_KEY", "")
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Peminjaman Ruang Kelas & LAB"
    ) {
        App(
            driverFactory = DriverFactory(),
            geminiApiKey = bacaGeminiApiKey()
        )
    }
}
