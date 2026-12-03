package com.example.myfirstkmpapp.data.local

import com.example.myfirstkmpapp.data.local.db.DrafSesiQueries
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Model domain ringan untuk draf formulir sesi belajar agar UI bebas dari dependensi SQLDelight. */
data class DrafSesiForm(
    val judul: String,
    val mataKuliahKode: String,
    val waktuMulai: String,
    val isOnline: Boolean,
    val tempatAtauLink: String,
)

/** Kontrak penyimpanan draf formulir sesi belajar (satu draf aktif per perangkat). */
interface PenyimpanDraf {
    suspend fun ambil(): DrafSesiForm?
    suspend fun simpan(draf: DrafSesiForm)
    suspend fun hapus()
}

/**
 * Implementasi [PenyimpanDraf] di atas query SQLDelight [DrafSesiQueries].
 * Dikerjakan oleh Nadia Anatashiva (123140060) untuk Checkpoint 7.
 */
class PenyimpanDrafSql(
    private val queries: DrafSesiQueries,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : PenyimpanDraf {

    override suspend fun ambil(): DrafSesiForm? = withContext(dispatcher) {
        queries.ambil().executeAsOneOrNull()?.let { baris ->
            DrafSesiForm(
                judul = baris.judul,
                mataKuliahKode = baris.mata_kuliah_kode,
                waktuMulai = baris.waktu_mulai,
                isOnline = baris.is_online,
                tempatAtauLink = baris.tempat_atau_link,
            )
        }
    }

    override suspend fun simpan(draf: DrafSesiForm) {
        withContext(dispatcher) {
            queries.simpan(
                judul = draf.judul,
                mata_kuliah_kode = draf.mataKuliahKode,
                waktu_mulai = draf.waktuMulai,
                is_online = draf.isOnline,
                tempat_atau_link = draf.tempatAtauLink,
            )
        }
    }

    override suspend fun hapus() {
        withContext(dispatcher) {
            queries.hapus()
        }
    }
}
