package com.example.myfirstkmpapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik tunggal state form. UI mengirim event, lalu mengamati StateFlow immutable.
 * Pengembangan Checkpoint 4: Ray Regan Sitepu (123140047).
 * Fungsi suspend dapat diganti pada pengujian untuk mengontrol hasil penyimpanan.
 */
class FormSesiViewModel(
    private val simpanSesi: suspend (SesiBelajar) -> Unit = { PenyimpananSesiBelajar.tambah(it) }
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormSesiUiState())
    val uiState: StateFlow<FormSesiUiState> = _uiState.asStateFlow()

    private fun ubahState(perubahan: (FormSesiUiState) -> FormSesiUiState) {
        _uiState.update { state ->
            if (state.sedangMenyimpan) state
            else perubahan(state).copy(pesanError = null, pesanSukses = null)
        }
    }

    fun ubahJudul(teks: String) = ubahState { it.copy(judul = teks.take(60)) }

    fun ubahIndeksMataKuliah(indeks: Int) {
        if (indeks in _uiState.value.daftarMataKuliah.indices) {
            ubahState { it.copy(indeksMataKuliah = indeks) }
        }
    }

    fun ubahWaktuMulai(teks: String) = ubahState { it.copy(waktuMulai = teks) }

    fun ubahIsOnline(online: Boolean) = ubahState { state ->
        val berupaLink = state.tempatAtauLink.startsWith("http", ignoreCase = true)
        val tempat = when {
            online == state.isOnline -> state.tempatAtauLink
            online && !berupaLink -> "https://meet.google.com/xyz-belajar"
            !online && berupaLink -> "Lab Komputer 3"
            else -> state.tempatAtauLink
        }
        state.copy(isOnline = online, tempatAtauLink = tempat)
    }

    fun ubahTempatAtauLink(teks: String) = ubahState { it.copy(tempatAtauLink = teks) }

    fun simpan(onSelesai: () -> Unit = {}) {
        val state = _uiState.value
        // Klik ganda diabaikan tanpa menimpa pesan dengan error validasi.
        if (state.sedangMenyimpan) return
        if (!state.bisaSimpan) {
            _uiState.update {
                it.copy(
                    pesanError = "Isi judul (maksimal 60 karakter), mata kuliah, jadwal, dan tempat sesi.",
                    pesanSukses = null
                )
            }
            return
        }
        val matkul = state.mataKuliahTerpilih ?: return
        // Kunci form sebelum launch agar dua event tidak menjadwalkan dua penyimpanan.
        _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null, pesanSukses = null) }

        viewModelScope.launch {
            try {
                val sesiBaru = SesiBelajar(
                    id = PenyimpananSesiBelajar.idBerikutnya(),
                    judul = "${matkul.kode.substringAfter("-")}: ${state.judul.trim()}",
                    mataKuliah = matkul,
                    waktuMulai = state.waktuMulai.trim(),
                    tautanMeeting = if (state.isOnline) state.tempatAtauLink.trim() else null,
                    status = if (state.isOnline) StatusSesiBelajar.Dijadwalkan
                    else StatusSesiBelajar.Berlangsung(state.tempatAtauLink.trim())
                )
                simpanSesi(sesiBaru)
                _uiState.value = FormSesiUiState(
                    daftarMataKuliah = state.daftarMataKuliah,
                    pesanSukses = "Sesi belajar berhasil ditambahkan!"
                )
            } catch (batal: CancellationException) {
                // Pembatalan lifecycle harus tetap membatalkan coroutine.
                throw batal
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(pesanError = "Sesi gagal disimpan. Silakan coba lagi.", pesanSukses = null)
                }
                return@launch
            } finally {
                _uiState.update { it.copy(sedangMenyimpan = false) }
            }
            // Navigasi hanya setelah penyimpanan sukses dan loading selesai.
            onSelesai()
        }
    }

    fun resetForm() {
        if (!_uiState.value.sedangMenyimpan) _uiState.value = FormSesiUiState()
    }

    /**
     * Mengisi awal field formulir dari [saran] AI agar dapat ditinjau & diedit pengguna
     * sebelum disimpan secara manual (tidak pernah auto-save).
     */
    fun terapkanSaran(saran: SaranSesi) = ubahState { state ->
        val indeksCocok = state.daftarMataKuliah.indexOfFirst {
            it.kode.equals(saran.mataKuliahKode.trim(), ignoreCase = true)
        }
        state.copy(
            judul = saran.judulSaran.trim().take(60).ifBlank { state.judul },
            indeksMataKuliah = if (indeksCocok >= 0) indeksCocok else state.indeksMataKuliah,
            waktuMulai = saran.rekomendasiJadwal.trim().ifBlank { state.waktuMulai },
        )
    }
}
