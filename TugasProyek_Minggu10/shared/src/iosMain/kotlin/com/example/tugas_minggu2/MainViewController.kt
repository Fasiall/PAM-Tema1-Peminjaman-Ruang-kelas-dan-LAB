package com.example.tugas_minggu2

import androidx.compose.ui.window.ComposeUIViewController
import com.example.tugas_minggu2.data.local.DriverFactory

fun MainViewController() = ComposeUIViewController {
    App(driverFactory = DriverFactory())
}
