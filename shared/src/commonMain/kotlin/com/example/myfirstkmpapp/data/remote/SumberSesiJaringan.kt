package com.example.myfirstkmpapp.data.remote

import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.model.SesiBelajar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi [Sumber] berbasis jaringan REST API menggunakan [SesiApi].
 * Dikerjakan oleh Nadia Anatashiva (123140060) sebagai Lead Checkpoint 6.
 */
class SumberSesiJaringan(private val api: SesiApi) : Sumber<SesiBelajar> {

    override suspend fun semua(): List<SesiBelajar> =
        api.semua().map { it.keSesiBelajar() }

    override suspend fun ambil(id: Int): SesiBelajar =
        api.ambil(id).keSesiBelajar()

    override fun pantau(id: Int): Flow<SesiBelajar> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: SesiBelajar): SesiBelajar =
        api.kirim(baru.keDtoBaru()).keSesiBelajar()
}
