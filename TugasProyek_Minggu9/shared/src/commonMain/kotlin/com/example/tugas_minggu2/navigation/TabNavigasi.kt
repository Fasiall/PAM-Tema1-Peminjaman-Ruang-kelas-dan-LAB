package com.example.tugas_minggu2.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

data class TabNavigasi(
    val label: String,
    val ikon: ImageVector,
    val rute: Any
)

val TAB_UTAMA = listOf(
    TabNavigasi("Beranda", Icons.Default.Home, RuteBeranda),
    TabNavigasi("Ruangan", Icons.Default.MeetingRoom, RuteRuangan),
    TabNavigasi("Profil", Icons.Default.Person, RuteProfil)
)

fun pindahTab(nav: NavController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
