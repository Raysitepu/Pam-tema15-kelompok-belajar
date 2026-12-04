package com.example.myfirstkmpapp.data

import kotlinx.coroutines.flow.Flow

/**
 * Kontrak sumber data generik untuk daftar dan detail entitas.
 * Diperluas oleh Nadia Anatashiva (123140060) pada Checkpoint 6 (Networking REST API).
 */
interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}
