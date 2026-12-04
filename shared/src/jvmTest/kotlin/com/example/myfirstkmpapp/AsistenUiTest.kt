package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.myfirstkmpapp.ai.AsistenPalsu
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.ui.asisten.AsistenTestTag
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.asisten.LayarAsisten
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Tes UI JVM tanpa jaringan, API key, atau emulator Android. */
@OptIn(ExperimentalTestApi::class)
class AsistenUiTest {
    private val catatan = "Bahas Navigation Compose dan ViewModel"

    private fun ComposeUiTest.isiCatatanDanMintaSaran() {
        onNodeWithTag(AsistenTestTag.CATATAN)
            .performScrollTo()
            .performTextInput(catatan)
        onNodeWithTag(AsistenTestTag.CATATAN).assertTextContains(catatan)
        onNodeWithTag(AsistenTestTag.MINTA_SARAN)
            .performScrollTo()
            .assertTextEquals("Minta Saran AI")
            .performClick()
        onNodeWithTag(AsistenTestTag.LABEL_SARAN_AI)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Saran AI (dapat diedit sebelum disimpan)")
    }

    @Test
    fun mengetikCatatanDanKlikMintaSaranMenampilkanLabelSaranAi() = runComposeUiTest {
        val viewModel = AsistenViewModel(AsistenPalsu())
        setContent { MaterialTheme { LayarAsisten(onPakaiDiForm = {}, viewModel = viewModel) } }

        onNodeWithTag(AsistenTestTag.KARTU_SARAN).assertDoesNotExist()
        isiCatatanDanMintaSaran()
        onNodeWithText("Diskusi Pengembangan Aplikasi Mobile").assertIsDisplayed()
    }

    @Test
    fun klikAbaikanMenghapusKartuDanMempertahankanKetikan() = runComposeUiTest {
        val viewModel = AsistenViewModel(AsistenPalsu())
        var jumlahPakai = 0
        setContent {
            MaterialTheme {
                LayarAsisten(onPakaiDiForm = { jumlahPakai++ }, viewModel = viewModel)
            }
        }
        isiCatatanDanMintaSaran()

        onNodeWithTag(AsistenTestTag.ABAIKAN).performScrollTo().performClick()

        onNodeWithTag(AsistenTestTag.KARTU_SARAN).assertDoesNotExist()
        onNodeWithTag(AsistenTestTag.LABEL_SARAN_AI).assertDoesNotExist()
        onNodeWithTag(AsistenTestTag.CATATAN).performScrollTo().assertTextContains(catatan)
        runOnIdle { assertEquals(0, jumlahPakai) }
    }

    @Test
    fun klikPakaiDiFormMeneruskanSaranYangDitampilkan() = runComposeUiTest {
        val viewModel = AsistenViewModel(AsistenPalsu())
        var saranDipakai: SaranSesi? = null
        setContent {
            MaterialTheme {
                LayarAsisten(onPakaiDiForm = { saranDipakai = it }, viewModel = viewModel)
            }
        }
        isiCatatanDanMintaSaran()
        runOnIdle { assertEquals(null, saranDipakai) }

        onNodeWithTag(AsistenTestTag.PAKAI_DI_FORM).performScrollTo().performClick()

        runOnIdle {
            val saran = assertNotNull(saranDipakai)
            assertEquals("IF25-22017", saran.mataKuliahKode)
            assertEquals("Diskusi Pengembangan Aplikasi Mobile", saran.judulSaran)
            assertEquals("Membahas $catatan.", saran.agendaRingkas)
        }
    }
}
