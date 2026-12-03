package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.ai.AsistenGagal
import com.example.myfirstkmpapp.ai.AsistenPalsu
import com.example.myfirstkmpapp.ai.AsistenSesi
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.ui.asisten.AsistenUiState
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.asisten.BATAS_KARAKTER_CATATAN
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Unit test AsistenViewModel & batas input P9 — Nadia Anatashiva (123140060). */
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenUiStateDanViewModelTest {

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun inputKosongDitolakLokalTanpaMemanggilAsisten() = runTest {
        var dipanggil = 0
        val vm = AsistenViewModel(
            asisten = object : AsistenSesi {
                override suspend fun sarankan(catatan: String): Result<SaranSesi> {
                    dipanggil++
                    return AsistenPalsu().sarankan(catatan)
                }
            }
        )
        vm.ubahCatatan("   ")
        vm.mintaSaran()
        advanceUntilIdle()
        assertEquals(0, dipanggil)
        assertIs<AsistenUiState.Gagal>(vm.uiState.value)
    }

    @Test
    fun batasKarakterDiterapkanDanSaranBerhasilMuncul() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.ubahCatatan("bahas sql join " + "x".repeat(400))
        assertEquals(BATAS_KARAKTER_CATATAN, vm.catatan.value.length)

        vm.mintaSaran()
        advanceUntilIdle()
        val state = assertIs<AsistenUiState.Saran>(vm.uiState.value)
        assertEquals("IF25-21012", state.isi.mataKuliahKode)

        vm.abaikanSaran()
        assertIs<AsistenUiState.Kosong>(vm.uiState.value)
    }

    @Test
    fun errorMempertahankanKetikanDanKlikGandaSaatMemuatDiabaikan() = runTest {
        val tunggu = CompletableDeferred<Unit>()
        var panggilan = 0
        val vmSlow = AsistenViewModel(
            asisten = object : AsistenSesi {
                override suspend fun sarankan(catatan: String): Result<SaranSesi> {
                    panggilan++
                    tunggu.await()
                    return Result.failure(IllegalStateException("Kuota habis"))
                }
            }
        )
        vmSlow.ubahCatatan("catatan penting user")
        vmSlow.mintaSaran()
        assertIs<AsistenUiState.Memuat>(vmSlow.uiState.value)
        vmSlow.mintaSaran()
        vmSlow.ubahCatatan("harus diabaikan saat memuat")
        runCurrent()
        assertEquals(1, panggilan)
        assertEquals("catatan penting user", vmSlow.catatan.value)

        tunggu.complete(Unit)
        advanceUntilIdle()
        val gagal = assertIs<AsistenUiState.Gagal>(vmSlow.uiState.value)
        assertEquals("Kuota habis", gagal.pesan)
        assertEquals("catatan penting user", vmSlow.catatan.value)

        val vmGagal = AsistenViewModel(AsistenGagal())
        vmGagal.mintaSaran("materi ktor")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vmGagal.uiState.value)
        assertEquals("materi ktor", vmGagal.catatan.value)
    }
}
