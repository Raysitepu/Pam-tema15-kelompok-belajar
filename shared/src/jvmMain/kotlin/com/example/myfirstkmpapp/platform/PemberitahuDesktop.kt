package com.example.myfirstkmpapp.platform

import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.awt.Color
import java.awt.GraphicsEnvironment
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage

class PemberitahuDesktop : Pemberitahu {

    private val _statusIzin = MutableStateFlow(StatusIzinNotifikasi.DIIZINKAN)
    override val statusIzin: StateFlow<StatusIzinNotifikasi> = _statusIzin.asStateFlow()

    private var trayIcon: TrayIcon? = null

    override fun ditolakPermanen(): Boolean = false

    override suspend fun mintaIzin(): StatusIzinNotifikasi {
        _statusIzin.value = StatusIzinNotifikasi.DIIZINKAN
        return _statusIzin.value
    }

    override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> {
        if (_statusIzin.value != StatusIzinNotifikasi.DIIZINKAN) {
            return Result.failure(IllegalStateException("Izin notifikasi belum diberikan."))
        }
        val judul = "Pengingat Sesi Belajar"
        val isi = "${sesi.judul} · ${sesi.mataKuliah.nama} (${sesi.waktuMulai})"
        return runCatching {
            val ikon = siapkanTrayIcon()
            if (ikon != null) {
                ikon.displayMessage(judul, isi, TrayIcon.MessageType.INFO)
            } else {
                println("[PemberitahuDesktop] $judul: $isi")
            }
        }
    }

    override fun bukaPengaturan() {
        println("[PemberitahuDesktop] Pengaturan notifikasi dikelola melalui pengaturan sistem operasi.")
    }

    fun tutup() {
        val ikon = trayIcon ?: return
        trayIcon = null
        runCatching {
            if (!GraphicsEnvironment.isHeadless() && SystemTray.isSupported()) {
                SystemTray.getSystemTray().remove(ikon)
            }
        }
    }

    private fun siapkanTrayIcon(): TrayIcon? {
        if (GraphicsEnvironment.isHeadless() || !SystemTray.isSupported()) return null
        trayIcon?.let { return it }
        return runCatching {
            val gambar = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB).apply {
                val g = createGraphics()
                g.color = Color(0x51, 0x45, 0xB8)
                g.fillOval(1, 1, 14, 14)
                g.dispose()
            }
            val baru = TrayIcon(gambar, "Kelompok Belajar - Pengingat Sesi").apply {
                isImageAutoSize = true
            }
            SystemTray.getSystemTray().add(baru)
            trayIcon = baru
            baru
        }.getOrNull()
    }
}