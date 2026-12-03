package com.example.myfirstkmpapp.ui.navigasi

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import kotlinx.serialization.Serializable

/** Rute bertipe untuk lima layar utama aplikasi Tema 15 (Kelompok Belajar). */
@Serializable
data object RuteBeranda

@Serializable
data class RuteDetail(val id: Int)

@Serializable
data object RuteForm

@Serializable
data object RuteAsisten

@Serializable
data object RuteProfil

/** Metadata item NavigationBar untuk tiga tab tingkat atas. */
data class TabUtama(
    val label: String,
    val ikon: ImageVector,
    val rute: Any,
)

val TAB_UTAMA = listOf(
    TabUtama("Beranda", Icons.Default.Home, RuteBeranda),
    TabUtama("Asisten", Icons.Default.Face, RuteAsisten),
    TabUtama("Profil", Icons.Default.Person, RuteProfil),
)

/** Menentukan apakah destinasi aktif termasuk tab utama yang menampilkan bottom navigation. */
fun NavDestination?.apakahTabUtama(): Boolean =
    TAB_UTAMA.any { this?.hasRoute(it.rute::class) == true }

/** Berpindah antar tab tanpa menumpuk back stack dan menjaga state tiap tab. */
fun pindahTab(navController: NavController, rute: Any) {
    navController.navigate(rute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
