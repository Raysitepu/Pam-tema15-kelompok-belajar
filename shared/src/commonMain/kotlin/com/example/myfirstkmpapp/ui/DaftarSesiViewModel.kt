package com.example.myfirstkmpapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.data.local.SumberDaftarSesi
import com.example.myfirstkmpapp.data.local.SumberDaftarSesiDummy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DaftarSesiViewModel(
    private val sumber: SumberDaftarSesi = SumberDaftarSesiDummy(),
) : ViewModel() {

    private val sedangMenyegarkan = MutableStateFlow(true)
    private val pesanError = MutableStateFlow<String?>(null)
    private val sudahSinkronAwal = MutableStateFlow(false)
    private var segarkanJob: Job? = null

    val uiState: StateFlow<DaftarSesiUiState> = combine(
        sumber.pantauSemua(),
        sedangMenyegarkan,
        pesanError,
        sudahSinkronAwal,
    ) { daftar, menyegarkan, error, selesaiAwal ->
        when {
            daftar.isNotEmpty() -> DaftarSesiUiState.Berhasil(
                daftar = daftar,
                pesanOffline = error,
                sedangMenyegarkan = menyegarkan,
            )
            menyegarkan || !selesaiAwal -> DaftarSesiUiState.Memuat
            error != null -> DaftarSesiUiState.Gagal(error)
            else -> DaftarSesiUiState.Berhasil(
                daftar = emptyList(),
                pesanOffline = null,
                sedangMenyegarkan = false,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DaftarSesiUiState.Memuat,
    )

    init {
        muatUlang()
    }

    fun muatUlang() {
        segarkanJob?.cancel()
        segarkanJob = viewModelScope.launch {
            sedangMenyegarkan.value = true
            pesanError.value = null
            try {
                sumber.segarkan()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesanError.value = pesanRamah(e)
            } finally {
                sedangMenyegarkan.value = false
                sudahSinkronAwal.value = true
            }
        }
    }

    private fun pesanRamah(e: Throwable): String {
        val teks = e.message.orEmpty().lowercase()
        return when {
            "timeout" in teks || "timed out" in teks ->
                "Server terlalu lama menjawab. Menampilkan data terakhir."
            "resolve" in teks || "connect" in teks || "network" in teks || "internet" in teks || "refused" in teks ->
                "Mode offline: tidak dapat terhubung ke server."
            "500" in teks || "502" in teks || "503" in teks ->
                "Server sedang bermasalah. Coba lagi nanti."
            else ->
                "Gagal menyinkronkan data dari server. Silakan coba lagi."
        }
    }
}