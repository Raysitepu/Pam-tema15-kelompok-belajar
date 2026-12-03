package com.example.myfirstkmpapp.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel layar detail yang memuat satu sesi belajar berdasarkan [id] dari sumber data.
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 5.
 */
class DetailSesiViewModel(
    id: Int,
    sumberDaftar: Flow<List<SesiBelajar>> = PenyimpananSesiBelajar.daftar,
) : ViewModel() {

    val uiState: StateFlow<DetailSesiUiState> = sumberDaftar
        .map { semuaSesi ->
            val sesi = semuaSesi.find { it.id == id }
            if (sesi == null) DetailSesiUiState.TidakDitemukan
            else DetailSesiUiState.Berhasil(sesi)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailSesiUiState.Memuat,
        )
}
