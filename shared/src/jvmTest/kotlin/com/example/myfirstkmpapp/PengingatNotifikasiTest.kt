package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.platform.PemberitahuPalsu
import com.example.myfirstkmpapp.platform.StatusIzinNotifikasi
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import com.example.myfirstkmpapp.ui.detail.DetailSesiUiState
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import com.example.myfirstkmpapp.ui.pengingat.PengaturanPengingat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Unit & UI test pengingat notifikasi (graceful degradation saat izin ditolak) — Nadia Anatashiva (123140060). */
@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTestApi::class)
class PengingatNotifikasiTest {

    private lateinit var store: ViewModelStore

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        PenyimpananSesiBelajar.reset()
        store = ViewModelStore()
    }

    @AfterTest
    fun teardown() {
        store.clear()
        PenyimpananSesiBelajar.reset()
        Dispatchers.resetMain()
    }

    @Test
    fun fiturSimpanDanDetailTetapNormalSaatIzinNotifikasiDitolak() = runTest {
        val pemberitahu = PemberitahuPalsu(
            statusAwal = StatusIzinNotifikasi.DITOLAK,
            hasilMintaIzin = StatusIzinNotifikasi.DITOLAK,
            permanenDitolak = true,
        )
        val awalJumlah = PenyimpananSesiBelajar.daftar.value.size

        val formVm = FormSesiViewModel()
        store.put("form", formVm)
        formVm.ubahJudul("Belajar Tanpa Izin Notifikasi")
        formVm.ubahWaktuMulai("2026-11-10T19:00")
        formVm.ubahTempatAtauLink("Lab IF")
        formVm.simpan()
        advanceUntilIdle()

        val daftarTerbaru = PenyimpananSesiBelajar.daftar.value
        assertEquals(awalJumlah + 1, daftarTerbaru.size)
        val sesiBaru = daftarTerbaru.first()

        val detailVm = DetailSesiViewModel(sesiBaru.id)
        store.put("detail", detailVm)
        val detailState = detailVm.uiState.first { it !is DetailSesiUiState.Memuat }
        val berhasil = assertIs<DetailSesiUiState.Berhasil>(detailState)
        assertEquals(sesiBaru.id, berhasil.sesi.id)

        val hasilPengingat = pemberitahu.aktifkanPengingat(sesiBaru)
        assertTrue(hasilPengingat.isFailure)
        assertTrue(pemberitahu.sesiDiingatkan.isEmpty())
        assertTrue(pemberitahu.ditolakPermanen())
    }

    @Test
    fun simulasiPerubahanIzinDanAktivasiPengingatBekerjaSesuaiStatus() = runTest {
        val pemberitahu = PemberitahuPalsu(
            statusAwal = StatusIzinNotifikasi.BELUM_DIMINTA,
            hasilMintaIzin = StatusIzinNotifikasi.DIIZINKAN,
        )
        val sesi = daftarSesiBelajarContoh.first()

        assertEquals(StatusIzinNotifikasi.DIIZINKAN, pemberitahu.mintaIzin())
        assertEquals(1, pemberitahu.jumlahMintaIzin)
        assertTrue(pemberitahu.aktifkanPengingat(sesi).isSuccess)
        assertEquals(listOf(sesi), pemberitahu.sesiDiingatkan)

        pemberitahu.simulasikanIzin(StatusIzinNotifikasi.DITOLAK, ditolakPermanen = true)
        assertTrue(pemberitahu.ditolakPermanen())
        pemberitahu.bukaPengaturan()
        assertEquals(1, pemberitahu.jumlahBukaPengaturan)
    }

    @Test
    fun uiPengingatMenanganiJalurDiizinkanDanDitolakPermanen() = runComposeUiTest {
        val sesi = daftarSesiBelajarContoh.first()
        val palsuDiizinkan = PemberitahuPalsu(
            statusAwal = StatusIzinNotifikasi.BELUM_DIMINTA,
            hasilMintaIzin = StatusIzinNotifikasi.DIIZINKAN,
        )
        setContent {
            MaterialTheme { PengaturanPengingat(pemberitahu = palsuDiizinkan, sesi = sesi) }
        }
        onNodeWithText("Aktifkan Pengingat Sesi").performClick()
        onNodeWithText("Lanjutkan").performClick()
        onNodeWithText("Pengingat sesi berhasil diaktifkan.").assertIsDisplayed()
        runOnIdle { assertEquals(listOf(sesi), palsuDiizinkan.sesiDiingatkan) }
    }

    @Test
    fun uiPengingatMenampilkanBukaPengaturanSaatDitolakPermanen() = runComposeUiTest {
        val sesi = daftarSesiBelajarContoh.first()
        val palsuDitolak = PemberitahuPalsu(
            statusAwal = StatusIzinNotifikasi.DITOLAK,
            hasilMintaIzin = StatusIzinNotifikasi.DITOLAK,
            permanenDitolak = true,
        )
        setContent {
            MaterialTheme { PengaturanPengingat(pemberitahu = palsuDitolak, sesi = sesi) }
        }
        onNodeWithText("Status izin: Ditolak").assertIsDisplayed()
        onNodeWithText("Buka Pengaturan").performClick()
        runOnIdle { assertEquals(1, palsuDitolak.jumlahBukaPengaturan) }
    }
}
