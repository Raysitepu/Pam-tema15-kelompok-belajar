package com.example.myfirstkmpapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myfirstkmpapp.ai.buatAsistenSesi
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.PenyimpanDrafSql
import com.example.myfirstkmpapp.data.local.SumberDaftarSesi
import com.example.myfirstkmpapp.data.local.SumberDaftarSesiDummy
import com.example.myfirstkmpapp.data.local.SumberSesiOffline
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.data.remote.buatClient
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuBelumTerpasang
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
import com.example.myfirstkmpapp.ui.FormSesiScreen
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import com.example.myfirstkmpapp.ui.LayarSesiBelajar
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.asisten.LayarAsisten
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import com.example.myfirstkmpapp.ui.detail.LayarDetailSesi
import com.example.myfirstkmpapp.ui.navigasi.RuteAsisten
import com.example.myfirstkmpapp.ui.navigasi.RuteBeranda
import com.example.myfirstkmpapp.ui.navigasi.RuteDetail
import com.example.myfirstkmpapp.ui.navigasi.RuteForm
import com.example.myfirstkmpapp.ui.navigasi.RuteProfil
import com.example.myfirstkmpapp.ui.navigasi.TAB_UTAMA
import com.example.myfirstkmpapp.ui.navigasi.apakahTabUtama
import com.example.myfirstkmpapp.ui.navigasi.pindahTab
import com.example.myfirstkmpapp.ui.profil.LayarProfil

@Composable
@Preview
fun App(
    kunciGemini: String = "",
    pemberitahu: Pemberitahu = PemberitahuBelumTerpasang,
    driverFactory: DriverFactory? = null,
) {
    val driver = remember(driverFactory) { driverFactory?.buatDriver() }
    val database = remember(driver) { driver?.let { KelompokBelajarDatabase(it) } }
    val httpClient = remember(driverFactory) { if (driverFactory != null) buatClient() else null }
    val sumberDaftar: SumberDaftarSesi = remember(database, httpClient) {
        if (database != null && httpClient != null) {
            SumberSesiOffline(db = database, api = SesiApi(httpClient))
        } else {
            SumberDaftarSesiDummy()
        }
    }
    val penyimpanDraf = remember(database) {
        database?.let { PenyimpanDrafSql(it.drafSesiQueries) }
    }

    DisposableEffect(driver, httpClient) {
        onDispose {
            httpClient?.close()
            driver?.close()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val formViewModel = viewModel { FormSesiViewModel(penyimpanDraf = penyimpanDraf) }
    val daftarViewModel = viewModel { DaftarSesiViewModel(sumberDaftar) }
    val asistenViewModel = viewModel(key = kunciGemini) {
        AsistenViewModel(asisten = buatAsistenSesi(kunciGemini))
    }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF5145B8),
            background = Color(0xFFF5F6FA),
            surface = Color.White,
            onSurface = Color(0xFF1D2438),
            onSurfaceVariant = Color(0xFF626A7D)
        )
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (backStackEntry?.destination.apakahTabUtama()) {
                    NavigationBar {
                        TAB_UTAMA.forEach { tab ->
                            NavigationBarItem(
                                selected = backStackEntry?.destination?.hasRoute(tab.rute::class) == true,
                                onClick = { pindahTab(navController, tab.rute) },
                                icon = { Icon(tab.ikon, contentDescription = null) },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RuteBeranda,
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                composable<RuteBeranda> {
                    LayarSesiBelajar(
                        onTambahSesi = {
                            formViewModel.resetForm()
                            navController.navigate(RuteForm)
                        },
                        onPilihSesi = { navController.navigate(RuteDetail(it)) },
                        viewModel = daftarViewModel,
                    )
                }
                composable<RuteDetail> { entry ->
                    val rute = entry.toRoute<RuteDetail>()
                    LayarDetailSesi(
                        id = rute.id,
                        pemberitahu = pemberitahu,
                        onKembali = { navController.popBackStack() },
                        viewModel = viewModel(key = "detail-${rute.id}") {
                            DetailSesiViewModel(
                                id = rute.id,
                                sumberDaftar = sumberDaftar.pantauSemua(),
                            )
                        },
                    )
                }
                composable<RuteForm> {
                    FormSesiScreen(
                        viewModel = formViewModel,
                        onKembali = { navController.popBackStack() },
                        onSelesai = { navController.popBackStack() }
                    )
                }
                composable<RuteAsisten> {
                    LayarAsisten(
                        viewModel = asistenViewModel,
                        onPakaiDiForm = { saran ->
                            formViewModel.resetForm()
                            formViewModel.terapkanSaran(saran)
                            navController.navigate(RuteForm)
                        },
                    )
                }
                composable<RuteProfil> {
                    LayarProfil(pemberitahu)
                }
            }
        }
    }
}

@Composable
fun SesiBelajarSection() {
    var tampilInfo by remember { mutableStateOf(false) }
    Button(onClick = { tampilInfo = !tampilInfo }) {
        Text(if (tampilInfo) "Tutup Info" else "Info Sesi Belajar")
    }
    AnimatedVisibility(tampilInfo) {
        Text("Sabtu & Minggu, 19.30 WIB di Lab IF")
    }
}

@Composable
fun AppHeader(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tema 15: Kelompok Belajar",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Aplikasi kolaborasi dan koordinasi kelompok belajar mahasiswa IF ITERA.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Platform: ${getPlatform().name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}