package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.data.local.PenyimpanDraf
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.ui.FormSesiScreen
import com.example.myfirstkmpapp.ui.FormSesiTestTag
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** UI test layar formulir sesi belajar dengan testTag — Marcel Kevin Togap Siagian (123140054). */
@OptIn(ExperimentalTestApi::class)
class FormSesiUiTest {

    private class DrafUiMemori(var tersimpan: DrafSesiForm? = null) : PenyimpanDraf {
        override suspend fun ambil(): DrafSesiForm? = tersimpan
        override suspend fun simpan(draf: DrafSesiForm) { tersimpan = draf }
        override suspend fun hapus() { tersimpan = null }
    }

    @Test
    fun judulKosongMenonaktifkanSimpanDanSubmitValidMemicuAksi() = runComposeUiTest {
        val hasilSimpan = mutableListOf<SesiBelajar>()
        var selesaiDipanggil = 0
        val viewModel = FormSesiViewModel { sesi -> hasilSimpan += sesi }

        setContent {
            MaterialTheme {
                FormSesiScreen(
                    viewModel = viewModel,
                    onKembali = {},
                    onSelesai = { selesaiDipanggil++ },
                )
            }
        }

        onNodeWithText("(Judul sesi masih kosong)").performScrollTo().assertIsDisplayed()
        onNodeWithTag(FormSesiTestTag.TOMBOL_SIMPAN).performScrollTo().assertIsNotEnabled()

        onNodeWithTag(FormSesiTestTag.JUDUL)
            .performScrollTo()
            .performTextInput("Koin DI dan UI Test")
        onNodeWithTag(FormSesiTestTag.CHIP_DARING).performScrollTo().performClick()
        onNodeWithTag(FormSesiTestTag.CHIP_LURING).performScrollTo().performClick()
        onNodeWithTag(FormSesiTestTag.TOMBOL_SIMPAN)
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        waitUntil(timeoutMillis = 3_000) { selesaiDipanggil == 1 }
        runOnIdle {
            assertEquals(1, hasilSimpan.size)
            assertEquals("22017: Koin DI dan UI Test", hasilSimpan.first().judul)
            assertEquals(1, selesaiDipanggil)
        }
    }

    @Test
    fun gagalSimpanMenampilkanPesanErrorDanDrafDapatDihapus() = runComposeUiTest {
        val drafAwal = DrafSesiForm(
            judul = "Draf UI",
            mataKuliahKode = "IF25-22017",
            waktuMulai = "2026-12-04T14:00",
            isOnline = true,
            tempatAtauLink = "https://meet.google.com/ui-test",
        )
        val penyimpan = DrafUiMemori(drafAwal)
        val viewModel = FormSesiViewModel(penyimpanDraf = penyimpan) {
            error("Simulasi gagal simpan")
        }
        var kembaliDipanggil = 0

        setContent {
            MaterialTheme {
                FormSesiScreen(
                    viewModel = viewModel,
                    onKembali = { kembaliDipanggil++ },
                    onSelesai = {},
                )
            }
        }

        waitUntil(timeoutMillis = 3_000) { viewModel.uiState.value.drafTersimpan }
        onNodeWithTag(FormSesiTestTag.INDIKATOR_DRAF).performScrollTo().assertIsDisplayed()
        onNodeWithTag(FormSesiTestTag.TOMBOL_SIMPAN)
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        waitUntil(timeoutMillis = 3_000) { viewModel.uiState.value.pesanError != null }
        onNodeWithTag(FormSesiTestTag.PESAN_ERROR).performScrollTo().assertIsDisplayed()

        onNodeWithTag(FormSesiTestTag.HAPUS_DRAF).performScrollTo().performClick()
        waitUntil(timeoutMillis = 3_000) { !viewModel.uiState.value.drafTersimpan }
        runOnIdle { assertNull(penyimpan.tersimpan) }

        onNodeWithTag(FormSesiTestTag.TOMBOL_BATAL).performScrollTo().performClick()
        runOnIdle { assertEquals(1, kembaliDipanggil) }
    }
}
