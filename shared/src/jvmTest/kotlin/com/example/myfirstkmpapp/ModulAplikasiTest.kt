package com.example.myfirstkmpapp

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.ai.AsistenGemini
import com.example.myfirstkmpapp.ai.AsistenPalsu
import com.example.myfirstkmpapp.ai.AsistenSesi
import com.example.myfirstkmpapp.data.Sumber
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.PenyimpanDrafSql
import com.example.myfirstkmpapp.data.local.SumberDaftarSesi
import com.example.myfirstkmpapp.data.local.SumberDaftarSesiDummy
import com.example.myfirstkmpapp.data.local.SumberSesiOffline
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.di.SumberDayaLokal
import com.example.myfirstkmpapp.di.daftarModulAplikasi
import com.example.myfirstkmpapp.di.dataModule
import com.example.myfirstkmpapp.di.tutupSumberDayaDi
import com.example.myfirstkmpapp.di.uiModule
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuBelumTerpasang
import com.example.myfirstkmpapp.platform.PemberitahuPalsu
import com.example.myfirstkmpapp.ui.DaftarSesiViewModel
import com.example.myfirstkmpapp.ui.FormSesiViewModel
import com.example.myfirstkmpapp.ui.asisten.AsistenViewModel
import com.example.myfirstkmpapp.ui.detail.DetailSesiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {

    @BeforeTest
    fun siapkan() {
        stopKoin()
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tutupKoin() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun modulAplikasiMenyelesaikanDependensiFallbackDanSeluruhViewModel() {
        val koinApp = startKoin {
            modules(dataModule, uiModule)
        }
        val koin = koinApp.koin
        try {
            assertNotNull(koin.get<SesiApi>())
            assertIs<SumberDaftarSesiDummy>(koin.get<SumberDaftarSesi>())
            assertNull(koin.get<SumberDayaLokal>().penyimpanDraf)
            assertNotNull(koin.get<Sumber<SesiBelajar>>())
            assertIs<AsistenPalsu>(koin.get<AsistenSesi>())
            assertSame(PemberitahuBelumTerpasang, koin.get<Pemberitahu>())

            assertNotNull(koin.get<DaftarSesiViewModel>())
            assertNotNull(koin.get<FormSesiViewModel>())
            assertNotNull(koin.get<DetailSesiViewModel> { parametersOf(1) })
            assertNotNull(koin.get<AsistenViewModel>())
        } finally {
            tutupSumberDayaDi(koin)
        }
    }

    @Test
    fun daftarModulAplikasiDenganDriverFactoryDanPlatformMenyediakanImplementasiNyata() {
        val pemberitahuPalsu = PemberitahuPalsu()
        val driverFactory = DriverFactory(JdbcSqliteDriver.IN_MEMORY)
        val modulTambahan = module {
            single<SumberDaftarSesi> { SumberDaftarSesiDummy() }
        }
        val koinApp = startKoin {
            allowOverride(true)
            modules(
                daftarModulAplikasi(
                    kunciGemini = "kunci-uji-koin",
                    pemberitahu = pemberitahuPalsu,
                    driverFactory = driverFactory,
                )
            )
        }
        val koin = koinApp.koin
        try {
            assertIs<SumberSesiOffline>(koin.get<SumberDaftarSesi>())
            assertIs<PenyimpanDrafSql>(koin.get<SumberDayaLokal>().penyimpanDraf)
            assertIs<AsistenGemini>(koin.get<AsistenSesi>())
            assertSame(pemberitahuPalsu, koin.get<Pemberitahu>())

            assertNotNull(koin.get<DaftarSesiViewModel>())
            assertNotNull(koin.get<FormSesiViewModel>())
            assertNotNull(koin.get<DetailSesiViewModel> { parametersOf(42) })
            assertNotNull(koin.get<AsistenViewModel>())
        } finally {
            tutupSumberDayaDi(koin)
        }

        // Pastikan modulTambahan juga dapat meng-override binding default untuk pengujian/platform.
        stopKoin()
        val koinOverride = startKoin {
            allowOverride(true)
            modules(daftarModulAplikasi(modulTambahan = listOf(modulTambahan)))
        }.koin
        try {
            assertIs<SumberDaftarSesiDummy>(koinOverride.get<SumberDaftarSesi>())
        } finally {
            tutupSumberDayaDi(koinOverride)
        }
    }
}
