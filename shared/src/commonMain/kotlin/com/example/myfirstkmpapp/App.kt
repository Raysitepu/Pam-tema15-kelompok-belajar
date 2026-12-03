package com.example.myfirstkmpapp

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.myfirstkmpapp.ai.buatAsistenSesi
import com.example.myfirstkmpapp.ui.LayarSesiBelajar
import com.example.myfirstkmpapp.ui.FormSesiScreen
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.asisten.LayarAsisten

private enum class LayarTugas9 { DAFTAR, ASISTEN, FORM }

@Composable
@Preview
fun App(kunciGemini: String = "") {
    var layar by rememberSaveable { mutableStateOf(LayarTugas9.DAFTAR) }
    var layarSebelumnya by rememberSaveable { mutableStateOf(LayarTugas9.DAFTAR) }
    val formViewModel = viewModel { FormSesiViewModel() }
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
                if (layar != LayarTugas9.FORM) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = layar == LayarTugas9.DAFTAR,
                            onClick = { layar = LayarTugas9.DAFTAR },
                            icon = { Text("Sesi", fontWeight = FontWeight.Bold) },
                            label = { Text("Beranda") },
                        )
                        NavigationBarItem(
                            selected = layar == LayarTugas9.ASISTEN,
                            onClick = { layar = LayarTugas9.ASISTEN },
                            icon = { Text("AI", fontWeight = FontWeight.Bold) },
                            label = { Text("Asisten") },
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (layar) {
                    LayarTugas9.DAFTAR -> LayarSesiBelajar(onBuatSesi = {
                        formViewModel.resetForm()
                        layarSebelumnya = LayarTugas9.DAFTAR
                        layar = LayarTugas9.FORM
                    })
                    LayarTugas9.ASISTEN -> LayarAsisten(
                        viewModel = asistenViewModel,
                        onPakaiDiForm = { saran ->
                            formViewModel.resetForm()
                            formViewModel.terapkanSaran(saran)
                            layarSebelumnya = LayarTugas9.ASISTEN
                            layar = LayarTugas9.FORM
                        },
                    )
                    LayarTugas9.FORM -> FormSesiScreen(
                        viewModel = formViewModel,
                        onKembali = { layar = layarSebelumnya },
                        onSelesai = { layar = LayarTugas9.DAFTAR }
                    )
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

/**
 * Header aplikasi yang menampilkan judul tema, deskripsi, dan info platform aktif via expect/actual.
 */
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

