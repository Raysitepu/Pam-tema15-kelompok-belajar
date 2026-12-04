package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.ai.AsistenSesi
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.ui.asisten.AsistenUiState
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

/** Empat skenario wajib unit testing Asisten untuk Checkpoint 10. */
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    private val saran = SaranSesi(
        mataKuliahKode = "IF25-22017",
        judulSaran = "Diskusi Navigation Compose",
        rekomendasiJadwal = "2026-12-10T19:30",
        agendaRingkas = "Membahas navigasi dan ViewModel.",
        alasan = "Sesuai catatan belajar.",
    )

    private class AsistenUji(private val hasil: Result<SaranSesi>) : AsistenSesi {
        val catatanDiterima = mutableListOf<String>()

        override suspend fun sarankan(catatan: String): Result<SaranSesi> {
            catatanDiterima += catatan
            return hasil
        }
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun inputKosongDitolakSecaraLokal() = runTest {
        val asisten = AsistenUji(Result.success(saran))
        val viewModel = AsistenViewModel(asisten)

        for (input in listOf("", "   ", "\t\n")) {
            viewModel.ubahCatatan(input)
            viewModel.mintaSaran()
            advanceUntilIdle()

            val gagal = assertIs<AsistenUiState.Gagal>(viewModel.uiState.value)
            assertTrue(gagal.pesan.isNotBlank())
            assertEquals(input, viewModel.catatan.value)
        }
        assertTrue(asisten.catatanDiterima.isEmpty(), "Input kosong tidak boleh dikirim ke AI")
    }

    @Test
    fun saranAiBerhasilMuncul() = runTest {
        val asisten = AsistenUji(Result.success(saran))
        val viewModel = AsistenViewModel(asisten)
        val catatan = "  Bahas Navigation Compose dan ViewModel  "

        viewModel.ubahCatatan(catatan)
        viewModel.mintaSaran()
        assertIs<AsistenUiState.Memuat>(viewModel.uiState.value)
        advanceUntilIdle()

        val hasil = assertIs<AsistenUiState.Saran>(viewModel.uiState.value)
        assertEquals(saran, hasil.isi)
        assertEquals(listOf(catatan.trim()), asisten.catatanDiterima)
        assertEquals(catatan, viewModel.catatan.value)
    }

    @Test
    fun errorTidakMenghilangkanKetikanPengguna() = runTest {
        val asisten = AsistenUji(Result.failure(IllegalStateException("Layanan AI sedang gagal")))
        val viewModel = AsistenViewModel(asisten)
        val catatan = "  Catatan penting tentang ViewModel\ndan navigasi  "

        viewModel.ubahCatatan(catatan)
        viewModel.mintaSaran()
        advanceUntilIdle()

        val gagal = assertIs<AsistenUiState.Gagal>(viewModel.uiState.value)
        assertEquals("Layanan AI sedang gagal", gagal.pesan)
        assertEquals(catatan, viewModel.catatan.value)
        assertEquals(listOf(catatan.trim()), asisten.catatanDiterima)
    }

    @Test
    fun abaikanMembersihkanSaranDanMempertahankanCatatan() = runTest {
        val asisten = AsistenUji(Result.success(saran))
        val viewModel = AsistenViewModel(asisten)
        val catatan = "Bahas Navigation Compose"
        viewModel.ubahCatatan(catatan)
        viewModel.mintaSaran()
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(viewModel.uiState.value)

        viewModel.abaikanSaran()
        advanceUntilIdle()

        assertIs<AsistenUiState.Kosong>(viewModel.uiState.value)
        assertEquals(catatan, viewModel.catatan.value)
        assertEquals(1, asisten.catatanDiterima.size)
    }
}
