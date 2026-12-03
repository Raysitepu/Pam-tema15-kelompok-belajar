package com.example.myfirstkmpapp.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
        return pernahDiminta && !activity.shouldShowRequestPermissionRationale(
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
            val manager = activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val kanal = NotificationChannel(
                    ID_KANAL,
                    "Pengingat Sesi Belajar",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Notifikasi pengingat jadwal diskusi Kelompok Belajar Tema 15."
                }
                manager.createNotificationChannel(kanal)
                Notification.Builder(activity, ID_KANAL)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(activity)
            }

            val ikon = activity.applicationInfo.icon.takeIf { it != 0 }
                ?: android.R.drawable.ic_dialog_info
            val notifikasi = builder
                .setSmallIcon(ikon)
                .setContentTitle("Pengingat: ${sesi.judul.substringAfter(": ")}")
                .setContentText("${sesi.mataKuliah.nama} · ${sesi.waktuMulai}")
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = activity.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            return when {
                granted -> StatusIzinNotifikasi.DIIZINKAN
                prefs.getBoolean(KUNCI_PERNAH_DIMINTA, false) -> StatusIzinNotifikasi.DITOLAK
                else -> StatusIzinNotifikasi.BELUM_DIMINTA
            }
        }
        val manager = activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val aktif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.areNotificationsEnabled()
        } else {
            true
        }
        return if (aktif) StatusIzinNotifikasi.DIIZINKAN else StatusIzinNotifikasi.DITOLAK
    }

    private companion object {
        const val ID_KANAL = "pengingat_sesi"
        const val NAMA_PREFS = "pengingat_izin_prefs"
        const val KUNCI_PERNAH_DIMINTA = "izin_notifikasi_pernah_diminta"
    }
}
