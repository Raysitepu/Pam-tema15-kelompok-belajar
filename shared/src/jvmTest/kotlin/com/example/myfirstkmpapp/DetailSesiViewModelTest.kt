package com.example.myfirstkmpapp

import androidx.lifecycle.ViewModelStore
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import com.example.myfirstkmpapp.platform.PemberitahuPalsu
import com.example.myfirstkmpapp.platform.StatusIzinNotifikasi
import com.example.myfirstkmpapp.ui.detail.DetailSesiUiState
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DetailSesiViewModelTest {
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
    fun stateAwalSebelumDikumpulkanAdalahMemuat() {
        val vm = DetailSesiViewModel(id = 1)
        store.put("detail-awal", vm)
        assertIs<DetailSesiUiState.Memuat>(vm.uiState.value)
    }

    @Test
    fun idValidMenghasilkanStateBerhasilDenganDataSesuai() = runTest {
        val target = daftarSesiBelajarContoh.first()
        val vm = DetailSesiViewModel(id = target.id)
        store.put("detail-valid", vm)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        val state = assertIs<DetailSesiUiState.Berhasil>(vm.uiState.value)
        assertEquals(target.id, state.sesi.id)
        assertEquals(target.judul, state.sesi.judul)
        job.cancel()
    }

    @Test
    fun idTidakDitemukanMenghasilkanStateTidakDitemukan() = runTest {
        val vm = DetailSesiViewModel(id = 9999)
        store.put("detail-kosong", vm)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        assertIs<DetailSesiUiState.TidakDitemukan>(vm.uiState.value)
        job.cancel()
    }

    @Test
    fun sesiBaruDiPenyimpananOtomatisMemperbaruiStateDetail() = runTest {
        val idBaru = PenyimpananSesiBelajar.idBerikutnya()
        val vm = DetailSesiViewModel(id = idBaru)
        store.put("detail-reaktif", vm)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()
        assertIs<DetailSesiUiState.TidakDitemukan>(vm.uiState.value)

        val sesiBaru = SesiBelajar(
            id = idBaru,
            judul = "Bedah Navigasi Compose",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            waktuMulai = "Kamis, 19:00",
            tautanMeeting = null,
            status = StatusSesiBelajar.Dijadwalkan
        )
        PenyimpananSesiBelajar.tambah(sesiBaru)
        advanceUntilIdle()

        val state = assertIs<DetailSesiUiState.Berhasil>(vm.uiState.value)
        assertEquals("Bedah Navigasi Compose", state.sesi.judul)
        job.cancel()
    }

    @Test
    fun sumberKustomMemuatStatusBerlangsungDanStatusIzinNotifikasiTerjaga() = runTest {
        val sesi = SesiBelajar(
            id = 77,
            judul = "Koin DI & Testing",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            waktuMulai = "2026-12-04T13:00",
            tautanMeeting = null,
            status = StatusSesiBelajar.Berlangsung("Lab Multimedia"),
        )
        val vm = DetailSesiViewModel(id = 77, sumberDaftar = flowOf(listOf(sesi)))
        store.put("detail-kustom", vm)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        val state = assertIs<DetailSesiUiState.Berhasil>(vm.uiState.value)
        assertEquals(StatusSesiBelajar.Berlangsung("Lab Multimedia"), state.sesi.status)

        val pemberitahu = PemberitahuPalsu(statusAwal = StatusIzinNotifikasi.DIIZINKAN)
        assertEquals(StatusIzinNotifikasi.DIIZINKAN, pemberitahu.statusIzin.value)
        pemberitahu.aktifkanPengingat(state.sesi)
        assertEquals(listOf(state.sesi), pemberitahu.sesiDiingatkan)
        job.cancel()
    }
}