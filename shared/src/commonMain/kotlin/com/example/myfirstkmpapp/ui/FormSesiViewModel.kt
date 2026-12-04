package com.example.myfirstkmpapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmpapp.ai.SaranSesi
import com.example.myfirstkmpapp.data.PenyimpananSesiBelajar
import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.data.local.PenyimpanDraf
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik tunggal state form. UI mengirim event, lalu mengamati StateFlow immutable.
 * Pengembangan Checkpoint 4: Ray Regan Sitepu (123140047).
 * Auto-save & pemuatan draf P7: Nadia Anatashiva (123140060).
 */
@OptIn(FlowPreview::class)
class FormSesiViewModel(
    private val penyimpanDraf: PenyimpanDraf? = null,
    sumber: Sumber<SesiBelajar>? = null,
    private val simpanSesi: suspend (SesiBelajar) -> Unit = {
        if (sumber != null) {
            sumber.kirim(it)
        } else {
            PenyimpananSesiBelajar.tambah(it)
        }
    },
) : ViewModel() {

    constructor(sumber: Sumber<SesiBelajar>) : this(penyimpanDraf = null, sumber = sumber)

    private val _uiState = MutableStateFlow(FormSesiUiState())
    val uiState: StateFlow<FormSesiUiState> = _uiState.asStateFlow()

    private val antreanDraf = MutableStateFlow<DrafSesiForm?>(null)
    private var sudahDieditPengguna = false

    init {
        if (penyimpanDraf != null) {
            viewModelScope.launch {
                val draf = penyimpanDraf.ambil()
                if (draf != null && !sudahDieditPengguna) {
                    _uiState.update { state ->
                        val indeksCocok = state.daftarMataKuliah.indexOfFirst {
                            it.kode.equals(draf.mataKuliahKode, ignoreCase = true)
                        }
                        state.copy(
                            judul = draf.judul.take(60),
                            indeksMataKuliah = if (indeksCocok >= 0) indeksCocok else state.indeksMataKuliah,
                            waktuMulai = draf.waktuMulai,
                            isOnline = draf.isOnline,
                            tempatAtauLink = draf.tempatAtauLink,
                            drafTersimpan = true,
                        )
                    }
                }
            }
            viewModelScope.launch {
                antreanDraf
                    .filterNotNull()
                    .debounce(500)
                    .collectLatest { draf ->
                        penyimpanDraf.simpan(draf)
                        _uiState.update { it.copy(drafTersimpan = true) }
                    }
            }
        }
    }

    private fun ubahState(perubahan: (FormSesiUiState) -> FormSesiUiState) {
        sudahDieditPengguna = true
        var stateBaru: FormSesiUiState? = null
        _uiState.update { state ->
            if (state.sedangMenyimpan) state
            else perubahan(state).copy(pesanError = null, pesanSukses = null).also { stateBaru = it }
        }
        val hasil = stateBaru ?: return
        if (penyimpanDraf != null) {
            antreanDraf.value = DrafSesiForm(
                judul = hasil.judul,
                mataKuliahKode = hasil.mataKuliahTerpilih?.kode.orEmpty(),
                waktuMulai = hasil.waktuMulai,
                isOnline = hasil.isOnline,
                tempatAtauLink = hasil.tempatAtauLink,
            )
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
                antreanDraf.value = null
                penyimpanDraf?.hapus()
                _uiState.value = FormSesiUiState(
                    daftarMataKuliah = state.daftarMataKuliah,
                    pesanSukses = "Sesi belajar berhasil ditambahkan!",
                    drafTersimpan = false,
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

    fun hapusDraf() {
        if (_uiState.value.sedangMenyimpan) return
        sudahDieditPengguna = true
        antreanDraf.value = null
        _uiState.value = FormSesiUiState(daftarMataKuliah = _uiState.value.daftarMataKuliah)
        if (penyimpanDraf != null) {
            viewModelScope.launch { penyimpanDraf.hapus() }
        }
    }

    fun resetForm() {
        if (!_uiState.value.sedangMenyimpan) {
            antreanDraf.value = null
            _uiState.value = FormSesiUiState(daftarMataKuliah = _uiState.value.daftarMataKuliah)
        }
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
