package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.fakes.SumberUji
import com.example.myfirstkmpapp.ui.DaftarSesiTestTag
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
import com.example.myfirstkmpapp.ui.LayarSesiBelajar
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DaftarSesiUiTest {

    private val dataContoh = daftarSesiBelajarContoh.take(3)

    @Test
    fun menampilkanDaftarSesiDanMenjalankanPencarianSertaCallback() = runComposeUiTest {
        val sesiPertama = dataContoh.maxBy { it.waktuMulai }
        val judulTampil = sesiPertama.judul.substringAfter(": ")
        val sumber = SumberUji(awal = dataContoh)
        val viewModel = DaftarSesiViewModel(sumber)
        var idTerpilih: Int? = null
        var tombolTambahDiklik = 0

        setContent {
            MaterialTheme {
                LayarSesiBelajar(
                    onTambahSesi = { tombolTambahDiklik++ },
                    onPilihSesi = { idTerpilih = it },
                    viewModel = viewModel,
                )
            }
        }

        onNodeWithTag(DaftarSesiTestTag.DAFTAR_SESI).assertIsDisplayed()
        onNodeWithText(judulTampil).assertIsDisplayed().performClick()
        onNodeWithTag(DaftarSesiTestTag.TOMBOL_BUAT_SESI).performClick()
        onNodeWithTag(DaftarSesiTestTag.KOLOM_CARI).performTextInput(judulTampil)

        runOnIdle {
            assertEquals(sesiPertama.id, idTerpilih)
            assertEquals(1, tombolTambahDiklik)
        }
    }

    @Test
    fun menampilkanBannerOfflineSaatServerGagalDenganCache() = runComposeUiTest {
        val sumber = SumberUji(
            awal = dataContoh,
            gagalSaatSegarkan = IllegalStateException("Connection refused"),
        )
        val viewModel = DaftarSesiViewModel(sumber)

        setContent {
            MaterialTheme {
                LayarSesiBelajar(
                    onTambahSesi = {},
                    onPilihSesi = {},
                    viewModel = viewModel,
                )
            }
        }

        onNodeWithTag(DaftarSesiTestTag.BANNER_OFFLINE).assertIsDisplayed()
        onNodeWithTag(DaftarSesiTestTag.DAFTAR_SESI).assertIsDisplayed()
    }

    @Test
    fun menampilkanKartuGagalDanCobaLagiMemulihkanDaftar() = runComposeUiTest {
        val sumber = SumberUji(
            awal = emptyList(),
            gagalSaatSegarkan = IllegalStateException("Connection refused"),
        )
        val viewModel = DaftarSesiViewModel(sumber)

        setContent {
            MaterialTheme {
                LayarSesiBelajar(
                    onTambahSesi = {},
                    onPilihSesi = {},
                    viewModel = viewModel,
                )
            }
        }

        onNodeWithTag(DaftarSesiTestTag.KARTU_GAGAL).assertIsDisplayed()

        sumber.gagalSaatSegarkan = null
        sumber.hasilSegarkanBerikutnya = dataContoh
        onNodeWithTag(DaftarSesiTestTag.TOMBOL_COBA_LAGI).performClick()

        onNodeWithTag(DaftarSesiTestTag.DAFTAR_SESI).assertIsDisplayed()
    }
}