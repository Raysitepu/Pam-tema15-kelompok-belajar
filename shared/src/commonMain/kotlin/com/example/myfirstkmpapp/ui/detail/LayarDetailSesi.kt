package com.example.myfirstkmpapp.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import com.example.myfirstkmpapp.ui.LabelStatusSesi
import com.example.myfirstkmpapp.ui.formatWaktuSesi
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.ui.pengingat.PengaturanPengingat

/** Penanda semantik stabil untuk UI test layar detail sesi belajar. */
object DetailSesiTestTag {
    const val KEMBALI = "detail_kembali"
    const val MEMUAT = "detail_memuat"
    const val TIDAK_DITEMUKAN = "detail_tidak_ditemukan"
    const val KODE_SKS = "detail_kode_sks"
    const val JUDUL = "detail_judul"
    const val TOMBOL_MEETING = "detail_tombol_meeting"
}

/**
 * Layar penuh rincian sesi belajar (upgrade dari DialogDetailSesi untuk navigasi P5).
 * Dikerjakan oleh Nadia Anatashiva (123140060).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarDetailSesi(
    id: Int,
    onKembali: () -> Unit,
    pemberitahu: Pemberitahu,
    viewModel: DetailSesiViewModel = viewModel(key = "detail-$id") { DetailSesiViewModel(id) },
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Detail Sesi Belajar", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(
                        onClick = onKembali,
                        modifier = Modifier.testTag(DetailSesiTestTag.KEMBALI),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (val ui = state) {
                DetailSesiUiState.Memuat -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.testTag(DetailSesiTestTag.MEMUAT))
                    }
                }

                DetailSesiUiState.TidakDitemukan -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Card(
                            modifier = Modifier
                                .widthIn(max = 520.dp)
                                .fillMaxWidth()
                                .testTag(DetailSesiTestTag.TIDAK_DITEMUKAN),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Sesi belajar tidak ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Data sesi dengan ID #$id tidak tersedia atau sudah dihapus.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(onClick = onKembali) {
                                    Text("Kembali ke Daftar")
                                }
                            }
                        }
                    }
                }

                is DetailSesiUiState.Berhasil -> {
                    KontenDetailSesi(sesi = ui.sesi, pemberitahu = pemberitahu)
                }
            }
        }
    }
}

@Composable
private fun KontenDetailSesi(sesi: SesiBelajar, pemberitahu: Pemberitahu) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${sesi.mataKuliah.kode} · ${sesi.mataKuliah.sks} SKS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(DetailSesiTestTag.KODE_SKS),
            )
            LabelStatusSesi(status = sesi.status)
        }

        Text(
            text = sesi.judul.substringAfter(": "),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag(DetailSesiTestTag.JUDUL),
        )

        KartuInfoDetail(
            label = "Mata Kuliah",
            isi = sesi.mataKuliah.nama,
        )

        KartuInfoDetail(
            label = "Jadwal Sesi Belajar",
            isi = formatWaktuSesi(sesi.waktuMulai),
        )

        val (labelLokasi, detailLokasi) = when (val s = sesi.status) {
            StatusSesiBelajar.Dijadwalkan -> Pair(
                "Status & Lokasi",
                if (sesi.tautanMeeting != null) "Pertemuan Daring (Online)" else "Tatap muka (ruang akan dikabarkan)",
            )
            is StatusSesiBelajar.Berlangsung -> Pair(
                "Ruang Diskusi (Sedang Berjalan)",
                s.ruang,
            )
            is StatusSesiBelajar.Selesai -> Pair(
                "Catatan Hasil Diskusi",
                s.catatan,
            )
        }
        KartuInfoDetail(label = labelLokasi, isi = detailLokasi)

        val tautan = sesi.tautanMeeting
        if (tautan != null) {
            KartuInfoDetail(label = "Tautan Pertemuan", isi = tautan)
            Button(
                onClick = { uriHandler.openUri(tautan) },
                modifier = Modifier.fillMaxWidth().testTag(DetailSesiTestTag.TOMBOL_MEETING),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Buka Tautan Meeting", fontWeight = FontWeight.SemiBold)
            }
        }

        PengaturanPengingat(pemberitahu, sesi)
    }
}

@Composable
private fun KartuInfoDetail(label: String, isi: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = isi,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
