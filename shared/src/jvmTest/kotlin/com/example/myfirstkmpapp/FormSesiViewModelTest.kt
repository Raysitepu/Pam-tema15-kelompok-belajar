package com.example.myfirstkmpapp

import androidx.lifecycle.ViewModelStore
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.data.local.PenyimpanDraf
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import com.example.myfirstkmpapp.platform.PemberitahuPalsu
import com.example.myfirstkmpapp.platform.StatusIzinNotifikasi
import com.example.myfirstkmpapp.ui.FormSesiUiState
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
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

/** Unit test JVM Checkpoint 4 — Ray Regan Sitepu (123140047). */
@OptIn(ExperimentalCoroutinesApi::class)
class FormSesiViewModelTest {
    private lateinit var viewModel: FormSesiViewModel
    private lateinit var store: ViewModelStore

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        PenyimpananSesiBelajar.reset()
        store = ViewModelStore()
        viewModel = FormSesiViewModel()
        store.put("form", viewModel)
    }

    @AfterTest
    fun teardown() {
        store.clear()
        PenyimpananSesiBelajar.reset()
        Dispatchers.resetMain()
    }

    @Test
    fun mutasiMengubahSalinanStateDanMembatasiJudul() {
        val awal = viewModel.uiState.value
        viewModel.ubahJudul("a".repeat(80))
        viewModel.ubahWaktuMulai("2026-10-27T16:00")
        viewModel.ubahTempatAtauLink("Ruang Diskusi")
        viewModel.ubahIndeksMataKuliah(1)
        val state = viewModel.uiState.value
        assertEquals("", awal.judul)
        assertEquals("a".repeat(60), state.judul)
        assertEquals("2026-10-27T16:00", state.waktuMulai)
        assertEquals("Ruang Diskusi", state.tempatAtauLink)
        assertEquals(state.daftarMataKuliah[1], state.mataKuliahTerpilih)
        assertTrue(state.bisaSimpan)
    }

    @Test
    fun indeksTidakValidDiabaikan() {
        val awal = viewModel.uiState.value
        viewModel.ubahIndeksMataKuliah(-1)
        viewModel.ubahIndeksMataKuliah(awal.daftarMataKuliah.size)
        assertEquals(awal, viewModel.uiState.value)
    }

    @Test
    fun pergantianModaMenyesuaikanTempatDanMempertahankanLinkKustom() {
        viewModel.ubahIsOnline(true)
        assertTrue(viewModel.uiState.value.isOnline)
        assertTrue(viewModel.uiState.value.tempatAtauLink.startsWith("https://"))
        viewModel.ubahTempatAtauLink("https://meet.google.com/kelompok")
        viewModel.ubahIsOnline(true)
        assertEquals("https://meet.google.com/kelompok", viewModel.uiState.value.tempatAtauLink)
        viewModel.ubahIsOnline(false)
        assertFalse(viewModel.uiState.value.isOnline)
        assertEquals("Lab Komputer 3", viewModel.uiState.value.tempatAtauLink)
    }

    @Test
    fun formTidakValidTidakMenulisAtauMemanggilCallback() = runTest {
        val awal = PenyimpananSesiBelajar.daftar.value
        var callback = false
        viewModel.simpan { callback = true }
        advanceUntilIdle()
        assertEquals(awal, PenyimpananSesiBelajar.daftar.value)
        assertFalse(callback)
        assertNotNull(viewModel.uiState.value.pesanError)
        assertFalse(viewModel.uiState.value.sedangMenyimpan)
    }

    @Test
    fun setiapMutasiInputMembersihkanError() {
        val mutasi: List<() -> Unit> = listOf(
            { viewModel.ubahJudul("Topik") },
            { viewModel.ubahWaktuMulai("2026-10-27T16:00") },
            { viewModel.ubahTempatAtauLink("Ruang Diskusi") },
            { viewModel.ubahIndeksMataKuliah(1) },
            { viewModel.ubahIsOnline(true) }
        )
        mutasi.forEach { ubah ->
            viewModel.resetForm()
            viewModel.simpan()
            assertNotNull(viewModel.uiState.value.pesanError)
            ubah()
            assertNull(viewModel.uiState.value.pesanError)
        }
    }

    @Test
    fun simpanLuringMenambahkanDataTrimDanMeresetFormSebelumCallback() = runTest {
        val awal = PenyimpananSesiBelajar.daftar.value
        val matkul = viewModel.uiState.value.mataKuliahTerpilih!!
        viewModel.ubahJudul("  Diskusi MVVM  ")
        viewModel.ubahWaktuMulai(" 2026-10-27T16:00 ")
        viewModel.ubahTempatAtauLink("  Ruang Diskusi  ")
        var callback = 0
        viewModel.simpan {
            assertFalse(viewModel.uiState.value.sedangMenyimpan)
            assertNotNull(viewModel.uiState.value.pesanSukses)
            callback++
        }
        assertTrue(viewModel.uiState.value.sedangMenyimpan)
        assertFalse(viewModel.uiState.value.bisaSimpan)
        assertEquals(0, callback)
        advanceUntilIdle()
        val tersimpan = PenyimpananSesiBelajar.daftar.value.first()
        assertEquals(awal.size + 1, PenyimpananSesiBelajar.daftar.value.size)
        assertEquals(awal.maxOf { it.id } + 1, tersimpan.id)
        assertEquals("${matkul.kode.substringAfter("-")}: Diskusi MVVM", tersimpan.judul)
        assertEquals(matkul, tersimpan.mataKuliah)
        assertEquals("2026-10-27T16:00", tersimpan.waktuMulai)
        assertNull(tersimpan.tautanMeeting)
        assertEquals(StatusSesiBelajar.Berlangsung("Ruang Diskusi"), tersimpan.status)
        assertEquals("", viewModel.uiState.value.judul)
        assertNull(viewModel.uiState.value.pesanError)
        assertEquals(1, callback)
    }

    @Test
    fun simpanDaringMemakaiLinkDanStatusDijadwalkan() = runTest {
        viewModel.ubahJudul("Diskusi daring")
        viewModel.ubahIndeksMataKuliah(1)
        val matkul = viewModel.uiState.value.mataKuliahTerpilih
        viewModel.ubahIsOnline(true)
        viewModel.ubahTempatAtauLink(" https://meet.google.com/kelompok ")
        viewModel.simpan()
        advanceUntilIdle()
        val tersimpan = PenyimpananSesiBelajar.daftar.value.first()
        assertEquals(matkul, tersimpan.mataKuliah)
        assertEquals("https://meet.google.com/kelompok", tersimpan.tautanMeeting)
        assertEquals(StatusSesiBelajar.Dijadwalkan, tersimpan.status)
        viewModel.ubahJudul("Topik berikutnya")
        assertNull(viewModel.uiState.value.pesanSukses)
    }

    @Test
    fun loadingMengunciMutasiResetDanSimpanGandaHinggaPenyimpananSelesai() = runTest {
        val selesai = CompletableDeferred<Unit>()
        var panggilan = 0
        val lambat = FormSesiViewModel {
            panggilan++
            selesai.await()
            PenyimpananSesiBelajar.tambah(it)
        }
        store.put("lambat", lambat)
        lambat.ubahJudul("Topik awal")
        val awal = PenyimpananSesiBelajar.daftar.value.size
        var callback = 0
        lambat.simpan { callback++ }
        val loading = lambat.uiState.value
        lambat.simpan { callback++ }
        runCurrent()
        lambat.ubahJudul("Topik berubah")
        lambat.ubahWaktuMulai("")
        lambat.ubahTempatAtauLink("")
        lambat.ubahIndeksMataKuliah(1)
        lambat.ubahIsOnline(true)
        lambat.resetForm()
        assertEquals(loading, lambat.uiState.value)
        assertEquals(1, panggilan)
        assertEquals(0, callback)
        assertEquals(awal, PenyimpananSesiBelajar.daftar.value.size)
        selesai.complete(Unit)
        advanceUntilIdle()
        assertEquals(awal + 1, PenyimpananSesiBelajar.daftar.value.size)
        assertEquals(1, callback)
        assertFalse(lambat.uiState.value.sedangMenyimpan)
    }

    @Test
    fun kegagalanMempertahankanInputDanDapatDicobaUlang() = runTest {
        var gagal = true
        val model = FormSesiViewModel {
            if (gagal) error("Penyimpanan tidak tersedia")
            PenyimpananSesiBelajar.tambah(it)
        }
        store.put("gagal", model)
        model.ubahJudul("Topik tetap tersedia")
        val awal = PenyimpananSesiBelajar.daftar.value
        var callback = 0
        model.simpan { callback++ }
        advanceUntilIdle()
        assertEquals(awal, PenyimpananSesiBelajar.daftar.value)
        assertEquals("Topik tetap tersedia", model.uiState.value.judul)
        assertNotNull(model.uiState.value.pesanError)
        assertNull(model.uiState.value.pesanSukses)
        assertFalse(model.uiState.value.sedangMenyimpan)
        assertTrue(model.uiState.value.bisaSimpan)
        assertEquals(0, callback)
        gagal = false
        model.simpan { callback++ }
        assertNull(model.uiState.value.pesanError)
        advanceUntilIdle()
        assertEquals(awal.size + 1, PenyimpananSesiBelajar.daftar.value.size)
        assertEquals(1, callback)
    }

    @Test
    fun lifecycleMembatalkanPenyimpananTanpaErrorAtauCallback() = runTest {
        val model = FormSesiViewModel { awaitCancellation() }
        store.put("batal", model)
        model.ubahJudul("Topik dibatalkan")
        val awal = PenyimpananSesiBelajar.daftar.value
        var callback = false
        model.simpan { callback = true }
        runCurrent()
        assertTrue(model.uiState.value.sedangMenyimpan)
        store.clear()
        advanceUntilIdle()
        assertFalse(model.uiState.value.sedangMenyimpan)
        assertNull(model.uiState.value.pesanError)
        assertNull(model.uiState.value.pesanSukses)
        assertFalse(callback)
        assertEquals(awal, PenyimpananSesiBelajar.daftar.value)
    }

    @Test
    fun resetFormMengembalikanDefaultDanMembersihkanPesan() {
        viewModel.ubahJudul("Diubah")
        viewModel.ubahIsOnline(true)
        viewModel.ubahWaktuMulai("")
        viewModel.simpan()
        viewModel.resetForm()
        assertEquals(FormSesiUiState(), viewModel.uiState.value)
    }

    @Test
    fun duaPenyimpananBerurutanMenghasilkanIdUnik() = runTest {
        val awal = PenyimpananSesiBelajar.daftar.value.size
        repeat(2) { urutan ->
            viewModel.ubahJudul("Sesi $urutan")
            viewModel.simpan()
            advanceUntilIdle()
        }
        val daftar = PenyimpananSesiBelajar.daftar.value
        assertEquals(awal + 2, daftar.size)
        assertEquals(daftar.size, daftar.map { it.id }.distinct().size)
    }

    @Test
    fun terapkanSaranMengisiFormTanpaAutoSaveDanAmanUntukKodeTidakDikenal() {
        val awalPenyimpanan = PenyimpananSesiBelajar.daftar.value
        viewModel.terapkanSaran(
            SaranSesi(
                mataKuliahKode = "IF25-21012",
                judulSaran = "  Review Normalisasi 3NF & Join  ",
                rekomendasiJadwal = " 2026-10-30T19:30 ",
                agendaRingkas = "Latihan SQL",
            )
        )
        val state = viewModel.uiState.value
        assertEquals("Review Normalisasi 3NF & Join", state.judul)
        assertEquals("IF25-21012", state.mataKuliahTerpilih?.kode)
        assertEquals("2026-10-30T19:30", state.waktuMulai)
        assertEquals(awalPenyimpanan, PenyimpananSesiBelajar.daftar.value)

        val indeksSebelum = state.indeksMataKuliah
        viewModel.terapkanSaran(
            SaranSesi(
                mataKuliahKode = "KODE-TIDAK-ADA",
                judulSaran = "a".repeat(80),
                rekomendasiJadwal = "",
                agendaRingkas = "Ringkas",
            )
        )
        assertEquals(indeksSebelum, viewModel.uiState.value.indeksMataKuliah)
        assertEquals("a".repeat(60), viewModel.uiState.value.judul)
        assertEquals("2026-10-30T19:30", viewModel.uiState.value.waktuMulai)
    }

    private class DrafMemori(var draf: DrafSesiForm? = null) : PenyimpanDraf {
        var jumlahSimpan = 0
        var jumlahHapus = 0
        override suspend fun ambil(): DrafSesiForm? = draf
        override suspend fun simpan(draf: DrafSesiForm) {
            jumlahSimpan++
            this.draf = draf
        }
        override suspend fun hapus() {
            jumlahHapus++
            draf = null
        }
    }

    @Test
    fun autoSaveDrafMenyimpanSetelahDebounceDanMemulihkanSaatDibuka() = runTest {
        val penyimpan = DrafMemori(
            DrafSesiForm(
                judul = "Draf Pulih",
                mataKuliahKode = "IF25-21012",
                waktuMulai = "2026-11-01T10:00",
                isOnline = true,
                tempatAtauLink = "https://meet.google.com/draf",
            )
        )
        val model = FormSesiViewModel(penyimpanDraf = penyimpan)
        store.put("draf-pulih", model)
        runCurrent()

        assertEquals("Draf Pulih", model.uiState.value.judul)
        assertTrue(model.uiState.value.drafTersimpan)
        assertTrue(model.uiState.value.isOnline)

        model.ubahJudul("Judul Diubah")
        advanceTimeBy(400)
        runCurrent()
        assertEquals(0, penyimpan.jumlahSimpan)

        advanceTimeBy(200)
        runCurrent()
        assertEquals(1, penyimpan.jumlahSimpan)
        assertEquals("Judul Diubah", penyimpan.draf?.judul)
    }

    @Test
    fun errorKirimPertahankanDrafLaluSuksesMenghapusDrafDanMemicuNotifikasi() = runTest {
        var harusGagal = true
        val penyimpan = DrafMemori()
        val pemberitahu = PemberitahuPalsu(statusAwal = StatusIzinNotifikasi.DIIZINKAN)
        val model = FormSesiViewModel(penyimpanDraf = penyimpan) { sesi ->
            if (harusGagal) error("Server gagal")
            PenyimpananSesiBelajar.tambah(sesi)
            pemberitahu.aktifkanPengingat(sesi)
        }
        store.put("draf-kirim", model)
        model.ubahJudul("Integrasi Koin")
        advanceTimeBy(600)
        runCurrent()
        assertNotNull(penyimpan.draf)

        model.simpan()
        advanceUntilIdle()
        assertNotNull(model.uiState.value.pesanError)
        assertNotNull(penyimpan.draf)
        assertTrue(pemberitahu.sesiDiingatkan.isEmpty())

        harusGagal = false
        model.simpan()
        advanceUntilIdle()
        assertNull(penyimpan.draf)
        assertEquals(1, penyimpan.jumlahHapus)
        assertFalse(model.uiState.value.drafTersimpan)
        assertEquals(1, pemberitahu.sesiDiingatkan.size)
    }

    @Test
    fun hapusDrafMembersihkanInputDanPenyimpanan() = runTest {
        val penyimpan = DrafMemori(
            DrafSesiForm("Draf Lama", "IF25-22017", "2026-11-02T09:00", false, "Lab 1")
        )
        val model = FormSesiViewModel(penyimpanDraf = penyimpan)
        store.put("draf-hapus", model)
        runCurrent()

        model.hapusDraf()
        advanceUntilIdle()

        assertEquals("", model.uiState.value.judul)
        assertFalse(model.uiState.value.drafTersimpan)
        assertNull(penyimpan.draf)
        assertEquals(1, penyimpan.jumlahHapus)
    }
}
