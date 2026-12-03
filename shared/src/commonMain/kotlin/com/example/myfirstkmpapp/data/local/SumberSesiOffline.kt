package com.example.myfirstkmpapp.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.myfirstkmpapp.data.daftarSesiBelajarContoh
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import com.example.myfirstkmpapp.data.local.db.Sesi_belajar
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.data.remote.keDtoBaru
import com.example.myfirstkmpapp.data.remote.keSesiBelajar
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface SumberDaftarSesi {
    fun pantauSemua(): Flow<List<SesiBelajar>>
    suspend fun segarkan()
}

class SumberSesiOffline(
    private val db: KelompokBelajarDatabase,
    private val ambilDariServer: suspend () -> List<SesiBelajar>,
    private val kirimKeServer: suspend (SesiBelajar) -> SesiBelajar = { it },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SumberDaftarSesi {

    constructor(
        db: KelompokBelajarDatabase,
        api: SesiApi,
        ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ) : this(
        db = db,
        ambilDariServer = { api.semua().map { it.keSesiBelajar() } },
        kirimKeServer = { sesi -> api.kirim(sesi.keDtoBaru()).keSesiBelajar() },
        ioDispatcher = ioDispatcher,
    )

    private val queries = db.sesiBelajarQueries

    override fun pantauSemua(): Flow<List<SesiBelajar>> =
        queries.semua()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { baris -> baris.map { it.keDomain() } }

    override suspend fun segarkan() {
        val dataServer = ambilDariServer()
        withContext(ioDispatcher) {
            queries.transaction {
                queries.hapusSemua()
                dataServer.forEach { simpanSatu(it) }
            }
        }
    }

    suspend fun cariById(id: Int): SesiBelajar? = withContext(ioDispatcher) {
        queries.cariById(id.toLong()).executeAsOneOrNull()?.keDomain()
    }

    suspend fun kirim(baru: SesiBelajar): SesiBelajar {
        val tersimpan = kirimKeServer(baru)
        withContext(ioDispatcher) {
            simpanSatu(tersimpan)
        }
        return tersimpan
    }

    private fun simpanSatu(sesi: SesiBelajar) {
        val statusTeks: String
        val ruang: String?
        val catatan: String?
        when (val st = sesi.status) {
            StatusSesiBelajar.Dijadwalkan -> {
                statusTeks = "Dijadwalkan"
                ruang = null
                catatan = null
            }
            is StatusSesiBelajar.Berlangsung -> {
                statusTeks = "Berlangsung"
                ruang = st.ruang
                catatan = null
            }
            is StatusSesiBelajar.Selesai -> {
                statusTeks = "Selesai"
                ruang = null
                catatan = st.catatan
            }
        }
        queries.simpan(
            id = sesi.id.toLong(),
            judul = sesi.judul,
            mata_kuliah_kode = sesi.mataKuliah.kode,
            mata_kuliah_nama = sesi.mataKuliah.nama,
            mata_kuliah_sks = sesi.mataKuliah.sks.toLong(),
            waktu_mulai = sesi.waktuMulai,
            tautan_meeting = sesi.tautanMeeting,
            status = statusTeks,
            ruang = ruang,
            catatan = catatan,
        )
    }
}

class SumberDaftarSesiDummy(
    awal: List<SesiBelajar> = daftarSesiBelajarContoh,
) : SumberDaftarSesi {
    private val daftar = MutableStateFlow(awal)

    override fun pantauSemua(): Flow<List<SesiBelajar>> = daftar.asStateFlow()

    override suspend fun segarkan() {}
}

private fun Sesi_belajar.keDomain(): SesiBelajar {
    val statusDomain = when (status) {
        "Berlangsung" -> StatusSesiBelajar.Berlangsung(ruang.orEmpty())
        "Selesai" -> StatusSesiBelajar.Selesai(catatan.orEmpty())
        else -> StatusSesiBelajar.Dijadwalkan
    }
    return SesiBelajar(
        id = id.toInt(),
        judul = judul,
        mataKuliah = MataKuliah(
            kode = mata_kuliah_kode,
            nama = mata_kuliah_nama,
            sks = mata_kuliah_sks.toInt(),
        ),
        waktuMulai = waktu_mulai,
        tautanMeeting = tautan_meeting,
        status = statusDomain,
    )
}