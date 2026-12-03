package com.example.myfirstkmpapp.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementasi [Pemberitahu] khusus Android dengan NotificationChannel,
 * runtime permission POST_NOTIFICATIONS (SDK 33+), dan intent ke Pengaturan aplikasi.
 * Dikerjakan oleh Marcel Kevin Togap Siagian (123140054) untuk Checkpoint 8.
 */
class PemberitahuAndroid(
    private val activity: Activity,
    private val mintaIzinLauncher: suspend () -> Boolean,
) : Pemberitahu {

    private val prefs = activity.getSharedPreferences(NAMA_PREFS, Context.MODE_PRIVATE)
    private val _statusIzin = MutableStateFlow(bacaStatusSaatIni())
    override val statusIzin: StateFlow<StatusIzinNotifikasi> = _statusIzin.asStateFlow()

    override fun perbaruiStatus() {
        _statusIzin.value = bacaStatusSaatIni()
    }

    override fun ditolakPermanen(): Boolean {
        val status = bacaStatusSaatIni()
        _statusIzin.value = status
        if (status != StatusIzinNotifikasi.DITOLAK) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        val pernahDiminta = prefs.getBoolean(KUNCI_PERNAH_DIMINTA, false)
        return pernahDiminta && !ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.POST_NOTIFICATIONS,
        )
    }

    override suspend fun mintaIzin(): StatusIzinNotifikasi {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            perbaruiStatus()
            return _statusIzin.value
        }
        val saatIni = bacaStatusSaatIni()
        if (saatIni == StatusIzinNotifikasi.DIIZINKAN) {
            _statusIzin.value = saatIni
            return saatIni
        }
        prefs.edit().putBoolean(KUNCI_PERNAH_DIMINTA, true).apply()
        val diizinkan = mintaIzinLauncher()
        val hasil = if (diizinkan) StatusIzinNotifikasi.DIIZINKAN else StatusIzinNotifikasi.DITOLAK
        _statusIzin.value = hasil
        return hasil
    }

    @SuppressLint("MissingPermission")
    override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> {
        perbaruiStatus()
        if (_statusIzin.value != StatusIzinNotifikasi.DIIZINKAN) {
            return Result.failure(IllegalStateException("Izin notifikasi belum diberikan."))
        }
        return try {
            val manager = NotificationManagerCompat.from(activity)
            val kanal = NotificationChannelCompat.Builder(
                ID_KANAL,
                NotificationManagerCompat.IMPORTANCE_DEFAULT,
            )
                .setName("Pengingat Sesi Belajar")
                .setDescription("Notifikasi pengingat jadwal diskusi Kelompok Belajar Tema 15.")
                .build()
            manager.createNotificationChannel(kanal)

            val ikon = activity.applicationInfo.icon.takeIf { it != 0 }
                ?: android.R.drawable.ic_dialog_info
            val notifikasi = NotificationCompat.Builder(activity, ID_KANAL)
                .setSmallIcon(ikon)
                .setContentTitle("Pengingat: ${sesi.judul.substringAfter(": ")}")
                .setContentText("${sesi.mataKuliah.nama} · ${sesi.waktuMulai}")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            manager.notify(sesi.id, notifikasi)
            Result.success(Unit)
        } catch (e: SecurityException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun bukaPengaturan() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", activity.packageName, null),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(intent)
    }

    private fun bacaStatusSaatIni(): StatusIzinNotifikasi {
        val manager = NotificationManagerCompat.from(activity)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            return when {
                granted -> StatusIzinNotifikasi.DIIZINKAN
                prefs.getBoolean(KUNCI_PERNAH_DIMINTA, false) -> StatusIzinNotifikasi.DITOLAK
                else -> StatusIzinNotifikasi.BELUM_DIMINTA
            }
        }
        return if (manager.areNotificationsEnabled()) {
            StatusIzinNotifikasi.DIIZINKAN
        } else {
            StatusIzinNotifikasi.DITOLAK
        }
    }

    private companion object {
        const val ID_KANAL = "pengingat_sesi"
        const val NAMA_PREFS = "pengingat_izin_prefs"
        const val KUNCI_PERNAH_DIMINTA = "izin_notifikasi_pernah_diminta"
    }
}
