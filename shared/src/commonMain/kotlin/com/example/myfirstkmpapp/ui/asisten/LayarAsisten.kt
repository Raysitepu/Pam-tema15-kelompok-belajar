package com.example.myfirstkmpapp.ui.asisten

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Kerangka tab Asisten untuk integrasi Gemini pada P9. */
@Composable
fun LayarAsisten() {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Card(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Asisten Persiapan Sesi", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Susun topik, agenda, dan jadwal belajar bersama dari catatanmu.")
                Text("Fitur saran AI akan tersedia pada Pertemuan 9.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Saran nantinya dapat ditinjau dan diedit sebelum disimpan. Hindari memasukkan data pribadi atau NIM.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
