package com.example.myfirstkmpapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.platform.*
import com.example.myfirstkmpapp.ui.pengingat.PengaturanPengingat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PengaturanPengingatUiTest {
    private class PemberitahuUji(
        awal: StatusIzinNotifikasi = StatusIzinNotifikasi.BELUM_DIMINTA,
        val hasil: StatusIzinNotifikasi = StatusIzinNotifikasi.DIIZINKAN,
        val permanen: Boolean = false,
    ) : Pemberitahu {
        override val statusIzin = MutableStateFlow(awal)
        var permintaan = 0
        var pengingat = 0
        var pengaturan = 0
        override fun ditolakPermanen() = permanen
        override suspend fun mintaIzin(): StatusIzinNotifikasi {
            permintaan++; statusIzin.value = hasil; return hasil
        }
        override suspend fun aktifkanPengingat(sesi: SesiBelajar): Result<Unit> {
            pengingat++; return Result.success(Unit)
        }
        override fun bukaPengaturan() { pengaturan++ }
    }

    @Test fun membukaLayarDanMenundaTidakMemintaIzin() = runComposeUiTest {
        val fake = PemberitahuUji()
        setContent { MaterialTheme { PengaturanPengingat(fake, daftarSesiBelajarContoh.first()) } }
        runOnIdle { assertEquals(0, fake.permintaan) }
        onNodeWithText("Aktifkan Pengingat Sesi").performClick()
        onNodeWithText("Izinkan pengingat sesi?").assertIsDisplayed()
        runOnIdle { assertEquals(0, fake.permintaan) }
        onNodeWithText("Nanti saja").performClick()
        runOnIdle { assertEquals(0, fake.permintaan); assertEquals(0, fake.pengingat) }
    }

    @Test fun persetujuanMengirimPengingatHanyaBilaIzinDiberikan() = runComposeUiTest {
        val fake = PemberitahuUji()
        setContent { MaterialTheme { PengaturanPengingat(fake, daftarSesiBelajarContoh.first()) } }
        onNodeWithText("Aktifkan Pengingat Sesi").performClick()
        onNodeWithText("Lanjutkan").performClick()
        onNodeWithText("Pengingat sesi berhasil diaktifkan.").assertIsDisplayed()
        runOnIdle { assertEquals(1, fake.permintaan); assertEquals(1, fake.pengingat) }
    }

    @Test fun penolakanTidakMengirimNotifikasiDanMemberiPenjelasan() = runComposeUiTest {
        val fake = PemberitahuUji(hasil = StatusIzinNotifikasi.DITOLAK)
        setContent { MaterialTheme { PengaturanPengingat(fake, daftarSesiBelajarContoh.first()) } }
        onNodeWithText("Aktifkan Pengingat Sesi").performClick()
        onNodeWithText("Lanjutkan").performClick()
        onNodeWithText("Izin belum diberikan. Kamu tetap dapat melihat dan membuat sesi belajar.").assertIsDisplayed()
        runOnIdle { assertEquals(1, fake.permintaan); assertEquals(0, fake.pengingat) }
    }

    @Test fun penolakanPermanenMengarahkanKePengaturan() = runComposeUiTest {
        val fake = PemberitahuUji(awal = StatusIzinNotifikasi.DITOLAK, permanen = true)
        setContent { MaterialTheme { PengaturanPengingat(fake) } }
        onNodeWithText("Buka Pengaturan").performClick()
        runOnIdle { assertEquals(1, fake.pengaturan); assertEquals(0, fake.permintaan) }
    }
}
