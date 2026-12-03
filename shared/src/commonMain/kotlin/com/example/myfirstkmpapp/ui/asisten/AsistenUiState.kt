package com.example.myfirstkmpapp.ui.asisten

import com.example.myfirstkmpapp.ai.SaranSesi

/**
 * Empat keadaan eksklusif layar Asisten AI Sesi Belajar.
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 9.
 */
sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranSesi) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}
