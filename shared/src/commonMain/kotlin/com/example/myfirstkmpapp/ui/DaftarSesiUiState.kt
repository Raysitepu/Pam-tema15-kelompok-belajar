package com.example.myfirstkmpapp.ui

import com.example.myfirstkmpapp.model.SesiBelajar

sealed interface DaftarSesiUiState {
    data object Memuat : DaftarSesiUiState
    data class Berhasil(val daftar: List<SesiBelajar>) : DaftarSesiUiState
    data class Gagal(val pesan: String) : DaftarSesiUiState
}