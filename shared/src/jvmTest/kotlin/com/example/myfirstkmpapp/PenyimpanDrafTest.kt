package com.example.myfirstkmpapp

import androidx.lifecycle.ViewModelStore
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.PenyimpanDrafSql
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Unit test SQLite in-memory untuk [PenyimpanDrafSql] & auto-save debounce [FormSesiViewModel] — Nadia Anatashiva (123140060). */
@OptIn(ExperimentalCoroutinesApi::class)
class PenyimpanDrafTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var store: ViewModelStore

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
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
    fun penyimpanDrafSqlMenyimpanMengambilMenimpaDanMenghapus() = runTest(testDispatcher) {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val queries = KelompokBelajarDatabase(driver).drafSesiQueries
            val repo = PenyimpanDrafSql(queries, dispatcher = testDispatcher)

            assertNull(repo.ambil())

            repo.simpan(
                DrafSesiForm(
                    judul = "Draf Pertama",
                    mataKuliahKode = "IF25-22017",
                    waktuMulai = "2026-11-01T19:00",
                    isOnline = false,
                    tempatAtauLink = "Lab IF",
                )
            )
            val pertama = repo.ambil()
            assertNotNull(pertama)
            assertEquals("Draf Pertama", pertama.judul)

            repo.simpan(
                DrafSesiForm(
                    judul = "Draf Kedua",
                    mataKuliahKode = "IF25-21012",
                    waktuMulai = "2026-11-02T20:00",
                    isOnline = true,
                    tempatAtauLink = "https://meet.example/db",
                )
            )
            val kedua = repo.ambil()
            assertNotNull(kedua)
            assertEquals("Draf Kedua", kedua.judul)
            assertEquals("IF25-21012", kedua.mataKuliahKode)
            assertTrue(kedua.isOnline)

            repo.hapus()
            assertNull(repo.ambil())
        } finally {
            driver.close()
        }
    }

    @Test
    fun formMemuatDrafAutoSaveDebounce500PertahankanSaatGagalDanHapusSaatSukses() = runTest(testDispatcher) {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val queries = KelompokBelajarDatabase(driver).drafSesiQueries
            val repo = PenyimpanDrafSql(queries, dispatcher = testDispatcher)
            repo.simpan(
                DrafSesiForm(
                    judul = "Draf Lama",
                    mataKuliahKode = "IF25-21012",
                    waktuMulai = "2026-11-03T15:00",
                    isOnline = true,
                    tempatAtauLink = "https://meet.example/lama",
                )
            )

            var gagalSimpan = true
            val vm = FormSesiViewModel(
                simpanSesi = {
                    if (gagalSimpan) error("Offline")
                    PenyimpananSesiBelajar.tambah(it)
                },
                penyimpanDraf = repo,
            )
            store.put("form-draf", vm)
            runCurrent()

            assertEquals("Draf Lama", vm.uiState.value.judul)
            assertEquals("IF25-21012", vm.uiState.value.mataKuliahTerpilih?.kode)
            assertTrue(vm.uiState.value.drafTersimpan)

            vm.ubahJudul("Draf Baru Debounce")
            advanceTimeBy(300)
            runCurrent()
            // Belum lewat 500ms, database masih menyimpan draf lama.
            assertEquals("Draf Lama", repo.ambil()?.judul)

            advanceTimeBy(250)
            runCurrent()
            assertEquals("Draf Baru Debounce", repo.ambil()?.judul)

            // Gagal simpan harus tetap mempertahankan draf.
            vm.simpan()
            runCurrent()
            assertNotNull(vm.uiState.value.pesanError)
            assertEquals("Draf Baru Debounce", repo.ambil()?.judul)

            // Sukses simpan harus menghapus draf.
            gagalSimpan = false
            vm.simpan()
            runCurrent()
            assertNull(repo.ambil())
            assertFalse(vm.uiState.value.drafTersimpan)
            assertEquals("", vm.uiState.value.judul)

            // Pastikan draf kosong tidak muncul lagi setelah debounce berlalu.
            advanceTimeBy(600)
            runCurrent()
            assertNull(repo.ambil())
        } finally {
            store.clear()
            driver.close()
        }
    }

    @Test
    fun hapusDrafMengosongkanFormDanDatabase() = runTest(testDispatcher) {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val queries = KelompokBelajarDatabase(driver).drafSesiQueries
            val repo = PenyimpanDrafSql(queries, dispatcher = testDispatcher)
            val vm = FormSesiViewModel(penyimpanDraf = repo)
            store.put("form-hapus", vm)
            runCurrent()

            vm.ubahJudul("Siap dihapus")
            advanceTimeBy(600)
            runCurrent()
            assertNotNull(repo.ambil())
            assertTrue(vm.uiState.value.drafTersimpan)

            vm.hapusDraf()
            runCurrent()
            assertNull(repo.ambil())
            assertFalse(vm.uiState.value.drafTersimpan)
            assertEquals("", vm.uiState.value.judul)

            advanceTimeBy(600)
            runCurrent()
            assertNull(repo.ambil())
            advanceUntilIdle()
        } finally {
            store.clear()
            driver.close()
        }
    }
}
