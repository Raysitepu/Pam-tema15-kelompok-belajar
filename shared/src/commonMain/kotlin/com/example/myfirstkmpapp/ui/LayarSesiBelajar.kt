package com.example.myfirstkmpapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstkmpapp.daftarAnggota
import com.example.myfirstkmpapp.data.cariSesi
import com.example.myfirstkmpapp.data.filterBerdasarkanStatus
import com.example.myfirstkmpapp.data.urutkanBerdasarkanWaktu
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar

private data class PilihanStatus(val label: String, val status: StatusSesiBelajar?)

private val pilihanStatus = listOf(
    PilihanStatus("Semua", null),
    PilihanStatus("Dijadwalkan", StatusSesiBelajar.Dijadwalkan),
    PilihanStatus("Berlangsung", StatusSesiBelajar.Berlangsung("")),
    PilihanStatus("Selesai", StatusSesiBelajar.Selesai(""))
)

@Composable
fun LayarSesiBelajar(
    onTambahSesi: () -> Unit,
    onPilihSesi: (Int) -> Unit,
    viewModel: DaftarSesiViewModel = viewModel { DaftarSesiViewModel() },
) {
    val uiState by viewModel.uiState.collectAsState()
    var kataKunci by rememberSaveable { mutableStateOf("") }
    var indeksStatus by rememberSaveable { mutableIntStateOf(0) }
    var terbaruDulu by rememberSaveable { mutableStateOf(true) }
    var tampilKelompok by rememberSaveable { mutableStateOf(false) }

    val posisiDaftar = key(kataKunci, indeksStatus, terbaruDulu) {
        rememberLazyListState()
    }
    val sedangMemuat = uiState is DaftarSesiUiState.Memuat ||
            (uiState as? DaftarSesiUiState.Berhasil)?.sedangMenyegarkan == true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambahSesi,
                modifier = Modifier.testTag(DaftarSesiTestTag.TOMBOL_BUAT_SESI),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Text("+", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text("Buat Sesi", fontWeight = FontWeight.SemiBold)
                }
            )
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxWidth().fillMaxHeight()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "TEMA 15 / IF ITERA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text("Sesi belajar", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { viewModel.muatUlang() },
                        enabled = !sedangMemuat,
                        modifier = Modifier.testTag(DaftarSesiTestTag.TOMBOL_SEGARKAN),
                    ) {
                        Text(if (sedangMemuat) "Menyinkronkan..." else "Segarkan")
                    }
                    TextButton(onClick = { tampilKelompok = true }) { Text("Kelompok") }
                }
                Text(
                    "Temukan teman diskusi untuk mata kuliahmu.",
                    modifier = Modifier.padding(start = 20.dp, top = 4.dp, bottom = 14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (val state = uiState) {
                    is DaftarSesiUiState.Memuat -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.testTag(DaftarSesiTestTag.INDIKATOR_MEMUAT)
                                )
                                Text(
                                    "Memuat daftar sesi belajar...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is DaftarSesiUiState.Gagal -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(DaftarSesiTestTag.KARTU_GAGAL),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        "Gagal memuat data",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        state.pesan,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { viewModel.muatUlang() },
                                        modifier = Modifier.testTag(DaftarSesiTestTag.TOMBOL_COBA_LAGI),
                                    ) {
                                        Text("Coba lagi")
                                    }
                                }
                            }
                        }
                    }

                    is DaftarSesiUiState.Berhasil -> {
                        val daftarSesi = state.daftar
                        val sesiTerlihat = remember(daftarSesi, kataKunci, indeksStatus, terbaruDulu) {
                            daftarSesi
                                .filterBerdasarkanStatus(pilihanStatus[indeksStatus].status)
                                .cariSesi(kataKunci)
                                .urutkanBerdasarkanWaktu(terbaruDulu)
                        }
                        val jumlahMataKuliah = daftarSesi.map { it.mataKuliah.kode }.distinct().size
                        val jumlahDijadwalkan = daftarSesi.filterBerdasarkanStatus(StatusSesiBelajar.Dijadwalkan).size

                        state.pesanOffline?.let { pesan ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                                    .testTag(DaftarSesiTestTag.BANNER_OFFLINE),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$pesan Data tersimpan lokal tetap ditampilkan.",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    TextButton(onClick = { viewModel.muatUlang() }) {
                                        Text("Coba lagi")
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Belajar bersama", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "$jumlahMataKuliah mata kuliah · $jumlahDijadwalkan dijadwalkan",
                                        color = Color.White.copy(alpha = 0.85f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${daftarSesi.size}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                    Text("total sesi", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = kataKunci,
                            onValueChange = { kataKunci = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                                .testTag(DaftarSesiTestTag.KOLOM_CARI),
                            label = { Text("Cari sesi atau mata kuliah") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = {
                                val warna = MaterialTheme.colorScheme.onSurfaceVariant
                                Canvas(Modifier.size(22.dp)) {
                                    drawCircle(warna, size.width * 0.29f, Offset(size.width * 0.4f, size.height * 0.4f), style = Stroke(2.dp.toPx()))
                                    drawLine(warna, Offset(size.width * 0.62f, size.height * 0.62f), Offset(size.width * 0.9f, size.height * 0.9f), 2.dp.toPx())
                                }
                            },
                            trailingIcon = if (kataKunci.isNotEmpty()) {
                                { TextButton(onClick = { kataKunci = "" }) { Text("Hapus") } }
                            } else null
                        )
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pilihanStatus.forEachIndexed { indeks, pilihan ->
                                FilterChip(
                                    selected = indeksStatus == indeks,
                                    onClick = { indeksStatus = indeks },
                                    label = { Text(pilihan.label) }
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${sesiTerlihat.size} sesi ditemukan",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = { terbaruDulu = !terbaruDulu }) {
                                Text(if (terbaruDulu) "Paling akhir ↓" else "Paling awal ↑")
                            }
                        }
                        LazyColumn(
                            state = posisiDaftar,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag(DaftarSesiTestTag.DAFTAR_SESI),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (sesiTerlihat.isEmpty()) {
                                item {
                                    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Belum ada sesi yang cocok", fontWeight = FontWeight.SemiBold)
                                        Text("Coba kata kunci atau status lain.", style = MaterialTheme.typography.bodyMedium)
                                        TextButton(onClick = { kataKunci = ""; indeksStatus = 0 }) { Text("Atur ulang pencarian") }
                                    }
                                }
                            }
                            items(sesiTerlihat, key = { it.id }) { sesi ->
                                KartuSesiBelajar(sesi = sesi, onKlik = { onPilihSesi(sesi.id) })
                            }
                        }
                    }
                }
            }
        }
    }
    if (tampilKelompok) {
        AlertDialog(
            onDismissRequest = { tampilKelompok = false },
            title = { Text("Kelompok belajar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    daftarAnggota.forEach { anggota ->
                        Column {
                            Text(anggota.nama, fontWeight = FontWeight.SemiBold)
                            Text("${anggota.nim} · ${anggota.peran}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { tampilKelompok = false }) { Text("Tutup") } }
        )
    }
}