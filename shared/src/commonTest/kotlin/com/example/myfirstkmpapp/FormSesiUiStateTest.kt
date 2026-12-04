package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.ui.FormSesiUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Validasi terhitung Checkpoint 4 — Ray Regan Sitepu (123140047). */
class FormSesiUiStateTest {
    private val valid = FormSesiUiState(judul = "Diskusi MVVM")

    @Test
    fun formAwalBelumDapatDisimpan() {
        assertFalse(FormSesiUiState().bisaSimpan)
        assertTrue(valid.bisaSimpan)
    }

    @Test
    fun setiapFieldWajibMenolakKosongDanWhitespace() {
        listOf("", "   ", "\t\n").forEach { kosong ->
            assertFalse(valid.copy(judul = kosong).bisaSimpan)
            assertFalse(valid.copy(waktuMulai = kosong).bisaSimpan)
            assertFalse(valid.copy(tempatAtauLink = kosong).bisaSimpan)
        }
    }

    @Test
    fun judulMaksimalEnamPuluhKarakter() {
        assertTrue(valid.copy(judul = "a".repeat(60)).bisaSimpan)
        assertFalse(valid.copy(judul = "a".repeat(61)).bisaSimpan)
    }

    @Test
    fun loadingMenonaktifkanSimpanDanCopyMenghitungUlangValidasi() {
        val loading = valid.copy(sedangMenyimpan = true)
        assertFalse(loading.bisaSimpan)
        assertTrue(loading.copy(sedangMenyimpan = false).bisaSimpan)
        assertTrue(valid.bisaSimpan)
    }

    @Test
    fun mataKuliahKosongAtauIndeksDiLuarBatasTidakMenggunakanDataPengganti() {
        listOf(
            valid.copy(daftarMataKuliah = emptyList()),
            valid.copy(indeksMataKuliah = -1),
            valid.copy(indeksMataKuliah = valid.daftarMataKuliah.size)
        ).forEach { state ->
            assertNull(state.mataKuliahTerpilih)
            assertFalse(state.bisaSimpan)
        }
    }

    @Test
    fun pilihanMataKuliahDanKeduaModaDihitungDariState() {
        val pilihan = valid.copy(indeksMataKuliah = valid.daftarMataKuliah.lastIndex)
        assertEquals(valid.daftarMataKuliah.last(), pilihan.mataKuliahTerpilih)
        assertTrue(pilihan.bisaSimpan)
        assertTrue(valid.copy(isOnline = true, tempatAtauLink = "https://meet.google.com/test").bisaSimpan)
    }
}
