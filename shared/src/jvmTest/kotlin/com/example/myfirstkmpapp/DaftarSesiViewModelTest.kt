package com.example.myfirstkmpapp

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.di.daftarModulAplikasi
import com.example.myfirstkmpapp.di.modulPlatformDesktop
import com.example.myfirstkmpapp.fakes.DrafUji
import com.example.myfirstkmpapp.fakes.SumberUji
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuDesktop
import com.example.myfirstkmpapp.ui.DaftarSesiUiState
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarSesiViewModelTest {

    private val dataContoh = daftarSesiBelajarContoh.take(3)

    @BeforeTest
    fun siapkan() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun bersihkan() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun suksesMemuatDaftarMenghasilkanStateBerhasilTanpaBannerOffline() = runTest {
        val sumber = SumberUji(awal = dataContoh)
        val viewModel = DaftarSesiViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = assertIs<DaftarSesiUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(3, state.daftar.size)
        assertNull(state.pesanOffline)
        assertEquals(1, sumber.jumlahSegarkan)
    }

    @Test
    fun serverGagalDenganCacheMenampilkanDataLokalDanBannerOffline() = runTest {
        val sumber = SumberUji(
            awal = dataContoh,
            gagalSaatSegarkan = IllegalStateException("Connection refused"),
        )
        val viewModel = DaftarSesiViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = assertIs<DaftarSesiUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(3, state.daftar.size)
        assertNotNull(state.pesanOffline)
        assertTrue(state.pesanOffline.contains("offline", ignoreCase = true))
    }

    @Test
    fun serverGagalTanpaCacheMenghasilkanStateGagal() = runTest {
        val sumber = SumberUji(
            awal = emptyList(),
            gagalSaatSegarkan = IllegalStateException("timeout saat menghubungi server"),
        )
        val viewModel = DaftarSesiViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = assertIs<DaftarSesiUiState.Gagal>(viewModel.uiState.value)
        assertTrue(state.pesan.contains("lama", ignoreCase = true))
    }

    @Test
    fun muatUlangBerhasilMenghapusBannerOfflineDanMemperbaruiData() = runTest {
        val sumber = SumberUji(
            awal = dataContoh.take(1),
            gagalSaatSegarkan = IllegalStateException("network unreachable"),
        )
        val viewModel = DaftarSesiViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()
        val awal = assertIs<DaftarSesiUiState.Berhasil>(viewModel.uiState.value)
        assertNotNull(awal.pesanOffline)

        sumber.gagalSaatSegarkan = null
        sumber.hasilSegarkanBerikutnya = dataContoh
        viewModel.muatUlang()
        advanceUntilIdle()

        val baru = assertIs<DaftarSesiUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(3, baru.daftar.size)
        assertNull(baru.pesanOffline)
        assertEquals(2, sumber.jumlahSegarkan)
    }

    @Test
    fun drafUjiDanModulPlatformDesktopBerfungsiSesuaiKontrak() = runTest {
        val drafUji = DrafUji()
        val draf = DrafSesiForm("Diskusi Koin", "IF25-22017", "2026-12-06T19:00", true, "https://meet.google.com/abc")
        drafUji.simpan(draf)
        assertEquals(draf, drafUji.ambil())
        drafUji.hapus()
        assertNull(drafUji.ambil())

        val koinApp = startKoin {
            allowOverride(true)
            modules(
                daftarModulAplikasi(
                    modulTambahan = listOf(
                        modulPlatformDesktop(
                            pemberitahu = PemberitahuDesktop(),
                            dbUrl = JdbcSqliteDriver.IN_MEMORY,
                        )
                    )
                )
            )
        }
        assertIs<PemberitahuDesktop>(koinApp.koin.get<Pemberitahu>())
    }
}