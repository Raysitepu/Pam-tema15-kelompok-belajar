package com.example.myfirstkmpapp.fakes

import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.data.local.SumberDaftarSesi
import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class SumberUji(
    awal: List<SesiBelajar> = emptyList(),
    var gagalSaatSegarkan: Throwable? = null,
    var hasilSegarkanBerikutnya: List<SesiBelajar>? = null,
) : SumberDaftarSesi, Sumber<SesiBelajar> {

    private val _daftar = MutableStateFlow(awal)
    var jumlahSegarkan: Int = 0
        private set

    fun aturDaftar(daftarBaru: List<SesiBelajar>) {
        _daftar.value = daftarBaru
    }

    override fun pantauSemua(): Flow<List<SesiBelajar>> = _daftar.asStateFlow()

    override suspend fun segarkan() {
        jumlahSegarkan++
        gagalSaatSegarkan?.let { throw it }
        hasilSegarkanBerikutnya?.let { _daftar.value = it }
    }

    override suspend fun semua(): List<SesiBelajar> {
        gagalSaatSegarkan?.let { throw it }
        return _daftar.value
    }

    override suspend fun ambil(id: Int): SesiBelajar =
        _daftar.value.firstOrNull { it.id == id }
            ?: throw NoSuchElementException("Sesi $id tidak ditemukan")

    override fun pantau(id: Int): Flow<SesiBelajar> =
        _daftar.map { daftar ->
            daftar.firstOrNull { it.id == id }
                ?: throw NoSuchElementException("Sesi $id tidak ditemukan")
        }

    override suspend fun kirim(baru: SesiBelajar): SesiBelajar {
        val idBaru = if (baru.id > 0) baru.id else ((_daftar.value.maxOfOrNull { it.id } ?: 0) + 1)
        val tersimpan = baru.copy(id = idBaru)
        _daftar.value = listOf(tersimpan) + _daftar.value
        return tersimpan
    }
}