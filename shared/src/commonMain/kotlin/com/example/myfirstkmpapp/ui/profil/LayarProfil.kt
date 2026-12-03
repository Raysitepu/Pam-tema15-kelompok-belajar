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
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.ui.pengingat.PengaturanPengingat

@Composable
fun LayarProfil(pemberitahu: Pemberitahu) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kelompok 15", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Tema 15: Kelompok Belajar")
                Text("Pengembangan Aplikasi Mobile · Teknik Informatika ITERA")
                PengaturanPengingat(pemberitahu)
            }
        }
        items(daftarAnggota, key = { it.nim }) { AnggotaCard(it) }
    }
}
