package com.example.myfirstkmpapp.ui.asisten

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstkmpapp.ai.SaranSesi

private data class ContohCatatan(val label: String, val teks: String)

private val daftarContohCepat = listOf(
    ContohCatatan(
        label = "Navigasi PAM",
        teks = "Bahas Navigation Compose dan ViewModel buat tugas PAM malam ini jam 19.30",
    ),
    ContohCatatan(
        label = "SQL & 3NF",
        teks = "Latihan SQL Join sama normalisasi 3NF Basis Data sebelum kuis besok sore",
    ),
    ContohCatatan(
        label = "Scheduling OS",
        teks = "Review manajemen memori dan CPU scheduling Sistem Operasi minggu ini",
    ),
)

@Composable
fun LayarAsisten(
    onPakaiDiForm: (SaranSesi) -> Unit,
    viewModel: AsistenViewModel = viewModel { AsistenViewModel() },
    modifier: Modifier = Modifier,
) {
    val catatan by viewModel.catatan.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val sedangMemuat = uiState is AsistenUiState.Memuat

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column {
                    Text(
                        text = "TEMA 15 / IF ITERA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = "Asisten Sesi AI",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tulis catatan belajar singkat untuk menyusun saran judul, mata kuliah, jadwal, dan agenda sesi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "Catatan privasi: Jangan menuliskan NIM, nomor HP, alamat, atau data pribadi lainnya di kolom catatan.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Contoh cepat",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        daftarContohCepat.forEach { contoh ->
                            AssistChip(
                                onClick = { viewModel.ubahCatatan(contoh.teks) },
                                enabled = !sedangMemuat,
                                label = { Text(contoh.label) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { viewModel.ubahCatatan(it) },
                    modifier = Modifier.fillMaxWidth().testTag(AsistenTestTag.CATATAN),
                    enabled = !sedangMemuat,
                    label = { Text("Catatan rencana belajar") },
                    placeholder = { Text("Contoh: Bahas Ktor & JSON buat persiapan presentasi besok malam") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Saran AI selalu ditinjau dulu di form sebelum disimpan.")
                            Text("${catatan.length}/$BATAS_KARAKTER_CATATAN")
                        }
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (catatan.isNotEmpty() || uiState !is AsistenUiState.Kosong) {
                        OutlinedButton(
                            onClick = { viewModel.bersihkanSemua() },
                            enabled = !sedangMemuat,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Bersihkan")
                        }
                    }
                    Button(
                        onClick = { viewModel.mintaSaran() },
                        enabled = !sedangMemuat,
                        modifier = Modifier.weight(1f).testTag(AsistenTestTag.MINTA_SARAN),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (sedangMemuat) "Meminta Saran..." else "Minta Saran AI")
                    }
                }

                when (val state = uiState) {
                    is AsistenUiState.Kosong -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Belum ada saran ditampilkan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Isi catatan di atas atau pilih contoh cepat, lalu tekan \"Minta Saran AI\". Hasilnya dapat diedit di form sebelum disimpan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is AsistenUiState.Memuat -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.testTag(AsistenTestTag.MEMUAT))
                                Text(
                                    text = "Menyusun saran sesi belajar...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is AsistenUiState.Saran -> {
                        KartuSaran(
                            saran = state.isi,
                            onPakai = { onPakaiDiForm(state.isi) },
                            onAbaikan = { viewModel.abaikanSaran() },
                        )
                    }

                    is AsistenUiState.Gagal -> {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag(AsistenTestTag.ERROR),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Tidak dapat membuat saran",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = state.pesan,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.mintaSaran() }) {
                                        Text("Coba lagi")
                                    }
                                    TextButton(onClick = { viewModel.abaikanSaran() }) {
                                        Text("Tutup")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
