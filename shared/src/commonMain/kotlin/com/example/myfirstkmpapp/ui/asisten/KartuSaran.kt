package com.example.myfirstkmpapp.ui.asisten

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myfirstkmpapp.ai.DAFTAR_MATA_KULIAH
import com.example.myfirstkmpapp.ai.SaranSesi

@Composable
fun KartuSaran(
    saran: SaranSesi,
    onPakai: () -> Unit,
    onAbaikan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val namaMataKuliah = DAFTAR_MATA_KULIAH
        .firstOrNull { it.kode == saran.mataKuliahKode }
        ?.nama
    val labelMataKuliah = if (namaMataKuliah != null) {
        "${saran.mataKuliahKode} · $namaMataKuliah"
    } else {
        saran.mataKuliahKode
    }

    Card(
        modifier = modifier.fillMaxWidth().testTag(AsistenTestTag.KARTU_SARAN),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "Saran AI (dapat diedit sebelum disimpan)",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag(AsistenTestTag.LABEL_SARAN_AI),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Text(
                text = saran.judulSaran,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            BarisRincianSaran(label = "Mata Kuliah", nilai = labelMataKuliah)
            BarisRincianSaran(label = "Rekomendasi Jadwal", nilai = saran.rekomendasiJadwal)
            BarisRincianSaran(label = "Agenda Ringkas", nilai = saran.agendaRingkas)

            if (saran.alasan.isNotBlank()) {
                BarisRincianSaran(label = "Alasan", nilai = saran.alasan)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onAbaikan,
                    modifier = Modifier.weight(1f).testTag(AsistenTestTag.ABAIKAN),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Abaikan")
                }
                Button(
                    onClick = onPakai,
                    modifier = Modifier.weight(1f).testTag(AsistenTestTag.PAKAI_DI_FORM),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Pakai di Form")
                }
            }
        }
    }
}

@Composable
private fun BarisRincianSaran(label: String, nilai: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
