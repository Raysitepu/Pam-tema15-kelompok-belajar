package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.data.remote.MataKuliahDto
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.data.remote.SesiBelajarBaruDto
import com.example.myfirstkmpapp.data.remote.SesiBelajarDto
import com.example.myfirstkmpapp.data.remote.buatClient
import com.example.myfirstkmpapp.data.remote.keDtoBaru
import com.example.myfirstkmpapp.data.remote.keSesiBelajar
import com.example.myfirstkmpapp.data.remote.pesanUntuk
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SesiApiTest {

    @Test
    fun pemetaanDtoKeDomainDanSebaliknyaMenjagaSeluruhVarianStatus() {
        val dtoFlat = SesiBelajarDto(
            id = 1,
            judul = "PAM: Ktor Client",
            mataKuliahKode = "IF25-22017",
            mataKuliahNama = "Pengembangan Aplikasi Mobile",
            mataKuliahSks = 3,
            waktuMulai = "2026-10-25T09:00",
            status = "Berlangsung",
            ruang = "Lab 2",
        )
        val sesi = dtoFlat.keSesiBelajar()
        assertEquals(StatusSesiBelajar.Berlangsung("Lab 2"), sesi.status)
        assertEquals("IF25-22017", sesi.mataKuliah.kode)

        val dtoNested = SesiBelajarDto(
            id = 2,
            judul = "PBO: Solid",
            mataKuliah = MataKuliahDto("IF25-21011", "PBO", 3),
            waktuMulai = "2026-10-25T13:00",
            status = "Selesai",
            catatan = "Catatan diskusi selesai",
        )
        assertEquals(StatusSesiBelajar.Selesai("Catatan diskusi selesai"), dtoNested.keSesiBelajar().status)

        val dtoBaru = SesiBelajar(
            id = 0,
            judul = "Basis Data",
            mataKuliah = MataKuliah("IF25-21012", "Basis Data", 3),
            waktuMulai = "2026-10-26T10:00",
            tautanMeeting = "https://meet.google.com/abc",
            status = StatusSesiBelajar.Dijadwalkan,
        ).keDtoBaru()
        assertEquals("Dijadwalkan", dtoBaru.status)
        assertEquals("IF25-21012", dtoBaru.mataKuliahKode)
    }

    @Test
    fun sesiApiGetSemuaAmbilDanPostDenganIgnoreUnknownKeys() = runTest {
        var methodTerakhir: HttpMethod? = null
        val engine = MockEngine { req ->
            methodTerakhir = req.method
            val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
            when {
                req.url.encodedPath == "/sesi" && req.method == HttpMethod.Get -> respond(
                    content = """[{"id":1,"judul":"PAM: Ktor","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-25T09:00","status":"Dijadwalkan","ekstraTidakDipakai":true}]""",
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )
                req.url.encodedPath == "/sesi/1" && req.method == HttpMethod.Get -> respond(
                    content = """{"id":1,"judul":"PAM: Ktor","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-25T09:00","status":"Dijadwalkan"}""",
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )
                req.url.encodedPath == "/sesi" && req.method == HttpMethod.Post -> respond(
                    content = """{"id":9,"judul":"Baru","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-26T09:00","status":"Dijadwalkan"}""",
                    status = HttpStatusCode.Created,
                    headers = jsonHeaders,
                )
                else -> respond("Not Found", HttpStatusCode.NotFound)
            }
        }
        val client = buatClient(engine = engine)
        val api = SesiApi(client, baseUrl = "http://localhost:18080/")

        val daftar = api.semua()
        assertEquals(1, daftar.size)
        assertEquals("PAM: Ktor", daftar.first().judul)

        val detail = api.ambil(1)
        assertEquals(1, detail.id)

        val terkirim = api.kirim(
            SesiBelajarBaruDto(
                judul = "Baru",
                mataKuliahKode = "IF25-22017",
                mataKuliahNama = "PAM",
                waktuMulai = "2026-10-26T09:00",
            )
        )
        assertEquals(HttpMethod.Post, methodTerakhir)
        assertEquals(9, terkirim.id)
        client.close()
    }

    @Test
    fun expectSuccessMelemparExceptionPadaHttp404DanHttp500() = runTest {
        val engine = MockEngine { req ->
            when (req.url.encodedPath) {
                "/sesi/404" -> respond("""{"error":"not found"}""", HttpStatusCode.NotFound)
                else -> respond("<html>Internal Server Error</html>", HttpStatusCode.InternalServerError)
            }
        }
        val client = buatClient(engine = engine)
        val api = SesiApi(client, baseUrl = "http://localhost:18080")

        val ex404 = assertFailsWith<ClientRequestException> { api.ambil(404) }
        assertEquals("Sesi belajar tidak ditemukan.", pesanUntuk(ex404))

        val ex500 = assertFailsWith<ServerResponseException> { api.semua() }
        assertTrue(pesanUntuk(ex500).contains("500"))
        client.close()
    }
}
