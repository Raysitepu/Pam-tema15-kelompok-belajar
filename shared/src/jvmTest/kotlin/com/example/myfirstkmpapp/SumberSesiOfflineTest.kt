package com.example.myfirstkmpapp

import androidx.lifecycle.ViewModelStore
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.SumberSesiOffline
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import com.example.myfirstkmpapp.ui.DaftarSesiUiState
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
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
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit test SQLite in-memory untuk [SumberSesiOffline] dan perilaku offline-first [DaftarSesiViewModel].
 * Dikerjakan oleh Marcel Kevin Togap Siagian (123140054) untuk Checkpoint 7.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SumberSesiOfflineTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var store: ViewModelStore

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        store = ViewModelStore()
    }

    @AfterTest
    fun teardown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun contohSesi(id: Int, judul: String, status: StatusSesiBelajar): SesiBelajar = SesiBelajar(
        id = id,
        judul = judul,
        mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
        waktuMulai = "2026-11-05T19:30",
        tautanMeeting = if (status is StatusSesiBelajar.Dijadwalkan) "https://meet.example/$id" else null,
        status = status,
    )

    @Test
    fun segarkanMenyimpanAtomikDanCacheLamaTetapUtuhSaatApiError() = runTest(testDispatcher) {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val db = KelompokBelajarDatabase(driver)
            var harusGagal = false
            val dataServer = listOf(
                contohSesi(1, "PAM: SQLDelight", StatusSesiBelajar.Dijadwalkan),
                contohSesi(2, "BD: Transaksi", StatusSesiBelajar.Berlangsung("Lab IF")),
                contohSesi(3, "SO: Ringkasan", StatusSesiBelajar.Selesai("Selesai dibahas")),
            )

            val sumber = SumberSesiOffline(
                db = db,
                ambilDariServer = {
                    if (harusGagal) throw IllegalStateException("Mode pesawat aktif")
                    dataServer
                },
                ioDispatcher = testDispatcher,
            )

            sumber.segarkan()
            val awal = sumber.pantauSemua().first { it.size == 3 }
            assertEquals(listOf(3, 2, 1), awal.map { it.id })
            assertEquals(StatusSesiBelajar.Berlangsung("Lab IF"), awal.first { it.id == 2 }.status)
            assertEquals(StatusSesiBelajar.Selesai("Selesai dibahas"), awal.first { it.id == 3 }.status)

            // Saat server gagal, segarkan() melempar exception sebelum menghapus cache lokal.
            harusGagal = true
            assertFailsWith<IllegalStateException> { sumber.segarkan() }

            val setelahError = sumber.pantauSemua().first()
            assertEquals(awal, setelahError)
            assertNotNull(sumber.cariById(1))
            assertNull(sumber.cariById(99))
        } finally {
            driver.close()
        }
    }

    @Test
    fun kirimMenyimpanLokalDanDaftarViewModelTampilkanBannerOfflineDenganCache() = runTest(testDispatcher) {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val db = KelompokBelajarDatabase(driver)
            var offline = false
            val sumber = SumberSesiOffline(
                db = db,
                ambilDariServer = {
                    if (offline) throw IllegalStateException("Connection refused: network unreachable")
                    listOf(contohSesi(1, "PAM: Cache Awal", StatusSesiBelajar.Dijadwalkan))
                },
                kirimKeServer = { it.copy(id = 10) },
                ioDispatcher = testDispatcher,
            )

            // Isi cache saat online terlebih dahulu, lalu tambah 1 sesi via kirim().
            sumber.segarkan()
            val terkirim = sumber.kirim(contohSesi(0, "PAM: Sesi Baru", StatusSesiBelajar.Berlangsung("GKU 2")))
            assertEquals(10, terkirim.id)
            assertEquals(2, sumber.pantauSemua().first().size)

            // Simulasikan restart dalam mode offline: ViewModel tetap menampilkan 2 sesi + banner offline.
            offline = true
            val vm = DaftarSesiViewModel(sumber)
            store.put("daftar-offline", vm)
            advanceUntilIdle()

            val state = vm.uiState.first { it !is DaftarSesiUiState.Memuat }
            val berhasil = assertIs<DaftarSesiUiState.Berhasil>(state)
            assertEquals(2, berhasil.daftar.size)
            assertNotNull(berhasil.pesanOffline)
            assertTrue(berhasil.pesanOffline.contains("offline", ignoreCase = true))
        } finally {
            store.clear()
            driver.close()
        }
    }
}
