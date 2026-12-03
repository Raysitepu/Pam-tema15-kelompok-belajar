package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.data.SumberSesiBelajarDummy
import com.example.myfirstkmpapp.data.remote.SesiApi
import com.example.myfirstkmpapp.data.remote.SumberSesiJaringan
import com.example.myfirstkmpapp.data.remote.buatClient
import com.example.myfirstkmpapp.data.remote.pesanUntuk
import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Unit test Repository P6 (`SumberSesiJaringan` & `SumberSesiBelajarDummy`) — Nadia Anatashiva (123140060). */
class SumberSesiJaringanTest {

    @Test
    fun sumberJaringanMemetakanSemuaAmbilPantauDanKirim() = runTest {
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
        val engine = MockEngine { req ->
            when {
                req.url.encodedPath == "/sesi" && req.method == HttpMethod.Get -> respond(
                    content = """[{"id":1,"judul":"PAM: Ktor","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-25T09:00","status":"Dijadwalkan"}]""",
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )
                req.url.encodedPath == "/sesi/1" && req.method == HttpMethod.Get -> respond(
                    content = """{"id":1,"judul":"PAM: Ktor","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-25T09:00","status":"Berlangsung","ruang":"Lab IF"}""",
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )
                req.url.encodedPath == "/sesi" && req.method == HttpMethod.Post -> respond(
                    content = """{"id":10,"judul":"PAM: Sesi Baru","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-10-26T14:00","tautan_meeting":"https://meet.google.com/abc","status":"Dijadwalkan"}""",
                    status = HttpStatusCode.Created,
                    headers = jsonHeaders,
                )
                else -> respond("Not Found", HttpStatusCode.NotFound)
            }
        }
        val client = buatClient(engine = engine)
        val sumber = SumberSesiJaringan(SesiApi(client, baseUrl = "http://localhost:18080"))

        val daftar = sumber.semua()
        assertEquals(1, daftar.size)
        assertEquals("PAM: Ktor", daftar.first().judul)

        val detail = sumber.ambil(1)
        assertEquals(StatusSesiBelajar.Berlangsung("Lab IF"), detail.status)

        val dipantau = sumber.pantau(1).first()
        assertEquals(detail, dipantau)

        val terkirim = sumber.kirim(
            SesiBelajar(
                id = 0,
                judul = "PAM: Sesi Baru",
                mataKuliah = MataKuliah("IF25-22017", "PAM", 3),
                waktuMulai = "2026-10-26T14:00",
                tautanMeeting = "https://meet.google.com/abc",
                status = StatusSesiBelajar.Dijadwalkan,
            )
        )
        assertEquals(10, terkirim.id)
        assertEquals("https://meet.google.com/abc", terkirim.tautanMeeting)
        client.close()
    }

    @Test
    fun sumberJaringanMeneruskanHttpErrorDenganPesanRamah() = runTest {
        val engine = MockEngine {
            respond("<html>Server Error</html>", HttpStatusCode.InternalServerError)
        }
        val client = buatClient(engine = engine)
        val sumber = SumberSesiJaringan(SesiApi(client, baseUrl = "http://localhost:18080"))

        val ex = assertFailsWith<ServerResponseException> { sumber.semua() }
        assertTrue(pesanUntuk(ex).contains("500"))
        client.close()
    }

    @Test
    fun sumberDummyMendukungSemuaDanKirimSambilMenjagaFallbackAmbil() = runTest {
        val dummy = SumberSesiBelajarDummy()
        val awal = dummy.semua()
        assertEquals(3, awal.size)

        val baru = dummy.kirim(
            SesiBelajar(
                id = 0,
                judul = "PAM: Uji Dummy",
                mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
                waktuMulai = "2026-10-30T19:00",
                tautanMeeting = null,
                status = StatusSesiBelajar.Dijadwalkan,
            )
        )
        assertEquals(4, baru.id)
        assertEquals(4, dummy.semua().size)
        assertEquals("PAM: Uji Dummy", dummy.ambil(4).judul)
        assertEquals("Sesi Belajar Mandiri #99", dummy.ambil(99).judul)
    }
}
