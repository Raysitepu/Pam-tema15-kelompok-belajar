package com.example.myfirstkmpapp.platform

import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

class PemberitahuIos : Pemberitahu {

    private val _statusIzin = MutableStateFlow(StatusIzinNotifikasi.BELUM_DIMINTA)
    override val statusIzin: StateFlow<StatusIzinNotifikasi> = _statusIzin.asStateFlow()

    override fun perbaruiStatus() {
        UNUserNotificationCenter.currentNotificationCenter()
            .getNotificationSettingsWithCompletionHandler { settings ->
                _statusIzin.value = when (settings?.authorizationStatus) {
                    UNAuthorizationStatusAuthorized,
                    UNAuthorizationStatusProvisional -> StatusIzinNotifikasi.DIIZINKAN
                    UNAuthorizationStatusDenied -> StatusIzinNotifikasi.DITOLAK
                    else -> StatusIzinNotifikasi.BELUM_DIMINTA
                }
            }
    }

    override fun ditolakPermanen(): Boolean = _statusIzin.value == StatusIzinNotifikasi.DITOLAK

    override suspend fun mintaIzin(): StatusIzinNotifikasi =
        suspendCancellableCoroutine { cont ->
            val opsi = UNAuthorizationOptionAlert or
                    UNAuthorizationOptionSound or
                    UNAuthorizationOptionBadge
            UNUserNotificationCenter.currentNotificationCenter()
                .requestAuthorizationWithOptions(opsi) { diizinkan, _ ->
                    val hasil = if (diizinkan) {
                        StatusIzinNotifikasi.DIIZINKAN
                    } else {
                        StatusIzinNotifikasi.DITOLAK
                    }
                    _statusIzin.value = hasil
                    if (cont.isActive) cont.resume(hasil)
                }
        }

    override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> {
        if (_statusIzin.value != StatusIzinNotifikasi.DIIZINKAN) {
            return Result.failure(IllegalStateException("Izin notifikasi belum diberikan."))
        }
        return suspendCancellableCoroutine { cont ->
            val konten = UNMutableNotificationContent().apply {
                setTitle("Pengingat Sesi Belajar")
                setBody("${sesi.judul} · ${sesi.mataKuliah.nama} (${sesi.waktuMulai})")
                setSound(UNNotificationSound.defaultSound())
            }
            val pemicu = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                timeInterval = 1.0,
                repeats = false,
            )
            val permintaan = UNNotificationRequest.requestWithIdentifier(
                identifier = "pengingat-sesi-${sesi.id}",
                content = konten,
                trigger = pemicu,
            )
            UNUserNotificationCenter.currentNotificationCenter()
                .addNotificationRequest(permintaan) { error ->
                    val hasil = if (error == null) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IllegalStateException(error.localizedDescription))
                    }
                    if (cont.isActive) cont.resume(hasil)
                }
        }
    }

    override fun bukaPengaturan() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        val app = UIApplication.sharedApplication
        if (app.canOpenURL(url)) {
            app.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
        }
    }
}