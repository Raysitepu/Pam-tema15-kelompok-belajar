package com.example.myfirstkmpapp.platform

import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class StatusIzinNotifikasi { DIIZINKAN, DITOLAK, BELUM_DIMINTA }

/** Adapter Android/iOS/Desktop tidak boleh meminta izin saat konstruksi. */
interface Pemberitahu {
    val statusIzin: StateFlow<StatusIzinNotifikasi>
    val tersedia: Boolean get() = true
    fun ditolakPermanen(): Boolean
    suspend fun mintaIzin(): StatusIzinNotifikasi
    /** Hanya dipanggil setelah izin DIIZINKAN; adapter menjadwalkan notifikasi platform. */
    suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit>
    fun bukaPengaturan()
    fun perbaruiStatus() {}
}

/** Digunakan saat adapter notifikasi perangkat belum tersedia. */
object PemberitahuBelumTerpasang : Pemberitahu {
    override val statusIzin = MutableStateFlow(StatusIzinNotifikasi.BELUM_DIMINTA).asStateFlow()
    override val tersedia = false
    override fun ditolakPermanen() = false
    override suspend fun mintaIzin() = statusIzin.value
    override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> =
        Result.failure(IllegalStateException("Layanan notifikasi belum dihubungkan pada platform ini."))
    override fun bukaPengaturan() = Unit
}
