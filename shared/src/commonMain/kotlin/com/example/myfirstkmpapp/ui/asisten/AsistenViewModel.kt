package com.example.myfirstkmpapp.ui.asisten

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.ai.AsistenPalsu
import com.example.myfirstkmpapp.ai.AsistenSesi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Batas panjang catatan pengguna agar hemat token & terhindar dari input berlebih. */
const val BATAS_KARAKTER_CATATAN = 300

/**
 * ViewModel asisten persiapan sesi belajar AI (Gemini / fallback offline).
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 9.
 */
class AsistenViewModel(
    private val asisten: AsistenSesi = AsistenPalsu(),
) : ViewModel() {

    private val _catatan = MutableStateFlow("")
    val catatan: StateFlow<String> = _catatan.asStateFlow()

    private val _uiState = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val uiState: StateFlow<AsistenUiState> = _uiState.asStateFlow()

    fun ubahCatatan(teks: String) {
        if (_uiState.value == AsistenUiState.Memuat) return
        _catatan.value = teks.take(BATAS_KARAKTER_CATATAN)
        if (_uiState.value is AsistenUiState.Gagal) {
            _uiState.value = AsistenUiState.Kosong
        }
    }

    fun mintaSaran(input: String = _catatan.value) {
        if (_uiState.value == AsistenUiState.Memuat) return
        val teks = input.take(BATAS_KARAKTER_CATATAN)
        _catatan.value = teks
        if (teks.isBlank()) {
            _uiState.value = AsistenUiState.Gagal("Tuliskan catatan belajar terlebih dahulu sebelum meminta saran.")
            return
        }
        _uiState.value = AsistenUiState.Memuat
        viewModelScope.launch {
            _uiState.value = asisten.sarankan(teks.trim()).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { error ->
                    AsistenUiState.Gagal(error.message ?: "Gagal meminta saran AI. Coba lagi nanti.")
                },
            )
        }
    }

    fun abaikanSaran() {
        if (_uiState.value != AsistenUiState.Memuat) {
            _uiState.value = AsistenUiState.Kosong
        }
    }

    fun bersihkanSemua() {
        if (_uiState.value != AsistenUiState.Memuat) {
            _catatan.value = ""
            _uiState.value = AsistenUiState.Kosong
        }
    }
}
