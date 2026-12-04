package com.example.myfirstkmpapp.di

import app.cash.sqldelight.db.SqlDriver
import com.example.myfirstkmpapp.ai.AsistenSesi
import com.example.myfirstkmpapp.ai.buatAsistenSesi
import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.PenyimpanDraf
import com.example.myfirstkmpapp.data.local.PenyimpanDrafSql
import com.example.myfirstkmpapp.data.local.SumberDaftarSesi
import com.example.myfirstkmpapp.data.local.SumberDaftarSesiDummy
import com.example.myfirstkmpapp.data.local.SumberSesiOffline
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.data.remote.SumberSesiJaringan
import com.example.myfirstkmpapp.data.remote.buatClient
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuBelumTerpasang
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import io.ktor.client.HttpClient
import org.koin.core.Koin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Pembungkus bertipe untuk kunci Gemini agar tidak bentrok dengan binding String lain di Koin. */
data class KonfigurasiKunciGemini(val nilai: String = "")

/** Menyimpan resource SQLDelight opsional sebagai instance non-null agar aman di Koin. */
internal class SumberDayaLokal(driverFactory: DriverFactory?) {
    val driver: SqlDriver? = driverFactory?.buatDriver()
    val database: KelompokBelajarDatabase? = driver?.let { KelompokBelajarDatabase(it) }
    val penyimpanDraf: PenyimpanDraf? = database?.let { PenyimpanDrafSql(it.drafSesiQueries) }
}

/** Modul lapisan data, jaringan, penyimpanan lokal, AI, dan fallback platform. */
val dataModule: Module = module {
    single<HttpClient> { buatClient() }
    single { SesiApi(get()) }
    single { SumberDayaLokal(getOrNull()) }
    single<SumberDaftarSesi> {
        val db = get<SumberDayaLokal>().database
        if (db != null) {
            SumberSesiOffline(db = db, api = get())
        } else {
            SumberDaftarSesiDummy()
        }
    }
    single<Sumber<SesiBelajar>> { SumberSesiJaringan(get()) }
    single<AsistenSesi> {
        buatAsistenSesi(getOrNull<KonfigurasiKunciGemini>()?.nilai.orEmpty())
    }
    single<Pemberitahu> { PemberitahuBelumTerpasang }
}

/** Modul ViewModel aplikasi; seluruh ViewModel disuntikkan melalui Koin. */
val uiModule: Module = module {
    viewModel { DaftarSesiViewModel(sumber = get()) }
    viewModel {
        FormSesiViewModel(
            penyimpanDraf = getOrNull<PenyimpanDraf>() ?: get<SumberDayaLokal>().penyimpanDraf,
        )
    }
    viewModel { (id: Int) ->
        DetailSesiViewModel(
            id = id,
            sumberDaftar = get<SumberDaftarSesi>().pantauSemua(),
        )
    }
    viewModel { AsistenViewModel(asisten = get()) }
}

/** Menyusun daftar modul Koin lengkap beserta konfigurasi platform opsional dan [modulTambahan]. */
fun daftarModulAplikasi(
    kunciGemini: String = "",
    pemberitahu: Pemberitahu = PemberitahuBelumTerpasang,
    driverFactory: DriverFactory? = null,
    modulTambahan: List<Module> = emptyList(),
): List<Module> {
    val modulKonfigurasi = module {
        if (kunciGemini.isNotBlank()) {
            single { KonfigurasiKunciGemini(kunciGemini) }
        }
        if (pemberitahu !== PemberitahuBelumTerpasang) {
            single<Pemberitahu> { pemberitahu }
        }
        if (driverFactory != null) {
            single { driverFactory }
        }
    }
    return listOf(dataModule, uiModule, modulKonfigurasi) + modulTambahan
}

/** Menutup resource jaringan dan driver database yang dikelola Koin saat komponen App dilepas. */
fun tutupSumberDayaDi(koin: Koin) {
    koin.getOrNull<HttpClient>()?.close()
    koin.getOrNull<SumberDayaLokal>()?.driver?.close()
}
