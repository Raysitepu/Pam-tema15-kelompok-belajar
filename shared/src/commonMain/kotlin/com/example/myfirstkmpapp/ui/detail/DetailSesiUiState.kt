package com.example.myfirstkmpapp.ui.detail

import com.example.myfirstkmpapp.model.SesiBelajar

/**
 * State layar detail sesi belajar.
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 5.
 */
sealed interface DetailSesiUiState {
    data object Memuat : DetailSesiUiState
    data class Berhasil(val sesi: SesiBelajar) : DetailSesiUiState
    data object TidakDitemukan : DetailSesiUiState
}
