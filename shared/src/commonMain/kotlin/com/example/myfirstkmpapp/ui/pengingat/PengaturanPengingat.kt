package com.example.myfirstkmpapp.ui.pengingat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.StatusIzinNotifikasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Izin hanya diminta setelah pengguna membaca penjelasan dan menekan Lanjutkan. */
@Composable
fun PengaturanPengingat(pemberitahu: Pemberitahu, sesi: SesiBelajar? = null) {
    val status by pemberitahu.statusIzin.collectAsState()
    val scope = rememberCoroutineScope()
    var tampilPenjelasan by remember { mutableStateOf(false) }
    var sibuk by remember { mutableStateOf(false) }
    var pesan by remember { mutableStateOf<String?>(null) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, pemberitahu) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) pemberitahu.perbaruiStatus()
        }
        lifecycle.addObserver(observer)
        pemberitahu.perbaruiStatus()
        onDispose { lifecycle.removeObserver(observer) }
    }
    fun jalankan(mintaIzin: Boolean) {
        if (sibuk) return
        sibuk = true
        pesan = null
        scope.launch {
            try {
                val izin = if (mintaIzin) pemberitahu.mintaIzin() else pemberitahu.statusIzin.value
                pesan = when {
                    izin != StatusIzinNotifikasi.DIIZINKAN ->
                        "Izin belum diberikan. Kamu tetap dapat melihat dan membuat sesi belajar."
                    sesi == null -> "Notifikasi diizinkan. Pilih sesi di Beranda untuk mengaktifkan pengingat."
                    else -> pemberitahu.aktifkanPengingat(sesi).fold(
                        onSuccess = { "Pengingat sesi berhasil diaktifkan." },
                        onFailure = { "Pengingat belum berhasil diaktifkan. Silakan coba lagi." },
                    )
                }
            } catch (batal: CancellationException) { throw batal }
            catch (_: Exception) { pesan = "Pengingat belum tersedia. Sesi belajarmu tetap dapat digunakan." }
            finally { sibuk = false }
        }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pengingat Sesi Belajar", fontWeight = FontWeight.SemiBold)
            Text(when (status) {
                StatusIzinNotifikasi.DIIZINKAN -> "Status izin: Diizinkan"
                StatusIzinNotifikasi.DITOLAK -> "Status izin: Ditolak"
                StatusIzinNotifikasi.BELUM_DIMINTA -> "Status izin: Belum diminta"
            })
            Text("Pengingat bersifat opsional. Semua fitur sesi tetap tersedia jika kamu menolak izin.",
                style = MaterialTheme.typography.bodySmall)
            if (!pemberitahu.tersedia) {
                Text("Layanan notifikasi belum dihubungkan pada platform ini.")
            } else if (status == StatusIzinNotifikasi.DITOLAK && pemberitahu.ditolakPermanen()) {
                Text("Izin dinonaktifkan oleh sistem. Kamu bisa mengubahnya melalui pengaturan aplikasi.")
                OutlinedButton(onClick = {
                    try { pemberitahu.bukaPengaturan() }
                    catch (_: Exception) { pesan = "Buka pengaturan notifikasi aplikasi melalui pengaturan perangkat." }
                }, enabled = !sibuk) { Text("Buka Pengaturan") }
            } else {
                Button(onClick = {
                    if (status == StatusIzinNotifikasi.DIIZINKAN) jalankan(false)
                    else tampilPenjelasan = true
                }, enabled = !sibuk && (sesi != null || status != StatusIzinNotifikasi.DIIZINKAN)) {
                    Text(if (sibuk) "Memproses…" else if (sesi == null) "Aktifkan Notifikasi" else "Aktifkan Pengingat Sesi")
                }
            }
            pesan?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
    if (tampilPenjelasan) {
        AlertDialog(
            onDismissRequest = { tampilPenjelasan = false },
            title = { Text("Izinkan pengingat sesi?") },
            text = { Text("Aplikasi memerlukan izin notifikasi untuk mengingatkan sesi yang kamu pilih. Kamu bisa menolak atau mengubahnya nanti di pengaturan perangkat.") },
            confirmButton = { TextButton(onClick = { tampilPenjelasan = false; jalankan(true) }) { Text("Lanjutkan") } },
            dismissButton = { TextButton(onClick = { tampilPenjelasan = false }) { Text("Nanti saja") } },
        )
    }
}
