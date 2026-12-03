package com.example.myfirstkmpapp

import androidx.lifecycle.ViewModelStore
import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class FormSesiKirimTest {
    private lateinit var store: ViewModelStore
    @BeforeTest fun setup() { Dispatchers.setMain(StandardTestDispatcher()); store = ViewModelStore() }
    @AfterTest fun cleanup() { store.clear(); Dispatchers.resetMain() }

    private class SumberUji(val aksi: suspend (SesiBelajar) -> SesiBelajar) : Sumber<SesiBelajar> {
        var panggilan = 0
        override suspend fun semua() = emptyList<SesiBelajar>()
        override suspend fun ambil(id: Int): SesiBelajar = error("Tidak dipakai")
        override fun pantau(id: Int): Flow<SesiBelajar> = flowOf()
        override suspend fun kirim(baru: SesiBelajar): SesiBelajar { panggilan++; return aksi(baru) }
    }
    private fun model(sumber: Sumber<SesiBelajar>) = FormSesiViewModel(sumber).also { store.put("form", it) }

    @Test fun submitMelaluiSumberDanTapGandaDiabaikan() = runTest {
        val tunda = CompletableDeferred<Unit>()
        val sumber = SumberUji { tunda.await(); it.copy(id = 99) }
        val vm = model(sumber)
        vm.ubahJudul("Diskusi API")
        var navigasi = 0
        vm.simpan { navigasi++ }; vm.simpan { navigasi++ }
        runCurrent()
        assertEquals(1, sumber.panggilan)
        assertTrue(vm.uiState.value.sedangMengirim)
        assertEquals(0, navigasi)
        tunda.complete(Unit); advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMengirim)
        assertEquals(1, navigasi)
        assertEquals("", vm.uiState.value.judul)
    }

    @Test fun gagalKirimMempertahankanInputDanDapatDicobaLagi() = runTest {
        var gagal = true
        val sumber = SumberUji { if (gagal) error("HTTP 500 rahasia internal") else it }
        val vm = model(sumber)
        vm.ubahJudul("Catatan tetap")
        var navigasi = 0
        vm.simpan { navigasi++ }; advanceUntilIdle()
        assertEquals("Catatan tetap", vm.uiState.value.judul)
        assertNotNull(vm.uiState.value.pesanError)
        assertFalse(vm.uiState.value.pesanError!!.contains("rahasia"))
        assertFalse(vm.uiState.value.sedangMengirim)
        assertEquals(0, navigasi)
        gagal = false; vm.simpan { navigasi++ }; advanceUntilIdle()
        assertEquals(2, sumber.panggilan)
        assertEquals(1, navigasi)
    }

    @Test fun inputTidakValidTidakMenghubungiServer() = runTest {
        val sumber = SumberUji { it }
        val vm = model(sumber)
        vm.simpan(); advanceUntilIdle()
        assertEquals(0, sumber.panggilan)
        assertNotNull(vm.uiState.value.pesanError)
    }
}
