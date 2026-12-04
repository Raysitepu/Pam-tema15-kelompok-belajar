package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import com.example.myfirstkmpapp.platform.PemberitahuPalsu
import com.example.myfirstkmpapp.ui.detail.DetailSesiTestTag
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import com.example.myfirstkmpapp.ui.detail.LayarDetailSesi
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI test layar detail sesi belajar dengan testTag — Marcel Kevin Togap Siagian (123140054). */
@OptIn(ExperimentalTestApi::class)
class DetailSesiUiTest {

    @Test
    fun layarDetailMenampilkanDataSesiTautanDanTombolKembali() = runComposeUiTest {
        val sesi = daftarSesiBelajarContoh.first { it.tautanMeeting != null }
        val viewModel = DetailSesiViewModel(id = sesi.id, sumberDaftar = flowOf(listOf(sesi)))
        var kembali = 0

        setContent {
            MaterialTheme {
                LayarDetailSesi(
                    id = sesi.id,
                    onKembali = { kembali++ },
                    pemberitahu = PemberitahuPalsu(),
                    viewModel = viewModel,
                )
            }
        }

        waitUntil(timeoutMillis = 3_000) {
            viewModel.uiState.value is com.example.myfirstkmpapp.ui.detail.DetailSesiUiState.Berhasil
        }
        onNodeWithTag(DetailSesiTestTag.KODE_SKS).assertIsDisplayed()
        onNodeWithTag(DetailSesiTestTag.JUDUL).assertTextContains(sesi.judul.substringAfter(": "))
        onNodeWithTag(DetailSesiTestTag.TOMBOL_MEETING).performScrollTo().assertIsDisplayed()
        onNodeWithTag(DetailSesiTestTag.KEMBALI).performClick()
        runOnIdle { assertEquals(1, kembali) }
    }

    @Test
    fun layarDetailMenampilkanStateTidakDitemukan() = runComposeUiTest {
        val viewModelKosong = DetailSesiViewModel(id = 9999, sumberDaftar = flowOf(emptyList()))
        setContent {
            MaterialTheme {
                LayarDetailSesi(
                    id = 9999,
                    onKembali = {},
                    pemberitahu = PemberitahuPalsu(),
                    viewModel = viewModelKosong,
                )
            }
        }
        onNodeWithTag(DetailSesiTestTag.TIDAK_DITEMUKAN).assertIsDisplayed()
        onNodeWithText("Kembali ke Daftar").assertIsDisplayed()
    }

    @Test
    fun layarDetailMenampilkanStatusSelesai() = runComposeUiTest {
        val sesiSelesai = SesiBelajar(
            id = 88,
            judul = "PAM: Retrospektif Modul",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            waktuMulai = "2026-12-01T15:00",
            tautanMeeting = null,
            status = StatusSesiBelajar.Selesai("Seluruh tes lulus"),
        )
        val viewModelSelesai = DetailSesiViewModel(id = 88, sumberDaftar = flowOf(listOf(sesiSelesai)))
        setContent {
            MaterialTheme {
                LayarDetailSesi(
                    id = 88,
                    onKembali = {},
                    pemberitahu = PemberitahuPalsu(),
                    viewModel = viewModelSelesai,
                )
            }
        }
        waitUntil(timeoutMillis = 3_000) {
            viewModelSelesai.uiState.value is com.example.myfirstkmpapp.ui.detail.DetailSesiUiState.Berhasil
        }
        onNodeWithText("Seluruh tes lulus").assertIsDisplayed()
    }

    @Test
    fun layarDetailMenampilkanMemuatLaluStatusBerlangsung() = runComposeUiTest {
        val aliran = kotlinx.coroutines.flow.MutableSharedFlow<List<SesiBelajar>>(replay = 0)
        val viewModel = DetailSesiViewModel(id = 77, sumberDaftar = aliran)
        setContent {
            MaterialTheme {
                LayarDetailSesi(
                    id = 77,
                    onKembali = {},
                    pemberitahu = PemberitahuPalsu(),
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(DetailSesiTestTag.MEMUAT).assertIsDisplayed()

        val sesiBerlangsung = SesiBelajar(
            id = 77,
            judul = "PAM: Live Coding",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            waktuMulai = "2026-12-04T13:00",
            tautanMeeting = null,
            status = StatusSesiBelajar.Berlangsung("Lab IF 2"),
        )
        runOnIdle { kotlinx.coroutines.runBlocking { aliran.emit(listOf(sesiBerlangsung)) } }
        waitUntil(timeoutMillis = 3_000) {
            viewModel.uiState.value is com.example.myfirstkmpapp.ui.detail.DetailSesiUiState.Berhasil
        }
        onNodeWithText("Lab IF 2").performScrollTo().assertIsDisplayed()
    }
}
