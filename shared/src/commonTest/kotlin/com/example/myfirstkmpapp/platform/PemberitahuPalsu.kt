package com.example.myfirstkmpapp.platform

import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementasi palsu [Pemberitahu] untuk mensimulasikan izin diterima/ditolak pada unit & UI test.
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 8.
 */
class PemberitahuPalsu(
    statusAwal: StatusIzinNotifikasi = StatusIzinNotifikasi.BELUM_DIMINTA,
    private var hasilMintaIzin: StatusIzinNotifikasi = StatusIzinNotifikasi.DIIZINKAN,
    private var permanenDitolak: Boolean = false,
    private var hasilAktifkan: Result<Unit> = Result.success(Unit),
) : Pemberitahu {

    private val _statusIzin = MutableStateFlow(statusAwal)
    override val statusIzin: StateFlow<StatusIzinNotifikasi> = _statusIzin.asStateFlow()

    var jumlahMintaIzin: Int = 0
        private set
    var jumlahBukaPengaturan: Int = 0
        private set
    val sesiDiingatkan = mutableListOf<SesiBelajar>()

    fun simulasikanIzin(
        status: StatusIzinNotifikasi,
        ditolakPermanen: Boolean = false,
    ) {
        _statusIzin.value = status
        hasilMintaIzin = status
        permanenDitolak = ditolakPermanen
    }

    override fun ditolakPermanen(): Boolean = permanenDitolak

    override suspend fun mintaIzin(): StatusIzinNotifikasi {
        jumlahMintaIzin++
        _statusIzin.value = hasilMintaIzin
        return hasilMintaIzin
    }

    override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> {
        if (_statusIzin.value != StatusIzinNotifikasi.DIIZINKAN) {
            return Result.failure(IllegalStateException("Izin notifikasi belum diberikan."))
        }
        return hasilAktifkan.onSuccess { sesiDiingatkan += sesi }
    }

    override fun bukaPengaturan() {
        jumlahBukaPengaturan++
    }
}
