package com.example.myfirstkmpapp.ui.profil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myfirstkmpapp.AnggotaCard
import com.example.myfirstkmpapp.daftarAnggota

@Composable
fun LayarProfil() {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kelompok 15", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Tema 15: Kelompok Belajar")
                Text("Pengembangan Aplikasi Mobile · Teknik Informatika ITERA")
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Pengaturan Pengingat", fontWeight = FontWeight.SemiBold)
                        Text("Notifikasi perangkat akan tersedia pada Pertemuan 8. Izin hanya diminta saat kamu memilih mengaktifkan pengingat.")
                    }
                }
            }
        }
        items(daftarAnggota, key = { it.nim }) { AnggotaCard(it) }
    }
}
