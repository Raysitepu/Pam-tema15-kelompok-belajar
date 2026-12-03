package com.example.myfirstkmpapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.data.SumberSesiBelajarDummy
import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DaftarSesiViewModel(
    private val sumber: Sumber<SesiBelajar> = SumberSesiBelajarDummy()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarSesiUiState>(DaftarSesiUiState.Memuat)
    val uiState: StateFlow<DaftarSesiUiState> = _uiState.asStateFlow()

    private var muatJob: Job? = null

    init {
        muatUlang()
    }

    fun muatUlang() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            _uiState.value = DaftarSesiUiState.Memuat
            try {
                val hasil = sumber.semua()
                _uiState.value = DaftarSesiUiState.Berhasil(hasil)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DaftarSesiUiState.Gagal(pesanRamah(e))
            }
        }
    }

    private fun pesanRamah(e: Throwable): String {
        val teks = e.message.orEmpty().lowercase()
        return when {
            "timeout" in teks || "timed out" in teks ->
                "Permintaan kehabisan waktu. Periksa koneksi lalu coba lagi."
            "resolve" in teks || "connect" in teks || "network" in teks || "internet" in teks ->
                "Tidak dapat terhubung ke server. Periksa koneksi internet."
            "500" in teks || "502" in teks || "503" in teks ->
                "Layanan server sedang gangguan. Coba beberapa saat lagi."
            else ->
                "Gagal memuat daftar sesi belajar. Silakan coba lagi."
        }
    }
}